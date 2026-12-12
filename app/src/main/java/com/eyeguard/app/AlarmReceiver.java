package com.eyeguard.app;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
        if (!pm.isInteractive()) { return; }
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        NotificationChannel c = new NotificationChannel("EyeGuardAlert", "Eye Guard Canh Bao", NotificationManager.IMPORTANCE_HIGH);
        c.enableVibration(true);
        nm.createNotificationChannel(c);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, new Intent(ctx, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification alert = new Notification.Builder(ctx, "EyeGuardAlert")
            .setContentTitle("Relax Eyes!")
            .setContentText("Ban da nhin man hinh 20 phut. Hay nghi mat ngay!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build();
        nm.notify(2, alert);
        Notification fg = new Notification.Builder(ctx, "EyeGuardChannel")
            .setContentTitle("Eye Guard")
            .setContentText("Het gio - Hay nghi mat!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pi)
            .setOngoing(true)
            .build();
        nm.notify(1, fg);
    }
}
