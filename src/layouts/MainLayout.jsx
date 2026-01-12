import React from 'react';
import { Brain, MessageSquare, Bot, Activity, Settings, LogOut } from 'lucide-react';
import clsx from 'clsx';

const NavItem = ({ id, label, icon: Icon, activeTab, setActiveTab, isMobile }) => (
    <button
        onClick={() => setActiveTab(id)}
        className={clsx(
            "flex items-center transition-all duration-200 group",
            isMobile
                ? "flex-col p-2 rounded-lg"
                : "w-full px-4 py-3 rounded-xl mb-1 hover:bg-slate-800/50",
            activeTab === id
                ? (isMobile ? "text-purple-400 scale-110" : "bg-gradient-to-r from-purple-900/30 to-purple-800/10 text-purple-300 border-l-2 border-purple-500 shadow-md shadow-purple-900/10")
                : "text-slate-500 hover:text-slate-300"
        )}
    >
        <Icon className={clsx(
            "transition-colors",
            isMobile ? "w-6 h-6 mb-1" : "w-5 h-5 mr-3",
            activeTab === id && "text-purple-400"
        )} />
        <span className={clsx("font-medium", isMobile ? "text-[10px]" : "text-sm tracking-wide")}>
            {label}
        </span>
        {!isMobile && activeTab === id && (
            <div className="ml-auto w-1.5 h-1.5 rounded-full bg-purple-400 shadow-[0_0_8px_rgba(192,132,252,0.8)]"></div>
        )}
    </button>
);

const MainLayout = ({ children, activeTab, setActiveTab }) => {
    return (
        <div className="flex h-screen w-full bg-[#0B0F19] text-slate-200 font-sans overflow-hidden relative">

            {/* 背景装饰 (Desktop only) */}
            <div className="hidden md:block absolute top-0 -left-20 w-96 h-96 bg-purple-900/20 rounded-full blur-[128px] pointer-events-none"></div>
            <div className="hidden md:block absolute bottom-0 -right-20 w-96 h-96 bg-blue-900/10 rounded-full blur-[128px] pointer-events-none"></div>

            {/* Initialize Sidebar (Desktop) */}
            <aside className="hidden md:flex w-72 flex-col border-r border-slate-800/50 bg-slate-950/50 backdrop-blur-xl z-20 mx-4 my-4 rounded-2xl shadow-2xl relative overflow-hidden ring-1 ring-white/5">
                <div className="absolute inset-0 bg-gradient-to-b from-white/5 to-transparent pointer-events-none"></div>

                {/* Logo Section */}
                <div className="p-6 border-b border-slate-800/50 flex items-center gap-3 relative z-10">
                    <div className="w-10 h-10 bg-gradient-to-tr from-purple-600 via-purple-500 to-indigo-500 rounded-xl flex items-center justify-center shadow-lg shadow-purple-500/30 ring-1 ring-white/10">
                        <Brain className="w-6 h-6 text-white" />
                    </div>
                    <div>
                        <h1 className="text-xl font-bold text-white tracking-tight">洞察者</h1>
                        <p className="text-[10px] text-purple-300/70 font-semibold uppercase tracking-[0.2em]">Insight AI</p>
                    </div>
                </div>

                {/* Navigation */}
                <nav className="flex-1 px-4 py-6 space-y-2 overflow-y-auto relative z-10">
                    <p className="px-4 text-xs font-semibold text-slate-600 uppercase tracking-wider mb-2">主功能</p>
                    <NavItem id="decoder" label="关系转译" icon={MessageSquare} activeTab={activeTab} setActiveTab={setActiveTab} />
                    <NavItem id="dojo" label="社交演练场" icon={Bot} activeTab={activeTab} setActiveTab={setActiveTab} />
                    <NavItem id="dashboard" label="情感趋势" icon={Activity} activeTab={activeTab} setActiveTab={setActiveTab} />
                </nav>

                {/* User / Footer */}
                <div className="p-4 border-t border-slate-800/50 bg-slate-900/30 relative z-10">
                    <button className="flex items-center w-full p-3 rounded-xl hover:bg-slate-800/50 transition-colors group">
                        <div className="w-9 h-9 rounded-full bg-gradient-to-br from-slate-700 to-slate-800 border border-slate-600 flex items-center justify-center">
                            <span className="text-xs font-bold text-slate-300">USER</span>
                        </div>
                        <div className="ml-3 text-left">
                            <p className="text-sm font-medium text-slate-200 group-hover:text-white">我的账户</p>
                            <p className="text-xs text-slate-500">Pro Plan</p>
                        </div>
                        <Settings className="w-4 h-4 ml-auto text-slate-500 group-hover:text-slate-300" />
                    </button>
                </div>
            </aside>

            {/* Main Content Area */}
            <main className="flex-1 flex flex-col h-full overflow-hidden relative z-10 md:my-4 md:mr-4 md:rounded-2xl md:ring-1 md:ring-white/5 md:bg-slate-900/40 md:backdrop-blur-sm md:shadow-2xl">

                {/* Mobile Header */}
                <div className="md:hidden px-5 py-4 bg-slate-900/90 backdrop-blur-md sticky top-0 z-20 border-b border-slate-800 flex justify-between items-center">
                    <div className="flex items-center gap-2">
                        <div className="w-8 h-8 bg-gradient-to-tr from-purple-600 to-blue-500 rounded-lg flex items-center justify-center shadow-lg shadow-purple-900/50">
                            <Brain className="w-5 h-5 text-white" />
                        </div>
                        <div>
                            <h1 className="text-lg font-bold text-white tracking-tight">洞察者</h1>
                        </div>
                    </div>
                    <div className="w-2 h-2 rounded-full bg-green-500 shadow-[0_0_10px_rgba(34,197,94,0.5)]"></div>
                </div>

                {/* Content Scroll Area */}
                <div className="flex-1 overflow-y-auto overflow-x-hidden relative scroll-smooth">
                    <div className="h-full w-full max-w-7xl mx-auto">
                        {children}
                    </div>
                </div>

                {/* Mobile Bottom Tab Bar */}
                <div className="md:hidden bg-slate-900/90 backdrop-blur-lg border-t border-slate-800 py-1 px-6 flex justify-between items-center pb-safe safe-area-bottom">
                    <NavItem id="decoder" label="解码" icon={MessageSquare} activeTab={activeTab} setActiveTab={setActiveTab} isMobile />
                    <NavItem id="dojo" label="演练" icon={Bot} activeTab={activeTab} setActiveTab={setActiveTab} isMobile />
                    <NavItem id="dashboard" label="趋势" icon={Activity} activeTab={activeTab} setActiveTab={setActiveTab} isMobile />
                </div>
            </main>
        </div>
    );
};

export default MainLayout;
