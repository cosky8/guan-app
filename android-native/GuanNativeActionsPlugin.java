package com.guan.messaging;

import android.content.Intent;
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
            JSObject result = new JSObject();
            result.put("started", true);
            call.resolve(result);
        } catch (Exception error) {
            call.reject("Could not start GUAN call service: " + error.getMessage());
        }
    }

    @PluginMethod
    public void stopCallService(PluginCall call) {
        try {
            getContext().stopService(new Intent(getContext(), GuanCallService.class));
            JSObject result = new JSObject();
            result.put("stopped", true);
            call.resolve(result);
        } catch (Exception error) {
            call.reject("Could not stop GUAN call service: " + error.getMessage());
        }
    }
}
