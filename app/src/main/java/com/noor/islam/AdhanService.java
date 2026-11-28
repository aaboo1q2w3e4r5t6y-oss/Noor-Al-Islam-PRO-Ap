package com.noor.islam;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.os.PowerManager;

public class AdhanService extends Service {
    private static final String CHANNEL = "adhan";
    private MediaPlayer player;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || "stop".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        NotificationChannel ch = new NotificationChannel(CHANNEL, "الأذان", NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(null, null);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        PendingIntent stop = PendingIntent.getService(this, 1,
                new Intent(this, AdhanService.class).setAction("stop"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String name = intent.getStringExtra("name");
        Notification n = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("حان الآن وقت صلاة " + name)
                .setContentText("اضغط «إيقاف» لإيقاف الأذان")
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "إيقاف", stop).build())
                .setDeleteIntent(stop)
                .build();
        startForeground(1, n);
        release();
        try (AssetFileDescriptor f = getAssets().openFd("audio/" + intent.getStringExtra("sound") + ".mp3")) {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
            player.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
            player.setOnCompletionListener(m -> stopSelf());
            player.prepare();
            player.start();
        } catch (Exception e) {
            android.util.Log.e("Adhan", "play", e);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void release() {
        if (player != null) { player.release(); player = null; }
    }

    @Override public void onDestroy() {
        release();
        super.onDestroy();
    }
}
