package com.grampus.hualauncherkai.FloatWindow;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.util.ToastUtil;

public class EMMForbidWindowManager {
    private static WifiForbidWindow wifiWarnWindow;
    private static LayoutParams wifiWindowParams;
    private static USBForbidWindow usbWarnWindow;
    private static LayoutParams usbWindowParams;
    // 全屏水印悬浮窗
    private static View watermarkView;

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
            WindowManager wm = getWindowManager(context);
            try {
                if (wifiWarnWindow.isAttachedToWindow()) {
                    wm.removeView(wifiWarnWindow);
                }
            } catch (Exception e) {
                ToastUtil.errlog("removeWatermark error:" + e);
            }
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

    public static void createWatermark(Context ctx) {

        WindowManager wm = getWindowManager(ctx);

        ToastUtil.showLog("createWatermark------------0" );
        if (watermarkView != null && watermarkView.isAttachedToWindow()) {
            return; // 已经存在
        }
        ToastUtil.showLog("createWatermark------------1" );
        Point spt = new Point();
        wm.getDefaultDisplay().getSize(spt);
        int w = spt.x, h = spt.y;

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? LayoutParams.TYPE_APPLICATION_OVERLAY
                : LayoutParams.TYPE_SYSTEM_ALERT;


        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                w, h,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);

        lp.gravity = Gravity.LEFT | Gravity.TOP;

        ToastUtil.showLog("createWatermark------------3" );
        watermarkView = new WatermarkView(ctx);
        ToastUtil.showLog("createWatermark------------4" );
        wm.addView(watermarkView, lp);

    }

    public static void removeWatermark(Context ctx) {
        if (watermarkView != null) {
            WindowManager wm = getWindowManager(ctx);
            try {
                if (watermarkView.isAttachedToWindow()) {
                    wm.removeView(watermarkView);
                }
            } catch (Exception e) {
                ToastUtil.errlog("removeWatermark error:" + e);
            }
            watermarkView = null;
        }
    }

    public static boolean isWatermarkShowing() {
        return watermarkView != null;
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
            WindowManager wm = getWindowManager(context);
            try {
                if (usbWarnWindow.isAttachedToWindow()) {
                    wm.removeView(usbWarnWindow);
                }
            } catch (Exception e) {
                ToastUtil.errlog("removeWatermark error:" + e);
            }
            usbWarnWindow = null;
        }
    }
}
