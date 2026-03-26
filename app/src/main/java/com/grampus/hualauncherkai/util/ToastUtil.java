package com.grampus.hualauncherkai.util;

import android.util.Log;
import android.widget.Toast;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;

/**
 * @author fsy
 * @date 2022/12/2 10:53
 * 那个之前的Tell.toast一点不好用
 */
public class ToastUtil {
    private static String TAG = "EMM ToastUtil";
    public static void shortShow(String msg){
        Toast.makeText(EMMApp.mApp,msg,Toast.LENGTH_SHORT).show();
        Log.w(TAG, "shortShow: "+msg);
    }

    public static void longShow(String msg){
        Toast.makeText(EMMApp.mApp,msg,Toast.LENGTH_LONG).show();
    //    Log.i(TAG, "longShow: "+msg);
    }

    public static void showLog(String msg){
    //    Toast.makeText(EMMApp.mApp,msg,Toast.LENGTH_SHORT).show();
        if(NetDataHub.get()!=null)
        {
            NetDataHub.get().addLog(msg);
        }
        Log.w(TAG, "showLog: "+msg);
    }

    public static void showTimeLog(String msg){
        msg = DateUtil.getCurrentMillTime() + " " + msg;
        if(NetDataHub.get()!=null)
        {
            NetDataHub.get().addLog(msg);
        }
        Log.w(TAG, "showLog: "+msg);
    }

    public static void debugLog(String msg){
        if(EMMApp.mApp.debugMode && NetDataHub.get()!=null)
        {
            NetDataHub.get().addLog(msg);
        }
        Log.w(TAG, "showLog: "+msg);
    }
    public static void log(String msg){
        Log.w(TAG, "log: "+msg);
    }

    public static void logTest(String msg,boolean islog){
        if(islog) {
            if(NetDataHub.get()!=null)
            {
                NetDataHub.get().addLog(msg);
            }
            Log.w(TAG, "log: " + msg);
        }
    }

    public static void errlog(String msg){
        if(NetDataHub.get()!=null)
        {
            NetDataHub.get().addLog(msg);
        }
        Log.e(TAG, "log: "+msg);
    }

}

