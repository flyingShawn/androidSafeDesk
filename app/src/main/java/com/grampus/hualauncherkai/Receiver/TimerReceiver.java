package com.grampus.hualauncherkai.Receiver;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.SystemClock;

import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2023/8/23 18:10
 * @description onReceive()方法会在主线程中执行，所以执行耗时操作要用线程
 */
@RequiresApi(api = Build.VERSION_CODES.M)
public class TimerReceiver extends BroadcastReceiver {

/*
    private Handler handler;

    @Override
    public void onReceive(Context context, Intent intent) {

        ToastUtil.log("123123|TimerReceiver onReceive");
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        handler.post(new Runnable() {
            @Override
            public void run() {
                // 启动 TimerService
                Intent serviceIntent = new Intent(context, TimerService.class);
                context.startService(serviceIntent);
            }
        });

   }
   */
//*
    public static int TimerCount = 0;
    Context m_context;
    @Override
    public void onReceive(Context context, Intent intent) {

        if(TimerCount++ > 120)
            TimerCount = 0;

        m_context = context;
        ToastUtil.log("TimerReceiver|TimerAsyncTask onReceive "+TimerCount);
        new TimerAsyncTask().execute();
    }

    private class TimerAsyncTask extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {
            // 执行耗时操作
            ToastUtil.log("TimerReceiver|TimerAsyncTask doInBackground "+TimerCount);
            boolean checkOk = NetCtrlHub.get().TimerCheckMain(TimerCount);
            //add 2024.7.29 最可能是网络导致检测失败，此时count-1下次重新检测
            if(!checkOk && TimerCount > 0)
                TimerCount--;
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            // 重新调度下一次执行
            scheduleNextExecution(m_context);
        }
    }
    @RequiresApi(api = Build.VERSION_CODES.M)
    private void scheduleNextExecution(Context context) {

        ToastUtil.showLog( "\n" + DateUtil.getCurrentTime() + "TimerReceiver scheduleNextExecution--TimerCount:" + "|"+ TimerCount);
        long delayMillis = 30 * 1000; // 30秒
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, new Intent(context, TimerReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + delayMillis, pendingIntent);
    }
//*/
}
