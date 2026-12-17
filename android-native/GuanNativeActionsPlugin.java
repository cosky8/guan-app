package com.guan.messaging;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

@CapacitorPlugin(name = "GuanNativeActions")
public class GuanNativeActionsPlugin extends Plugin {
    @PluginMethod
    public void startCallService(PluginCall call) {
        String type = call.getData().optString("callType", "voice");
        Intent intent = new Intent(getContext(), GuanCallService.class);
        intent.putExtra("call_type", "video".equals(type) ? "video" : "voice");
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) getContext().startForegroundService(intent);
            else getContext().startService(intent);
            JSObject result = new JSObject(); result.put("started", true); call.resolve(result);
        } catch (Exception error) { call.reject("Could not start GUAN call service: " + error.getMessage()); }
    }

    @PluginMethod
    public void stopCallService(PluginCall call) {
        try {
            getContext().stopService(new Intent(getContext(), GuanCallService.class));
            JSObject result = new JSObject(); result.put("stopped", true); call.resolve(result);
        } catch (Exception error) { call.reject("Could not stop GUAN call service: " + error.getMessage()); }
    }

    @PluginMethod
    public void consumePendingNotificationAction(PluginCall call) {
        SharedPreferences prefs = getContext().getSharedPreferences("guan_notification_actions", 0);
        long created = prefs.getLong("created_at", 0);
        JSObject result = new JSObject();
        if (created == 0 || System.currentTimeMillis() - created > 300000) {
            result.put("pending", false); call.resolve(result); return;
        }
        result.put("pending", true);
        result.put("action", prefs.getString("action", ""));
        result.put("conversation_id", prefs.getString("conversation_id", ""));
        result.put("call_id", prefs.getString("call_id", ""));
        result.put("reply_text", prefs.getString("reply_text", ""));
        prefs.edit().clear().apply();
        call.resolve(result);
    }
}
