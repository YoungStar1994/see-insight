/**
 * 模拟服务 - 处理前端模拟交互逻辑
 */
export const simulationService = {
    /**
     * 模拟音频录制过程
     * @param {Function} onStart - 开始录制的回调
     * @param {Function} onComplete - 完成录制的回调(返回模拟文本)
     * @param {number} duration - 模拟耗时(ms)
     */
    simulateAudio(onStart, onComplete, duration = 3000) {
        onStart();
        setTimeout(() => {
            const mockText = '（带着哭腔）你怎么总是这么晚才回消息？你是不是根本不在乎我了？';
            onComplete(mockText);
        }, duration);
    },

    /**
     * 模拟图片扫描过程
     * @param {Function} onStart - 开始扫描的回调
     * @param {Function} onComplete - 完成扫描的回调(返回模拟文本)
     * @param {number} duration - 模拟耗时(ms)
     */
    simulateImage(onStart, onComplete, duration = 2500) {
        onStart();
        setTimeout(() => {
            const mockText = 'A: 明晚一起吃个饭？\nB: 看情况吧，最近挺忙的。\nA: 忙到连吃饭的时间都没有了？还是在躲着我？';
            onComplete(mockText);
        }, duration);
    }
};
