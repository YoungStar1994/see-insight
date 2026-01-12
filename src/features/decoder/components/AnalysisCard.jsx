import React from 'react';
import { Sparkles, Activity, Zap, ShieldAlert, Brain } from 'lucide-react';
import ProgressBar from '../../../components/ui/ProgressBar';

const AnalysisCard = ({ result }) => {
    if (!result) return null;

    return (
        <div className="animate-fade-in-up space-y-4 pb-20 md:pb-0">
            {/* 核心解码 */}
            <div className="glass-panel rounded-2xl p-5 border-l-4 border-l-purple-500">
                <h3 className="text-purple-300 text-xs font-bold uppercase tracking-wider mb-3 flex items-center">
                    <Sparkles className="w-3 h-3 mr-1.5" /> 潜台词解码器 (Subtext Decoder)
                </h3>
                <div className="mb-4">
                    <p className="text-[10px] text-gray-500 mb-1.5 uppercase tracking-wide">原始内容</p>
                    <div className="p-3 bg-slate-900/60 rounded-xl text-gray-300 italic text-sm leading-relaxed">
                        "{result.original}"
                    </div>
                </div>
                <div>
                    <p className="text-[10px] text-purple-400 mb-1.5 uppercase tracking-wide font-bold">AI 深度翻译</p>
                    <div className="p-4 bg-purple-500/10 rounded-xl text-purple-100 border border-purple-500/20 shadow-inner text-sm leading-relaxed relative overflow-hidden">
                        <div className="absolute top-0 left-0 w-1 h-full bg-purple-500"></div>
                        {result.subtext}
                    </div>
                </div>
            </div>

            {/* 仪表盘 */}
            <div className="grid grid-cols-2 gap-4">
                {/* 情绪温度 */}
                <div className="glass-panel p-4 rounded-2xl relative overflow-hidden">
                    <div className="flex items-center mb-3 relative z-10">
                        <Activity className="w-3.5 h-3.5 text-pink-500 mr-2" />
                        <span className="text-[10px] text-gray-400 font-bold uppercase">情绪光谱</span>
                    </div>
                    <div className={`text-xl font-bold ${result.emotion.color} mb-2 relative z-10`}>
                        {result.emotion.primary}
                    </div>
                    <ProgressBar value={result.emotion.intensity} colorClass="bg-gradient-to-r from-blue-500 to-pink-500" />
                    <div className="text-right text-[10px] text-gray-500 mt-1">{result.emotion.intensity}% 强度</div>

                    {/* Bg decorative */}
                    <div className={`absolute -bottom-6 -right-6 w-24 h-24 rounded-full blur-xl opacity-20 ${result.emotion.color.replace('text-', 'bg-')}`}></div>
                </div>

                {/* 权力天平 */}
                <div className="glass-panel p-4 rounded-2xl relative overflow-hidden">
                    <div className="flex items-center mb-3 relative z-10">
                        <Zap className="w-3.5 h-3.5 text-yellow-500 mr-2" />
                        <span className="text-[10px] text-gray-400 font-bold uppercase">权力动态</span>
                    </div>
                    <div className="flex justify-between text-[10px] text-gray-400 mb-1.5 relative z-10">
                        <span>你 ({result.powerDynamic.userScore})</span>
                        <span>对方 ({result.powerDynamic.otherScore})</span>
                    </div>
                    <div className="relative h-2 bg-slate-700/50 rounded-full mb-2 overflow-hidden z-10">
                        <div className="absolute top-0 bottom-0 left-0 bg-blue-500 transition-all duration-500" style={{ width: `${result.powerDynamic.userScore}%` }}></div>
                        <div className="absolute top-0 bottom-0 right-0 bg-red-500 transition-all duration-500" style={{ width: `${result.powerDynamic.otherScore}%` }}></div>
                    </div>
                    <div className="text-center text-sm font-bold text-white mt-1 relative z-10">
                        {result.powerDynamic.status}
                    </div>
                </div>
            </div>

            {/* 风险预警 */}
            {result.flags.length > 0 && (
                <div className="bg-red-900/10 border border-red-500/20 p-4 rounded-2xl relative overflow-hidden">
                    <div className="flex items-center mb-3 relative z-10">
                        <ShieldAlert className="w-4 h-4 text-red-400 mr-2" />
                        <span className="text-xs text-red-400 font-bold uppercase">高风险模式检测</span>
                    </div>
                    <div className="flex flex-wrap gap-2 relative z-10">
                        {result.flags.map((flag, idx) => (
                            <span key={idx} className="px-2.5 py-1 bg-red-500/10 text-red-200 text-[10px] font-medium rounded-md border border-red-500/20">
                                {flag}
                            </span>
                        ))}
                    </div>
                </div>
            )}

            {/* 建议 */}
            <div className="glass-panel rounded-2xl p-5">
                <h3 className="text-green-400 text-xs font-bold uppercase tracking-wider mb-4 flex items-center">
                    <Brain className="w-3 h-3 mr-1.5" /> 应对策略 (Strategy)
                </h3>

                <div className="space-y-4">
                    <div>
                        <div className="text-[10px] text-green-400 mb-2 flex items-center font-bold">
                            <span className="w-1.5 h-1.5 rounded-full bg-green-500 mr-2 shadow-[0_0_5px_rgba(34,197,94,0.6)]"></span>
                            温和版 (维护关系)
                        </div>
                        <div className="p-3 bg-slate-900/50 rounded-xl border border-slate-700/50 text-gray-300 text-sm hover:border-green-500/30 transition-colors cursor-copy select-all">
                            "{result.advice.soft}"
                        </div>
                    </div>
                    <div>
                        <div className="text-[10px] text-orange-400 mb-2 flex items-center font-bold">
                            <span className="w-1.5 h-1.5 rounded-full bg-orange-500 mr-2 shadow-[0_0_5px_rgba(249,115,22,0.6)]"></span>
                            坚定版 (设立边界)
                        </div>
                        <div className="p-3 bg-slate-900/50 rounded-xl border border-slate-700/50 text-gray-300 text-sm hover:border-orange-500/30 transition-colors cursor-copy select-all">
                            "{result.advice.firm}"
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AnalysisCard;
