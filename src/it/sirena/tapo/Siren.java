package it.sirena.tapo;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** Plays the looping alarm sound and shows the red screen. One siren per process. */
public final class Siren {
    private static final String CHANNEL = "allarme";
    private static final int NOTIFICATION_ID = 1;
    private static final String SAVED_VOLUME = "savedAlarmVolume";
    // Alarm rhythm: 1s on, 0.5s off, repeated from index 0.
    private static final long[] VIBRATION = {0, 1000, 500};
    private static MediaPlayer player;
    private static boolean ringing;

    private Siren() {}

    public static synchronized boolean isRinging() {
        return ringing;
    }

    public static synchronized void start(Context context) {
        if (ringing) return;
        ringing = true;
        Context app = context.getApplicationContext();

        // USAGE_ALARM vibrates in silent mode too.
        app.getSystemService(Vibrator.class).vibrate(VibrationEffect.createWaveform(VIBRATION, 0),
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM));

        AudioManager audio = app.getSystemService(AudioManager.class);
        // Saved on disk so STOP can restore it even if the process died mid-alarm.
        // Kept if already there: after a crash the current volume is the raised one.
        SharedPreferences prefs = prefs(app);
        if (!prefs.contains(SAVED_VOLUME)) {
            prefs.edit().putInt(SAVED_VOLUME, audio.getStreamVolume(AudioManager.STREAM_ALARM)).commit();
        }
        audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);

        player = new MediaPlayer();
        // USAGE_ALARM rings in silent mode and through Do Not Disturb (alarms are allowed by default).
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        player.setLooping(true);
        if (!play(app, RingtoneManager.TYPE_ALARM) && !play(app, RingtoneManager.TYPE_RINGTONE)) {
            player.release();
            player = null; // no sound available: vibration and red screen still go
        }
        showScreen(app);
    }

    public static synchronized void stop(Context context) {
        ringing = false;
        context.getSystemService(Vibrator.class).cancel();
        SharedPreferences prefs = prefs(context);
        if (prefs.contains(SAVED_VOLUME)) {
            context.getSystemService(AudioManager.class)
                    .setStreamVolume(AudioManager.STREAM_ALARM, prefs.getInt(SAVED_VOLUME, 0), 0);
            prefs.edit().remove(SAVED_VOLUME).commit();
        }
        if (player != null) {
            player.stop();
            player.release();
            player = null;
        }
        context.getSystemService(NotificationManager.class).cancel(NOTIFICATION_ID);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("siren", Context.MODE_PRIVATE);
    }

    private static boolean play(Context app, int type) {
        Uri uri = RingtoneManager.getDefaultUri(type);
        if (uri == null) return false;
        try {
            player.reset();
            player.setDataSource(app, uri);
            player.prepare();
            player.start();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void showScreen(Context app) {
        Intent intent = new Intent(app, AlarmActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pending = PendingIntent.getActivity(app, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationManager nm = app.getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL, "Allarme", NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(null, null); // the MediaPlayer makes the sound
        nm.createNotificationChannel(channel);

        // Full-screen intent opens the red screen over the lock screen; when the phone is in use
        // Android shows it as a banner instead, so we also try to open it directly.
        nm.notify(NOTIFICATION_ID, new Notification.Builder(app, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("ALLARME TAPO")
                .setContentText("Tocca per fermare la sirena")
                .setCategory(Notification.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(pending)
                .setFullScreenIntent(pending, true)
                .build());
        try {
            app.startActivity(intent);
        } catch (Exception ignored) {
            // blocked from background: the notification above covers it
        }
    }
}
