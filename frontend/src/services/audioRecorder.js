import { Capacitor } from '@capacitor/core';

/**
 * 音频录制服务
 * 支持Web和Android/iOS平台
 * 使用Web Audio API进行录音
 */
class AudioRecorder {
  constructor() {
    this.mediaRecorder = null;
    this.audioChunks = [];
    this.stream = null;
    this.isRecording = false;
    this.audioContext = null;
    this.analyser = null;
    this.dataArray = null;
    this.onVolumeChange = null;
  }

  /**
   * 检查是否支持录音
   */
  isSupported() {
    return !!(navigator.mediaDevices && navigator.mediaDevices.getUserMedia);
  }

  /**
   * 请求麦克风权限并开始录音
   * @param {Object} options - 录音选项
   * @param {Function} options.onVolumeChange - 音量变化回调 (0-100)
   * @returns {Promise<void>}
   */
  async start(options = {}) {
    if (this.isRecording) {
      throw new Error('录音已在进行中');
    }

    if (!this.isSupported()) {
      throw new Error('当前设备不支持录音功能');
    }

    try {
      // 请求麦克风权限
      this.stream = await navigator.mediaDevices.getUserMedia({
        audio: {
          echoCancellation: true,
          noiseSuppression: true,
          autoGainControl: true,
          sampleRate: 44100,
        }
      });

      // 创建音频上下文用于音量检测
      this.audioContext = new (window.AudioContext || window.webkitAudioContext)();
      const source = this.audioContext.createMediaStreamSource(this.stream);
      this.analyser = this.audioContext.createAnalyser();
      this.analyser.fftSize = 256;
      source.connect(this.analyser);
      
      const bufferLength = this.analyser.frequencyBinCount;
      this.dataArray = new Uint8Array(bufferLength);

      // 设置音量检测回调
      if (options.onVolumeChange) {
        this.onVolumeChange = options.onVolumeChange;
        this.startVolumeDetection();
      }

      // 检测MIME类型支持
      const mimeTypes = [
        'audio/webm;codecs=opus',
        'audio/webm',
        'audio/mp4',
        'audio/ogg;codecs=opus',
        'audio/wav',
      ];
      
      let selectedMimeType = '';
      for (const type of mimeTypes) {
        if (MediaRecorder.isTypeSupported(type)) {
          selectedMimeType = type;
          break;
        }
      }

      // 创建MediaRecorder
      this.mediaRecorder = new MediaRecorder(this.stream, {
        mimeType: selectedMimeType || undefined,
        audioBitsPerSecond: 128000,
      });

      this.audioChunks = [];

      this.mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
          this.audioChunks.push(event.data);
        }
      };

      this.mediaRecorder.onstop = () => {
        this.stopVolumeDetection();
      };

      this.mediaRecorder.onerror = (event) => {
        console.error('录音错误:', event);
        this.cleanup();
      };

      // 开始录音，每100ms收集一次数据
      this.mediaRecorder.start(100);
      this.isRecording = true;

    } catch (error) {
      this.cleanup();
      
      // 处理特定错误
      if (error.name === 'NotAllowedError' || error.name === 'PermissionDeniedError') {
        throw new Error('麦克风权限被拒绝，请在设置中允许访问麦克风');
      } else if (error.name === 'NotFoundError') {
        throw new Error('未找到麦克风设备');
      } else if (error.name === 'NotReadableError') {
        throw new Error('麦克风被其他应用占用');
      } else {
        throw new Error('启动录音失败: ' + error.message);
      }
    }
  }

  /**
   * 开始音量检测
   */
  startVolumeDetection() {
    const detectVolume = () => {
      if (!this.isRecording || !this.analyser) return;

      this.analyser.getByteFrequencyData(this.dataArray);
      
      // 计算平均音量
      let sum = 0;
      for (let i = 0; i < this.dataArray.length; i++) {
        sum += this.dataArray[i];
      }
      const average = sum / this.dataArray.length;
      
      // 转换为0-100的音量值
      const volume = Math.min(100, Math.round((average / 128) * 100));
      
      if (this.onVolumeChange) {
        this.onVolumeChange(volume);
      }

      requestAnimationFrame(detectVolume);
    };

    detectVolume();
  }

  /**
   * 停止音量检测
   */
  stopVolumeDetection() {
    this.onVolumeChange = null;
  }

  /**
   * 停止录音并返回音频文件
   * @returns {Promise<{blob: Blob, file: File, duration: number, url: string}>}
   */
  async stop() {
    if (!this.isRecording) {
      throw new Error('录音未开始');
    }

    return new Promise((resolve, reject) => {
      const startTime = this.mediaRecorder.startTime || Date.now();
      
      this.mediaRecorder.onstop = () => {
        try {
          const endTime = Date.now();
          const duration = Math.round((endTime - startTime) / 1000);

          // 创建Blob
          const mimeType = this.mediaRecorder.mimeType || 'audio/webm';
          const blob = new Blob(this.audioChunks, { type: mimeType });
          
          // 创建File对象
          const extension = this.getExtensionFromMimeType(mimeType);
          const fileName = `recording_${Date.now()}.${extension}`;
          const file = new File([blob], fileName, { type: mimeType });
          
          // 创建URL
          const url = URL.createObjectURL(blob);

          this.cleanup();

          resolve({
            blob,
            file,
            duration,
            url,
            mimeType,
          });
        } catch (error) {
          this.cleanup();
          reject(error);
        }
      };

      this.mediaRecorder.stop();
      this.isRecording = false;
    });
  }

  /**
   * 取消录音
   */
  cancel() {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.stop();
    }
    this.cleanup();
  }

  /**
   * 清理资源
   */
  cleanup() {
    this.isRecording = false;
    this.stopVolumeDetection();

    // 停止所有轨道
    if (this.stream) {
      this.stream.getTracks().forEach(track => track.stop());
      this.stream = null;
    }

    // 关闭音频上下文
    if (this.audioContext) {
      this.audioContext.close().catch(() => {});
      this.audioContext = null;
    }

    this.mediaRecorder = null;
    this.audioChunks = [];
    this.analyser = null;
    this.dataArray = null;
  }

  /**
   * 获取录音状态
   */
  getStatus() {
    return {
      isRecording: this.isRecording,
      isSupported: this.isSupported(),
    };
  }

  /**
   * 从MIME类型获取文件扩展名
   */
  getExtensionFromMimeType(mimeType) {
    const typeMap = {
      'audio/webm': 'webm',
      'audio/webm;codecs=opus': 'webm',
      'audio/mp4': 'm4a',
      'audio/mpeg': 'mp3',
      'audio/ogg': 'ogg',
      'audio/ogg;codecs=opus': 'ogg',
      'audio/wav': 'wav',
    };
    
    for (const [type, ext] of Object.entries(typeMap)) {
      if (mimeType.includes(type)) {
        return ext;
      }
    }
    
    return 'webm';
  }
}

// 创建单例实例
const audioRecorder = new AudioRecorder();

export default audioRecorder;
export { AudioRecorder };
