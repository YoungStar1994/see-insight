import React from 'react';
import { Loader2 } from 'lucide-react';

const LoadingState = ({ text = "正在深度解码..." }) => (
    <div className="flex flex-col items-center justify-center py-12 space-y-4">
        <div className="relative w-16 h-16">
            <div className="absolute top-0 left-0 w-full h-full border-4 border-slate-700 rounded-full"></div>
            <div className="absolute top-0 left-0 w-full h-full border-4 border-t-purple-500 rounded-full animate-spin"></div>
        </div>
        <div className="text-center space-y-1">
            <p className="text-purple-400 font-medium animate-pulse">{text}</p>
            <p className="text-xs text-gray-500">分析情绪微表情 | 计算权力权重 | 检索心理学模型</p>
        </div>
    </div>
);

export default LoadingState;
