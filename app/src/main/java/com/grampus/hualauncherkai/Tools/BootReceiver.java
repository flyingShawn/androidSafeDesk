package com.grampus.hualauncherkai.Tools;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Handler;

import androidx.core.content.ContextCompat;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.TcpSock.FileTranObj;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.File;
import java.nio.charset.Charset;

/**
 * Created by Grampus on 2017/4/18.
 */

public class BootReceiver extends BroadcastReceiver
{
    static Handler handler;

    static boolean firstCheck = true;

    static public void setHandler(Handler hd)
    {
        handler = hd;
    }

    private void startMyApp(Context context) {
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        ToastUtil.log("startMyApp---Action:"+context.getPackageName());
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            context.startActivity(launchIntent);
        }
    }

    private FileTranObj fileObj = new FileTranObj();
    private void writeBootLog(String data)
    {
        ToastUtil.log(data);
        if (ContextCompat.checkSelfPermission(EMMApp.mApp.mainContext, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ToastUtil.log("BootReceiver-----no read permission");
            return ;
        }

        if(firstCheck)
        {
            firstCheck = false;
            File file =new File(FileExplorer.getBootLogPath());
            if(file.exists())
            {
                if(file.length() > 10*1024*1024)
                {
                    file.delete();
                }
            }
        }
        String date1 = DateUtil.getCurrentMillTime();
        data = "[" + date1 + "]----:" +data + "\n";
        fileObj.writeData(data.getBytes(Charset.forName("UTF-8")), FileExplorer.getBootLogPath());
    }

    @Override
    public void onReceive(Context context, Intent intent)
    {
        String action = intent.getAction();

        writeBootLog("BootReceiver---Intent---Action:"+action);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            writeBootLog("BootReceiver---Intent.ACTION_BOOT_COMPLETED");
            // 开机完成
            startMyApp(context);
        } else if ("com.hisense.home.resume".equals(action)) {
            writeBootLog("BootReceiver---com.hisense.home.resume");
            // Home键事件
            startMyApp(context);
        }

        else if (Intent.ACTION_PACKAGE_ADDED.equals(action))
        {
            EMMApp.mApp.canRefreshDesk = true;
            String packageName = intent.getDataString();
            //System.out.println("安装了:" + packageName + "包名的程序");
            writeBootLog("BootReceiver---ACTION_PACKAGE_ADDED:" + packageName);
            try
            {
                handler.sendEmptyMessage(1);
            }
            catch (Exception e)
            {

            }
        }
        else if (Intent.ACTION_PACKAGE_REMOVED.equals(action))
        //接收卸载广播
        {
            EMMApp.mApp.canRefreshDesk = true;
            String packageName = intent.getDataString();
            writeBootLog("BootReceiver---ACTION_PACKAGE_REMOVED:" + packageName);
//            startMyApp(context);
            try
            {
                handler.sendEmptyMessage(1);
            }
            catch (Exception e)
            {

            }
        }
    }
}