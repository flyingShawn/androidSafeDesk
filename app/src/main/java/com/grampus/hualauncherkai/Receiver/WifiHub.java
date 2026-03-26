package com.grampus.hualauncherkai.Receiver;

import static android.net.wifi.WifiManager.WIFI_STATE_ENABLED;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMFloatWindowService;
import com.grampus.hualauncherkai.Tools.BootReceiver;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.lang.reflect.Method;
import java.util.List;
//import static com.amap.api.location.APSServiceBase.LOCATION;

/**
 * Created by Grampus on 2017/5/11.
 */


public class WifiHub extends BootReceiver {
    private static final String WIFISSID_UNKNOW = "<unknown ssid>";
    //    private static AlertDialog settingWifiDialog; //add by fsy 2021.11.3 警告框弃用
    public static boolean g_isWhiteWifi = true; //现在是不是不用这个了？
    public static String wifiSsid = "<unknown ssid>";

    private static String CMNET = "cmnet";
    private static String UNINET = "uninet";
    private static String CHINA_TELCOM34 = "China Telecom34";
    private static String ZJDYYY_UNINET = "zjdyyy01.njiot";

    private static String bssid = "";

    /**
     * @author fsy
     * @date 2023/2/27 17:38
     * @description 排除中国移动、中国联通、中国电信    cmnet   uninet   China Telecom34
     * 现在不用，需要的话，自己在管理机上配置
     */
    private static boolean isChineseNet(String ssid) {

        String[] ChineNet = {CMNET, UNINET, CHINA_TELCOM34, ZJDYYY_UNINET, "3gnet", "ims"};

        for (String net : ChineNet) {
            if (net.equalsIgnoreCase(ssid))
            {
                NetDataHub.get().addLog("isChineseNet==ture");
                return true;
            }
        }
        return false;
    }

    public static String getWifiSSID(Context context) {
        /*
         *  先通过 WifiInfo.getSSID() 来获取
         */
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            WifiInfo info = wifiManager.getConnectionInfo();
            String wifiId = info != null ? info.getSSID() : null;
            bssid = info != null ? info.getBSSID() : null;
            String result = wifiId != null ? wifiId.trim() : null;
            if (!StringUtil.isEmpty(result)) {
                //        NetDataHub.get().addLog("WifiHub---getWifiSSID-------1---wifi:"+result );
                // 部分机型上获取的 ssid 可能会带有 引号
                if (result.charAt(0) == '"' && result.charAt(result.length() - 1) == '"') {
                    result = result.substring(1, result.length() - 1);
                }
            }
            // 如果上面通过 WifiInfo.getSSID() 来获取到的是 空或者 <unknown ssid>，则使用 networkInfo.getExtraInfo 获取
            if (StringUtil.isEmpty(result) || WIFISSID_UNKNOW.equalsIgnoreCase(result.trim())) {
                NetDataHub.get().addLog("WifiHub-----方法1获取wifi不成功" );
                NetworkInfo networkInfo = getNetworkInfo(context);
                if (networkInfo.isConnected()) {
                    if (networkInfo.getExtraInfo() != null) {
                        result = networkInfo.getExtraInfo().replace("\"", "");
                        //            NetDataHub.get().addLog("WifiHub---getWifiSSID----2--wifi:[" +result+"]");
                    }
                }
            }
            // 如果获取到的还是 空或者 <unknown ssid>，则遍历 wifi 列表来获取
            if (StringUtil.isEmpty(result) || WIFISSID_UNKNOW.equalsIgnoreCase(result.trim())) {
                NetDataHub.get().addLog("WifiHub-----方法2获取wifi不成功");
                //    NetDataHub.get().addLog("WifiHub---getWifiSSID------3" );
                result = getSSIDByNetworkId(context);
            }
            return result;
        } catch (Exception e) {
            NetDataHub.get().addLog("WifiHub---getWifiSSID error" + e.toString());
        }
        return WIFISSID_UNKNOW;
    }

    public static NetworkInfo getNetworkInfo(Context context) {
        try {
            //    NetDataHub.get().addLog("WifiHub---getNetworkInfo ---1" );
            final ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (null != connectivityManager) {
                return connectivityManager.getActiveNetworkInfo();
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("WifiHub---getNetworkInfo--error" + e.toString());
            e.printStackTrace();
        }
        return null;
    }

    /*  又看了一遍，此处方法和第一种直接获取应该没区别啊，似乎无用。获取不成功也是位置权限没开的原因吧，应该是一样的
     *  遍历wifi列表来获取，wifi没开启应该算了吧？不要开wifi吧？
     */
    private static String getSSIDByNetworkId(Context context) {
        String ssid = WIFISSID_UNKNOW;
        try {
//            NetDataHub.get().addLog("WifiHub---getSSIDByNetworkId------1" );
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            //    wifiManager.setWifiEnabled(true);
            if (wifiManager != null) {

                if (wifiManager.getWifiState() != WIFI_STATE_ENABLED) {
                    NetDataHub.get().addLog("WifiHub  WIFI_STATE_ENABLED  false");
                    wifiManager.setWifiEnabled(true);
                    NetDataHub.get().addLog("WifiHub  enable ");
       //             Thread.sleep(300);    //不要随便sleep
                }

                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                int networkId = wifiInfo.getNetworkId();
                //NetDataHub.get().addLog("WifiHub---getSSIDByNetworkId------wifiInfo.getNetworkId："+networkId );

                @SuppressLint("MissingPermission") List<WifiConfiguration> configuredNetworks = wifiManager.getConfiguredNetworks();
                //   NetDataHub.get().addLog("WifiHub---getConfiguredNetworks---size:"+configuredNetworks.size() );

                if (configuredNetworks.isEmpty()) {
                    NetDataHub.get().addLog("WifiHub---getConfiguredNetworks---获取wifi列表为空 return");
                    return ssid;
                }
                for (WifiConfiguration wifiConfiguration : configuredNetworks) {
                    NetDataHub.get().addLog("WifiHub---wifiConfiguration.SSID-:" + wifiConfiguration.SSID + "id" + wifiConfiguration.networkId);
                    if (wifiConfiguration.networkId == networkId) {
                        ssid = wifiConfiguration.SSID;
                        NetDataHub.get().addLog("WifiHub---wifiConfiguration.SSID-==");
                        break;        //测试注掉
                    }
                }

            }
            return ssid;
        } catch (Exception e) {
            NetDataHub.get().addLog("WifiHub---getSSIDByNetworkId--error:" + e.toString());
        }
        return ssid;
    }


    //app 刚开始运行，需要走这控制wifi  每次onResume需要控制wifi  定时访问服务器后需要走这
    @SuppressLint("HardwareIds")
    public static boolean wifiThink(Context context) {
        try {
            Tell.log("开始执行wifiThink");
            if (EMMApp.g_bUseHuaWeiMDM || EMMApp.s_bUseHonorMDM)
                return false;

            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                if (wifiManager.getWifiState() != WifiManager.WIFI_STATE_ENABLED) {
                    return false;//wifi未开启，不需要管控
                }
            }

            if(NetDataHub.get() == null)
                return false;

            if (NetDataHub.get().bOpenMachineRightNowNoWifiControl == true) {
                NetDataHub.get().addLog("wifiThink------刚开机，此连不上服务器，不进行wifi控制.");
                return false;
            }


            if (NetDataHub.get().isForbitWifi()) {

                NetCtrlHub.get().checkForbitWifi();
                return true;
//                if (wifiManager != null) {
//                    wifiManager.setWifiEnabled(false);
//                    return true;
//                }
            }
            //如果是禁用移动网，可以在这里判断，是移动网，禁止使用，由于没有提供方法去关闭移动网络，所以还要改界面，要求用户关闭移动网，先不弄了
            //有人提再说 NetDataHub.isCtrlMobileNet

            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        //    String mac = wifiInfo.getMacAddress(); // 获取 Wi-Fi 网卡的 MAC 地址

            String ssid = "";
            //-------add by gwb;2020.9.27
            //Build.VERSION.SDK_INT  这个值好像是手机系统的编译SDK值。add by gwb;
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
                ssid = getWifiSSID(context);
/*2023.5.30 无法获取mac
                DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
                ComponentName componentName = new ComponentName(context, DeviceReceiver.class);
                boolean isActive = devicePolicyManager.isAdminActive(componentName);
                NetDataHub.get().addLog("wifiThink------设备管理器isActive:"+isActive);
                if(isActive)
                    devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_CONFIG_WIFI);

                bssid = devicePolicyManager.getWifiMacAddress(componentName) == null ? "" : devicePolicyManager.getWifiMacAddress(componentName);
//*/
                //bssid = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            } else {
                ssid = wifiInfo.getSSID();//发现在安卓9.0下面是得不到wifi ID的。
                bssid = wifiInfo.getBSSID();
            }

            //不是  ConnectivityManager.TYPE_WIFI  ， 不处理
            wifiSsid = ssid;
            if (!ssid.equals("<unknown ssid>")) {
                ToastUtil.log("wifi useful--- ssid:" + ssid+ " " + bssid);

                g_isWhiteWifi = true;  //防止上次检测为非白名单后，管理机关闭了策略。
                //String config = Save.getValue(context, "WIFI_APP_WHITE", "0");
                //if (NetDataHub.get() != null && NetDataHub.get().isCtrlWifi() && "0".equals(config)) {
                if (NetDataHub.get() != null && NetDataHub.get().isCtrlWifi()) {
                    //    NetDataHub.get().addLog("WifiHub------wifiThink----ssid:"+ssid);

                    //if (NetDataHub.get().isInWifiList(wifiInfo.getSSID(), wifiInfo.getBSSID(), context)) {

                    if (NetDataHub.get().isInWifiList(ssid, bssid, context) || EMMApp.mApp.useNoWiFiNet) {//mod by fsy 2023.3.1   || isChineseNet(ssid)
                        //NetDataHub.get().addLog("wifi 在白名单内，不用改变 useWireNet:"+EMMApp.mApp.useWireNet);
                        /*
                        if(settingWifiDialog != null) 警告框暂时不用了  add by fsy 2021.11.4
                        {
                            Log.w("wifihub","settingWifi---Dialog dismiss");
                            settingWifiDialog.dismiss();
                            return false;
                        }
                        */
                        g_isWhiteWifi = true;
                        if (EMMFloatWindowService.isShowWifiControl())
                            EMMFloatWindowService.getInstance().reqShow = false;
                        return false;

                    } else {
                    /*
                        int netId = wifiInfo.getNetworkId();
                        NetDataHub.get().addLog("--------wifiInfo.getNetworkId："+netId );
                        boolean bRet=false;//bRet = wifiManager.disableNetwork(netId);
                        wifiManager.removeNetwork(netId);//add by gwb;2020.9.17
                    */
                        g_isWhiteWifi = false;
                        if (EMMFloatWindowService.isShowWifiControl()) {
                            NetDataHub.get().addLog("EMMFloatWindowService start");//测试1
                            EMMFloatWindowService.getInstance().reqShow = true;
                        } else {
                            if (NetDataHub.get().isUseWifiWhite()) {//非华为  没有wifi禁用
                                new Thread(new Runnable() { // 匿名类的Runnable接口
                                    @Override
                                    public void run() {
                                        Intent intent = new Intent(EMMApp.mApp.mainContext, EMMFloatWindowService.class);
                                        EMMApp.mApp.mainContext.startService(intent);
                                    }
                                }).start();
                            }
                            NetDataHub.get().addLog("EMMFloatWindowService not start");//测试1
                        }

                        //      wifiManager.disconnect();
                        //       Intent intent = new Intent();
                        //       intent.setAction("android.net.wifi.PICK_WIFI_NETWORK");
                        //      context.startActivity(intent);

                        //测试：移除断开"ytsoft"，自动链接 "TP-LINK_3121"
                        //    WifiAutoConnectManager wifiAutoConnectManager =new WifiAutoConnectManager(wifiManager);
                        //    wifiAutoConnectManager.connect("TP-LINK_3121","yangtusoft1",WIFICIPHER_WPA);

/*                        WifiNetworkSpecifier.Builder builder = new WifiNetworkSpecifier.Builder()
                                setSsid(ssid)
                                .setBssid(MacAddress.fromString(bssid))
                                .setWpa2Passphrase(password)
                                .build();
                        ;
                        builder.disconnect();*/

                        NetDataHub.get().addLog("wifiThink------阻止非法wifi!  ssid:[" + ssid + "]  ");

//                    wifiManager.setWifiEnabled(false);
//                    wifiManager.removeNetwork(netId);
//                    wifiManager.saveConfiguration();
//                    Looper.prepare();
//                    Tell.toast("断开非法wifi[" + wifiInfo.getSSID() + "]", context);
//                    Looper.loop();

                        return true;
                    }
                }
            } else {
                if (EMMFloatWindowService.isShowWifiControl())
                    EMMFloatWindowService.getInstance().reqShow = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            Tell.log("wifiThink出错------->" + e.toString());
            NetDataHub.get().addLog("wifiThink------断开非法wifi!异常！！！" + e.toString());
        }
        return false;
    }

    /*  add by fsy 2021.11.3未能解决其他应用上不能弹出的问题， 此处先注掉，不删除。
    private static void SettingWifi(final Context context){
       // Log.d(TAG,"setUpServIp=--------");
        //Intent intent = new Intent(this, ForgetActivity.class);
        //startActivityForResult(intent, 1);

   //     boolean isWifiOk = false;

        Intent mHomeIntent = new Intent(Intent.ACTION_MAIN);
        mHomeIntent.addCategory(Intent.CATEGORY_HOME);
        mHomeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        context.startActivity(mHomeIntent);

        if(settingWifiDialog != null)
        {
            Log.w("wifihub","settingWifi---show");
            settingWifiDialog.show();
            return;
        }

        AlertDialog.Builder builder1=new AlertDialog.Builder(context);
        View view= LayoutInflater.from(context).inflate(R.layout.activity_wifi_setting,null);

   //     edIP= (EditText) view.findViewById(R.id.et1);

        //builder1.setOnCancelListener()
        //tvSetUp = (ImageButton) findViewById(R.id.id_setup_ip);
        Button button= (Button)view.findViewById(R.id.id_btn_next);
        Log.w("wifihub","settingWifi---444444");


        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                switch (id) {
                    case R.id.id_btn_next:
                       {
                           Log.w("wifihub","settingWifi---55555555");
                           Intent intent = new Intent();
                           intent.setAction("android.net.wifi.PICK_WIFI_NETWORK");
                           context.startActivity(intent);
                       }
                        break;
                    default:
                        break;
                }
                //
            }
        });

        //再次弹出
        Log.w("wifihub","settingWifi---55555");


        settingWifiDialog = builder1.setView(view)
                .setTitle("警告")
                .setIcon(R.drawable.ic_launcher)
                .setCancelable(false)
                .show();//setTitle("设置").

        Log.w("wifihub","settingWifi---7777");

    //    settingWifiDialog.dismiss();
     //  settingWifiDialog.cancel();
    }
*/
    /** 警告框方式，暂时不用，改用悬浮框了，先注掉
     * 此方式效果更好，但未解决在其他应用上不能弹出的问题
     * fsy 2021.11.3
     * @param context
     * @return

    public boolean AlertWiFi(Context context,String ssid){
        try {
            if (NetDataHub.get() != null && NetDataHub.get().isCtrlWifi()) {
                Log.w("wifihub", "AlertWiFi---111111");
                //Tell.log("wifi 需要进行wifi操作白名单");
                //if (NetDataHub.get().isInWifiList(wifiInfo.getSSID(), wifiInfo.getBSSID(), context)) {
                if (NetDataHub.get().isInWifiList(ssid, "", context)) {//add by gwb;2020.9.27
                    //Tell.log("wifi 在白名单内，不用改变");
                    NetDataHub.get().addLog("wifiThink-----wifi 在白名单内，不用改变");
                    if (settingWifiDialog != null) {
                        Log.w("wifihub", "settingWifi---Dialog dismiss");
                        settingWifiDialog.dismiss();
                        return false;
                    }

                } else {
                    Log.w("wifihub", "settingWifi---000000");
                    SettingWifi(context);
                    Log.w("wifihub", "settingWifi---11111111");

                    return true;
                }
            }
            Log.w("wifihub", "AlertWiFi---66666");
        }  catch (Exception e) {
            Log.e("wifihub", "AlertWiFi---error"+e.toString());
        }
        return false;
    }
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        //状态断开和连接各一次？
        String action = intent.getAction();

        if (action.equals("android.net.wifi.RSSI_CHANGED")) {

            if (wifiThink(context)) {
                Tell.toast("检测到非法wifi", context);
                // NetDataHub.get().addLog("WifiHub---onReceive-----阻止非法wifi!");
            }

        }
    }

    /**
     * 判断热点是否开启
     *
     * @param context
     * @return
     */
    public static boolean isApOn(Context context) { //add by gwb;2021.2.19
        WifiManager wifimanager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        try {
            Method method = wifimanager.getClass().getDeclaredMethod("isWifiApEnabled");
            method.setAccessible(true);

            return (Boolean) method.invoke(wifimanager);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 关闭WiFi
     *
     * @param context
     */
    public static void closeWifi(Context context) {//add by gwb;2021.2.19
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {//只有小于指定版本的才可以用。

                WifiManager wifimanager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
                if (wifimanager.isWifiEnabled()) {
                    wifimanager.setWifiEnabled(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 关闭WiFi热点
     */
    public static void closeWifiAp(Context context) {
        if (!NetDataHub.m_bForbitAP) {
            NetDataHub.get().addLog("closeWifiAp---m_bForbitAP=false  热点变化不处理！！！");
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {//只有小于指定版本的才可以用。
            //if (true) {//只有小于指定版本的才可以用。
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            if (isApOn(context)) {
                try {
                    NetDataHub.get().addLog("closeWifiAp---开始关闭热点!!!");

                    Method method = wifiManager.getClass().getMethod("getWifiApConfiguration");
                    method.setAccessible(true);
                    WifiConfiguration config = (WifiConfiguration) method.invoke(wifiManager);
                    Method method2 = wifiManager.getClass().getMethod("setWifiApEnabled", WifiConfiguration.class, boolean.class);
                    method2.invoke(wifiManager, config, false);
                } catch (Exception e) {
                    NetDataHub.get().addLog("closeWifiAp---关闭热点异常！！！");
                    e.printStackTrace();
                }
            } else
                NetDataHub.get().addLog("closeWifiAp---热点已关闭!");
        }
    }


}
