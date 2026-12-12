package com.eyeguard.app;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.PowerManager;
public class EyeGuardService extends Service {
    private static final String CHANNEL_ID = "EyeGuardChannel";
    private static final String CHANNEL_ALERT_ID = "EyeGuardAlert";
    private static final int NOTIF_ID = 1;
    private static final int NOTIF_ALERT_ID = 2;
    private static final long WARNING_MS = 20L * 60L * 1000L;
    private long targetTime = 0;
    private BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (Intent.ACTION_SCREEN_OFF.equals(action)) { stopCounting(); }
            else if (Intent.ACTION_SCREEN_ON.equals(action)) { startCounting(); }
        }
    };
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannels();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screenReceiver, filter);
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm.isInteractive()) { beginCount(); }
    }
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIF_ID, buildNotification());
        return START_STICKY;
    }
    private PendingIntent alarmIntent() {
        return PendingIntent.getBroadcast(this, 0, new Intent(this, AlarmReceiver.class),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
    private PendingIntent openAppIntent() {
        return PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    }
    private void beginCount() {
        targetTime = System.currentTimeMillis() + WARNING_MS;
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        am.cancel(alarmIntent());
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(targetTime, openAppIntent()), alarmIntent());
    }
    private void startCounting() {
        cancelAlertNotification();
        beginCount();
        refreshNotification();
    }
    private void stopCounting() {
        targetTime = 0;
        ((AlarmManager) getSystemService(ALARM_SERVICE)).cancel(alarmIntent());
        cancelAlertNotification();
        refreshNotification();
    }
    private void cancelAlertNotification() {
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(NOTIF_ALERT_ID);
    }
    private void refreshNotification() {
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(NOTIF_ID, buildNotification());
    }
    private Notification buildNotification() {
        Notification.Builder b = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Eye Guard")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(openAppIntent())
            .setOngoing(true);
        if (targetTime > 0) {
            b.setContentText("Con lai de nghi mat");
            b.setWhen(targetTime);
            b.setShowWhen(true);
            b.setUsesChronometer(true);
            b.setChronometerCountDown(true);
        } else {
            b.setContentText("Man hinh tat - Da reset");
        }
        return b.build();
    }
    private void createNotificationChannels() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel c1 = new NotificationChannel(CHANNEL_ID, "Eye Guard", NotificationManager.IMPORTANCE_LOW);
        c1.setSound(null, null);
        nm.createNotificationChannel(c1);
        NotificationChannel c2 = new NotificationChannel(CHANNEL_ALERT_ID, "Eye Guard Canh Bao", NotificationManager.IMPORTANCE_HIGH);
        c2.enableVibration(true);
        nm.createNotificationChannel(c2);
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        ((AlarmManager) getSystemService(ALARM_SERVICE)).cancel(alarmIntent());
        cancelAlertNotification();
        unregisterReceiver(screenReceiver);
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
