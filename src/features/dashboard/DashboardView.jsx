import React from 'react';
import { Activity } from 'lucide-react';

const DashboardView = () => {
    return (
        <div className="p-6 md:p-10 max-w-6xl mx-auto h-full overflow-y-auto">
            <div className="mb-8">
                <h2 className="text-2xl font-bold text-white mb-2">关系健康度趋势</h2>
                <p className="text-gray-400 text-sm">基于过去 30 天的对话分析</p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                {/* Main Chart Placeholder */}
                <div className="col-span-1 md:col-span-2 md:row-span-2 glass-panel rounded-3xl p-8 min-h-[300px] flex flex-col items-center justify-center border border-white/5 relative overflow-hidden group">
                    <div className="absolute inset-0 bg-gradient-to-tr from-purple-500/10 to-transparent opacity-50 group-hover:opacity-100 transition-opacity"></div>
                    <Activity className="w-16 h-16 mb-4 text-slate-700 group-hover:text-purple-500/50 transition-colors duration-500" />
                    <h3 className="text-xl font-medium text-slate-300 relative z-10">长期趋势追踪</h3>
                    <p className="text-sm mt-2 text-slate-500 max-w-md text-center relative z-10">
                        RAG 引擎正在学习您的对话模式。在 Pro 版本中，这里将展示情绪波动曲线与权力动态热力图。
                    </p>
                </div>

                {/* Stat Card 1 */}
                <div className="glass-panel p-6 rounded-3xl border border-white/5 flex flex-col justify-between h-40">
                    <div className="text-slate-400 text-xs font-bold uppercase tracking-wider">本周对话分析</div>
                    <div className="text-4xl font-bold text-white">0</div>
                    <div className="flex items-center text-xs text-slate-500">
                        <span className="w-2 h-2 rounded-full bg-slate-600 mr-2"></span>
                        暂无数据
                    </div>
                </div>

                {/* Stat Card 2 */}
                <div className="glass-panel p-6 rounded-3xl border border-white/5 flex flex-col justify-between h-40">
                    <div className="text-slate-400 text-xs font-bold uppercase tracking-wider">高风险触发次数</div>
                    <div className="text-4xl font-bold text-green-400">0</div>
                    <div className="flex items-center text-xs text-green-500/70">
                        安全等级：优
                    </div>
                </div>

                {/* Pro Banner */}
                <div className="glass-panel p-6 rounded-3xl border border-purple-500/30 bg-purple-900/10 flex items-center justify-between col-span-1 md:col-span-3">
                    <div>
                        <h4 className="text-lg font-bold text-white mb-1">升级到 Insight Pro</h4>
                        <p className="text-sm text-purple-200/70">解锁无限次分析、历史回溯与伴侣性格建模。</p>
                    </div>
                    <button className="px-6 py-2 bg-white text-purple-900 font-bold rounded-xl hover:bg-gray-100 transition-colors shadow-lg">
                        查看方案
                    </button>
                </div>
            </div>
        </div>
    );
};

export default DashboardView;
