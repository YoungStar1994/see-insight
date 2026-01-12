import React, { useState } from 'react';
import MainLayout from './layouts/MainLayout';
import DecoderView from './features/decoder/DecoderView';
import DojoSimulator from './features/dojo/DojoSimulator';
import DashboardView from './features/dashboard/DashboardView';

function App() {
  const [activeTab, setActiveTab] = useState('decoder');

  return (
    <MainLayout activeTab={activeTab} setActiveTab={setActiveTab}>
      {activeTab === 'decoder' && <DecoderView />}
      {activeTab === 'dojo' && <DojoSimulator />}
      {activeTab === 'dashboard' && <DashboardView />}
    </MainLayout>
  );
}

export default App;
