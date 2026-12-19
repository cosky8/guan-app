package com.guan.messaging;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.media.AudioAttributes;
import android.text.TextUtils;
import androidx.core.app.NotificationCompat;
import androidx.core.app.RemoteInput;
import com.capacitorjs.plugins.pushnotifications.MessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.Map;

public class GuanFirebaseMessagingService extends MessagingService {
    private static final String MESSAGE_CHANNEL = "guan_messages";
    private static final String CALL_CHANNEL = "guan_calls";

    @Override
    public void onMessageReceived(RemoteMessage message) {
        super.onMessageReceived(message);
        Map<String, String> data = message.getData();
        String type = data.get("type");
        if (!"message".equals(type) && !"call".equals(type)) return;
        String conversationId = data.get("conversation_id");
        String callId = data.get("call_id");
        String sender = data.get("sender_name");
        if (TextUtils.isEmpty(sender)) sender = "GUAN contact";
        boolean call = "call".equals(type);
        String channel = call ? CALL_CHANNEL : MESSAGE_CHANNEL;
        ensureChannel(channel, call ? "GUAN calls" : "GUAN messages", call);
        int notificationId = call
            ? (callId == null ? 74030 : callId.hashCode())
            : (conversationId == null ? 74031 : conversationId.hashCode());

        Intent open = actionIntent("open", conversationId, callId, null);
        PendingIntent content = PendingIntent.getBroadcast(this, notificationId + 1, open,
            PendingIntent.FLAG_UPDATE_CURRENT | immutableFlag());

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channel)
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle(call ? sender + " is calling" : "New message from " + sender)
            .setContentText(call ? ("video".equals(data.get("call_type")) ? "Incoming video call" : "Incoming voice call") : "You have a new message on GUAN")
            .setCategory(call ? NotificationCompat.CATEGORY_CALL : NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(call ? NotificationCompat.PRIORITY_MAX : NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(!call)
            .setOngoing(call)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(content);

        if (call) {
            Intent accept = actionIntent("accept", null, callId, null);
            Intent decline = actionIntent("decline", null, callId, null);
            builder.addAction(0, "Accept", PendingIntent.getBroadcast(this, notificationId + 2, accept,
                PendingIntent.FLAG_UPDATE_CURRENT | immutableFlag()));
            builder.addAction(0, "Decline", PendingIntent.getBroadcast(this, notificationId + 3, decline,
                PendingIntent.FLAG_UPDATE_CURRENT | immutableFlag()));
            Intent fullScreenIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (fullScreenIntent != null) {
                fullScreenIntent.setClass(this, MainActivity.class);
                fullScreenIntent.setAction(GuanNotificationActionReceiver.ACTION);
                fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                fullScreenIntent.putExtra("guan_action", "open");
                fullScreenIntent.putExtra("call_id", callId);
                PendingIntent fullScreen = PendingIntent.getActivity(this, notificationId + 5, fullScreenIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | immutableFlag());
                builder.setFullScreenIntent(fullScreen, true);
            }
        } else {
            RemoteInput remoteInput = new RemoteInput.Builder(GuanNotificationActionReceiver.KEY_TEXT_REPLY)
                .setLabel("Write a reply").build();
            Intent reply = actionIntent("reply", conversationId, null, null);
            int replyFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent replyPending = PendingIntent.getBroadcast(this, notificationId + 4, reply, replyFlags);
            builder.addAction(new NotificationCompat.Action.Builder(0, "Reply", replyPending)
                .addRemoteInput(remoteInput).setAllowGeneratedReplies(true).build());
            builder.addAction(0, "Open", content);
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.notify(notificationId, builder.build());
    }

    private Intent actionIntent(String action, String conversationId, String callId, String reply) {
        Intent intent = new Intent(this, GuanNotificationActionReceiver.class);
        intent.putExtra("guan_action", action);
        intent.putExtra("conversation_id", conversationId);
        intent.putExtra("call_id", callId);
        if (reply != null) intent.putExtra("reply_text", reply);
        return intent;
    }

    private int immutableFlag() {
        return Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
    }

    private void ensureChannel(String id, String name, boolean call) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(id) != null) return;
        NotificationChannel channel = new NotificationChannel(id, name,
            call ? NotificationManager.IMPORTANCE_HIGH : NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(call ? "Incoming GUAN voice and video calls" : "New GUAN chat messages");
        channel.enableVibration(true);
        if (call) {
            channel.setSound(Settings.System.DEFAULT_RINGTONE_URI,
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            channel.setVibrationPattern(new long[]{0, 700, 500, 700, 500, 700});
        }
        channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        manager.createNotificationChannel(channel);
    }
}
