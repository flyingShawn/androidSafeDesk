package com.grampus.hualauncherkai.FloatWindow;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import com.grampus.hualauncherkai.Data.NetDataHub;

public class EMMForbidWifiWindowManager {
    private static WifiForbidWindow wifiWarnWindow;
    private static LayoutParams wifiWindowParams;
    private static USBForbidWindow usbWarnWindow;
    private static LayoutParams usbWindowParams;

    private static WindowManager mWindowManager;        //用于控制在屏幕上添加或移除悬浮窗。
    private final static String TAG = "EMMFloatWindowManager";
    public static void createWifiWarnWindow(Context context) {
        try {
            WindowManager windowManager = getWindowManager(context);
            Point spt = new Point();
            windowManager.getDefaultDisplay().getSize(spt);
            int screenWidth = spt.x;
            int screenHeight = spt.y;
            if (wifiWarnWindow == null) {
                wifiWarnWindow = new WifiForbidWindow(context);
               if (wifiWindowParams == null) {
              //     NetDataHub.get().addLog("\n\nsmallWindowParams == null\n");//测试1
                    Log.i(TAG,"wifiWarnWindowParams == null" );
                    wifiWindowParams = new LayoutParams();
                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT) {  //安卓4.4以下用这个（待测，并没有相应设备）
                        wifiWindowParams.type = LayoutParams.TYPE_PHONE;
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {     //安卓8以上和8以下的Type要区分好
                       wifiWindowParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;//TYPE_SYSTEM_ERROR
                    }else {
                       wifiWindowParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;//TYPE_SYSTEM_ALERT
                    }

                    wifiWindowParams.format = PixelFormat.RGBA_8888;
                    wifiWindowParams.flags = LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | LayoutParams.FLAG_NOT_FOCUSABLE;
                    wifiWindowParams.gravity = Gravity.LEFT | Gravity.TOP;
                    wifiWindowParams.x = screenWidth;
                    wifiWindowParams.y = (int)(screenHeight*0.8);
                    wifiWindowParams.width = WifiForbidWindow.viewWidth;
                    wifiWindowParams.height = WifiForbidWindow.viewHeight;
                    //Log.i(TAG,"smallWindowParams == null" );
                }
                /* smallWindow.setParams(smallWindowParams);*/
                windowManager.addView(wifiWarnWindow, wifiWindowParams);
            }
        }catch (Exception e)
        {
            NetDataHub.get().addLog("updateViewPosition  error :"+e.toString());//测试1
            Log.e(TAG,"updateViewPosition  error :"+e.toString());
        }
    }

    public static void removeWifiWarnWindow(Context context) {
        if (wifiWarnWindow != null) {
            WindowManager windowManager = getWindowManager(context);
            windowManager.removeView(wifiWarnWindow);

            wifiWarnWindow = null;
        }
    }

    public static boolean isWindowShowing() {
        return wifiWarnWindow !=null;
    }

    public static WindowManager getWindowManager(Context context) {
        if (mWindowManager == null) {
            mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        }
        return mWindowManager;
    }

    public static void createUSBWarnWindow(Context context) {
        try {
            WindowManager windowManager = getWindowManager(context);
            Point spt = new Point();
            windowManager.getDefaultDisplay().getSize(spt);
            int screenWidth = spt.x;
            int screenHeight = spt.y;
            if (usbWarnWindow == null) {
                usbWarnWindow = new USBForbidWindow(context);
                if (usbWindowParams == null) {
                    //     NetDataHub.get().addLog("\n\nsmallWindowParams == null\n");//测试1
                    Log.i(TAG,"usbWarnWindow == null" );
                    usbWindowParams = new LayoutParams();
                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT) {  //安卓4.4以下用这个（待测，并没有相应设备）
                        usbWindowParams.type = LayoutParams.TYPE_PHONE;
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {     //安卓8以上和8以下的Type要区分好
                        usbWindowParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;//TYPE_SYSTEM_ERROR
                    }else {
                        usbWindowParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;//TYPE_SYSTEM_ALERT
                    }

                    usbWindowParams.format = PixelFormat.RGBA_8888;
                    usbWindowParams.flags = LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | LayoutParams.FLAG_NOT_FOCUSABLE;
                    usbWindowParams.gravity = Gravity.LEFT | Gravity.TOP;
                    usbWindowParams.x = screenWidth;
                    usbWindowParams.y = (int)(screenHeight*0.8);
                    usbWindowParams.width = USBForbidWindow.viewWidth;
                    usbWindowParams.height = USBForbidWindow.viewHeight;
                    //Log.i(TAG,"smallWindowParams == null" );
                }
                /* smallWindow.setParams(smallWindowParams);*/
                windowManager.addView(usbWarnWindow, usbWindowParams);
            }
        }catch (Exception e)
        {
            NetDataHub.get().addLog("updateViewPosition  error :"+e.toString());//测试1
            Log.e(TAG,"updateViewPosition  error :"+e.toString());
        }
    }


    public static void removeUSBWarnWindow(Context context) {
        if (usbWarnWindow != null) {
            WindowManager windowManager = getWindowManager(context);
            windowManager.removeView(usbWarnWindow);

            usbWarnWindow = null;
        }
    }
}
