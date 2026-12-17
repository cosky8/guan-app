package com.guan.messaging;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.core.app.RemoteInput;

public class GuanNotificationActionReceiver extends BroadcastReceiver {
    public static final String ACTION = "com.guan.messaging.NOTIFICATION_ACTION";
    public static final String KEY_TEXT_REPLY = "guan_reply_text";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getStringExtra("guan_action");
        String conversationId = intent.getStringExtra("conversation_id");
        String callId = intent.getStringExtra("call_id");
        String reply = null;
        if ("reply".equals(action)) {
            Bundle results = RemoteInput.getResultsFromIntent(intent);
            if (results != null) reply = results.getCharSequence(KEY_TEXT_REPLY) == null
                ? null : results.getCharSequence(KEY_TEXT_REPLY).toString();
        }
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) return;
        launch.setClass(context, MainActivity.class);
        launch.setAction(ACTION);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        launch.putExtra("guan_action", action);
        launch.putExtra("conversation_id", conversationId);
        launch.putExtra("call_id", callId);
        if (reply != null) launch.putExtra("reply_text", reply);
        context.startActivity(launch);
    }
}
