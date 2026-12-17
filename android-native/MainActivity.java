package com.guan.messaging;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(GuanNativeActionsPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
