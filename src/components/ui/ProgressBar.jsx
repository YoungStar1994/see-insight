import React from 'react';

const ProgressBar = ({ value, colorClass }) => (
    <div className="w-full bg-slate-700 rounded-full h-2.5 mb-1">
        <div className={`h-2.5 rounded-full ${colorClass}`} style={{ width: `${value}%` }}></div>
    </div>
);

export default ProgressBar;
