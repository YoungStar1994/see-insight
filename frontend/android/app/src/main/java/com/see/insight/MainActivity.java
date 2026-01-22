package com.see.insight;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(android.os.Bundle savedInstanceState) {
        registerPlugin(ChatOverlayPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
