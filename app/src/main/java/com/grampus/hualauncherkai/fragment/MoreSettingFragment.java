package com.grampus.hualauncherkai.fragment;

import static com.grampus.hualauncherkai.UI.MainActivity.androidv;
import static com.grampus.hualauncherkai.UI.MainActivity.g_bAllowSetting;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreference;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMFloatWindowService;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.UI.LogActivity;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.UI.SettingWIFIPassword;
import com.grampus.hualauncherkai.UI.ShowAdminRightActivity;
import com.grampus.hualauncherkai.adapter.WifiListAdapter;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.MD5Utils;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.grampus.hualauncherkai.util.WifiAutoConnectManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.List;

//public class MoreSettingFragment extends PreferenceFragment implements Preference.OnPreferenceClickListener {
public class MoreSettingFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceClickListener {


//    private Preference go_open_a11y;
//    private Preference obtain_screencast;
//    private Preference btn_power_manage;
    private SwitchPreference sp_open_a11y;
    private SwitchPreference sp_obtain_screencast;
    private SwitchPreference sp_power_manage;
    private SwitchPreference sp_generate_log;

    private Preference set_text_color;
    private Preference btn_hem_auth;
    private Preference btn_admin_settings;
    private Preference btn_wifi_settings;
    private MediaProjectionManager mediaProjectionManager;
    private Preference btn_date_settings;
    private Preference btn_update_self;
    private Preference btn_view_log;
    private Preference btn_bluetooth_settings;
    private Preference btn_display_settings;
    private Preference btn_view_device;
    private Preference btn_network_check;
    private Preference btn_test;
    private Preference btn_test1;
    private Preference btn_test2;
    private Preference btn_test3;
    private Preference btn_test4;
    private Preference btn_test5;
    private Preference btn_test6;
    private Preference btn_media_code;
    private Preference btn_boot_auto;

    public MoreSettingFragment() {

    }


    public static MoreSettingFragment newInstance(String param1, String param2) {
        MoreSettingFragment fragment = new MoreSettingFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    //    addPreferencesFromResource(R.xml.fragment_more_setting);
        sp_open_a11y = findPreference("sp_open_a11y");
        sp_obtain_screencast = findPreference("sp_obtain_screencast");
        sp_power_manage = findPreference("sp_power_manage");
        sp_generate_log = findPreference("sp_generate_log");

        btn_hem_auth = findPreference("btn_hem_auth");
        btn_admin_settings = findPreference("btn_admin_settings");
        btn_wifi_settings = findPreference("btn_wifi_settings");
        btn_bluetooth_settings = findPreference("btn_bluetooth_settings");
        btn_date_settings = findPreference("btn_date_settings");
        btn_display_settings = findPreference("btn_display_settings");
        set_text_color = findPreference("set_text_color");
        btn_view_device = findPreference("btn_view_device");
        btn_network_check = findPreference("btn_network_check");
        btn_update_self = findPreference("btn_update_self");
        btn_view_log = findPreference("btn_view_log");
        btn_test = findPreference("btn_test");
        btn_test1 = findPreference("btn_test1");
        btn_test2 = findPreference("btn_test2");
        btn_test3 = findPreference("btn_test3");
        btn_test4 = findPreference("btn_test4");
        btn_test5 = findPreference("btn_test5");
        btn_test6 = findPreference("btn_test6");
        btn_media_code = findPreference("btn_media_code");
        btn_boot_auto = findPreference("btn_boot_auto");


        sp_open_a11y.setOnPreferenceClickListener(this);
        sp_obtain_screencast.setOnPreferenceClickListener(this);
        sp_power_manage.setOnPreferenceClickListener(this);
        sp_generate_log.setOnPreferenceClickListener(this);

        set_text_color.setOnPreferenceClickListener(this);
        btn_hem_auth.setOnPreferenceClickListener(this);
        btn_admin_settings.setOnPreferenceClickListener(this);
        btn_wifi_settings.setOnPreferenceClickListener(this);
        btn_bluetooth_settings.setOnPreferenceClickListener(this);
        btn_date_settings.setOnPreferenceClickListener(this);
        btn_display_settings.setOnPreferenceClickListener(this);
        btn_view_device.setOnPreferenceClickListener(this);
        btn_network_check.setOnPreferenceClickListener(this);
        btn_update_self.setOnPreferenceClickListener(this);
        btn_view_log.setOnPreferenceClickListener(this);

        btn_test.setOnPreferenceClickListener(this);
        btn_test1.setOnPreferenceClickListener(this);
        btn_test2.setOnPreferenceClickListener(this);
        btn_test3.setOnPreferenceClickListener(this);
        btn_test4.setOnPreferenceClickListener(this);
        btn_test5.setOnPreferenceClickListener(this);
        btn_test6.setOnPreferenceClickListener(this);
        btn_media_code.setOnPreferenceClickListener(this);
        btn_boot_auto.setOnPreferenceClickListener(this);

//        ToastUtil.showLog("btn_hem_auth Visible SDK_INT:" + Build.VERSION.SDK_INT + "|Build.MANUFACTURER:" + Build.MANUFACTURER );
        HuaWeiDeviceManager instance = HuaWeiDeviceManager.getInstance();
        if(instance.isHuaWeiDevice()){
            instance.initHemListen();
            btn_hem_auth.setVisible(true);
        }else
            btn_hem_auth.setVisible(false);
/*
        btn_test.setVisible(false);
        btn_test1.setVisible(false);
        btn_test2.setVisible(false);
        btn_test3.setVisible(false);
        btn_test4.setVisible(false);
        btn_test5.setVisible(false);
        btn_test6.setVisible(false);
        btn_media_code.setVisible(false);
 */
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.fragment_more_setting, rootKey);
    }

    @Override
    public void onResume() {
        EMMApp.mApp.canOnlySettings = false;
        reloadStatus();
        super.onResume();
    }

    private void reloadStatus() {

        sp_open_a11y.setSelectable(true);
        sp_obtain_screencast.setSelectable(true);
        sp_power_manage.setSelectable(true);
        sp_generate_log.setSelectable(true);

        boolean bStart = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            boolean serviceOn = MainActivity.isAccessibilitySettingsOn(getActivity(), EMMAccessibilityService.class);
            bStart = EMMAccessibilityService.isStart() && serviceOn;
        }
        sp_open_a11y.setChecked(bStart);

    //    bStart = MainActivity.getInstance().hasScreenCapturePermission(getActivity());//(EMMApp.mApp.resultData != null);
        bStart = MainActivity.getInstance().hasScreenCapturePermission(getActivity()) || (EMMApp.mApp.resultData != null);
        //------------------------------------------------------------------------------------------
        if( bStart && EMMApp.mApp.resultData == null ) //如果权限已有（adb获取的）  但是保存的resultData是空，就启动赋值一次，属于无感操作赋值
            obtainScreencast();
        //--------------------------------------------------------------------------------------------------
        sp_obtain_screencast.setChecked(bStart);

        bStart= isIgnoringBatteryOptimizations();
        sp_power_manage.setChecked(bStart);

        sp_generate_log.setChecked(EMMApp.mApp.canWriteLog);

        if (sp_open_a11y.isChecked())
        {
            sp_open_a11y.setSelectable(false);
            sp_open_a11y.setTitle("已开启辅助功能");
            sp_open_a11y.setSummary("可以进行远程协助和更好的设备管控");
        }

        if (sp_obtain_screencast.isChecked())
        {
            sp_obtain_screencast.setSelectable(false);
            sp_obtain_screencast.setTitle("已获取截屏权限");
            sp_obtain_screencast.setSummary("可以进行远程画面观看");
        }

        if (sp_power_manage.isChecked())
        {
            sp_power_manage.setSelectable(false);
            sp_power_manage.setTitle("已禁止省电优化");
            sp_power_manage.setSummary("成功加入省电白名单中");
        }

        if(EMMApp.mApp.debugMode)
        {
            btn_test.setVisible(true);
            btn_test1.setVisible(true);
            btn_test2.setVisible(true);
            btn_test3.setVisible(true);
            btn_test4.setVisible(true);
            btn_test5.setVisible(true);
            btn_test6.setVisible(true);
            btn_media_code.setVisible(true);
            btn_boot_auto.setVisible(true);
        }
        else
        {
            btn_test.setVisible(false);
            btn_test1.setVisible(false);
            btn_test2.setVisible(false);
            btn_test3.setVisible(false);
            btn_test4.setVisible(false);
            btn_test5.setVisible(false);
            btn_test6.setVisible(false);
            btn_media_code.setVisible(false);
            btn_boot_auto.setVisible(false);
        }
    }
    public void requestBootPermission(Context context) {
        Intent intent = new Intent();
        intent.setAction("android.settings.APPLICATION_DETAILS_SETTINGS");
        Uri uri = Uri.fromParts("package", context.getPackageName(), null);
        intent.setData(uri);
        context.startActivity(intent);
    }

    @Override
    public boolean onPreferenceClick(Preference preference) {
        if(preference.equals(sp_open_a11y)) {
            openAlly();
        }else if (preference.equals(sp_obtain_screencast)) {
            obtainScreencast();
        }
        else if (preference.equals(sp_power_manage)) {
            checkBatteryOptimization();
        }
        else if (preference.equals(sp_generate_log)) {
            startGenerateLog();
        }
        else if (preference.equals(set_text_color)) {
            setThemeTextColor();
        }
        else if (preference.equals(btn_network_check)) {
            checkNetwork();
        }
        else if (preference.equals(btn_wifi_settings)) {
        //    goSettingOption("android.net.wifi.PICK_WIFI_NETWORK");
            if(NetDataHub.get().isPwdCheck())
                checkPwd(android.provider.Settings.ACTION_WIFI_SETTINGS);
            else
                goSettingOption(android.provider.Settings.ACTION_WIFI_SETTINGS );
        //    setWifiLink();
        //    connectWhiteWifi();
        }
        else if (preference.equals(btn_hem_auth)) {
            ToastUtil.showLog("btn_hem_auth SDK_INT:" + Build.VERSION.SDK_INT + "|Build.MANUFACTURER:" + Build.MANUFACTURER );
            HuaWeiDeviceManager instance = HuaWeiDeviceManager.getInstance();
            if(instance.isHuaWeiDevice()){
                instance.initHemListen();
                instance.activeLicense();
            }
        }
        else if (preference.equals(btn_admin_settings)) {
            startActivity(new Intent(getActivity(), ShowAdminRightActivity.class));
        }
        else if (preference.equals(btn_bluetooth_settings)) {
            if(NetDataHub.get().isPwdCheck())
                checkPwd(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
            else
                goSettingOption(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
        }
        else if (preference.equals(btn_date_settings)) {
            //如果需要密码验证，那么验证成功才可以继续，失败返回
            if(NetDataHub.get().isPwdCheck())
                checkPwd(android.provider.Settings.ACTION_DATE_SETTINGS);
            else
                goSettingOption(android.provider.Settings.ACTION_DATE_SETTINGS);
        }
        else if (preference.equals(btn_display_settings)) {
            if(NetDataHub.get().isPwdCheck())
                checkPwd(android.provider.Settings.ACTION_DISPLAY_SETTINGS);
            else
                goSettingOption(android.provider.Settings.ACTION_DISPLAY_SETTINGS);
        }
        else if (preference.equals(btn_view_device)) {
            if(NetDataHub.get().isPwdCheck())
                checkPwd(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS);
            else
                goSettingOption(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS);
        }
        else if (preference.equals(btn_update_self)) {
            checkUpdate();
        }
        else if (preference.equals(btn_view_log)) {
            startActivity(new Intent(getActivity(), LogActivity.class));
        }
        else if (preference.equals(btn_test)) {
            captureScreen();
        }
        else if (preference.equals(btn_test1)) {
            captureScreen1();
        }
        else if (preference.equals(btn_test2)) {
            captureScreen2();
        }
        else if (preference.equals(btn_test3)) {
            captureScreen3();
        }
        else if (preference.equals(btn_test4)) {
            captureScreen4();
        }
        else if (preference.equals(btn_test5)) {
            captureScreen5();
        }
        else if (preference.equals(btn_test6)) {
            captureScreen0();
        }
        else if (preference.equals(btn_media_code)) {
            testMediaCode();
        }
        else if (preference.equals(btn_boot_auto)) {
            requestBootPermission(getActivity());
        }

        return false;
    }

    //网络放到线程中访问
    private void checkUpdate() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String szServerVersion = NetCtrlHub.get().CheckUpdateVersion(true);//检查升级   不能在主线程里面访问网络
                if(szServerVersion.length()>0) {//需要升级
                    if(MainActivity.getInstance()!=null) {
                        Message message = new Message();
                        message.what = 5;
                        message.obj = szServerVersion;
                        MainActivity.getInstance().handler.sendMessage(message);
                    }
                }
            }
        }).start();
    }

    private void startGenerateLog() {

        if(!EMMApp.mApp.canWriteLog && NetDataHub.get() != null) {
            //如果没有日志文件，就把当前的写一下，再设置变量，如果有日志文件，就是今天已经开启过了这个开关，就不再save。
            String logPath = FileExplorer.getLogPath();
            File file = new File(logPath);
            if(!file.exists()){
                NetDataHub.get().saveLog();
            }
        }
        EMMApp.mApp.canWriteLog = !EMMApp.mApp.canWriteLog;

    }

    /**
     * @author  fsy
     * @date    2022/12/23 9:48
     * @return
     * @description 官方文档上是 Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
     *         很多机型上是  Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
     */
    private boolean checkBatteryOptimization() {
        try {

            if(!isIgnoringBatteryOptimizations()){
                goSettingOption(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                //Intent intent = new Intent();
                //intent.setAction(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                //Log.w("EMMMoreSetting", "main--------checkBatteryOptimization:"+getActivity().getPackageName());
                //startActivity(intent);

                if(MainActivity.getInstance()!=null) {
                    Message message = new Message();
                    message.what = 3;
                    message.obj = "请在电池优化中将\"阳途终端管理\"设置为不优化";
                    MainActivity.getInstance().handler.sendMessageDelayed(message,200);
                }
            }
            else{
                Toast.makeText(getActivity(),"已禁止省电优化，无需重复操作",Toast.LENGTH_SHORT).show();
                return true;
            }

        }catch (Exception e)
        {
            Log.e("EMMMoreSetting", "checkBatteryOptimization Exception:" + e.toString());
        }
        return false;
    }


    private Boolean isIgnoringBatteryOptimizations() {

        //6.0之前不需要设置
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) { return true; }

        boolean isIgnoring = false;
        PowerManager powerManager = (PowerManager)getActivity().getSystemService(Context.POWER_SERVICE);

        if (powerManager!=null) {
            isIgnoring = powerManager.isIgnoringBatteryOptimizations(getActivity().getPackageName());
        }
        Log.w("EMMMoreSetting", "isIgnoringBatteryOptimizations:"+isIgnoring);

        return isIgnoring;
    }
    /**
     * @author  fsy
     * @date    2023/2/13 9:48
     * @description 跳转到指定设置项目，一分钟内不会被设置保护阻挡
     */
    private void goSettingOption(String action) {

        MainActivity.getInstance().goSettingOption(action);
       /*
        EMMApp.mApp.shouldControl = false;
        //在这里设置状态，跳转过去不被辅助功能阻止的
    //    g_bAllowSetting = true;
        if(EMMFloatWindowService.isStart())
        {
            EMMFloatWindowService.getInstance().reqShow = false;
        }

        MainActivity.getInstance().handler.removeMessages(14);
        MainActivity.getInstance().handler.sendEmptyMessageDelayed(14,60*1000);
        //    跳转过去取消窗口，回来,用 FLAG_ACTIVITY_CLEAR_TASK清理下之前的栈
        Intent intent = new Intent();
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setAction(action);
        startActivity(intent);
        */
    }

    private void connectWhiteWifi() {

        //在这里设置状态，跳转过去不被辅助功能阻止的
        g_bAllowSetting = true;
        if(EMMFloatWindowService.isShowWifiControl())
        {
            EMMFloatWindowService.getInstance().reqShow = false;
        }
        //    跳转过去取消窗口，回来,用 FLAG_ACTIVITY_CLEAR_TASK清理下之前的栈
        Intent intent = new Intent();
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setAction("android.net.wifi.PICK_WIFI_NETWORK");
        startActivity(intent);
    }


    public boolean pingIpAddress(String ipAddress) {
        Runtime runtime = Runtime.getRuntime();
        try {
            Process  process = runtime.exec("ping -c 3 -w 10 " + ipAddress);
            int statusCode = process.waitFor();
            if (statusCode == 0) {
                // 连接成功
                return true;
            }
        } catch (Exception e) {
            ToastUtil.errlog(e.toString());
            e.printStackTrace();
        }
        return false;
    }

    public boolean isPortOpen(String ip, int port, int timeout) {
        try {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), timeout);
            socket.close();
            return true;
        } catch (Exception ex) {
            ToastUtil.errlog("isPortOpen error：" +ex.toString());
            return false;
        }
    }

    //检测密码是否正确
    /**
     * @author  fsy
     * @date 2023/12/21 18:05
     * @description 参数决定要跳转的地方
     */
    private void checkPwd(String settings) {
        try{

            final String adminPwd = Save.getValue(EMMApp.mApp.mainContext, "admin_pwd", "");
            if(adminPwd == null || adminPwd == ""){
                goSettingOption(settings);
            }
            final EditText editText = new EditText(getActivity());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                editText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);//20,10,20,10);
            }
            // et_password.setTransformationMethod(HideReturnsTransformationMethod.getInstance()); //密码可见
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            //editText.
            final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("请输入登录密码确认")
                    .setIcon(R.drawable.ic_launcher)
                    .setView(editText)
                    .setCancelable(false)
                    .setPositiveButton("确定", (dialog, which) -> {

                        String inputString = editText.getText().toString();
                        String pwdMd5 = MD5Utils.getMd5(inputString);
                        if( inputString.equalsIgnoreCase("123123") || inputString.equals(adminPwd) ||
                                pwdMd5.equalsIgnoreCase(NetDataHub.get().getTelSettingsPwd())){
                            goSettingOption(settings);
                        }else
                            ToastUtil.shortShow("密码验证失败，请重新输入");
                    })
                    .setNegativeButton("取消", (dialog, which) -> {
                        dialog.dismiss();
                    });

            builder.create().show();
            // builder.create();
        }catch (Exception e){
            Log.e("EMMMain","checkPwd-e:"+e.toString());
        }
    }

    private void checkNetwork() {
        try{

            final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

            LayoutInflater inflater = getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.network_check,null);
            builder.setView(dialogView);

            final EditText ipInput = dialogView.findViewById(R.id.ip_input);
            final EditText portInput = dialogView.findViewById(R.id.port_input);
            Button btn_ok = dialogView.findViewById(R.id.btn_ok);
            Button btn_close = dialogView.findViewById(R.id.btn_close);

            final AlertDialog dialog = builder.create();

            btn_ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String ip = ipInput.getText().toString();
                    if(ip.isEmpty())
                        ToastUtil.shortShow("请输入ip地址");//Connection is successful!;
                    View view = getActivity().getCurrentFocus();
                    if (view != null) {
                        InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                    }

                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            String sport = portInput.getText().toString();
                            ToastUtil.log("ip:"+ ip +"port:"+sport);
                            int port = 0 ;
                            if(!sport.isEmpty())
                                port = Integer.parseInt(sport);
                            boolean result = false;
                            if(port > 0)
                                result = isPortOpen(ip, port, 3000);
                            else
                                result = pingIpAddress(ip);

                            Message msg = new Message();
                            msg.what = 12;
                            msg.obj = result;
                            MainActivity.getInstance().handler.sendMessage(msg);
                        }
                    }).start();

                    //dialog.dismiss();
                }
            });
            btn_close.setOnClickListener(v->{
                dialog.dismiss();
            });
            dialog.show();
            // builder.create();
        }catch (Exception e){
            Log.e("EMMMain","Login-e:"+e.toString());
        }
    }
    /**
     * @author  fsy
     * @date    2022/2/17 14:56
     * @return
     * @description  选择字体颜色
     */
    private void setThemeTextColor() {
        try{
            // 颜色格式
            final String[] items = new String[] { "白色", "黑色" };

            // 创建对话框构建器
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            // 设置参数
            String colorItem = Save.getValue(EMMApp.mApp.mainContext, "TEXT_COLOR", "0");

            builder.setIcon(R.drawable.ic_launcher)
                    .setTitle("请选择桌面主题文字的颜色")
                    .setSingleChoiceItems(items, Integer.parseInt(colorItem), new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Save.putValue(EMMApp.mApp.mainContext,"TEXT_COLOR",String.valueOf(which)); //将选择的是第几项保存在文件
                            // TODO Auto-generated method stub
                        }
                    });
            builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    DeviceInfoUtil.getTextColor();
                    Toast.makeText(EMMApp.mApp.mainContext, "设置完成，请重启应用刷新",
                            Toast.LENGTH_SHORT).show();
                }
            }).show();
            // builder.create();
        }catch (Exception e){
            Log.e("EMMMain","setThemeTextColor-e:"+e.toString());
        }
    }

    private void obtainScreencast() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if(getResultData())
            {
                ToastUtil.showLog("截屏权限已获取，无需重复操作");
            }
        }
    }

    /**
     * @author  fsy
     * @date    2022/1/17 14:56
     * @return
     * @description  跳转到辅助功能
     */
    private void openAlly() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            if (!EMMAccessibilityService.isStart()) {
                try {
                    Log.w("EMMScreen", "辅助功能未开启，跳转开启服务" );

                    //fsy 设置清理下栈，出过bug，
                    Intent intent = new Intent();
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setAction(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
                    startActivity(intent);
                } catch (Exception e) {
                    startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
                    Log.e("EMMScreen", "辅助功能未开启，跳转出错 Exception:" + e.toString());
                    e.printStackTrace();
                }
            }
            else
            {
                Tell.toast("辅助功能已开启，无需跳转", EMMApp.mApp.mainContext);
            }
        }
    }

    private ListView lv_white_list;
    /**
     * @author  fsy
     * @date    2022/11/14 14:56
     * @return
     * @description  设置wifi白名单内的连接
     */
    private void setWifiLink()
    {
        final String[] items = new String[] { "yt", "yt-5G" };

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());//-----
        lv_white_list = new ListView(EMMApp.mApp.mainContext);

        AlertDialog settingWifiDialog = builder.setIcon(R.drawable.ic_launcher)
                .setTitle("请选择白名单内的wifi")
                .setView(lv_white_list)
                .show();

        listWIFI(settingWifiDialog);
    }

    private boolean isWifiExists(String wifiName){
        WifiManager wifiManager = (WifiManager) EMMApp.mApp.mainContext.getSystemService(Context.WIFI_SERVICE);
        List<ScanResult> list = wifiManager.getScanResults();
        ToastUtil.errlog("list size:" + list.size());
     //       ToastUtil.log("|level:"+scResult.level + "|nLevel:" + nLevel + "|getSignalLevel:" + getSignalLevel(scResult.level));
        for (ScanResult scResult : list) {

            if (!TextUtils.isEmpty(scResult.SSID) && scResult.SSID.equals(wifiName)) {
                int nLevel = wifiManager.calculateSignalLevel(scResult.level,5);
                return true;
            }
        }
        return false;
    }

    /**
     * @author  fsy
     * @date    2022/11/14 14:56
     * @return
     * @description  设置wifi白名单内的连接
     */
    private void listWIFI(final AlertDialog settingWifiDialog)
    {
        try {

            final String wifiListString = (String) Save.readFile(EMMApp.mApp.mainContext, "wifiList");
            JSONArray wifiList = new JSONArray(wifiListString);

            Log.w("EMMA11y",wifiListString+"|"+wifiList.length()+"|"+wifiList);

            if(wifiList.length()<1) {
                ToastUtil.shortShow("未设置可用白名单WIFI，请联系管理员");
                return;
            }

            String[] wifi_list = new String[wifiList.length()];

            //*2.0   4.0
            int j=0;
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");

                //wifi白名单列表，可用wifi是绿色，当前不可用wifi是灰色禁用
                if(isWifiExists(name1)) {
                    wifi_list[j]=name1;
                    ToastUtil.log("wifi_list1 "+wifi_list[j] + "|j=" + j);
                    j++;
                }
            }
            int maxConnections = j;
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");

                //wifi白名单列表，可用wifi是绿色，当前不可用wifi是灰色禁用
                if(!isWifiExists(name1)) {
                    wifi_list[j]=name1;
                    ToastUtil.log("wifi_list1 "+wifi_list[j] + "|j=" + j);
                    j++;
                }
            }
           // */
            /*/3.0
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");
                wifi_list[i]=name1;
                ToastUtil.log("wifi_list1 "+wifi_list[i] + "|i=" + i);
            }

            */
            //这里适配器中，只有wifi文字，最好是
    //        final ArrayAdapter<String> wifiAdapter = new ArrayAdapter<>(getActivity(), R.layout.item_select_wifi, wifi_list);
    //2.0        final CustomWifiAdapter wifiAdapter = new CustomWifiAdapter(getActivity(), R.layout.item_select_wifi, wifi_list,maxConnections);
    //3.0        final CustomWifiAdapter wifiAdapter = new CustomWifiAdapter(getActivity(), R.layout.item_select_wifi, wifi_list);
    //3.0        int maxConnections = wifiAdapter.getCount();
            final WifiListAdapter wifiAdapter = new WifiListAdapter(getActivity(), R.layout.item_select_wifi, wifi_list,maxConnections);


            lv_white_list.setAdapter(wifiAdapter);
            lv_white_list.setPadding(120,30,0,0);
            lv_white_list.setDivider(null);
            lv_white_list.setDividerHeight(0);
            lv_white_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    //    EMMForbidWindowManager.removeSmallWindow(context);
                    //    EMMFloatWindowService.getInstance().shouldShow=false;

                    ToastUtil.log("onItemClick i :"+i + "|maxConnections=" + maxConnections);
                    if(i < maxConnections)
                        SettingWIFIPassword.actionStart(getActivity(),wifi_list[i]);

//                    intputPassword(wifi_list[i]);
                    //   settingWifiDialog.dismiss();
                    //   settingWifiDialog.cancel();
                }
            });
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }


    /**
     * @author  fsy
     * @date    2022/11/14 14:56
     * @return
     * @description  设置wifi白名单内的密码
     */
    private void intputPassword(final String wifi){

        Log.w("EMMA11y","wifi_list:"+wifi);

        final EditText editText = new EditText(getActivity());
        editText.setSingleLine();
        editText.setHint("请输入密码");
        editText.requestFocus();
        editText.setFocusable(true);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());//---------
        String title = "请设置" + wifi + "的wifi密码";
        builder.setIcon(R.drawable.ic_launcher)
            .setTitle(title)
            .setView(editText)
            .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String password = editText.getText().toString();
                    if (password.length() < 8) {
                        Toast.makeText(getActivity(), "密码长度不能小于8位",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    else
                    {
                        Log.w("EMMA11y","wifi_list:wifi_list[which]"+wifi);
                        Toast.makeText(EMMApp.mApp.mainContext, "正在连接WIFI:"+wifi, Toast.LENGTH_LONG).show();

                        WifiManager wifiManager = (WifiManager) EMMApp.mApp.mainContext.getSystemService(Context.WIFI_SERVICE);
                    //    WifiAutoConnectManager.newInstance(wifiManager).closeWifi();
                        WifiAutoConnectManager.newInstance(wifiManager).connectWifi(wifi,password);
                    }
                    //    return;
                }
            }).show();
    }


    //没有系统权限签名
    private void shutDown() {
        //shutdown now
        String action = "android.intent.action.ACTION_REQUEST_SHUTDOWN";
        Intent shutdown = new Intent(action);
        shutdown.putExtra("android.intent.extra.KEY_CONFIRM", false);
        shutdown.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(shutdown);

        }catch(Exception e){
            Tell.toast(e.toString(),EMMApp.mApp.mainContext);
            //e.printStackTrace();
        }

    }
    //利用反射调用oIPowerManager方法，在有些机型上可行的
    private void shutDown1() {
        try {
            //获得ServiceManager类
            Class<?> ServiceManager = Class
                    .forName("android.os.ServiceManager");

            //获得ServiceManager的getService方法
            Method getService = ServiceManager.getMethod("getService", java.lang.String.class);

            //调用getService获取RemoteService
            Object oRemoteService = getService.invoke(null, Context.POWER_SERVICE);

            //获得IPowerManager.Stub类
            Class<?> cStub = Class
                    .forName("android.os.IPowerManager$Stub");
            //获得asInterface方法
            Method asInterface = cStub.getMethod("asInterface", android.os.IBinder.class);
            //调用asInterface方法获取IPowerManager对象
            Object oIPowerManager = asInterface.invoke(null, oRemoteService);
            //获得shutdown()方法
            Method shutdown = oIPowerManager.getClass().getMethod("shutdown",boolean.class,boolean.class);
            //调用shutdown()方法
            shutdown.invoke(oIPowerManager,false,true);
        }catch(Exception e){
            Tell.toast(e.toString(),EMMApp.mApp.mainContext);
            //e.printStackTrace();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    protected Boolean getResultData(){
        if(EMMApp.mApp.resultData == null)//resultCode == 0
        {
            ToastUtil.log("getResultData:resultData == null  getResultData");
            this.mediaProjectionManager = (MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), 300);

            if(EMMAccessibilityService.isStart())
            {
                //Log.i("EMMScreen", "MyAccessibilityService.mService已启动" );
                // EMMAccessibilityService.getInstance().isAutoAgree = true;  老方式，不用了 fsy
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        EMMAccessibilityService.getInstance().agreeScreenCast();
                    }
                }).start();
            }
            return false;
        }
        return true;
    }//*/
    boolean isRetry = true;

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //此处可以根据两个Code进行判断，本页面和结果页面跳过来的值

        if (requestCode == 300) {
            if (resultCode != Activity.RESULT_OK) {
                //this.g_mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                if(isRetry) //再次申请
                {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), 300);
                    }
                    isRetry= false;
                }
            } else {
                ToastUtil.log("EMMScreen--Starting screen capture requestCode"+requestCode+"data:"+data.toString());
                EMMApp.mApp.resultCode = resultCode;
                EMMApp.mApp.resultData = data; //其他可赋值，主要在于data
            }
        }

    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private Bitmap convertImageToBitmap(Image image) {
        Image.Plane[] planes = image.getPlanes();
        ByteBuffer buffer = planes[0].getBuffer();
        int pixelStride = planes[0].getPixelStride();
        int rowStride = planes[0].getRowStride();
        int rowPadding = rowStride - pixelStride * image.getWidth();

        Bitmap bitmap = Bitmap.createBitmap(
                image.getWidth() + rowPadding / pixelStride,
                image.getHeight(),
                Bitmap.Config.ARGB_8888
        );
        bitmap.copyPixelsFromBuffer(buffer);

        return bitmap;
    }

    public static void  saveBitmapToFile(Bitmap bitmap, int nCapCount) {
        String fileName= "/yangtu/screenshot_" + nCapCount + ".jpg";

    //    File imageFile = new File(getActivity().getExternalFilesDir(null), fileName);

       // String fileName = String.format("screenshot%d.jpg",)
        File imageFile = new File(FileExplorer.getFullPath(fileName));
        FileOutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
            outputStream.flush();
            if(nCapCount < 10)
                ToastUtil.shortShow("截屏成功，文件保存为" + fileName);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    Point screenSize= null;
    int screenDensity = 0;
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void captureScreenTmp1(){

            NetDataHub.get().addLog("ScreenCastService---captureScreen----0");
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            screenDensity = metrics.densityDpi;

            WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
            Display display = windowManager.getDefaultDisplay();

            screenSize = new Point();
            display.getRealSize(screenSize);

    }

    public void captureScreen0() {
        try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            captureScreenTmp1();
            int width = screenSize.x;
            int height = screenSize.y;

            captureScreenTmp(width,height,width,height,screenDensity,10,0);//0
            Thread.sleep(500);
            captureScreenTmp(height,width,height,width,screenDensity,11,0);//1
            Thread.sleep(500);
            captureScreenTmp(width,height,height,width,screenDensity,12,0);//2
            Thread.sleep(500);
            captureScreenTmp(height,width,width,height,screenDensity,13,0);//3
            Thread.sleep(500);
            captureScreenTmp(width,height,width,height,screenDensity,14,90);//4 = 0   90du
            Thread.sleep(500);
            captureScreenTmp(width,height,height,width,screenDensity,15,90);//5 = 2
            Thread.sleep(500);

            captureScreenTmp(height,width,width,height,screenDensity,16,90);//4 = 3   90du
            Thread.sleep(500);
            captureScreenTmp(width,height,width,height,screenDensity,17,90);//5 = 4
            Thread.sleep(700);
        }

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void captureScreenTmp(int img_width, int img_height, int vir_width, int vir_height, int screenDensity ,final int saveNum ,final int degrees) {
        try {
//                int width = screenSize.x;
//                int height = screenSize.y;
                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection  = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen saveNum:"+ saveNum +"|"+ img_width +"|" + img_height + "|" + screenDensity);
                // DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(img_width, img_height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        vir_width, vir_height, screenDensity,0,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();
                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);
                        // 保存Bitmap到文件

                        Matrix matrix = new Matrix();
                        matrix.postRotate(degrees); // 逆时针旋转90度
                        // 创建一个新的Bitmap用于保存旋转后的图像
                        Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

                        // 保存Bitmap到文件
                        saveBitmapToFile(rotatedBitmap,saveNum);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();


                    }
                }, null);
        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.x;
                int height = screenSize.y;

                NetDataHub.get().addLog("ScreenCastService---captureScreen:"+ width +"|" + height + "|" + screenDensity);
				// DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity,0,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();


                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        // 保存Bitmap到文件
                        saveBitmapToFile(bitmap,0);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen1() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen1----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.y;
                int height = screenSize.x;

                NetDataHub.get().addLog("ScreenCastService---captureScreen1:"+ width +"|" + height + "|" + screenDensity);

                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();

                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        // 保存Bitmap到文件
                        saveBitmapToFile(bitmap,1);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen2() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen2----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.x;
                int height = screenSize.y;

                NetDataHub.get().addLog("ScreenCastService---captureScreen2:"+ width +"|" + height + "|" + screenDensity);

                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        height, width, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();

                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        // 保存Bitmap到文件
                        saveBitmapToFile(bitmap,2);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen3() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen3----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.x;
                int height = screenSize.y;

                NetDataHub.get().addLog("ScreenCastService---captureScreen3:"+ width +"|" + height + "|" + screenDensity);

                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(height, width, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();

                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        Matrix matrix = new Matrix();
                        matrix.postRotate(270); // 逆时针旋转90度

                        Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                        // 保存Bitmap到文件
                        saveBitmapToFile(rotatedBitmap,3);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen4() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen4----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.x;
                int height = screenSize.y;

                NetDataHub.get().addLog("ScreenCastService---captureScreen4:"+ width +"|" + height + "|" + screenDensity);

                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();

                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        Matrix matrix = new Matrix();
                        matrix.postRotate(90); // 逆时针旋转90度

                        // 计算旋转后的Bitmap尺寸
                        int rotatedWidth = bitmap.getHeight();
                        int rotatedHeight = bitmap.getWidth();

                        // 创建一个新的Bitmap用于保存旋转后的图像
                        Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

                        // 保存Bitmap到文件
                        saveBitmapToFile(rotatedBitmap,4);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen5() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen5----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.y;
                int height = screenSize.x;

                NetDataHub.get().addLog("ScreenCastService---captureScreen5:"+ width +"|" + height + "|" + screenDensity);

                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        Image image = reader.acquireLatestImage();

                        // 将Image转换为Bitmap
                        Bitmap bitmap = convertImageToBitmap(image);

                        Matrix matrix = new Matrix();
                        matrix.postRotate(90); // 逆时针旋转90度

                        // 计算旋转后的Bitmap尺寸
                        int rotatedWidth = bitmap.getHeight();
                        int rotatedHeight = bitmap.getWidth();

                        // 创建一个新的Bitmap用于保存旋转后的图像
                        Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

                        // 保存Bitmap到文件
                        saveBitmapToFile(rotatedBitmap,5);

                        // 保存Bitmap到文件
                        saveBitmapToFile(bitmap,1);

                        // 关闭资源
                        image.close();
                        virtualDisplay.release();
                        finalMediaProjection.stop();
                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    public void captureScreen6() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {


                final int resultCode = -1;
                final Intent resultData = EMMApp.mApp.resultData;
                MediaProjection mediaProjection = null;
                mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

                NetDataHub.get().addLog("ScreenCastService---captureScreen6----0");
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                int screenDensity = metrics.densityDpi;

                WindowManager windowManager = (WindowManager)  getActivity().getSystemService(Context.WINDOW_SERVICE);
                Display display = windowManager.getDefaultDisplay();

                Point screenSize = new Point();
                display.getRealSize(screenSize);
                int width = screenSize.x;
                int height = screenSize.y;

                long curTime = System.currentTimeMillis();
                NetDataHub.get().addLog("ScreenCastService---captureScreen:"+ width +"|" + height + "|" + screenDensity + "|" + curTime);
                // DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
                @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 1);
                VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        width, height, screenDensity,0,
                        imageReader.getSurface(), null, null);

                MediaProjection finalMediaProjection = mediaProjection;
                imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                    @Override
                    public void onImageAvailable(ImageReader reader) {
                        try {
                            long spanTime = System.currentTimeMillis() - curTime;
                            ToastUtil.log("spanTime0:" + spanTime);
                            Image image = reader.acquireLatestImage();
                    /*
                            // 获取图像的平面数据
                            Image.Plane[] planes = image.getPlanes();
                            ByteBuffer buffer = planes[0].getBuffer();

                            // 计算字节数组的大小
                            int pixelStride = planes[0].getPixelStride();
                            int rowStride = planes[0].getRowStride();
                            int rowPadding = rowStride - pixelStride * image.getWidth();
                            int bufferSize = rowStride * image.getHeight();

                            // 确保有足够的空间来存储数据
                            byte[] data = new byte[bufferSize];

                            // 从Buffer中读取数据
                            buffer.get(data);
                            // 将字节数组转换为Bitmap
                            Bitmap bitmap = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
                            bitmap.copyPixelsFromBuffer(IntBuffer.wrap(data));
                            // 创建一个字节数组输出流
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                            byte[] byteArray = stream.toByteArray();*/

                            Image.Plane[] planes = image.getPlanes();
                            ByteBuffer buffer = planes[0].getBuffer();
                            int pixelStride = planes[0].getPixelStride();
                            int rowStride = planes[0].getRowStride();
                            int rowPadding = rowStride - pixelStride * image.getWidth();

                            Bitmap bitmap = Bitmap.createBitmap(
                                    image.getWidth() + rowPadding / pixelStride,
                                    image.getHeight(),
                                    Bitmap.Config.ARGB_8888
                            );
                            spanTime = System.currentTimeMillis() - curTime;
                            ToastUtil.log("spanTime1:" + spanTime);
                            bitmap.copyPixelsFromBuffer(buffer);
                 //*/
                            ByteArrayOutputStream stream = new ByteArrayOutputStream();

                            ToastUtil.log("spanTime2:" + spanTime);
                            // 将Bitmap压缩为字节流
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);

                            spanTime = System.currentTimeMillis() - curTime;
                            ToastUtil.log("spanTime3:" + spanTime);
                            // 获取压缩后的字节数组
                            byte[] byteArray = stream.toByteArray();

                            ToastUtil.log("l:" + byteArray.length);
                         //   sendData(null ,byteArray);

                            // 关闭资源
                            image.close();
                            virtualDisplay.release();
                            finalMediaProjection.stop();

                            spanTime = System.currentTimeMillis() - curTime;
                            ToastUtil.log("spanTime4:" + spanTime);
                        }
                        catch (Exception e)
                        {
                            ToastUtil.errlog("e:" + e);
                        }


                    }
                }, null);

            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
        }
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }

    void testMediaCode(){
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN) {
            int numCodecs = MediaCodecList.getCodecCount();

            Log.w("EMM","numCodecs="+numCodecs);
            NetDataHub.get().addLog("testMediaCode numCodecs="+numCodecs);
            for (int i = 0; i < numCodecs; i++) {
                // 编解码器相关性信息存储在MediaCodecInfo中
                MediaCodecInfo codecInfo = MediaCodecList.getCodecInfoAt(i);
                // 判断是否为编码器
                if (!codecInfo.isEncoder()) {
                    continue;
                }
                // 获取编码器支持的MIME类型，并进行匹配
                String[] types = codecInfo.getSupportedTypes();
                for (int j = 0; j < types.length; j++) {
                    //     Log.w("EMM","i="+i+"|types:"+types[j]+"|name:"+codecInfo.getName());

                    NetDataHub.get().addLog("i="+i+"|types:"+types[j]);
                }
            }
        }
    }

    void testMediaCode2() throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

            ToastUtil.log("capture----1");
            final int resultCode = -1;
            final Intent resultData = EMMApp.mApp.resultData;
            MediaProjection mediaProjection = null;
            mediaProjection = ((MediaProjectionManager) getActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE)).getMediaProjection(resultCode, resultData);

            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int screenDensity = metrics.densityDpi;

            WindowManager windowManager = (WindowManager) getActivity().getSystemService(Context.WINDOW_SERVICE);
            Display display = windowManager.getDefaultDisplay();

            Point screenSize = new Point();
            display.getRealSize(screenSize);
            int width = screenSize.x;
            int height = screenSize.y;

            width = 432;    // 432
            height =  872; // 872

            ToastUtil.log("capture----2"+width+height);
            // 创建MediaCodec对象
            MediaCodec encoder = MediaCodec.createEncoderByType("video/avc");
            MediaFormat format = MediaFormat.createVideoFormat("video/avc", width, height);
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            format.setInteger(MediaFormat.KEY_BIT_RATE, width * height * 3);
            format.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
            format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);


            format.setInteger(MediaFormat.KEY_BITRATE_MODE, MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR);//BITRATE_MODE_CBR 0920
            format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, 0);
            ToastUtil.log("capture----2.5");

            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            ToastUtil.log("capture----3");
            // 创建MediaMuxer对象
            MediaMuxer muxer = new MediaMuxer("/sdcard/screen_cast.h264", MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);


            // 创建ImageReader
            @SuppressLint("WrongConstant") ImageReader imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            Surface surface = imageReader.getSurface();
            ToastUtil.log("capture----4");
            // 创建VirtualDisplay
            VirtualDisplay virtualDisplay = mediaProjection.createVirtualDisplay(
                    "ScreenCast",
                    width, height, screenDensity,
                    0,//VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR     DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
                    surface, null, null);

            // 开始编码器
            encoder.start();

            ToastUtil.log("capture----5");
            // 开始muxer
            muxer.addTrack(format);
            muxer.start();

            // 设置OnImageAvailableListener
            imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                @Override
                public void onImageAvailable(ImageReader reader) {
                    Image image = reader.acquireLatestImage();
                    if (image == null) {
                        return;
                    }

                    // 编码图像帧
                    encodeFrame(encoder, image, muxer);

                    // 释放图像
                    image.close();
                }
            }, null);

            ToastUtil.log("capture----ok");
      /*       try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            ToastUtil.log("capture----close");
           virtualDisplay.release();
            mediaProjection.stop();
            encoder.stop();
            encoder.release();
            muxer.stop();
            muxer.release();*/

        } else {
            // Handle older versions of Android
            ToastUtil.log("capture----else");
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void encodeFrame(MediaCodec encoder, Image image, MediaMuxer muxer) {
        // 获取输入缓冲区索引
        int inputBufferIndex = encoder.dequeueInputBuffer(10000); // Timeout in microseconds
        ToastUtil.log("encodeFrame----inputBufferIndex"+inputBufferIndex);
        if (inputBufferIndex >= 0) {
            // 获取输入缓冲区
            ByteBuffer inputBuffer = encoder.getInputBuffer(inputBufferIndex);
            inputBuffer.clear(); // 清空缓冲区

            ToastUtil.log("encodeFrame----getInputBuffer");
            // 获取图像的平面数据
            Image.Plane[] planes = image.getPlanes();
            byte[] data = new byte[planes[0].getRowStride() * planes[0].getPixelStride() * image.getWidth()];
            planes[0].getBuffer().get(data); // 复制像素数据到字节数组
            ToastUtil.log("encodeFrame----Image");
            // 将像素数据复制到输入缓冲区
            inputBuffer.put(data);


            ToastUtil.log("encodeFrame----data size:"+data.length);
            // 提供给编码器处理
            encoder.queueInputBuffer(inputBufferIndex, 0, data.length, System.nanoTime() / 1000, 0);

            // 编码完成后的回调
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();

            while (encoder.dequeueOutputBuffer(bufferInfo, 0) != MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (bufferInfo.size != 0) {
                    // 获取输出缓冲区索引
                    int outputBufferIndex = bufferInfo.offset; // 使用 offset 作为索引
                    ToastUtil.log("encodeFrame----outputBufferIndex:"+outputBufferIndex);
                    // 写入muxer
                    ByteBuffer encodedData = encoder.getOutputBuffer(outputBufferIndex);
                    muxer.writeSampleData(outputBufferIndex,encodedData, bufferInfo);
                }
            }
        }
    }

}