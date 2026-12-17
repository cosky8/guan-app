package com.guan.messaging;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private static final String PREFS = "guan_notification_actions";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(GuanNativeActionsPlugin.class);
        super.onCreate(savedInstanceState);
        saveNotificationAction(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        saveNotificationAction(intent);
    }

    private void saveNotificationAction(Intent intent) {
        if (intent == null || !GuanNotificationActionReceiver.ACTION.equals(intent.getAction())) return;
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        editor.putString("action", intent.getStringExtra("guan_action"));
        editor.putString("conversation_id", intent.getStringExtra("conversation_id"));
        editor.putString("call_id", intent.getStringExtra("call_id"));
        editor.putString("reply_text", intent.getStringExtra("reply_text"));
        editor.putLong("created_at", System.currentTimeMillis());
        editor.apply();
        intent.setAction(null);
    }
}
