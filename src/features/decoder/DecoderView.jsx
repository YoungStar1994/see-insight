import React, { useState } from 'react';
import { Sparkles, Mic, Image as ImageIcon, Loader2, RefreshCw, Activity, Brain } from 'lucide-react';
import { analyzeText } from './api/openRouterService';
import AnalysisCard from './components/AnalysisCard';
import LoadingState from '../../components/ui/LoadingState';

const DecoderView = () => {
    const [inputText, setInputText] = useState('');
    const [isAnalyzing, setIsAnalyzing] = useState(false);
    const [isTranscribing, setIsTranscribing] = useState(false);
    const [isProcessingImage, setIsProcessingImage] = useState(false);
    const [result, setResult] = useState(null);
    const [error, setError] = useState(null);

    const handleAnalyze = async (textToAnalyze) => {
        const text = textToAnalyze || inputText;
        if (!text) return;

        setIsAnalyzing(true);
        setResult(null);
        setError(null);

        try {
            const data = await analyzeText(text);
            setResult(data);
        } catch (err) {
            console.error("Analysis error:", err);
            setError("AI 分析失败，请稍后重试或检查网络连接。");
        } finally {
            setIsAnalyzing(false);
        }
    };

    const loadExample = (type) => {
        const examples = {
            pua: "你这人怎么这么敏感？我就是开个玩笑而已，只有你才会把这种事当真。我对你这么好，你还不知足。",
            guilt: "没事，你忙你的吧。反正我这些年生病住院也是一个人扛过来的，我不像你，命好，有人疼。",
        };
        setInputText(examples[type]);
        handleAnalyze(examples[type]);
    };

    // 模拟语音输入
    const handleAudioInput = () => {
        if (isTranscribing) return;
        setIsTranscribing(true);
        setInputText(""); // 清空现有输入
        // 模拟录音 -> 转文字延迟
        setTimeout(() => {
            const mockAudioText = "（带着哭腔）其实我根本不在乎你去不去聚会，我只是觉得你从来没有考虑过我的感受。每次遇到这种事，你第一反应就是逃避，留我一个人面对。";
            setInputText(mockAudioText);
            setIsTranscribing(false);
        }, 2000);
    };

    // 模拟图片上传 OCR
    const handleImageInput = () => {
        if (isProcessingImage) return;
        setIsProcessingImage(true);
        setInputText(""); // 清空现有输入
        // 模拟上传 -> OCR 识别延迟
        setTimeout(() => {
            const mockOCRText = "[23:15] 他：行吧，都是我的错行了吧？\n[23:16] 他：你满意了吗？\n[23:16] 他：反正我在你心里也就是个外人。\n[23:18] 他：以后我的事你少管。";
            setInputText(mockOCRText);
            setIsProcessingImage(false);
        }, 2000);
    };

    return (
        <div className="p-4 md:p-8 h-full flex flex-col md:flex-row gap-6 max-w-7xl mx-auto">

            {/* Left Panel: Input & Controls */}
            <div className={`flex-1 flex flex-col transition-all duration-500 ${result ? 'md:w-1/3 md:flex-none' : 'md:w-full md:max-w-2xl md:mx-auto'}`}>

                <div className="text-center py-4 md:py-8 md:text-left">
                    <h2 className="text-2xl font-bold text-white mb-2 flex items-center justify-center md:justify-start">
                        关系透镜 <span className="ml-2 text-xs bg-purple-500/20 text-purple-300 px-2 py-0.5 rounded-full border border-purple-500/30">AI Decoder</span>
                    </h2>
                    <p className="text-gray-400 text-sm">将模糊的对话放入 AI 显微镜下，<br className="md:hidden" />看清背后的动机与权力结构。</p>
                </div>

                <div className="space-y-4 bg-slate-900/50 p-4 rounded-2xl border border-white/5 shadow-inner flex-1 flex flex-col">
                    <div className="relative flex-1 min-h-[160px]">
                        <textarea
                            value={inputText}
                            onChange={(e) => setInputText(e.target.value)}
                            placeholder={isTranscribing ? "正在录音并转换为文字..." : isProcessingImage ? "正在扫描图片提取文字..." : "粘贴对话记录，或使用下方按钮..."}
                            disabled={isTranscribing || isProcessingImage}
                            className={`w-full h-full bg-slate-950/50 border border-slate-700/50 rounded-xl p-4 text-sm focus:outline-none focus:ring-2 focus:ring-purple-500/50 focus:border-purple-500/50 text-gray-300 resize-none transition-all placeholder:text-slate-600 ${isTranscribing || isProcessingImage ? 'opacity-50 animate-pulse' : ''}`}
                        />

                        {/* Controls Overlay */}
                        <div className="absolute bottom-3 right-3 flex space-x-2">
                            <button
                                onClick={handleAudioInput}
                                disabled={isTranscribing || isProcessingImage}
                                className={`p-2 rounded-full transition-colors flex items-center justify-center backdrop-blur-sm ${isTranscribing ? 'bg-red-500/20 text-red-500 animate-pulse ring-2 ring-red-500' : 'bg-slate-800/80 text-gray-400 hover:bg-purple-500 hover:text-white border border-slate-700/50'}`}
                                title="录音分析 (模拟)"
                            >
                                {isTranscribing ? <Loader2 className="w-4 h-4 animate-spin" /> : <Mic className="w-4 h-4" />}
                            </button>
                            <button
                                onClick={handleImageInput}
                                disabled={isTranscribing || isProcessingImage}
                                className={`p-2 rounded-full transition-colors flex items-center justify-center backdrop-blur-sm ${isProcessingImage ? 'bg-blue-500/20 text-blue-500 animate-pulse ring-2 ring-blue-500' : 'bg-slate-800/80 text-gray-400 hover:bg-blue-500 hover:text-white border border-slate-700/50'}`}
                                title="上传截图 (模拟)"
                            >
                                {isProcessingImage ? <Loader2 className="w-4 h-4 animate-spin" /> : <ImageIcon className="w-4 h-4" />}
                            </button>
                        </div>
                    </div>

                    <button
                        onClick={() => handleAnalyze()}
                        disabled={!inputText || isTranscribing || isProcessingImage || isAnalyzing}
                        className="w-full bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-purple-900/30 transition-all active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center group"
                    >
                        {isAnalyzing ? <Loader2 className="w-5 h-5 animate-spin mr-2" /> : <Sparkles className="w-5 h-5 mr-2 group-hover:rotate-12 transition-transform" />}
                        {isAnalyzing ? "正在深度解码..." : "开始深度分析"}
                    </button>
                </div>

                <div className="mt-6 md:mt-8">
                    <p className="text-xs text-gray-500 mb-3 text-center md:text-left uppercase tracking-wider font-semibold">快速载入典型场景</p>
                    <div className="grid grid-cols-2 gap-3">
                        <button onClick={() => loadExample('pua')} className="p-3 bg-slate-900/50 hover:bg-slate-800 border border-slate-800/50 hover:border-purple-500/30 rounded-xl text-left transition-all group">
                            <span className="text-xs text-purple-400 block mb-1 group-hover:text-purple-300 font-medium">场景 A: 煤气灯</span>
                            <span className="text-[10px] text-gray-500 group-hover:text-gray-400">"你太敏感了..."</span>
                        </button>
                        <button onClick={() => loadExample('guilt')} className="p-3 bg-slate-900/50 hover:bg-slate-800 border border-slate-800/50 hover:border-orange-500/30 rounded-xl text-left transition-all group">
                            <span className="text-xs text-orange-400 block mb-1 group-hover:text-orange-300 font-medium">场景 B: 道德绑架</span>
                            <span className="text-[10px] text-gray-500 group-hover:text-gray-400">"我都是为了你好..."</span>
                        </button>
                    </div>
                </div>
            </div>

            {/* Right Panel: Results */}
            <div className={`flex-1 transition-all duration-500 ${result ? 'opacity-100 translate-x-0' : 'hidden md:flex md:opacity-50 md:grayscale md:scale-95 opacity-0'}`}>
                {isAnalyzing ? (
                    <div className="h-full flex items-center justify-center bg-slate-900/30 rounded-3xl border border-white/5 backdrop-blur-sm">
                        <LoadingState text="正在构建心理侧写..." />
                    </div>
                ) : error ? (
                    <div className="h-full flex flex-col items-center justify-center bg-slate-900/30 rounded-3xl border border-red-500/30 backdrop-blur-sm p-8 text-center">
                        <div className="w-16 h-16 bg-red-500/10 rounded-full flex items-center justify-center mb-4">
                            <Activity className="w-8 h-8 text-red-500" />
                        </div>
                        <h3 className="text-xl font-bold text-white mb-2">分析未能完成</h3>
                        <p className="text-gray-400 mb-6">{error}</p>
                        <button
                            onClick={() => handleAnalyze()}
                            className="bg-slate-800 hover:bg-slate-700 text-white px-6 py-2 rounded-xl transition-colors"
                        >
                            重试
                        </button>
                    </div>
                ) : result ? (
                    <div className="h-full overflow-y-auto no-scrollbar rounded-3xl bg-slate-900/30 border border-white/5 backdrop-blur-sm p-1">
                        <div className="flex justify-between items-center p-4 border-b border-white/5 bg-white/5 backdrop-blur-md sticky top-0 z-10 rounded-t-3xl">
                            <h2 className="text-white font-bold flex items-center">
                                <Activity className="w-4 h-4 mr-2 text-green-400" /> 分析报告
                            </h2>
                            <button onClick={() => { setResult(null); setInputText(''); }} className="text-xs bg-slate-800 hover:bg-slate-700 text-gray-300 px-3 py-1.5 rounded-full flex items-center transition-colors">
                                <RefreshCw className="w-3 h-3 mr-1" /> 重置
                            </button>
                        </div>
                        <div className="p-4 md:p-6">
                            <AnalysisCard result={result} />
                        </div>
                    </div>
                ) : (
                    <div className="hidden md:flex h-full items-center justify-center flex-col text-slate-700 border-2 border-dashed border-slate-800 rounded-3xl bg-slate-900/20">
                        <Brain className="w-16 h-16 mb-4 opacity-20" />
                        <p className="font-medium text-slate-600">等待输入...</p>
                        <p className="text-xs text-slate-700 mt-2 max-w-xs text-center">在左侧输入对话内容，AI 将为您拆解潜台词与心理博弈。</p>
                    </div>
                )}
            </div>
        </div>
    );
};

export default DecoderView;
