package com.grampus.hualauncherkai.util;

import static com.grampus.hualauncherkai.R.mipmap.ic_launcher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.grampus.hualauncherkai.UI.MainActivity;

/**
 * @author fsy
 * @date 2024/7/29 11:31
 * @description
 */
public class NotificationUtil {

    public static int notificationID = 100;
    //新安装应用提示：应用安装提示        "EMM_INSTALL"
    public static void createNotifiction(Context context, String title, String content,String channelID) {

        NotificationManager manager = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            String channelName = title;
            NotificationChannel channel = new NotificationChannel(channelID,
                    channelName, NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        // 创建要启动的Activity的Intent
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 0);

        Notification notification =
                new NotificationCompat.Builder(context, channelID)
                        .setContentTitle(title)
                        .setContentText(content)        //.setWhen(System.currentTimeMillis())
                        .setSmallIcon(ic_launcher)
                        .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), ic_launcher))
                        .setContentIntent(pendingIntent)
                        .setDefaults(NotificationCompat.DEFAULT_SOUND)
                        .setAutoCancel(true)
                        .build();

        manager.notify(notificationID, notification);
        notificationID++;
    }


    public static Notification createServiceNotifiction(Context context, String title, String content,String channelID) {

        NotificationManager manager = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            String channelName = title;
            NotificationChannel channel = new NotificationChannel(channelID,
                    channelName, NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        // 创建要启动的Activity的Intent
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 0);

        Notification notification =
                new NotificationCompat.Builder(context, channelID)
                        .setContentTitle(title)
                        .setContentText(content)
                        .setSmallIcon(ic_launcher)
                        .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), ic_launcher))
                        .setContentIntent(pendingIntent)
                        .build();
        return notification;
    }

}
