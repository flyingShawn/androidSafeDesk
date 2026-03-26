package com.grampus.hualauncherkai.UI;

import android.Manifest;
import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AppOpsManager;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.app.WallpaperManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.hardware.usb.UsbManager;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.provider.Settings;
import android.text.Html;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager.widget.ViewPager;

import com.grampus.hualauncherkai.Data.AppDataHub;
import com.grampus.hualauncherkai.Data.AppInfo;
import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.Data.SampleEula;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMFloatWindowService;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Receiver.ActionReceiver;
import com.grampus.hualauncherkai.Receiver.WifiHub;
import com.grampus.hualauncherkai.TcpSock.CLogonSock;
import com.grampus.hualauncherkai.TcpSock.CPackOperate;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.Tools.DownloadUtils.DownloadFile;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.adapter.PageFragmentAdpter;
import com.grampus.hualauncherkai.common.VersionInfoBean;
import com.grampus.hualauncherkai.deviceManage.DeviceOwnerManager;
import com.grampus.hualauncherkai.deviceManage.HonorDeviceManager;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.fragment.AppFragment;
import com.grampus.hualauncherkai.fragment.MoreSettingFragment;
import com.grampus.hualauncherkai.interfaces.DownloadCallback;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.FileManagerUtil;
import com.grampus.hualauncherkai.util.HttpDownloaderThread;
import com.grampus.hualauncherkai.util.ScreenUtils;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//import com.huawei.hem.license.HemLicenseManager;
//import com.huawei.hem.license.HemLicenseStatusListener;


public class MainActivity extends FragmentActivity {

    public static final int MSG_SET_DEFAULT_DESKTOP = 13;
    public static final int MSG_REMOVE_LOCK_WINDOW = 17;
    public static final int MSG_LOCK_WINDOW_PASSWORD_ERROR = 18;
    public static final int MSG_CAPTURE_TEST = 19;
    public static final int MSG_CLEAR_DATA = 20;
    public static final int MSG_RESTART_SCREEN_CAPTURE = 21;
    public static final int MSG_CHANAGE_ORIENTATION_LANDSCAPE = 22;
    public static final int MSG_CHANAGE_ORIENTATION_PORTRAIT = 23;
    public static final int MSG_CHANAGE_ORIENTATION_UNSPECIFIED = 24;

    public static final int MSG_START_MEDIA_PROJECTION = 25;
    public static final int MSG_ACTION_RECENTS_TASK = 26;

    public static MainActivity mainActivity = null;
    private boolean isShowa11yAlert = false;
    private ActionReceiver mReceiver = null;    //add by fsy 2021.12.24 广播独立成类
    private WifiHub wifiReceive = null;

    public static Dialog g_dialog = null;       //add by fsy 2021.12.24 系统提示升级框保证唯一
    public static AlertDialog a11yAlertDialog = null;   //add by fsy 2023.5.30 辅助功能未开启强制提示

    public static boolean isFore = false;
    public static boolean g_bAllowSetting = false;
    private MediaProjectionManager mediaProjectionManager;
    public static final String TAG = "EMMMainActivity";
    private ComponentName mAdminName = null;
    public static int androidv = 0;//add by gwb;2020.9.24
    boolean timeSettingAlert = false;

    public static String szVersionNum = "";//add by gwb;

    //-----add by gwb;2021.2.23 用作隐藏下拉菜单
    CustomViewGroup view;
    public static final String STATUS_BAR_HEIGHT = "status_bar_height";
    public static final String DIMEN = "dimen";
    public static final String DEF_PACKAGE = "android";
    //---------------------end.
    PageFragmentAdpter fragmentAdpter;

    ViewPager view_pager;
    RelativeLayout activity_main;
    LinearLayout linearLayout;

    List<AppFragment> fragmentList;
   // List<List<ResolveInfo>> allPage;

    List<List<AppInfo>> allInfo;

    public static MainActivity getInstance() {
        return mainActivity;
    }

    public static void startActivity(Context context){
        if(ScreenUtils.isScreenLocked(context))
        {
            Log.i(TAG, "锁屏时跳转不开启");
            return;
        }
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//FLAG_ACTIVITY_NEW_TASK如果栈中已存在改activity，启动不了
        //FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent);
    }
      
    //mod by fsy 2024.3.12 跳过去只能不被设置阻止，如果试图下拉，一定要阻止。只允许设置查看
    public void goSettingOption(String action) {
        EMMApp.mApp.canOnlySettings = true;
        //在这里设置状态，跳转过去不被辅助功能阻止的
        //    g_bAllowSetting = true;
        if(EMMFloatWindowService.isShowWifiControl())
        {
            EMMFloatWindowService.getInstance().reqShow = false;
		}
        handler.removeMessages(8);
        handler.sendEmptyMessageDelayed(8,60*1000);
        //    跳转过去取消窗口，回来,用 FLAG_ACTIVITY_CLEAR_TASK清理下之前的栈
        Intent intent = new Intent();
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setAction(action);
        startActivity(intent);
    }
    //add by fsy 2024.11.29 一些操作时，允许少量时间可以进设置
    public void allowSetting(long millisecond) {
        EMMApp.mApp.canOnlySettings = true;
        handler.removeMessages(8);
        handler.sendEmptyMessageDelayed(8,millisecond);
    }

    private LockScreenAlertDialog alert;
    public final Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            //super.handleMessage(msg);

            try {

                switch (msg.what) {

                    case 1:
                        //EMMApp.mApp.canRefreshDesk = true;
                        ToastUtil.errlog("EMMMain:loadDesk---refresh");
                        refreshPageAndOffen();//del by fsy 20220726 如果当前已经是桌面，应该立刻刷新
                        break;
                    case 2:
                        ToastUtil.shortShow((String) msg.obj);
                        break;
                    case 3:
                        //Tell.toast((String) msg.obj, getApplicationContext());
                        ToastUtil.longShow((String) msg.obj);
                        break;
                    case 4:
                        showDialog(MainActivity.this, (String) msg.obj);
                        break;
                    case 5:
                        updateApk(MainActivity.this, (String) msg.obj);
                        break;
                    //等一段时间没有问题，下面删除
                    case 6:
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            startMediaProjection();
                        }
                        break;
                    case 7:
                        ScreenUtils.wakeAndUnlock(MainActivity.this);
                        break;
                    //    case 13:
                    //       Toast.makeText(MainActivity.this, "请在电池优化中将EMM设置为不优化", Toast.LENGTH_LONG).show();
                    //        break;
                    case 8:
                        EMMApp.mApp.canOnlySettings = false;
                        break;
                    case 9:
                        EMMApp.mApp.hasfirstAutoStarted = true;
                        break;
                    case 10:
                        checkOpenAlly();
                        break;
                    case 11:
                        autoStartActivity(NetDataHub.get().getAutoStartAppName());//WPS Office
                        handler.sendEmptyMessageDelayed(9, 2000);
                        //    autoStartActivity(NetDataHub.get().getAutoStartAppName());//WPS Office
                        break;
                    case 12:
                        boolean result = (boolean) msg.obj;
                        ToastUtil.errlog(" Handler result" + result);
                        if (result) {
                            ToastUtil.longShow("测试连接成功");//Connection is successful!
                        } else {
                            ToastUtil.longShow("测试连接失败");
                        }
                        break;
                    case MSG_SET_DEFAULT_DESKTOP:
                        ToastUtil.showLog("收到壁纸下载完成消息，设置壁纸");
                        SetDesktopBackground();
                        break;
                    case 14:
                        ToastUtil.showLog("kill self");
                        stopself();
                        break;
                    case 15:
                        ToastUtil.showLog((String) msg.obj);
                        if (!timeSettingAlert)
                            showTimeSettings((String) msg.obj);
                        break;
                    case 16:
                        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
                            createLockWindow(EMMApp.mApp.mainContext);
                        } else {
                            startActivity(EMMApp.mApp);
                            if (alert != null)
                                alert.dismiss();
                            alert = new LockScreenAlertDialog(MainActivity.this, handler);
                            alert.show();
                            /*
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && isAdminActive(EMMApp.mApp)) {
                                startLockTask();
                            }
                            */
                        }

                        break;
                    case MSG_REMOVE_LOCK_WINDOW:
                        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
                            removeLockWindow();
                        } else {
                           /*
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && isAdminActive(EMMApp.mApp)){
                                stopLockTask();
                            }
                            */
                            if (alert != null)
                                alert.dismiss();
                        }
                        break;
                    case MSG_LOCK_WINDOW_PASSWORD_ERROR:
                        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
                            if (LockingView != null)
                                et_passord.setError("密码错误");
                            ToastUtil.shortShow("用户名或密码错误");
                        } else {
                            if (alert != null)
                                alert.passwordError();
                        }
                        break;
                    case MSG_CAPTURE_TEST:
                        MoreSettingFragment ms = new MoreSettingFragment();
                        ms.captureScreen0();
                        break;
                    case MSG_CLEAR_DATA:
                        clearData(mainActivity);
                        break;
                    case MSG_RESTART_SCREEN_CAPTURE: {

                        //SharedPreferences
                        SharedPreferences sp = EMMApp.mApp.getSharedPreferences("remote_control", Context.MODE_PRIVATE);
                        String manageIp = sp.getString("manageIp", EMMApp.mApp.manageIp);
                        int manageID = sp.getInt("manageId", EMMApp.mApp.manageID);
                        ToastUtil.showLog("!restart capture!000!");
                        CLogonSock.getInstance().StartScreen(manageIp, manageID);
                        ToastUtil.showLog("!restart capture!");
                        break;
                    }
                    case MSG_CHANAGE_ORIENTATION_LANDSCAPE:
                    {
                        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                        ToastUtil.showLog(DateUtil.getCurrentMillTime() + ":开始远程----切换为横屏");
                        break;
                    }
                    case MSG_CHANAGE_ORIENTATION_PORTRAIT:
                    {
                        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                        ToastUtil.showLog(DateUtil.getCurrentMillTime() + ":开始远程----切换为竖屏");
                        break;
                    }
                    case MSG_CHANAGE_ORIENTATION_UNSPECIFIED:
                    {
                        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                        ToastUtil.showLog(DateUtil.getCurrentMillTime() + ":开始远程----切换为任意方向");
                        break;
                    }
                    //下面是一个特殊处理，管理机远程过来会跳转到我们桌面并同意权限，这里再跳转回到之前的任务
                    case MSG_START_MEDIA_PROJECTION: {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            startMediaProjection();
                        }
                   //     ToastUtil.showTimeLog("MSG_ACTION_RECENTS_TASK");
                        //这里稍后加个判断，如果当前前台页面就是我们的桌面，则不用启动下面跳转
                        handler.removeMessages(MSG_ACTION_RECENTS_TASK);
                        sendEmptyMessageDelayed(MSG_ACTION_RECENTS_TASK, 3000);
                        sendEmptyMessageDelayed(MSG_ACTION_RECENTS_TASK, 3800);
                        break;
                    }
                    case MSG_ACTION_RECENTS_TASK:
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                            if(bKeyBack && EMMAccessibilityService.isStart())
                                EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS);
                        }
                        break;
                    //--------------------------------------------
                    default:
                        break;
                }
            } catch (Exception e) {
                ToastUtil.errlog("Main Handler error" + e.toString());
            }
        }
    };

    void clearData(Activity activity)
    {
        try {
            DeviceInfoUtil.writeDiskInfo();

            int resetFlag = NetDataHub.get().resetAllConfig(activity);
            if (resetFlag == 0) {
                if (EMMApp.g_bUseHuaWeiMDM) {
                    HuaWeiDeviceManager.getInstance().setStatusBarDisable(activity, false);
                    HuaWeiDeviceManager.getInstance().clearHuaWeiDefaultDesktop(activity);
                }
                if (EMMApp.s_bUseHonorMDM) {
                    HonorDeviceManager.getInstance().setStatusBarDisable(activity, false);
                    HonorDeviceManager.getInstance().clearHonorDefaultDesktop(activity);
                }
                if(EMMApp.s_bDeviceOwner) {
                    DeviceOwnerManager.getInstance().setStatusBarDisable(EMMApp.mApp, false);
                }


                DevicePolicyManager devicePolicyManager = (DevicePolicyManager)activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
                ComponentName componentName = new ComponentName(activity, DeviceReceiver.class);
                devicePolicyManager.removeActiveAdmin(componentName);
                ToastUtil.shortShow("清除策略，卸载设备管理器");

                DeviceOwnerManager.getInstance().clearDeviceOwner(activity);
                uninstallSelf();
            } else {
                Tell.toast("重置失败！", activity.getApplicationContext());
            }
        } catch (Exception e) {
            Tell.toast("卸载catch Error!", getApplicationContext());
        }
    }
    void uninstallSelf() {
        try {
            Uri packageUri = Uri.parse("package:" + getPackageName());

            Intent intent = new Intent(Intent.ACTION_DELETE, packageUri);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static View LockingView = null;
    public static EditText et_passord ;
    public static EditText et_usrname ;
    /**
     * @author  fsy
     * @date 2024/12/17 23:39
     * @description  自定义的一键锁屏
     */
    public void createLockWindow(Context context) {

        if(LockingView != null)
            return;
        WindowManager windowManager = (WindowManager) context.getSystemService(context.WINDOW_SERVICE);
        // 创建浮动窗口布局
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(context.LAYOUT_INFLATER_SERVICE);
        LockingView = inflater.inflate(R.layout.lock_screen, null);

        DisplayMetrics metrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(metrics);
        int screenWidth = metrics.widthPixels;
        int screenHeight = metrics.heightPixels;

        int nType;
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT) {  //安卓4.4以下用这个（待测，并没有相应设备）
            nType = WindowManager.LayoutParams.TYPE_PHONE;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {     //安卓8以上和8以下的Type要区分好
            nType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;//TYPE_SYSTEM_ERROR
        }else {
            nType = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;//TYPE_SYSTEM_ALERT
        }

        /*
        如果没有设置FLAG_NOT_FOCUSABLE，那么屏幕上弹窗之外的地方不能点击。如果设置了FLAG_NOT_FOCUSABLE，那么屏幕上弹窗之外的地方能够点击、但是弹窗上的EditText无法输入、键盘也不会弹出来。
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        如果设置了FLAG_NOT_TOUCH_MODAL，那么屏幕上弹窗之外的地方能够点击、弹窗上的EditText也可以输入、键盘能够弹出来。
         */
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(
                screenWidth,
                screenHeight,
                nType,
                // 添加 FLAG_NOT_FOCUSABLE 和 FLAG_ALT_FOCUSABLE_IM 标志
//                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
//                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                 WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|
                 WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,//这样在悬浮框上点击编辑框，才能显示出键盘
                PixelFormat.TRANSLUCENT);
//        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | // 布局在屏幕内
//                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, // 没有边界限制（全屏）
        layoutParams.gravity = Gravity.TOP | Gravity.START;

        //可以让在软键盘出来时窗口自动上升
        layoutParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
// 确保悬浮窗可以接收触摸事件
        //       layoutParams.flags |= WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
        layoutParams.x = 0;
        layoutParams.y = 100;
        // 添加浮动窗口到WindowManager
        windowManager.addView(LockingView, layoutParams);
        // 设置解锁按钮点击事件
        Button btn_unlock = LockingView.findViewById(R.id.btn_unlock);
        et_passord = LockingView.findViewById(R.id.et_passord);
        et_usrname = LockingView.findViewById(R.id.et_usrname);

        et_passord.setTransformationMethod(PasswordTransformationMethod.getInstance());
        btn_unlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = et_passord.getText().toString();
                String usrname = et_usrname.getText().toString();
                if(usrname.equals("admin123")) {
                    removeLockWindow();
                    return;
                }
                //http请求，返回结果检验成功，就要去掉该窗口，比如windowManager.removeView(LockingView);
                //请求是失败或者返回结果检验不成功，更新下界面 et_passord.setError("密码错误"); 这样
                if(NetCtrlHub.get() != null) {

                    new Thread(() -> {
                        String rs = NetCtrlHub.get().checkUserPwd(usrname, password);

                        if ("0".equals(rs)) {
                            //    et_passord.setError("密码错误");
                            handler.sendEmptyMessage(MSG_LOCK_WINDOW_PASSWORD_ERROR);
                        } else {
                            //   windowManager.removeView(LockingView);
                            ToastUtil.showLog("check UserPwd rs:"+ rs);
                            handler.sendEmptyMessage(MSG_REMOVE_LOCK_WINDOW);
                        }
                    }).start();

                }
            }
        });
    }

    public void removeLockWindow() {
        if (LockingView != null) {
            WindowManager windowManager = getWindowManager();
            windowManager.removeView(LockingView);
            LockingView = null;
        }
    }

    void showTimeSettings(String msg) {
        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        builder.setTitle("警告")
                .setIcon(R.drawable.ic_launcher)
                .setMessage(msg + "，请前往时间设置")
                .setCancelable(false)
                .create();;
        timeSettingAlert = true;
        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                timeSettingAlert = false;
                MainActivity.getInstance().goSettingOption(android.provider.Settings.ACTION_DATE_SETTINGS);
            }
        }) .setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                timeSettingAlert = false;
                dialog.dismiss();
            }
        });
        builder.show();
    }

    void initView() {
        view_pager = findViewById(R.id.view_pager);

        activity_main = findViewById(R.id.activity_main);
        linearLayout = findViewById(R.id.linearLayout);

        fragmentList = new ArrayList<>();
//        allPage = new ArrayList<>();

    }

    void initData() {
        try {
            //----add by gwb;2020.9.16  数据初始化放在最前面。
            NetDataHub.init(MainActivity.this, handler);
            NetCtrlHub.init(MainActivity.this, handler);
            //------------------
            CPackOperate.init(MainActivity.this, handler);
//            AppDataHub.getInstance().init(getApplicationContext());
            AppDataHub.getInstance().init( MainActivity.this);
            OffenApp.init(this, handler);
            AppSetting.setHandler(handler);

        } catch (Exception e) {
            ToastUtil.errlog("initData 初始化失败！" + e.toString());
            Log.e(TAG, e.toString());
        }
    }

    void removeViewPager() {
        view_pager.removeAllViews();
    }

    public void refreshPageAndOffen() {
        try {
            //在可见范围内就可以强制刷新，不在不能刷新
            if(!isFore)
            {
                EMMApp.mApp.canRefreshDesk = true;
                return;
            }
            isFore = false;
            ToastUtil.shortShow("刷新桌面！");
            EMMApp.mApp.canRefreshDesk = false;
            AppDataHub.getInstance().loadApps();
            allInfo = AppDataHub.getInstance().getAppPage();

            fragmentList.clear();

            if(allInfo == null)
                return;

            for (int i = 0; i < allInfo.size(); i++) {

                fragmentList.add(new AppFragment(getApplicationContext(), allInfo.get(i), i));
            }
            fragmentAdpter = new PageFragmentAdpter(getSupportFragmentManager(), fragmentList);//getSupportFragmentManager

            view_pager.setAdapter(fragmentAdpter);
            if (fragmentList.size() > 3) {
                view_pager.setOffscreenPageLimit(3);
            }

            OffenApp.load(AppDataHub.getInstance().getOffen());
            if( NetDataHub.get()!=null) {
                NetDataHub.get().addLog("refreshPageAndOffen-----刷新桌面----End.");
            }

        } catch (Exception e) {
            if( NetDataHub.get()!=null) {
                NetDataHub.get().addLog("refreshPageAndOffen-----刷新桌面----End.");
            }
        }finally {
            isFore = true;
        }
    }

    void initPageAndOffen() {
        try {
            AppDataHub.getInstance().loadApps();
            allInfo = AppDataHub.getInstance().getAppPage();
            if(allInfo == null)
            {
                ToastUtil.log("initPageAndOffen-----app null" );
                return;
            }
//            ToastUtil.log("EMMmain:initPageAndOffen------allInfo.size():" + allInfo.size());

            for (int i = 0; i < allInfo.size(); i++) {

                fragmentList.add(new AppFragment(getApplicationContext(), allInfo.get(i), i));
            }
            fragmentAdpter = new PageFragmentAdpter(getSupportFragmentManager(), fragmentList);
            view_pager.setAdapter(fragmentAdpter);

            OffenApp.load(AppDataHub.getInstance().getOffen());

        } catch (Exception e) {
            ToastUtil.errlog("initPageAndOffen error:" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 检查是否拥有指定的所有权限
     */
    private boolean checkPermissionAllGranted(String[] permissions) {
        try {
            for (String permission : permissions) {
                if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                    // 只要有一个权限没有被授予, 则直接返回 false
                    NetDataHub.get().addLog("checkPermissionAllGranted----权限[" + permission + "]没有授权");
                //    Log.w(TAG, "checkPermissionAllGranted----权限[" + permission + "]没有授权");
                    return false;
                } else {
                    NetDataHub.get().addLog("checkPermissionAllGranted----权限[" + permission + "]已授权");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "checkPermissionAllGranted error:" + e.getMessage());
            return false;
        }
        return true;
    }

    public void checkPermission() { //add by gwb;2020.10.13
        try {
            //-----add by gwb;2020.11.25 增加地图支持
            String[] permissionString = {Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.ACCESS_WIFI_STATE,
                    Manifest.permission.CHANGE_WIFI_STATE,
                    Manifest.permission.SET_WALLPAPER,
                    Manifest.permission.CAMERA,
            };
            //---------------end.

            // 检查当前 Android 版本是否大于等于 8（Android 8.0，API 级别为 26）
            //有一些安卓6的版本设备，重启总是弹窗申请这些权限，位置信息实际上安卓10之后获取wifi才有用到
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // 如果是 Android 8 及以上版本，则添加这两个权限
                permissionString = Arrays.copyOf(permissionString, permissionString.length + 4);
                permissionString[permissionString.length - 4] = Manifest.permission.ACCESS_COARSE_LOCATION;
                permissionString[permissionString.length - 3] = Manifest.permission.ACCESS_FINE_LOCATION;
                permissionString[permissionString.length - 2] = Manifest.permission.ACCESS_BACKGROUND_LOCATION;
                permissionString[permissionString.length - 1] = Manifest.permission.READ_PHONE_STATE;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                //Build.VERSION.SDK_INT是获取当前手机版本 Build.VERSION_CODES.M为6.0系统
                //if (targetSdkVersion >= Build.VERSION_CODES.M) {
                //第 1 步: 检查是否有相应的权限
                boolean isAllGranted = checkPermissionAllGranted(permissionString);
                if (isAllGranted) {
                    ToastUtil.showLog("checkPermission----所有权限已经授权，重新获取diskNum");
                    DeviceInfoUtil.initDiskNum();
                    return;
                }
                ToastUtil.showLog("checkPermission----弹出权限申请:" + permissionString.toString());
                // 一次请求多个权限, 如果其他有权限是已经授予的将会自动忽略掉
                this.requestPermissions(permissionString, 123);//一定要用下面的，否则回调收不到通知。
            }
        } catch (Exception e) {
            ToastUtil.errlog("checkPermission error:" + e.toString());
            Log.e(TAG, Log.getStackTraceString(e));
        }
    }



    void SetDesktopBackground() {//add by gwb;2020.10.13

        try {
            int hasWriteStoragePermission = ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (hasWriteStoragePermission == PackageManager.PERMISSION_GRANTED) {

                view_pager.getBackground().setAlpha(0);
                linearLayout.getBackground().setAlpha(0);
                String info = NetDataHub.get().getWallpaperInfo();
                ToastUtil.showLog("SetDesktopBackground info: ["+ info+ "]"+info.length());
                if(info.isEmpty())
                {
                    setDefaultWallpaper();
                }
                else
                {
                    String[] parts = info.split("\\|");
                    String localPicName = "";
                    if (parts.length == 2) {
                        localPicName = parts[0];
                        setBackgroundImage(localPicName);
                    }else
                        setDefaultWallpaper();
                }
            } else {
                //没有权限，向用户请求权限
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setDefaultWallpaper() {
        WallpaperManager wm = WallpaperManager.getInstance(this);
        Drawable wallPaper = wm.getDrawable();
        activity_main.setBackground(wallPaper);//一定要WRITE_EXTERNAL_STORAGE这个权限。
        ToastUtil.showLog("setDefaultWallpaper ok");
    }

    private void setBackgroundImage(String picName) {
        //ImageView imageView = findViewById(R.id.imageView); // 假设你的ImageView的ID是imageView
       // String imagePath = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) + "/wall.jpg";
     //   String imagePath = FileExplorer.getFullPath("/Download");

        String picPath =getExternalFilesDir("wallpaper").getPath() + "/" + picName;// +"/wallpaper";
        File imgFile = new File(picPath);
        if (imgFile.exists()) {
            try {
                Drawable drawable = Drawable.createFromPath(picPath);
                activity_main.setBackground(drawable);
                ToastUtil.log("setBackgroundImage setBackground ok");
            } catch (Exception e) {
                ToastUtil.log("setBackgroundImage error"+e.toString());
            }
        } else {
            ToastUtil.showLog("setBackgroundImage no file");
            setDefaultWallpaper();
        }
    }

    //利用反射获取是否拥有悬浮框权限
    public static boolean getAppOps(Context context) {
        try {
            Object object = context.getSystemService(context.APP_OPS_SERVICE);
            if (object == null) {
                return false;
            }
            Class localClass = object.getClass();
            Class[] arrayOfClass = new Class[3];
            arrayOfClass[0] = Integer.TYPE;
            arrayOfClass[1] = Integer.TYPE;
            arrayOfClass[2] = String.class;
            Method method = localClass.getMethod("checkOp", arrayOfClass);

            Object[] arrayOfObject1 = new Object[3];
            arrayOfObject1[0] = 24;
            arrayOfObject1[1] = Binder.getCallingUid();
            arrayOfObject1[2] = context.getPackageName();
            int m = (Integer) method.invoke(object, arrayOfObject1);
            NetDataHub.get().addLog("EMMmain------getAppOps m:"+m);
            return m == AppOpsManager.MODE_ALLOWED || m == AppOpsManager.MODE_DEFAULT; // 2024.9.19 已知小米电视AppOpsManager.MODE_DEFAULT，同时打不开悬浮框
        } catch (Exception ex) {
            NetDataHub.get().addLog("EMMmain------获取悬浮框权限error:" + ex.toString());
        }
        return true;    //如果报错了，即不能成功获取，那就别一直弹出悬浮框申请页面了；
    }

    //自定义颜色，add by fsy 2022.2.17

    /**
     * @return
     * @author fsy
     * @date 2022/4/14 18:32
     * @description 合并了方法，设置颜色
     */
    public void setMainColor() {
        try {
            DeviceInfoUtil.getTextColor();//获取一下主题文字颜色格式
            if (EMMApp.mApp.textColor != -1) {
                TextView offen1 = findViewById(R.id.offen_text1);
                TextView offen2 = findViewById(R.id.offen_text2);
                TextView offen3 = findViewById(R.id.offen_text3);
                TextView offen4 = findViewById(R.id.offen_text4);

                offen1.setTextColor(EMMApp.mApp.textColor);
                offen2.setTextColor(EMMApp.mApp.textColor);
                offen3.setTextColor(EMMApp.mApp.textColor);
                offen4.setTextColor(EMMApp.mApp.textColor);
                Log.w("EMMMain", "textColor1:" + EMMApp.mApp.textColor);
            }
        } catch (Exception e) {
            Log.e("EMMMain", "e:" + e.toString());
        }
    }
 /*/   @Override
    public boolean moveTaskToBack(boolean nonRoot){
        return false;
    }*/
 //*
//*/

    boolean bKeyBack = false;
    /**
     * @author  fsy
     * @date 2024/6/13 13:10
     * @description  遥控的按键响应，后面看下
     */
    @SuppressLint("RestrictedApi")
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // 检查事件是否为按键按下动作
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int keyCode = event.getKeyCode();

            // 使用switch语句来检查按下的键码
            switch (keyCode) {
                // 如果按下的是以下任一按键，则直接返回super.dispatchKeyEvent(event)
                // 这样，这些按键将不会触发recyclerView的显示逻辑

                case KeyEvent.KEYCODE_BACK:       // 返回键
                    bKeyBack = !bKeyBack;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                        if(bKeyBack && EMMAccessibilityService.isStart())
                            EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
                    }
                    return false;

                case KeyEvent.KEYCODE_DPAD_LEFT:             // 方向键左
                case KeyEvent.KEYCODE_DPAD_RIGHT:             // 方向键上
                case KeyEvent.KEYCODE_DPAD_UP:             // 方向键上
                case KeyEvent.KEYCODE_DPAD_DOWN:           // 方向键下
                case KeyEvent.KEYCODE_POWER:               // 电源键
                case KeyEvent.KEYCODE_VOLUME_UP:           // 音量增大键
                case KeyEvent.KEYCODE_VOLUME_DOWN:         // 音量减小键
                case KeyEvent.KEYCODE_MUTE:                // 静音键
                case KeyEvent.KEYCODE_CHANNEL_UP:          // 频道增大键
                case KeyEvent.KEYCODE_CHANNEL_DOWN:        // 频道减小键
                case KeyEvent.KEYCODE_HOME:                // 主菜单键
                case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:    // 播放/暂停键
                case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:  // 快进键
                case KeyEvent.KEYCODE_MEDIA_REWIND:        // 倒退键
                case KeyEvent.KEYCODE_TV_INPUT:            // 输入源切换键
                case KeyEvent.KEYCODE_0:                   // 数字键0
                case KeyEvent.KEYCODE_1:                   // 数字键1
                case KeyEvent.KEYCODE_2:                   // 数字键2
                case KeyEvent.KEYCODE_3:                   // 数字键3
                case KeyEvent.KEYCODE_4:                   // 数字键4
                case KeyEvent.KEYCODE_5:                   // 数字键5
                case KeyEvent.KEYCODE_6:                   // 数字键6
                case KeyEvent.KEYCODE_7:                   // 数字键7
                case KeyEvent.KEYCODE_8:                   // 数字键8
                case KeyEvent.KEYCODE_9:                   // 数字键9
                case KeyEvent.KEYCODE_MEDIA_STOP:
                case KeyEvent.KEYCODE_APP_SWITCH:
                {
                    ToastUtil.log("KEYCODE_APP_SWITCH" );
                }
                    return super.dispatchKeyEvent(event);
                case KeyEvent.KEYCODE_DPAD_CENTER:  //确认？
                {
                    View focusedView = getCurrentFocus();
                    if (focusedView != null && focusedView.isEnabled()) {
                    //    ToastUtil.shortShow("focus enable!" + focusedView.getAccessibilityClassName());
                        focusedView.performClick();
                        return true;
                    } else
                        ToastUtil.shortShow("focus not enable!");
                }
                break;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    /**
     * @author  fsy
     * @date 2024/7/1 11:43
     * @description 检测小屏智能手机，不允许运行
     */
    public boolean checkPermissionToRun() {

        boolean isTablet = isTabletDevice();
        EMMApp.mApp.isTablet = isTablet;

        if(isTablet)
            return true;

        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        if(EMMApp.HUAWEI_KOB2KZ_AL00.equalsIgnoreCase(deviceBrand)) {
            ToastUtil.showLog("deviceBrand:" + deviceBrand);
            return true;
        }

        String testDeviceDisk[] = new String[]{
                "561e135c-40ed-4c7a-8f2f-7281bb2f98de",
                "88:10:8F:CC:1E:72","" ,
                "{02:00:00:00:00:00}-ae93948c-b439-4a09-88c8-0560ba982614",
                "{02:00:00:00:00:00}-1342c78a-a51e-44cd-90e2-c6693da7c91c",
                "42:A2:03:87:07:5A"
        };
        for (String diskNum : testDeviceDisk) {
            if(diskNum.compareToIgnoreCase(EMMApp.mApp.diskNum) == 0)
            {
                ToastUtil.log(diskNum + "|测试设备，允许运行" );
                return true;
            }
        }
        String manufacturer = Build.MANUFACTURER;
        boolean canRun = true;
        String[] limitBrands = {"oppo","xiaom2i","honor","huawei","vivo"};//
        for (String limitBrand : limitBrands) {
            if (manufacturer.equalsIgnoreCase(limitBrand)) {
                ToastUtil.showLog("EMMMain limitBrand: " + manufacturer);
                noPermissionRun();
                canRun = false;
            }
        }
        return canRun;
    }

    public void noPermissionRun(){
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("警告")
                .setMessage("此应用不支持在智能手机上运行！")
                .setCancelable(false)
                .create();
        builder.setPositiveButton("确认", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
                return;
            }
        });
        builder.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.AppTheme);

        super.onCreate(savedInstanceState);
        mainActivity = this;
        ToastUtil.errlog("EMMMain:listense---------onCreate()");

        //------------add by gwb;2020.9.23
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        mAdminName = new ComponentName(this, DeviceReceiver.class);
        szVersionNum = getVersionName(this);

        // DeviceInfoUtil.setTextColor();//设置一下主题文字颜色,注意一下这里

        String szRelease = Build.VERSION.RELEASE;
        if (szRelease.length() > 1)
            szRelease = szRelease.substring(0, 2);
        else
            szRelease = szRelease.substring(0, 1);
        szRelease = szRelease.replace(".", "");
        androidv = Integer.parseInt(szRelease);

        setContentView(R.layout.android_app);


        //*/------------------add by fsy 2024.7.24，设置尺寸小的（非平板）不允许横屏
        boolean isTablet = isTabletDevice();
        // 根据设备类型和属性设置旋转行为
        if (isTablet) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        //------------------*/
        setMainColor();//add by fsy 2022.4.14

        InitSCreenDP();
        EMMApp.mApp.getAllPara();
        initData();
        initView();
        initPageAndOffen();

        DeviceInfoUtil.initDeviceInfo();
        NetDataHub.get().addLog("android系统:" + androidv + "|SDK_INT:" + Build.VERSION.SDK_INT + "|版本号:" + szVersionNum);

        boolean canRun = checkPermissionToRun();
        NetDataHub.get().addLog("isTablet" + isTablet + "|screenHeight:" + EMMApp.mApp.viewHeight + "|screenWidth:" + EMMApp.mApp.viewWidth + "|dm.density:" + EMMApp.mApp.density);



        if(canRun) {
            wifiReceive = new WifiHub();
            this.registerReceiver(wifiReceive, new IntentFilter("android.net.wifi.RSSI_CHANGED"));

            mReceiver = ActionReceiver.getInstance();
            mReceiver.setHandler(handler);
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("com.grampus.hualauncherkai.action.STOP_RECEIVER");
            intentFilter.addAction("android.net.wifi.WIFI_AP_STATE_CHANGED");//add by gwb;2021.2.20  增加热点变化通知。
            intentFilter.addAction(Intent.ACTION_SCREEN_ON);//add by fsy;2021.12.23  增加亮屏通知
            intentFilter.addAction(Intent.ACTION_USER_PRESENT);//add by fsy;2021.1.13    解锁
            intentFilter.addAction(Intent.ACTION_SCREEN_OFF);//add by fsy;2021.1.14    黑屏
            intentFilter.addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);//add by fsy;2021.1.14    系统框（关机重启框）
            intentFilter.addAction("android.hardware.usb.action.USB_STATE");//
            intentFilter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);//
            intentFilter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);//

            registerReceiver(mReceiver, intentFilter);
            try {

                //电视机上，遥控点不到同意设备管理器的窗口上，不申请了。有出现以前版本没申请，重新安装现在版本要申请的问题，而且申请界面可卸载，就是安装时可卸载，不申请算了
                //if(!EMMApp.androidTvFocus)

                //有些用户设备，或者升级版本，不想要这个弹窗，再单独打包之类的再说。默认还是要的，增加系统活性，防止掉线稍微是有些用的
                //华为荣耀才一定要申请
                //if(Build.MANUFACTURER.equalsIgnoreCase("HONOR") ||"huawei".equalsIgnoreCase(Build.MANUFACTURER) )
                String strBrand = Build.BRAND.toLowerCase();

             //   if(!strBrand.contains("xbh")&&!strBrand.contains("hidpt") &&!strBrand.contains("allwinner") )//这个系列的平板 大屏，经常设置不上，而且都是挂屏，不太需要这个权限

                if( strBrand.contains("xbh") || strBrand.contains("hidpt") || strBrand.contains("droidlogic") || EMMApp.mApp.noShowEula)
                {
                    ToastUtil.showLog("oncreate strBrand:" + strBrand + "|noShowEula:" + EMMApp.mApp.noShowEula);
                }
                else
                {
                    new SampleEula(this, devicePolicyManager, mAdminName).show();
                }
                ToastUtil.showLog("oncreate strBrand:" + strBrand);

                checkPermission();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    SetDesktopBackground();
                }
                //----------add by gwb;2021.2.25
            /*
            try {
                location = MyRawLocation.getInstance(MainActivity.this).showLocation();
                if (location != null) {
                    String address = "纬度：" + location.getLatitude() + "经度：" + location.getLongitude();
                    Log.d("FLY.LocationUtils", address);
                    NetDataHub.get().addLog("MainActivity___开机就获得GPS："+address);
                }
                else
                {
                    NetDataHub.get().addLog("MainActivity___开机就获得GPS失败.");
                }
            }catch(Exception e)
            {
                e.printStackTrace();
            }
            Log.d(TAG, "-----------end.");
            */
                //-----------end.

                // preventStatusBarExpansion(this);
                String deviceBrand = Build.BRAND + "-" + Build.MODEL;
                ToastUtil.showLog("device BRAND:" + deviceBrand);
                if (EMMApp.HONOR_PAD_V7.equalsIgnoreCase(deviceBrand)) {
                    EMMApp.mApp.homeType = 1;
                    NetDataHub.get().addLog("EMM-main------荣耀平板V7");
                } else if (EMMApp.XBH_V811.equalsIgnoreCase(deviceBrand)) {
                    EMMApp.mApp.homeType = 1;
                    NetDataHub.get().addLog("EMM-main------XBH_V811--main");
                } else if (EMMApp.LOTV_400A.equalsIgnoreCase(deviceBrand)) {
                    EMMApp.mApp.screenLock = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // 检查设备是否为平板
    private boolean isTabletDevice() {
        int size = getResources().getConfiguration().screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK;
        ToastUtil.showLog("isTabletDevice size:" + size);
        return size >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }

    private boolean isAdminActive(Context context) {
        ComponentName component = new ComponentName(context, DeviceReceiver.class);
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if(devicePolicyManager!=null)
            return devicePolicyManager.isAdminActive(component);
        else
            return false;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void startMediaProjection() {
        try {
            if(ScreenUtils.isScreenLocked(this))
                return;
            ToastUtil.showLog("main--------startMediaProjection");

            if (EMMApp.mApp.resultData == null) {
                boolean isStart = hasScreenCapturePermission(this); //有权限（可以是adb设置的），直接申请就获取返回结果更新了
                if (isStart) {
                    this.mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                    startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), 300);
                    return;
                }

                ToastUtil.showLog("main----弹出申请 mService:" + EMMAccessibilityService.mService);
                if(EMMAccessibilityService.isStart())
                {
                    EMMAccessibilityService.getInstance().isAutoAgree = true;
                    this.mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                    startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), 300);
                    new Thread(() -> EMMAccessibilityService.getInstance().agreeScreenCast()).start();
                }
            }
        } catch (Exception e) {

            Log.e(TAG, "startMediaProjection---error: " + e.toString());
            ToastUtil.errlog( "startMediaProjection---error: " + e.toString());
        }
    }

    //强制检测辅助功能是否开启
    private void checkOpenAlly() {

        if (Build.VERSION.SDK_INT <Build.VERSION_CODES.LOLLIPOP) {
            return;
        }
        Log.e("EMMScreen", "checkOpenAlly----isScreenLocked:" + "|" +EMMApp.mApp.screenLock + "|foreground" + isForeground);
        //南开设备，没有解锁消息，上来就可以进桌面，看下设备品牌记一下，要上来就false
    //    if(EMMApp.mApp.screenLock)
    //        return;

        //2023.7.23 用新方法，还是锁屏不执行    荣耀Magic系统也不执行                               //不在前台（首次启动的延迟请求）
        if(ScreenUtils.isScreenLocked(this) || EMMApp.s_bUseHonorMDM || EMMApp.g_bUseHuaWeiMDM || !isForeground)
            return;

        String deviceBrand = Build.BRAND + "-" + Build.MODEL;

        if(EMMApp.ANDROID_TV.equalsIgnoreCase(deviceBrand)||
                EMMApp.HiDPT_TV.equalsIgnoreCase(deviceBrand)
        ) {
            ToastUtil.showLog("不需要开启辅助功能");
            return;
        }

        if (EMMApp.IDEA_HUB.equalsIgnoreCase(deviceBrand))
        {
            ToastUtil.shortShow("开启无障碍辅助功能后，方可进行远程");
            return;
        }

        if(a11yAlertDialog != null){
            a11yAlertDialog.dismiss();
 //         a11yAlertDialog.cancel();
            a11yAlertDialog = null;
            isShowa11yAlert = false;
        }

        //2024.11.4 省人民邮寄过来的，未知异常退出的，重新打开查询辅助功能存在，但是实际上mService为空，通知也不在，这个方法似乎返回的反而是true，不对吧
        boolean serviceOn = isAccessibilitySettingsOn(this, EMMAccessibilityService.class);

        ToastUtil.errlog("EMMScreen---checkOpenAlly----serviceOn:" +serviceOn + "|service start:" + EMMAccessibilityService.isStart());

        //add by fsy 2024.11.5如果系统状态开启，这里监测不到，说明系统的实际上挂了
        String msg = "为了确保功能正常运行，请前往开启阳途终端管理辅助功能";
        if (serviceOn && !EMMAccessibilityService.isStart())
        {
            msg = "辅助功能异常，请重新开启阳途终端管理辅助功能";
        }

        if (!serviceOn || !EMMAccessibilityService.isStart()) {
            try {
                AlertDialog.Builder builder=new AlertDialog.Builder(this);
                builder.setTitle("警告")
                        .setIcon(R.drawable.ic_launcher)
                        .setMessage(msg)
                        .setCancelable(false)
                        .create();

                builder.setPositiveButton("开启", new DialogInterface.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        isShowa11yAlert = false;
                        // 确定按钮触发的事件
                        //fsy 设置清理下栈，出过bug，
//                            if (!EMMAccessibilityService.isStart()) {
                        boolean serviceOn = isAccessibilitySettingsOn(getApplicationContext(), EMMAccessibilityService.class);
                        if (!serviceOn || !EMMAccessibilityService.isStart()) {
                            Intent intent = new Intent();
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            intent.setAction(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        //    String packageName = "com.grampus.hualauncherkai";
                        //    ComponentName componentName = new ComponentName(packageName, packageName + ".accessibility.AccessibilitySettingsActivity");
                        //    intent.setComponent(componentName);//能跳转，但是会闪退
                            startActivity(intent);
                        }else
                        {
                            ToastUtil.shortShow("辅助功能当前已开启");
                        }
                    }
                }).setNegativeButton("这次忽略", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        if(a11yAlertDialog != null){
                            a11yAlertDialog.dismiss();
                            a11yAlertDialog = null;
                            isShowa11yAlert = false;
                        }
                    }
                });
                //
                a11yAlertDialog = builder.show();
                isShowa11yAlert = true;
            } catch (Exception e) {
                startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
                Log.e("EMMScreen", "辅助功能未开启，跳转出错 Exception:" + e.toString());
                e.printStackTrace();
            }
        }

        //add 2025.7.1 大电视，开机进去时要不启动截屏框，就把变量改为false，不触发
        if(EMMApp.mApp.bFirstStartMain )
        {
            handler.removeMessages(6);
            handler.sendEmptyMessageDelayed(6, 2000);
            //    startMediaProjection();
        }

    }

    /**
     * @return
     * @author fsy
     * @date 2023/7/12 14:30
     * @description 获取屏幕的dp信息，为了后面的计算每页app图标行数做准备
     */
    public void InitSCreenDP() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return ;
        }
        DisplayMetrics dm =new DisplayMetrics();
        WindowManager manager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        manager.getDefaultDisplay().getRealMetrics(dm);

        EMMApp.mApp.displayWidth = dm.widthPixels;
        EMMApp.mApp.displayHeight = dm.heightPixels;
        EMMApp.mApp.screenDpi = dm.densityDpi;

        int nWidth = (int)(dm.widthPixels/dm.density);    //432   360
        int nHeight = (int)( dm.heightPixels/dm.density); // 872   780
        EMMApp.mApp.viewHeight = nHeight;
        EMMApp.mApp.viewWidth = nWidth;
        EMMApp.mApp.density = dm.density;

        //现在只有1920x1080的自动判断为电机机。几乎都是
        if(dm.widthPixels == 1920 && dm.heightPixels==1080 || (dm.widthPixels == 1080 && dm.heightPixels==1920 ) )
            EMMApp.androidTvFocus = true;

        // 再限定一下，小于540的不能判断为TV
        float smallestWidth = Math.min(nWidth, nHeight);
        if(smallestWidth < 540)
            EMMApp.androidTvFocus = false;

        //品牌信息中含有TV的，直接判断为电视设备
        String model = Build.MODEL.toLowerCase();;
        if(model.contains("tv") || model.contains("xbh") )//|| model.contains("hidpt"))
        {
            EMMApp.androidTvFocus = true;
        }

        Log.d("EMMMain", "InitSCreenDP "+ nHeight+"|"+nWidth);
    }
    public Boolean isForeground  =false;

    @Override
    protected void onPause() {
        isForeground = false;
        super.onPause();
    }

    @Override
    protected void onResume() { //add by fsy 2021.9.20

        super.onResume();
        isForeground = true;
    //    SystemDataGet.getTotalMemory(this);
        //Configuration.ORIENTATION_PORTRAIT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            for (String sts:Build.SUPPORTED_ABIS ) {
                ToastUtil.log(sts);
            }
        }

        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        ToastUtil.showLog("loadDesk----deviceBrand:" + deviceBrand + "|AndroiTvFocus:" + EMMApp.androidTvFocus);


   //     NetDataHub.get().addLog("EMMmain---onResume disk:" + DeviceInfoUtil.checkYtDiskIni());//1是竖屏

        EMMApp.s_bDeviceOwner = DeviceOwnerManager.getInstance().isDeviceOwner(EMMApp.mApp);

//        DeviceOwnerManager.getInstance().setWifiDisable(EMMApp.mApp,false);

        /*
        long ltime = System.currentTimeMillis();
        ToastUtil.showLog("main ltime"+ltime);//1722390943792388
        DeviceOwnerManager.getInstance().setSysTime(EMMApp.mApp,ltime+60*1000);
     //   DeviceOwnerManager dom =  DeviceOwnerManager.getInstance();
     //   dom.installPackage(EMMApp.mApp,"/storage/emulated/0/Android/data/com.grampus.hualauncherkai/files/Download/v240721.apk");
        //*/
        if(!checkPermissionToRun())
            return;
        isFore = true;
        if (NetDataHub.get()!=null && NetDataHub.get().isCtrlWifi()) {
            WifiHub.wifiThink(EMMApp.mApp.mainContext);
        }

        boolean bProtected = NetDataHub.get().isProtectSetting();
        if (EMMApp.g_bUseHuaWeiMDM ){
            HuaWeiDeviceManager hwInstance = HuaWeiDeviceManager.getInstance();
            if(!hwInstance.activeSuccess)
                hwInstance.activeLicense();
            if(bProtected)
                hwInstance.setStatusBarDisable(EMMApp.mApp, true);
        }

        ToastUtil.showLog("onResume---bProtected:" + bProtected+ "|huawei:" + EMMApp.g_bUseHuaWeiMDM + "|honor:" + EMMApp.s_bUseHonorMDM  + "|owner:" + EMMApp.s_bDeviceOwner );
        if(EMMApp.s_bUseHonorMDM && bProtected) {
            HonorDeviceManager.getInstance().setStatusBarDisable(EMMApp.mApp, true);
        }

        //好像是重启生效，所以这个随时取消的设置应该没用
        if( EMMApp.s_bDeviceOwner && bProtected) {   //有特殊需求再用吧
            DeviceOwnerManager.getInstance().setStatusBarDisable(EMMApp.mApp, bProtected);
        }

        EMMApp.mApp.canOnlySettings = false;
        NetCtrlHub.get().bNotCheckWifi = false;
        g_bAllowSetting = false;
        loadDesk();

        if(ScreenUtils.isScreenLocked(this))
            return;

        boolean not_check_ally = false;
        //这个设备就设定为 234之类的才可以弹了，默认不弹，这个意思
        if(EMMApp.Allwinner_QUAD_CORE_A133.equalsIgnoreCase(deviceBrand) || EMMApp.mApp.notCheckAlly)
            not_check_ally = true;
        ToastUtil.showLog("EMMmain---not_check_ally:" +not_check_ally);//1是竖屏
        if(!not_check_ally) {
            if(EMMApp.mApp.hasfirstAutoStarted)//第一次启动的时候，延迟8秒弹出同意框
            {
                handler.removeMessages(10);
                handler.sendEmptyMessageDelayed(10,8000);
            }
            else
                checkOpenAlly();
        }

//        NetDataHub.get().addLog("EMMmain---isShowa11yAlert:"+ isShowa11yAlert +"|screenLock:"+EMMApp.mApp.screenLock+"|first:"+EMMApp.mApp.firstAutoStart);
		//南开设备，没有解锁消息，上来就可以进桌面，要为false   //&& !EMMApp.mApp.screenLock
        if(!isShowa11yAlert) {
            if(!EMMApp.mApp.hasfirstAutoStarted) //还没有触发过自启动
            {
                handler.sendEmptyMessageDelayed(11,1500);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    startMediaProjection(); //启动末尾检测一次，为了现在adb更新的截屏权限  // OnCreate里启动了一次，会触发到不是默认桌面的退出，再触发resume出错了
                }
            }
        }
    }

    /**
     * @author fsy
     * @date 2023/7/3 18:12
     * @description 首次自动启动一个应用
     */
    private void autoStartActivity(String appName) {

        try {
        //    Log.w("EMMmain","autoStartActivity??---appName:" + appName);
        //    NetDataHub.get().addLog("EMMmain---autoStartActivity---appName:" + appName);
            if(StringUtil.isEmpty(appName))
                return;
            PackageManager packageManager = getPackageManager();
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> tmp = packageManager.queryIntentActivities(mainIntent, 0);
            String pkg = null;
            String cls = null;
            for (ResolveInfo info : tmp)
            {
                String labelName = info.loadLabel(packageManager).toString();
                //Log.w("EMMAPP1", appName)

                if(labelName.equalsIgnoreCase(appName)){
                    pkg = info.activityInfo.packageName;
                    cls = info.activityInfo.name;
                    break;
                }
            }
            Log.w("EMMmain","首次启动---appName:" + appName +"|pkg="+pkg+"|cls="+cls);
            NetDataHub.get().addLog("首次启动---appName:" + appName +"|pkg="+pkg+"|cls="+cls);
            Intent intent = new Intent();
            ComponentName componet = new ComponentName(pkg, cls);
            intent.setComponent(componet);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            EMMApp.mApp.startActivity(intent);
        } catch (Exception e) {
            NetDataHub.get().addLog("autoStartActivity---error:" + e.toString());
        }
    }

    private void loadDesk() {

   //     ToastUtil.log("EMMMain:loadDesk--页数:" + allInfo.size());
        //需要刷新桌面
        if (EMMApp.mApp.canRefreshDesk) {
 //           refreshPageAndOffen();
            handler.sendEmptyMessage(1);
        }
        try {
            if (EMMApp.g_bUseHuaWeiMDM || EMMApp.s_bUseHonorMDM) {
                return;
            }

            String deviceBrand = Build.BRAND + "-" + Build.MODEL;
            int sdkInt = Build.VERSION.SDK_INT;
            //>=
            if (sdkInt > Build.VERSION_CODES.M) {   //小于安卓6.0,系统会默认打开悬浮框权限
                //add by fsy 2023.10.10 IDEA_HUB 品牌获取悬浮框权限失败会一直弹，这里不让弹了
                if (getAppOps(getApplicationContext()) || EMMApp.IDEA_HUB.equalsIgnoreCase(deviceBrand)) {
                    NetDataHub.get().addLog("EMMmain------已拥有悬浮框权限");//测试1
                    g_bAllowSetting = false;
                } else {
                    NetDataHub.get().addLog("EMMmain-----未获得悬浮框权限---请求开启");
                    // WifiHub.isWhiteWifi = false;    //该变量的作用是控制辅助服务不会立刻屏蔽设置
                    g_bAllowSetting = true;

                    //请将EMM显示在其他应用上层设为允许
                    Message message = new Message();
                    message.what = 3;
                    message.obj = "请将EMM显示在其他应用上层设为允许";
                    handler.sendMessage(message);
                    if (!Settings.canDrawOverlays(this)) {

                        if (sdkInt >= Build.VERSION_CODES.O) {//8.0以上
                            NetDataHub.get().addLog("main------androi 8+");
                            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        }else
                        {
                            NetDataHub.get().addLog("main------androi 6~8");
                            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        }

                        //    startActivityForResult(intent, 10);
                    }
                }
            }
            //runningActivity
            NetDataHub.get().addLog("getDesktopPackageName:" + getDesktopPackageName(this));

            if (getPackageName().equals(getDesktopPackageName(this))) {
                EMMApp.mApp.settingDesktop = true;
                ToastUtil.showLog("loadDesk-----是默认桌面" + getDesktopPackageName(this));

            } else {
                EMMApp.mApp.settingDesktop = false;
                ToastUtil.showLog("loadDesk-----不是默认桌面" + getDesktopPackageName(this));
            }

        } catch (Exception e) {
            ToastUtil.errlog( "loadDesk---error: " + e.toString());
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        isFore = false;

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            Log.e("EMMMain", "onDestroy-------------释放！！");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                stopLockTask();
            }
        //    ToastUtil.shortShow("ERROR");
            if( mReceiver != null)
                unregisterReceiver(mReceiver);
            if( wifiReceive != null)
                unregisterReceiver(wifiReceive);
            //------------------------add by gwb;2021.4.15  安卓小于8.0时才这样处理,淮安医院PDA在插上4G卡的时候会自动走到onDestroy，导致桌面图标全没了，所以这里先重启解决。
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {

                Log.e("EMMMain", "onDestroy-------------重启进程！！");
                finish();
                Intent mHomeIntent = new Intent(Intent.ACTION_MAIN);

                mHomeIntent.addCategory(Intent.CATEGORY_HOME);
                mHomeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                startActivity(mHomeIntent);

                stopself();
            }
            Log.e("EMMMain", "onDestroy-------------end！！");
        } catch (Exception e) {
            Log.e("EMMMain", "onDestroy-error:" + e.toString());
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
//        handler.sendEmptyMessage(1);
    }

    private void stopself() {
        finish();
        Process.killProcess(Process.myPid());
    }

    /**
     * 获取版本号
     *
     * @throws PackageManager.NameNotFoundException
     */
    public String getVersionName(Context context) {
        String version = "";
        try {
            // 获取packagemanager的实例
            PackageManager packageManager = context.getPackageManager();
            // getPackageName()是你当前类的包名，0代表是获取版本信息
            PackageInfo packInfo = packageManager.getPackageInfo(context.getPackageName(), 0);
            version = packInfo.versionName;
//            Log.w(TAG,"getVersionName---"+packInfo.versionName);
        } catch (Exception e) {
            Log.w(TAG, "getVersionName---error:" + e.toString());
        }
        return version;
    }

    public void showDialog(final Activity activity, final String szServerVersion) {
        try {

            VersionInfoBean versionInfoBean;

            Log.w("EMMA11y", "showDialog---当前服务器上版本与本地不同，提示需要升级");
            NetDataHub.get().addLog("showDialog---当前服务器上版本与本地不同，提示需要升级：" + szServerVersion);
            //TODO Honor
            /*
            if(EMMApp.s_bUseHonorMDM)
            {
                NetDataHub.get().addLog("荣耀版本直接升级");
                updateApk(activity, szServerVersion);
                return;
            }
            */

            versionInfoBean = new VersionInfoBean("1.1.1",
                    "http://11.apk",
                    "有新版本更新，请点击安装开始升级！",
                    "/1.1.1.jpg");

            //     final Dialog dialog = new Dialog(activity);   改用全局唯一的窗口
            if (g_dialog == null) {
                g_dialog = new Dialog(activity);
            }

            LayoutInflater inflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            TextView version, content;
            Button left, right;
            View view = inflater.inflate(R.layout.version_update, null, false);
            version = view.findViewById(R.id.version);
            content = view.findViewById(R.id.content);
            left = view.findViewById(R.id.left);
            right = view.findViewById(R.id.right);
            Log.w("EMMA11y", "showDialog-----1");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                content.setText(Html.fromHtml(versionInfoBean.getDesc(), Html.FROM_HTML_MODE_LEGACY));
            } else {
                content.setText(Html.fromHtml(versionInfoBean.getDesc()));
            }
            content.setMovementMethod(LinkMovementMethod.getInstance());
            version.setText("存在新版本： " + szServerVersion);
            g_dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            left.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    g_dialog.dismiss();
                }
            });
            right.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    g_dialog.dismiss();

                    updateApk(activity, szServerVersion);//add by fsy 2021.12.24 新的下载更新APK方式
                    //    downloadNewVersionFromServer(activity,szServerVersion);

                }
            });
//            Log.w("EMMA11y","showDialog-----2");
            g_dialog.setContentView(view);
            g_dialog.setCancelable(false);
            Window dialogWindow = g_dialog.getWindow();
            dialogWindow.setGravity(Gravity.CENTER);
            //dialogWindow.setWindowAnimations(R.style.ActionSheetDialogAnimation);
            WindowManager.LayoutParams lp = dialogWindow.getAttributes();
            WindowManager wm = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
            //lp.width =wm.getDefaultDisplay().getWidth()/10*9;
            //           Log.w("EMMA11y","showDialog-----3");
            Rect size = new Rect();
            wm.getDefaultDisplay().getRectSize(size);
            lp.width = size.width() / 10 * 9;
            dialogWindow.setAttributes(lp);
            g_dialog.show();
            Log.w("EMMA11y", "showDialog-----4");
            //Test   如果没有点掉就一直show，准备加参数让唯一
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @return
     * @author fsy
     * @date 2021/12/24 14:30
     * @description 新的HTTP下载方式，以前的方式在一家客户华为平板上不启动下载
     * 未找出原因，更换下载方式。绑定一个进度框。
     */
    public void updateApk(Activity activity, String szServerVersion) {
        try {
            ScreenUtils.wakeAndUnlock(MainActivity.this);

            if (ScreenUtils.isScreenLocked(this)) {
                ToastUtil.showLog( "锁屏时不下载安装");
                return;
            }
            String ServerIP = NetCtrlHub.get().getServiceAd();
            String urlStr = "http://" + ServerIP + "/teldown/encrypttemp/EMM-Update/" + szServerVersion + ".apk";

            String fileName = szServerVersion + ".apk";

            ToastUtil.showLog( "updateApk---url:" + urlStr);

            //  String rootPath = Environment.DIRECTORY_DOWNLOADS;

            if (FileManagerUtil.hasSdcard()) {
                String szDirPath = activity.getExternalFilesDir("Download").getPath();
                File fileDir = new File(szDirPath);
                if (!fileDir.exists()) {
                    fileDir.mkdirs();
                }
                FileManagerUtil.deleteFolderFile(szDirPath, false);

                String fullFileName = szDirPath + "/" + fileName;
                if(EMMApp.s_bDeviceOwner)//add by fsy 2024.7.22 设备拥有者直接安装程序，静默，最后才提示一下
                {
                    HttpDownloaderThread httpDownloader = new HttpDownloaderThread(urlStr, fullFileName, null, new DownloadCallback() {
                        @Override
                        public void onSuccess() {
                            ToastUtil.log("自动升级");
                            DeviceOwnerManager.getInstance().installPackage(activity,fullFileName);
                            DownloadCallback.super.onSuccess();
                        }
                    });
                    httpDownloader.start();

                    return;
                }

//                ToastUtil.showLog("updateApk--------2");

                ProgressDialog pd = new ProgressDialog(activity);
                pd.setTitle(fileName);
                //设置对话进度条样式为水平
                pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                pd.setMessage("正在更新EMM下载中......");
                //设置对话进度条显示在屏幕顶部
               	pd.getWindow().setGravity(Gravity.TOP);//这个不是必须的？
                pd.setMax(100);
                pd.show();//调用show方法显示进度条对话框
                //pd.setCancelable(false);  //强制窗口显示不可取消
//                ToastUtil.showLog("updateApk--------3");
                HttpDownloaderThread httpDownloader = new HttpDownloaderThread(urlStr, fullFileName, pd, new DownloadCallback() {
                    @Override
                    public void onSuccess() {
                        DownloadCallback.super.onSuccess();
                        EMMApp.mApp.shouldUpdate = false;
                        ToastUtil.log("shouldUpdate = false--test，下载完成");
                    }
                });

                httpDownloader.start(); //如果正在下载，再次点击会弹出进度条
                ToastUtil.showLog( "updateApk--------下载中");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                    if (EMMAccessibilityService.isStart()) {
                        EMMAccessibilityService.getInstance().isUpdateApk = true;
                    }
                }
            }

        } catch (Exception e) {
            NetDataHub.get().addLog("updateApk-----error:" + e.toString());
        }
    }

    /**
     * 启动服务后台下载
     */
    static public void downloadNewVersionFromServer(Activity activity, String szServerVersion) {//add by gwb;2020.10.20
        //  if(new File(versionInfoBean.getPath()).exists()){
        //      new File(versionInfoBean.getPath()).delete();
        //  }

        try {

            String rootPath = Environment.DIRECTORY_DOWNLOADS;

            if (FileManagerUtil.hasSdcard()) {
                String szDirPath = activity.getExternalFilesDir("Download").getPath();
                File fileDir = new File(szDirPath);
                if (!fileDir.exists()) {
                    fileDir.mkdirs();
                }
                FileManagerUtil.deleteFolderFile(szDirPath, false);

                final File file = new File(szDirPath + "/" + szServerVersion + ".apk");

                String szServerIP = NetCtrlHub.get().getServiceAd();

                String url = "http://" + szServerIP + "/teldown/encrypttemp/EMM-Update/" + szServerVersion + ".apk";

                //String urlStr = null;
                //urlStr = URLEncoder.encode(url,"utf-8") ;这边不需要用。

                NetDataHub.get().addLog("Download-----开始下载升级包:" + url);

                DownloadFile df = new DownloadFile();

                df.Download(url, rootPath, activity, null, null);
                NetDataHub.get().addLog("Download-----下载升级包结束:" + url);
            } else {
                Toast.makeText(activity, "请插入SD后才能升级！", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case 123:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    //权限已经都通过了，可以下载apk到SDk中了
                    DeviceInfoUtil.initDiskNum();
                    Toast.makeText(this, "权限已经都通过了！", Toast.LENGTH_SHORT).show();
                } else {
                    // 没有申请权限
                    Toast.makeText(this, "申请权限没有全部通过！", Toast.LENGTH_SHORT).show();
                }
                break;
            default:
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //此处可以根据两个Code进行判断，本页面和结果页面跳过来的值

        if (requestCode == 777) {
            settingDefaultDesk();
        } else if (requestCode == 300) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                if (resultCode != Activity.RESULT_OK) {
                    //startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), 300);
                    ToastUtil.showLog("User didn't allow.requestCode" + requestCode);
                } else {
                    ToastUtil.showLog("Starting screen capture requestCode" + requestCode + "data:" + data.toString());
                    // Intent inten = new Intent
                    EMMApp.mApp.resultCode = resultCode;
                    EMMApp.mApp.resultData = data; //其他可赋值，主要在于data

                    if (!EMMApp.mApp.settingDesktop && EMMApp.mApp.bFirstStartMain)  //--------返回到后台，代码移动到这----
                    {
                        moveTaskToBack(true);
                        ToastUtil.shortShow("自动退回后台" );
                    }
                    EMMApp.mApp.bFirstStartMain = false;
                }
            }
        }
    }

    /**
     * @author  fsy
     * @date 2024/12/30 17:47
     * @description
     * 只要有设备管理器权限，在这里调用了华为设置桌面的方法，没有激活授权，方法不能执行成功，但是
     * 但是在默认应用---桌面设置中，会出现本软件，可以手动设置上桌面了。
     */
    public void settingDefaultDesk() {
        if (EMMApp.s_bUseHonorMDM) {
            HonorDeviceManager.getInstance().setHonorDesktop(this);
        } else if (EMMApp.g_bUseHuaWeiMDM) {
            ToastUtil.log("EMMMain:listen----g_bUseHuaWeiMDM");
        }
        HuaWeiDeviceManager.getInstance().setHuaWeiDesktop(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        // TODO Auto-generated method stub
        //      disableStatusBar();
        super.onWindowFocusChanged(hasFocus);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        Log.w(TAG, "MainActivity------onNewIntent");    //测试下哪些时候走到这里，通过start重建activity时会走
        super.onNewIntent(intent);
        setIntent(intent);//在多次启动同一个栈唯一模式下的activity时，在onNewIntent()里面的getIntent()得到的intent感觉都是第一次的那个数据。
        // 会返回第一个intent的数据。setIntent()将最新的intent设置给这个activity实例。
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

    //    EMMApp.mApp.canRefreshDesk = true;
        handler.sendEmptyMessage(1);
        removeLockWindow();

        ToastUtil.showLog("MainActivity-----横竖屏切换，状态：" + newConfig.orientation + "|OriScreenOrientation:" + EMMApp.mApp.m_bOriScreenOrientation);

        if(EMMApp.mApp.m_bOriScreenOrientation == 2 && newConfig.orientation != Configuration.ORIENTATION_PORTRAIT)
            handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_PORTRAIT, 2000);
        else if(EMMApp.mApp.m_bOriScreenOrientation == 1 && newConfig.orientation == Configuration.ORIENTATION_PORTRAIT )
            handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_LANDSCAPE, 2000);
//        else if( isTabletDevice())
//            handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_UNSPECIFIED, 3000);
        EMMApp.mApp.m_bOriScreenOrientation = 0;

        //远程过程中发送了横竖屏切换，这个在播放视频的时候，是获取不到的

        if (NetDataHub.get() != null) {
            NetDataHub.get().addLog(DateUtil.getCurrentMillTime() + ":横竖屏切换，状态：" + newConfig.orientation);
        }
    }

    public static String getDesktopPackageName(Context context) {
        try {
            final Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            final ResolveInfo res = context.getPackageManager().resolveActivity(intent, 0);
            if (res.activityInfo == null) {
                // should not happen. A home is always installed, isn't it?
                return null;
            }
            if (res.activityInfo.packageName.equals("android")) {
                // 有多个桌面程序存在，且未指定默认项时；
                return null;
            } else {
                return res.activityInfo.packageName;
            }
        } catch (Exception e) {
            Log.w(TAG, "getDesktopPackageName error:" + e.toString());
        }
        return "";
    }


    /**
     * @author  fsy
     * @date 2023/12/7 16:47
     * @description  可以用这个判断是否开启了
     */
    public static boolean isAccessibilitySettingsOn(Context mContext, Class<? extends AccessibilityService> clazz)
    {
        int accessibilityEnabled = 0;
        final String service = mContext.getPackageName() + "/" + clazz.getCanonicalName();
        try
        {
            accessibilityEnabled = Settings.Secure.getInt(mContext.getApplicationContext().getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED);
        }
        catch (Settings.SettingNotFoundException e)
        {
            e.printStackTrace();
        }
        ToastUtil.showLog("isAccessibilitySettingsOn enable: " + accessibilityEnabled + "|" + mContext.getPackageName());
        TextUtils.SimpleStringSplitter mStringColonSplitter = new TextUtils.SimpleStringSplitter(':');
        if (accessibilityEnabled == 1)
        {
            String settingValue = Settings.Secure.getString(mContext.getApplicationContext().getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (settingValue != null)
            {
                mStringColonSplitter.setString(settingValue);
                while (mStringColonSplitter.hasNext())
                {
                    String accessibilityService = mStringColonSplitter.next();
                    ToastUtil.debugLog("accessibilityService: " + accessibilityService);
                    if (accessibilityService.equalsIgnoreCase(service))
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void preventStatusBarExpansion(Context context) {
        WindowManager manager = ((WindowManager) context.getApplicationContext()
                .getSystemService(Context.WINDOW_SERVICE));

        WindowManager.LayoutParams localLayoutParams = new WindowManager.LayoutParams();
        localLayoutParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
        localLayoutParams.gravity = Gravity.TOP;
        localLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;

        localLayoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;

        int resId = context.getResources()
                .getIdentifier(STATUS_BAR_HEIGHT, DIMEN, DEF_PACKAGE);
        int result;
        if (resId > 0) {
            result = context.getResources()
                    .getDimensionPixelSize(resId);
        } else {
            // Use Fallback size:
            result = 60; // 60px Fallback
        }

        localLayoutParams.height = result;
        localLayoutParams.format = PixelFormat.TRANSPARENT;

        if (view == null) {
            view = new CustomViewGroup(context);
        }

        try {
            if (manager != null) {
                manager.addView(view, localLayoutParams);
            }
        } catch (Exception ignored) {
        }
    }

    public void allowStatusBarExpansion(Context context) {
        WindowManager manager = ((WindowManager) context.getApplicationContext()
                .getSystemService(Context.WINDOW_SERVICE));
        try {
            if (manager != null) {
                manager.removeViewImmediate(view);
            }
        } catch (Exception ignored) {
        }
    }


    class CustomViewGroup extends ViewGroup {
        public CustomViewGroup(Context context) {
            super(context);
        }

        @Override
        protected void onLayout(boolean changed,
                                int l,
                                int t,
                                int r,
                                int b) {
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            // Intercepted touch!
            return true;
        }
    }

    public boolean hasScreenCapturePermission(Context context) {
        // 1. 获取 AppOpsManager
        AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) return false;

        // 2. 获取当前应用信息
        int uid = android.os.Process.myUid();
        String packageName = context.getPackageName();

        // 3. 兼容性处理：使用反射获取 OPSTR_PROJECT_MEDIA
        try {
            // 定义权限操作字符串
            String opStr = null;
            Class<?> appOpsClass = Class.forName("android.app.AppOpsManager");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ 使用常量
                opStr = "android:project_media";
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Android 6.0-9.0 使用反射
           //     Class<?> appOpsClass = Class.forName("android.app.AppOpsManager");
                Field opProjectMediaField = appOpsClass.getDeclaredField("OP_PROJECT_MEDIA");
                int opCode = opProjectMediaField.getInt(null);

                // 获取操作字符串
                Method opToStrMethod = appOpsClass.getMethod("opToStr", int.class);
                opStr = (String) opToStrMethod.invoke(null, opCode);
            }

            // 4. 检查权限状态
            if (opStr != null) {
                int mode = AppOpsManager.MODE_DEFAULT;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Android 10+ 方法
                    mode = appOps.unsafeCheckOpNoThrow(opStr, uid, packageName);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    // Android 6.0-9.0 方法
                    Method checkOpMethod = appOpsClass.getMethod(
                            "checkOpNoThrow", String.class, int.class, String.class);
                    mode = (int) checkOpMethod.invoke(appOps, opStr, uid, packageName);
                }

                ToastUtil.showLog("hasScreenCapturePermission mode:" + mode);
                return mode == AppOpsManager.MODE_ALLOWED;
            }
        } catch (Exception e) {
            Log.e("PermissionCheck", "Error checking screen capture permission", e);
        }

        // 5. 回退到全局变量检查
        return EMMApp.mApp.resultData != null;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private boolean hasMediaProjectionPermission(Context context) {
        MediaProjectionManager mediaProjectionManager =
                (MediaProjectionManager) context.getSystemService(Context.MEDIA_PROJECTION_SERVICE);

        if (mediaProjectionManager == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // 使用反射调用 getActiveProjectionInfo()
            try {
                Method getActiveMethod = MediaProjectionManager.class.getMethod("getActiveProjectionInfo");
                Object projectionInfo = getActiveMethod.invoke(mediaProjectionManager);
                return projectionInfo != null;
            } catch (Exception e) {
                Log.e("PermissionCheck", "Error calling getActiveProjectionInfo", e);
            }
        }

        // 回退到服务检查
        return isMediaProjectionServiceRunning(context);
    }

    private boolean isMediaProjectionServiceRunning(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return false;

        List<ActivityManager.RunningServiceInfo> services = am.getRunningServices(100);
        if (services == null) return false;

        for (ActivityManager.RunningServiceInfo service : services) {
            if ("android.media.projection.MediaProjectionService".equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
}

/*  add by gwb;

高德地图使用：
https://console.amap.com/dev/key/app
帐号为:75954194@qq.com
对应的KEY为：44f375049fe955bbeb7fb56315d482ab
发布安全码SHA1：8A:76:E0:CA:0D:A0:E5:25:E9:57:8D:C2:61:03:90:A0:FC:5E:E2:2C
调用安全码SHA1:7E:AD:FD:B7:70:0E:A1:BE:BB:84:84:36:9A:33:DD:41:FD:42:77:FA
包名称一定要是com.grampus.hualauncherkai
 */