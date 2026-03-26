package com.grampus.hualauncherkai.Data;

import static com.grampus.hualauncherkai.Data.NetCtrlHub.NACUrl;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.os.UserManager;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Receiver.WifiHub;
import com.grampus.hualauncherkai.TcpSock.FileTranObj;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.deviceManage.HonorDeviceManager;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by Grampus on 2017/5/10.
 */

public class NetDataHub
{
    private static NetDataHub netDataHub;

    public static NetDataHub get()
    {
        return netDataHub;
    }

    Handler handler;
    public static NetDataHub init(Activity context, Handler handler)
    {
        if (netDataHub == null)
        {
            netDataHub = new NetDataHub(context);
            netDataHub.handler = handler;
            netDataHub.readWifiListAndWhiteApp();
        }
        return netDataHub;
    }

    private NetDataHub(Activity context)
    {
        this.context = context;
        whiteApp = new ArrayList<>();
        allLog = new StringBuffer();
        appList = new JSONArray();
        isCtrlWifi = false;
        isCtrlApp = false;
    }

    Activity context;

    StringBuffer allLog;
    String policyChange = "0";
    public boolean bOpenMachineRightNowNoWifiControl = false;//add by gwb;

    /**
     * appList格式
     * SoftName
     * VersionNum
     * InstallDate
     * Publisher
     */
    public JSONArray appList;//为了防止访问空指针可以都new个空值，占用很小
    public JSONArray wifiList;
    public JSONArray sandboxSoftList;

    /**
     * whiteApp单纯的App白名单列表
     * 里面只有白名单App的名字
     */
    public List<String> whiteApp = new ArrayList<>();

    public boolean isUseWifiWhite() {
        return useWifiWhite;
    }

    public void setUseWifiWhite(boolean useWifiWhite) {
        this.useWifiWhite = useWifiWhite;
    }

    public boolean isProtectSetting() {
        return protectSetting;
    }

    public void setProtectSetting(boolean protectSetting) {
        this.protectSetting = protectSetting;
    }

    private boolean useWifiWhite = true;  //add by fsy;2021.11.18
    private boolean protectSetting = true; //默认要禁用设置

    private String customInfo = ""; //add by fsy;2023.7.11 桌面展示的自定义的文字内容
    private String customColor= ""; //add by fsy;2023.11.10 桌面展示的自定义的文字的颜色

    private String customTextSize = "0"; //add by fsy;2023.7.11 桌面展示的自定义的文字内容
    private  boolean showSN = false;
    private  boolean USBAlertON = false;    //add by fsy 2023.8.22 U盘报警日志
    private  boolean SimRecordON = false;    //add by fsy 2025.1.21 Sim卡变动日志

    private  boolean showIP = true;    //add by fsy 2023.8.28 默认要展示ip
    private  boolean showMAC = false;    //add by fsy 2023.8.28 默认要展示mac  mod by fsy 2025.6.30
    private  boolean showUser = true;    //add by fsy 2023.9.4 显示设备用户名，这是管理机可自定义的东西
    private  String userInfo = ""; //add by fsy;2023.9.4 桌面展示的用户信息

    private boolean showFlash = false;
    private boolean showWiFiSet = false;

    private  boolean pwdCheck = false; //add by fsy;2023.12.21 一些快捷启动是否需要验证密码
    private  boolean timerSyncEnable = false; //add by fsy;2024.7.22 设置时间同步
    private  String telSettingsPwd = ""; //add by fsy;2025.1.26 设置移动端取消设置保护密码

    private  String customFieldInfo = ""; //add by fsy;2024.3.26
    private  String wallpaperInfo = ""; //add by fsy;2024.3.28

    private boolean forbitWifi = false;
    private JSONArray appSoftList = new JSONArray();


    public void setSoftWareList(JSONArray appSoftList) {
        if(appSoftList != null)
            this.appSoftList = appSoftList;
    }

    public JSONArray getSoftWareList() {
        return appSoftList;
    }
    public boolean isForbitWifi() {
        return forbitWifi;
    }

    //调用这个方法，只在访问php后调用下，其它时候不调用
    public void setForbitWifi(boolean forbitWifi) {

        //禁用wifi策略下，发现当前是wifi连接中，就不禁用
        EMMApp.mApp.useWifiWork = SystemDataGet.getConnectionType(EMMApp.mApp) == 0;
        if(EMMApp.mApp.useWifiWork)
            this.forbitWifi = false;
        else
            this.forbitWifi = forbitWifi;
    }

    public String getWallpaperInfo() {
        if(wallpaperInfo == null )
            wallpaperInfo = "";
        ToastUtil.log("wallpaperInfo:"+wallpaperInfo);
        return wallpaperInfo;
    }

    public void setWallpaperInfo(String wallpaperInfo) {
        ToastUtil.log("EMMMain wallpaperInfo" + "|" + wallpaperInfo);
        if(this.wallpaperInfo != wallpaperInfo)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.wallpaperInfo = wallpaperInfo;
        }
    }


    public String getCustomFieldInfo() {
        if(customFieldInfo == "" || customFieldInfo == null )
            customFieldInfo = "0";
        ToastUtil.log("customFieldInfo:"+customFieldInfo);
        return customFieldInfo;
    }

    public void setCustomFieldInfo(String customFieldInfo) {
        Log.w("EMMMain", "setCustomTextSize" + "|" + customFieldInfo);
        if(this.customFieldInfo != customFieldInfo)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.customFieldInfo = customFieldInfo;
        }
    }

    public String getTelSettingsPwd() {
        return telSettingsPwd;
    }

    public void setTelSettingsPwd(String telSettingsPwd) {
        this.telSettingsPwd = telSettingsPwd;
    }

    public boolean isTimerSyncEnable() {
        return timerSyncEnable;
    }

    public void setTimerSyncEnable(boolean timerSyncEnable) {
        this.timerSyncEnable = timerSyncEnable;
    }

    public boolean isPwdCheck() {
        return pwdCheck;
    }

    public void setPwdCheck(boolean pwdCheck) {
        this.pwdCheck = pwdCheck;
    }

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        if(this.userInfo != userInfo)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.userInfo = userInfo;
        }
    }

    public boolean isShowUser() {
        return showUser;
    }

    public void setShowUser(boolean showUser) {
        if(this.showUser != showUser) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showUser = showUser;
        }
    }

    public boolean isShowIP() {
        return showIP;
    }

    public void setShowIP(boolean showIP) {
        ToastUtil.log("1231234|setShowIP:"+ this.showIP + "|"+showIP);
        if(this.showIP != showIP) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showIP = showIP;
        }
    }

    public boolean isShowMAC() {
        return showMAC;
    }

    public void setShowMAC(boolean showMAC) {

        ToastUtil.log("1231234|setShowMAC:"+ this.showMAC + "|"+showMAC);
        if(this.showMAC != showMAC) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showMAC = showMAC;
        }
    }

    public boolean isShowFlash() {
        return showFlash;
    }

    public void setShowFlash(boolean showFlash) {
        ToastUtil.log("1231234|setShowFlash:"+ this.showFlash + "|"+showFlash);
        if(this.showFlash != showFlash) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showFlash = showFlash;
        }
    }

    public boolean isShowWiFiSet() {
        return showWiFiSet;
    }

    public void setShowWiFiSet(boolean showWiFiSet) {
        ToastUtil.log("1231234|setShowWiFiSet:"+ this.showWiFiSet + "|"+showWiFiSet);
        if(this.showWiFiSet != showWiFiSet) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showWiFiSet = showWiFiSet;
        }
    }

    public String getCustomTextSize() {
        if(customTextSize.length() < 1)
            customTextSize = "0";
        return customTextSize;
    }

    public void setCustomTextSize(String customTextSize) {
        Log.w("EMMMain", "setCustomTextSize" + "|" + customTextSize);
        if(this.customTextSize != customTextSize)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.customTextSize = customTextSize;
        }
    }
    public String getCustomInfo() {
        return customInfo;
    }

    public void setCustomInfo(String customInfo) {
        //不用每次都在 AppFragment 中设置文字，不同的时候进行一个设置
        if(this.customInfo != customInfo)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.customInfo = customInfo;
        }
    }
    public String getCustomColor() {
        return customColor;
    }

    public void setCustomColor(String customColor) {
        if(this.customColor != customColor)
        {
            EMMApp.mApp.canRefreshDesk = true;
            this.customColor = customColor;
        }
    }

    public boolean isShowSN() {
        return showSN;
    }

    public void setShowSN(boolean showSN) {
        if(this.showSN != showSN) {
            EMMApp.mApp.canRefreshDesk = true;
            this.showSN = showSN;
        }

    }

    public boolean isUSBAlertON() {
        return USBAlertON;
    }

    public void setUSBAlertON(boolean USBAlertON) {
            this.USBAlertON = USBAlertON;
    }

    public boolean isSimRecordON() {
        return SimRecordON;
    }

    public void setSimRecordON(boolean SimRecordON) {
            this.SimRecordON = SimRecordON;
    }

    private String autoStartAppName = ""; //add by fsy;2023.7.4 设置自启动应用

    public String getAutoStartAppName() {
        return autoStartAppName;
    }

    public void setAutoStartAppName(String autoStartAppName) {
        this.autoStartAppName = autoStartAppName;
    }

    //这是可以为空的，要注意
    public JSONArray getShortcutArray() {
        return shortcutArray;
    }

    public void setShortcutArray(JSONArray shortcutArray) {
        this.shortcutArray = shortcutArray;
    }

    private JSONArray shortcutArray = new JSONArray();
    JSONObject hardList;
    public static boolean isCtrlWifi = false;
    public static boolean isCtrlApp = false;

    public static boolean isCtrlMobileNet = false;

    public static boolean isCtrlBlueTooth= false;
    public static boolean isCtrlCamera= false;
    public static boolean isCtrlUSB= false;
    public static String NACAddr = "";

    public static boolean isShowAppStore = true;

    public static boolean m_bUseGpsPos = false;
    public static boolean m_bForbitAP = false;
    public int  g_nEquipID = 0;//add by gwb;2021.9.14

    public static boolean m_ManagerLogon = false;//add by gwb;2020.9.16
    public static boolean isSandBoxOn = false;
    public static boolean isForbitSandBoxCopy = false;
    public static boolean isForbitSandBoxShare = false;

    public void saveWifiListAndWhiteApp()
    {
        Save.fileSave(isCtrlWifi, context, "isCtrlWifi");
        Save.fileSave(isCtrlApp, context, "isCtrlApp");

        Save.fileSave(isCtrlMobileNet, context, "isCtrlMobileNet");
        Save.fileSave(forbitWifi, context, "forbitWifi");

        Save.fileSave(isCtrlBlueTooth, context, "isCtrlBlueTooth");
        Save.fileSave(isCtrlCamera, context, "isCtrlCamera");
        Save.fileSave(isCtrlUSB, context, "isCtrlUSB");
        Save.fileSave(USBAlertON, context, "USBAlertON");//add by fsy;2025.1.21
        Save.fileSave(SimRecordON, context, "SimRecordON");//add by fsy;2025.1.21

        Save.fileSave(NACAddr, context, "NACAddr");

        Save.fileSave(m_bUseGpsPos, context, "isUseGpsPos");//add by gwb;2021.2.20
        Save.fileSave(m_bForbitAP, context, "isForbitAP");//add by gwb;2021.2.20
        Save.fileSave(isShowAppStore, context, "isUseAppStore");//add by gwb;2021.3.25
        Save.fileSave(protectSetting, context, "protectSetting");//add by fsy;2023.3.24
        Save.fileSave(autoStartAppName, context, "autoStartAppName");//add by fsy;2023.7.4
        Save.fileSave(showSN, context, "showSN");//add by fsy;2023.7.11

        Save.fileSave(customInfo, context, "customInfo");//add by fsy;2023.7.11
        Save.fileSave(customColor, context, "customColor");//add by fsy;2023.11.17
        Save.fileSave(customTextSize, context, "customTextSize");//add by fsy;2023.7.12
        Save.fileSave(showIP, context, "showIP");//add by fsy;2023.8.28
        Save.fileSave(showMAC, context, "showMAC");//add by fsy;2023.8.28
        Save.fileSave(showUser, context, "showUser");//add by fsy;2023.9.4
        Save.fileSave(userInfo, context, "userInfo");//add by fsy;2023.9.4
        Save.fileSave(showFlash, context, "showFlash");
        Save.fileSave(showWiFiSet, context, "showWiFiSet");
        Save.fileSave(pwdCheck, context, "pwdCheck");//add by fsy;2023.12.21
        Save.fileSave(timerSyncEnable, context, "timerSyncEnable");//add by fsy;2024.7.30
        Save.fileSave(telSettingsPwd, context, "telSettingsPwd");//add by fsy;2025.1.26
        Save.fileSave(customFieldInfo, context, "customFieldInfo");//add by fsy;2024.3.26
        Save.fileSave(wallpaperInfo, context, "wallpaperInfo");//add by fsy;2024.3.26

        Save.fileSave(EMMApp.mApp.lyACHeightDP , context, "lyACHeightDP");//add by fsy;2023.7.12

        Save.fileSave(isSandBoxOn, context, "isSandBoxOn");
        Save.fileSave(isForbitSandBoxCopy, context, "isForbitSandBoxCopy");
        Save.fileSave(isForbitSandBoxShare, context, "isForbitSandBoxShare");

        if (wifiList != null)
        {
            Save.fileSave(wifiList.toString(), context, "wifiList");
        }
        Save.fileSave(whiteApp, context, "whiteApp");
        Save.fileSave(sandboxSoftList, context, "sandboxSoftList");
    }

    public void readWifiListAndWhiteApp()
    {
        //addLog("版本更新:----2021.2.20-----增加禁用热点.");

        addLog(DateUtil.getCurrentMillTime() + "开机准备读取本地WIFI与App白名单-----begin.");

        boolean bShouldWifiControl = false;
        Object isW = Save.readFile(context, "isCtrlWifi");
        if (isW != null)
        {
            isCtrlWifi = (boolean) isW;
            //addLog("wifi开关读取成功" + isCtrlWifi);
            addLog("WIFI白名单开关读取成功:" + isCtrlWifi);
            bShouldWifiControl = isCtrlWifi;
        }
        else
            bShouldWifiControl = false;

        Object isA = Save.readFile(context, "isCtrlApp");
        if (isA != null)
        {
            isCtrlApp = (boolean) isA;
            addLog("App白名单开关读取成功:" + isCtrlApp);
        }

        Object isM = Save.readFile(context, "isCtrlMobileNet");
        if (isM != null)
        {
            isCtrlMobileNet = (boolean) isM;
            addLog("禁用移动网络:" + isCtrlMobileNet);
        }
        Object ctrlWifiObj = Save.readFile(context, "forbitWifi");
        if (ctrlWifiObj != null)
        {
            forbitWifi = (boolean) ctrlWifiObj;
            addLog("禁用wifi:" + forbitWifi);
        }

        Object isB = Save.readFile(context, "isCtrlBlueTooth");
        if (isB != null)
        {
            isCtrlBlueTooth = (boolean) isB;
            addLog("禁用蓝牙:" + isCtrlBlueTooth);
        }

        Object isC = Save.readFile(context, "isCtrlCamera");
        if (isC != null)
        {
            isCtrlCamera = (boolean) isC;
            addLog("禁用相机:" + isCtrlCamera);
        }

        Object isU = Save.readFile(context, "isCtrlUSB");
        if (isU != null)
        {
            isCtrlUSB = (boolean) isU;
            addLog("禁用USB:" + isCtrlUSB);
        }
        Object USBAlertObj = Save.readFile(context, "USBAlertON");
        if (USBAlertObj != null)
        {
            USBAlertON = (boolean) USBAlertObj;
            addLog("USB插入报警:" + USBAlertON);
        }
        Object simObj = Save.readFile(context, "SimRecordON");
        if (simObj != null)
        {
            SimRecordON = (boolean) simObj;
            addLog("记录sim卡日志:" + SimRecordON);
        }

        Object isForbitAPValue = Save.readFile(context, "isForbitAP");//add by gwb;2021.2.20
        if (isForbitAPValue != null)
        {
            m_bForbitAP = (boolean) isForbitAPValue;
            addLog("禁用热点:" + m_bForbitAP);
        }

        Object isUseAppStoreObj = Save.readFile(context, "isUseAppStore");//add by gwb;2021.2.20
        if (isUseAppStoreObj != null)
        {
            isShowAppStore = (boolean) isUseAppStoreObj;
            addLog("显示应用商店:" + isShowAppStore);
        }

        Object NACAddrObj = Save.readFile(context, "NACAddr");  //add by fsy 2021.12.20
        if (NACAddrObj != null)
        {
            NACAddr = (String) NACAddrObj;
        //    AndroidPolicy.NACAddr0 = NACAddr;
            addLog("设置准入IP:" + NACAddr);
            Log.w("EMMNET", "==设置准入IP = "+NACAddr);
        }
        Object psOBJ = Save.readFile(context, "protectSetting");  //add by fsy 2021.12.20
        if (psOBJ != null)
        {
            protectSetting = (boolean) psOBJ;
            addLog("是否保护设置:" + protectSetting);
        }

        Object aspOBJ = Save.readFile(context, "autoStartAppName");  //add by fsy 2023.7.4
        if (aspOBJ != null)
        {
            autoStartAppName = (String) aspOBJ;
            addLog("自动启动应用:" + autoStartAppName);
        }

        Object showSNOBJ = Save.readFile(context, "showSN");  //add by fsy 2023.7.11
        if (showSNOBJ != null)
        {
            showSN = (boolean) showSNOBJ;
            addLog("展示序列号:" + showSN);
        }

        Object showIPOBJ = Save.readFile(context, "showIP");  //add by fsy 2023.7.11 读配置文件的IP，如果没有，会读取到吗？
        if (showIPOBJ != null)
        {
            showIP = (boolean) showIPOBJ;
            addLog("展示IP:" + showIP);
        }
        Object showMACOBJ = Save.readFile(context, "showMAC");  //add by fsy 2023.7.11 读配置文件的MAC
        if (showMACOBJ != null)
        {
            showMAC = (boolean) showMACOBJ;
            addLog("展示Mac:" + showMAC);
        }

        Object showUserOBJ = Save.readFile(context, "showUser");
        if (showUserOBJ != null)
        {
            showUser = (boolean) showUserOBJ;
            addLog("展示用户信息:" + showUser);
        }

        Object showFlashOBJ = Save.readFile(context, "showFlash");
        if (showFlashOBJ != null)
        {
            showFlash = (boolean) showFlashOBJ;
            addLog("展示手电筒快捷键:" + showFlash);
        }

        Object showWiFiSetOBJ = Save.readFile(context, "showWiFiSet");
        if (showWiFiSetOBJ != null)
        {
            showWiFiSet = (boolean) showWiFiSetOBJ;
            addLog("展示WiFi快捷键:" + showWiFiSet);
        }

        Object userInfoOBJ = Save.readFile(context, "userInfo");
        if (userInfoOBJ != null)
        {
            userInfo = (String) userInfoOBJ;
            addLog("用户信息:" + userInfo);
        }

        Object pwdCheckOBJ = Save.readFile(context, "pwdCheck");
        if (pwdCheckOBJ != null)
        {
            pwdCheck = (boolean) pwdCheckOBJ;
            addLog("设置时间需要密码验证:" + pwdCheck);
        }

        Object timerSyncEnableOBJ = Save.readFile(context, "timerSyncEnable");
        if (timerSyncEnableOBJ != null)
        {
            timerSyncEnable = (boolean) timerSyncEnableOBJ;
            addLog("设置时间同步:" + timerSyncEnable);
        }

        Object telSettingsPwdOBJ = Save.readFile(context, "telSettingsPwd");
        if (telSettingsPwdOBJ != null)
        {
            telSettingsPwd = (String) telSettingsPwdOBJ;
            addLog("已设置移动端设置保护密码");
        }

        Object cusInfoOBJ = Save.readFile(context, "customInfo");
        if (cusInfoOBJ != null)
        {
            customInfo = (String) cusInfoOBJ;
            addLog("自定义展示文字:" + customInfo);
        }

        Object customFieldInfoOBJ = Save.readFile(context, "customFieldInfo");
        if (cusInfoOBJ != null)
        {
            customFieldInfo = (String) customFieldInfoOBJ;
            addLog("自定义展示字段内容:" + customFieldInfo);
        }

        Object wallpaperInfoOBJ = Save.readFile(context, "wallpaperInfo");
        if (cusInfoOBJ != null)
        {
            wallpaperInfo = (String) wallpaperInfoOBJ;
            addLog("设置壁纸信息:" + wallpaperInfo);
        }

        Object cusColorOBJ = Save.readFile(context, "customColor");
        if (cusColorOBJ != null)
        {
            customColor = (String) cusColorOBJ;
            addLog("展示文字颜色:" + customColor);
            if(!TextUtils.isEmpty(customColor))
                EMMApp.mApp.textColor = Color.parseColor(customColor);
        }

        Object ctxSizeOBJ = Save.readFile(context, "customTextSize");  //add by fsy 2023.7.12
        if (ctxSizeOBJ != null)
        {
            customTextSize = (String) ctxSizeOBJ;
            addLog("文字大小:" + customTextSize);
        }

        Object lyACHeightOBJ = Save.readFile(context, "lyACHeightDP");  //add by fsy 2023.7.12 ly_analogClock的dp高度
        if (lyACHeightOBJ != null)
        {
            EMMApp.mApp.lyACHeightDP = (int) lyACHeightOBJ;
            Log.e("EMMMain","netData---Save.readFile lyACHeightDP="+EMMApp.mApp.lyACHeightDP );
        }

		Object watermark_on = Save.readFile(context, "watermark_on");
        if (watermark_on != null)
        {
            WaterMarkData.instance().setWatermarkOn((boolean) watermark_on);
            addLog("屏幕水印开关:" + watermark_on);
        }
        Object watermark_text = Save.readFile(context, "watermark_text");
        if (watermark_text != null)
        {
            WaterMarkData.instance().setWatermarkText((String) watermark_text);
            addLog("水印文字:" + watermark_text);
        }
        Object watermark_style = Save.readFile(context, "watermark_style");
        if (watermark_style != null)
        {
            WaterMarkData.instance().setWatermarkStyle((String) watermark_style);
            addLog("水印格式:" + watermark_style);
        }

        Object isSandBoxOnOBJ = Save.readFile(context, "isSandBoxOn");
        if (isSandBoxOnOBJ != null)
        {
            isSandBoxOn = (boolean) isSandBoxOnOBJ;
            addLog("开启安全域:" + isSandBoxOn);
        }
        Object isForbitSandBoxCopyOBJ = Save.readFile(context, "isForbitSandBoxCopy");
        if (isForbitSandBoxCopyOBJ != null)
        {
            isForbitSandBoxCopy = (boolean) isForbitSandBoxCopyOBJ;
            addLog("禁止安全域粘贴:" + isForbitSandBoxCopy);
        }
        Object isForbitSandBoxShareOBJ = Save.readFile(context, "isForbitSandBoxShare");
        if (isForbitSandBoxShareOBJ != null)
        {
            isForbitSandBoxShare = (boolean) isForbitSandBoxShareOBJ;
            addLog("禁止域外向域内分享:" + isForbitSandBoxShare);
        }

        String wifiListString = (String) Save.readFile(context, "wifiList");
        if (wifiListString != null)
        {
            try
            {
                wifiList = new JSONArray(wifiListString);
                //addLog("本地WIFI白名单读取成功");

                //add by gwb;2020.9.14
                if(wifiListString.length()<1)
                    bShouldWifiControl = false;

                //-------add by gwb;2021.2.8  开机的时候也得控制一下，防止开机改wifi
                if(bShouldWifiControl){
                    //wifi白名单列表
                    if (wifiList != null)
                    {
                        addLog("readWifiListAndWhiteApp---APP刚运行--需要控制wifi.");//过滤开关没有开的时候不进行wifi禁用。
                        setWifiList(wifiList);
                        WifiHub.wifiThink(context);
                    }
                }
                //----------------End.

                for (int i = 0; i < wifiList.length(); i++)
                {
                    JSONObject one = wifiList.getJSONObject(i);
                    addLog(one.getString("Name1") + " " + one.getString("Name2"));
                }
                //---------------------end.
            }
            catch (JSONException e)
            {
                e.printStackTrace();
            }
        }

        if (EMMApp.g_bUseHuaWeiMDM && !bShouldWifiControl ){
            addLog("readWifiListAndWhiteApp----进程首次启动--华为手机不需要控制wifi.");//过滤开关没有开的时候不进行wifi禁用。
            HuaWeiDeviceManager.getInstance().removeWifiList(context);
        }
        if (EMMApp.s_bUseHonorMDM && !bShouldWifiControl){
            addLog("readWifiListAndWhiteApp----进程首次启动--荣耀设备不需要控制wifi.");//过滤开关没有开的时候不进行wifi禁用。
            HonorDeviceManager.getInstance().removeWifiList(context);
        }
        //-------------------end.

        whiteApp = (List<String>) Save.readFile(context, "whiteApp", allLog);
        if (whiteApp == null)
        {
            addLog("本地读取App白名单失败");
        }
        else
        {
            System.out.println(whiteApp);

            StringBuffer sb = new StringBuffer();
            for (String one : whiteApp)
            {
                sb.append(one + "\n");
            }
            addLog("本地读取App白名单列表:\n" + whiteApp.size() + "项\n" + sb.toString());
        }

        String sandboxSoftListString = (String) Save.readFile(context, "sandboxSoftList");
        if (sandboxSoftListString != null) {
            try {
                sandboxSoftList = new JSONArray(sandboxSoftListString);
                if (isSandBoxOn) {
                    if (sandboxSoftList != null) {
                        addLog("readWifiListAndWhiteApp---APP刚运行--获取sandbox应用列表");
                        setWifiList(wifiList);
                        WifiHub.wifiThink(context);
                    }
                }
                for (int i = 0; i < sandboxSoftList.length(); i++) {
                    JSONObject one = sandboxSoftList.getJSONObject(i);
                    addLog(one.getString("Name1") + " " + one.getString("Name2"));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 2020.04.26 未来修改
     * 重置所有管控的方法
     * 返回值为0，1
     * 0为正常重置
     * 1为重置本地文件时发生错误
     *
     * @param activity
     * @return
     */
    public int resetAllConfig(Activity activity)
    {
        try
        {
            Save.fileSave(false, context, "isCtrlWifi");
            Save.fileSave(false, context, "isCtrlApp");

            Save.fileSave(false, context, "isCtrlMobileNet");
            Save.fileSave(false, context, "forbitWifi");
            Save.fileSave(false, context, "isCtrlBlueTooth");
            Save.fileSave(false, context, "isCtrlCamera");
            Save.fileSave(false, context, "isCtrlUSB");
            Save.fileSave(false, context, "isForbitAP");

            Save.fileSave("", context, "NACAddr");
            Save.fileSave("1", context, "service_ad");

            isCtrlWifi = false;
            isCtrlApp = false;
            isCtrlMobileNet = false;
            forbitWifi = false;
            isCtrlBlueTooth = false;
            isCtrlCamera = false;
            isCtrlUSB = false;
            NACAddr = "";
            m_bUseGpsPos = false;
            m_bForbitAP = false;

            NetCtrlHub.get().setServiceAd("");
            NetCtrlHub.bHaveGetPolicy = false;
        }
        catch (Exception e)
        {
            return 1;
        }
        return 0;
    }

    public boolean isCtrlApp()
    {
        return isCtrlApp;
    }

    public void setCtrlApp(boolean ctrlApp)
    {
        isCtrlApp = ctrlApp;
    }

    public String getPolicyChange()
    {
        return policyChange;
    }

    public void setPolicyChange(String policyChange)
    {
        this.policyChange = policyChange;
    }

    public boolean isCtrlWifi()
    {
        return isCtrlWifi;
    }

    public void setCtrlWifi(boolean ctrlWifi)
    {
        isCtrlWifi = ctrlWifi;
    }

    public void setCtrlMobileNet(boolean ctrlMobileNet)
    {
        isCtrlMobileNet = ctrlMobileNet;
    }

    public void setCtrlBlueTooth(boolean ctrlBlueTooth)
    {
        isCtrlBlueTooth = ctrlBlueTooth;
    }

    public void setCtrlCamera(boolean ctrlCamera)
    {
        isCtrlCamera = ctrlCamera;
    }
    public void setUseGpsPos(boolean bUseGpsPos)
    {
        m_bUseGpsPos = bUseGpsPos;
    }
    public void setForbidAP(boolean bForbitAP)
    {
        m_bForbitAP = bForbitAP;
    }

    public void setCtrlUSB(boolean ctrlUSB)
    {
        isCtrlUSB = ctrlUSB;
    }

    public void setNACAddr(String addr)
    {
        NACAddr = addr;
    }

    private static String optNonNullString(JSONObject jsonObject, String key) {
        if (jsonObject == null) return "";
        String value = jsonObject.optString(key, "");
        if (value == null || "null".equalsIgnoreCase(value)) return "";
        return value;
    }

    /**
     * 兼容 C++ server 下发的配置 JSON（TCP）与 PHP 拉取（HTTP）
     * 统一处理服务器下发/拉取的 getConfiglist JSON 数据。
     * JSON 结构：[{ "Name": "...", "Value": "..." }, ...]
     */
   // public boolean applyConfigList(JSONArray jsonArray) {
    public boolean applyConfigListFromJson(String json) {

        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return false;
        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(json);
            if (jsonArray == null)
                return false;

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.optJSONObject(i);
                if (jsonObject == null) continue;

                String name = optNonNullString(jsonObject, "Name").toLowerCase();
                String value = optNonNullString(jsonObject, "Value");
                boolean isTrue = !"0".equals(value);

                switch (name) {
                    case "wififilteron":
                        setCtrlWifi(isTrue);
                        break;
                    case "appfilteron":
                        setCtrlApp(isTrue);
                        break;
                    case "forbitbluetooth":
                        setCtrlBlueTooth(isTrue);
                        break;
                    case "forbitusbon":
                        setCtrlUSB(isTrue);
                        break;
                    case "forbitcamon":
                        setCtrlCamera(isTrue);
                        break;
                    case "usegpspos":
                        setUseGpsPos(isTrue);
                        break;
                    case "useappstore":
                        isShowAppStore = isTrue;
                        break;
                    case "forbitap":
                        setForbidAP(isTrue);
                        break;
                    case "zripset":
                        setNACAddr(value);
                        break;
                    case "settingprotectoff":
                        setProtectSetting(!isTrue);
                        break;
                    case "autostartapp":
                        setAutoStartAppName(value);
                        break;
                    case "showsnon":
                        setShowSN(isTrue);
                        break;
                    case "custominfo":
                        setCustomInfo(value);
                        break;
                    case "customcolor":
                        setCustomColor(value);
                        break;
                    case "customtextsize":
                        setCustomTextSize(value);
                        break;
                    case "usbalerton":
                        setUSBAlertON(isTrue);
                        break;
                    case "simrecordon":
                        setSimRecordON(isTrue);
                        break;
                    case "showipon":
                        setShowIP(isTrue);
                        break;
                    case "showmacon":
                        setShowMAC(isTrue);
                        break;
                    case "showuseron":
                        setShowUser(isTrue);
                        break;
                    case "showflashon":
                        setShowFlash(isTrue);
                        break;
                    case "showwifiseton":
                        setShowWiFiSet(isTrue);
                        break;
                    case "userinfo":
                        setUserInfo(value);
                        break;
                    case "pwdcheckon":
                        setPwdCheck(isTrue);
                        break;
                    case "timer_sync_enable":
                        setTimerSyncEnable(isTrue);
                        break;
                    case "tel_custom_field":
                        setCustomFieldInfo(value);
                        break;
                    case "forbitmobilenet":
                        setCtrlMobileNet(isTrue);
                        break;
                    case "forbitwifi":
                        setForbitWifi(isTrue);
                        break;
                    case "tel_settings_pwd":
                        setTelSettingsPwd(value);
                        break;
                    case "watermark_on":
                        WaterMarkData.instance().setWatermarkOn(isTrue);
                        break;
                    case "watermark_text":
                        WaterMarkData.instance().setWatermarkText(value);
                        break;
                    case "watermark_style":
                        WaterMarkData.instance().setWatermarkStyle(value);
                        break;
                    case "sandboxon":
                        isSandBoxOn = isTrue;
                        break;
                    case "sandboxcopyon":
                        isForbitSandBoxCopy = isTrue;
                        break;
                    case "sandboxshareon":
                        isForbitSandBoxShare = isTrue;
                        break;
                }
            }
            return true;
        } catch (Exception e) {
            ToastUtil.errlog("applyConfigList error:" + e);
            return false;
        }
    }


    FileTranObj fileObj = new FileTranObj();
    public void addLog(String data)
    {
        if (allLog != null)
        {
            data = data + "\n";
            allLog.append(data);
            if(EMMApp.mApp.canWriteLog)
                fileObj.writeData(data.getBytes(Charset.forName("UTF-8")), FileExplorer.getLogPath());
            Tell.log("addLog---" + data);
        }
    }

    public void saveLog(String logPath)
    {
        if (allLog != null)
        {
            fileObj.writeData(allLog.toString().getBytes(Charset.forName("UTF-8")), logPath);
            Tell.log("addLog---" + allLog);
        }
    }
    public void saveLog()
    {
        saveLog( FileExplorer.getLogPath());
    }

    static FileTranObj sfileObj = new FileTranObj();
    public static void addLog1(String data)
    {

        if(EMMApp.mApp.debugMode) {
            ToastUtil.showLog(data);
            data = data + "\n";
            sfileObj.writeData(data.getBytes(Charset.forName("UTF-8")), FileExplorer.getLogPath());
        }
 //       ToastUtil.log("EMMA11y:" + data);
        if(EMMApp.mApp.canSendLog)
        {
            data = "\n"+data;
            try {
                ToastUtil.errlog("EMMA11y" + data);
                NetCtrlHub.get().getLogonSock().SendTelLogToServ(data);
//                NetDataHub.get().addLog(data);
            }catch(Exception e)
            {
                ToastUtil.errlog("EMMA11y addLog1 e:"+e.toString());

            }
        }

    }

    public void deleteAllLog()//add by gwb;2020.10.12
    {
        allLog.setLength(0);
    }

    void addAllLog()
    {
        Calendar calendar = Calendar.getInstance();
        allLog.append("------【" + calendar.get(Calendar.YEAR) + "/" + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.DAY_OF_MONTH) + " " + calendar.get(Calendar.HOUR_OF_DAY) + ":" + calendar.get(Calendar.MINUTE) + ":" + calendar.get(Calendar.SECOND) + "】---------");

        if (policyChange.equals("1"))
        {
            allLog.append("\n\n\n 策略发生变化了--------policyChange=1");
            allLog.append("\n是否进行wifi白名单监控:").append(isCtrlWifi);
            allLog.append("\n是否进行APP白名单监控:").append(isCtrlApp);
            allLog.append("\n白名单APP：");

            for (String one : whiteApp)
            {
                allLog.append("\n").append(one);
            }
            allLog.append("\n白名单WIFI:");
            for (int i = 0; i < wifiList.length(); i++)
            {
                try
                {
                    JSONObject one = wifiList.getJSONObject(i);
                    allLog.append("\n").append(one.getString("Name1")).append(" ").append(one.getString("Name2"));
                }
                catch (JSONException e)
                {
                    allLog.append("\n获取WIFI白名单日志失败");
                }
            }

        }
        else if (policyChange.equals("0"))
        {
            allLog.append("\n policyChange=0");
            allLog.append("\n是否进行wifi白名单监控:").append(isCtrlWifi);
            allLog.append("\n是否进行APP白名单监控:").append(isCtrlApp);
        }
        allLog.append("\nMac:").append(EMMApp.mApp.macAddr)
                .append("\nDiskNum:").append(EMMApp.mApp.diskNum)
                .append("\nZR-URL:").append(NACUrl)
                .append("\n显示GPS位置信息:").append(m_bUseGpsPos)
                .append("\n禁用热点:").append(m_bForbitAP)
                .append("\n显示应用商店:").append(isShowAppStore)
                .append("\n  \n  ");

        /*
        if (allLog.length() > 10000)
        {
            allLog = allLog.delete(0, allLog.length() - 1000);
        }*/
        if (allLog.length() > 20000)
        {
            allLog = allLog.delete(0, allLog.length() - 9000);
        }


    }

    public String getAllLog()
    {
        if (allLog.length() > 10000)//modify by gwb;2020.9.14
        {
            allLog = allLog.delete(0, allLog.length() - 9000);
        }
        return allLog.toString();
    }

    //mod by fsy    2023/2/20 14:49
    public void setWifiList(JSONArray wifiList) {
        //-----add by gwb;2020.10.7   华为手机添加wifi白名单
        if (EMMApp.g_bUseHuaWeiMDM){
            if(!isCtrlWifi)
                HuaWeiDeviceManager.getInstance().removeWifiList(context);
            else
                HuaWeiDeviceManager.getInstance().setHuaWeiWifiControl(context,wifiList);
        }

        if(EMMApp.s_bUseHonorMDM) {
            if(!isCtrlWifi)
                HonorDeviceManager.getInstance().removeWifiList(context);
            else
                HonorDeviceManager.getInstance().setHonorWifiControl(context,wifiList);
        }

        this.wifiList = wifiList;
        //saveWifiListAndWhiteApp();
    }

    public boolean isInWifiList(String ssid, String mac, Context context)
    {
     //   NetDataHub.get().addLog("isInWifiList---wifi白名单比对:");

        if (wifiList == null || wifiList.length() == 0)
        {
            Tell.log("isInWifiList---wifi白名单：白名单是空 所以直接通过");
            return true;
        }

        ssid = ssid.replace("\"", "");

        for (int i = 0; i < wifiList.length(); i++)
        {
            try
            {
                JSONObject o = wifiList.getJSONObject(i);

//                String whitSsid="\""+o.getString("Name1")+"\"";
                String whitSsid = o.getString("Name1");
                String whitMac = null;
                if (o.has("Name2"))
                {
                    whitMac = o.getString("Name2");
                }

                if (whitMac != null && !whitMac.equals(""))
                {

                    if (whitMac.equalsIgnoreCase(mac) && whitSsid.equalsIgnoreCase(ssid))
                    {
                        NetDataHub.get().addLog("当前wifi信息【" + ssid + "】MAC【" + mac + "】\n白名单信息【" + whitSsid + "】MAC【" + whitMac + "】在白名单列表中.");
                        return true;
                    }
                    else
                    {
                        NetDataHub.get().addLog("不是白名单内容 " + whitSsid + "!=" + ssid);
                        NetDataHub.get().addLog("不是白名单内容 " + whitMac + "!=" + mac);
                    }
                }
                else
                {   //mac未设置，就只比较名称
                    if (whitSsid.equalsIgnoreCase(ssid))
                    {
                        NetDataHub.get().addLog("当前wifi信息【" + ssid + "】MAC【" + mac + "】\n白名单信息【" + whitSsid + "】MAC【 "+ whitMac + "】");
                        return true;
                    }
                }
            }
            catch (JSONException e)
            {
                Tell.log("wifi白名单：白名单读取错误，先叫你过去吧");
                NetDataHub.get().addLog("wifi白名单：白名单读取错误 + " + e.toString());
                return true;
            }

        }
        NetDataHub.get().addLog("当前wifi信息【" + ssid + "】【" + mac + "】\n白名单中信息" + wifiList.toString() + "不在白名单中");

        return false;
    }

    public void setWhiteApp(JSONArray array)
    {
        List<String> tmp = new ArrayList<>();
        try
        {
            for (int i = 0; i < array.length(); i++)
            {
                JSONObject jsonObject = array.getJSONObject(i);
                String name = jsonObject.getString("Name1");
                tmp.add(name);
//                Tell.log(name+"载入白名单");
            }
            whiteApp = tmp;
            //saveWifiListAndWhiteApp();
        }
        catch (JSONException e)
        {
            e.printStackTrace();
        }

    }

    public boolean isInWhite(String name)
    {
        /* del by gwb;2020.10.15  这个好像不需要。
        String config = Save.getValue(context, "WIFI_APP_WHITE", "0");
        if ("1".equals(config))
        {
            return true;
        }
         */
        if (!isCtrlApp)
        {
            return true;
        }
        if (whiteApp == null || whiteApp.size() == 0)
        {
            Tell.log("白名单为空 或者isCtrlApp=false 所以直接放行");
            return true;
        }
        for (String one : whiteApp)
        {
            if (name.equalsIgnoreCase(one))
            {
                Tell.log(one + "在白名单中 放行");

                return true;
            }
        }
        //Tell.log(name + "不在白名单中 禁止！");

        return false;
    }


    public void saveWhiteApp()
    {
        Save.fileSave(whiteApp, context, "whiteApp");
    }


    public void setContext(Activity context)
    {
        this.context = context;
    }

    //需要获取的时候调用一次
    /**
     * @author  fsy
     * @date 2025/6/4 13:08
     * @description app列表获取方式和过滤方式调整，上传到服务器的移动端应用库中
     */
    public JSONArray getAppList()
    {
        appList  = new JSONArray(); // 重新创建空数组 就数组无引用很快会自动释放的

        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:SS");
        for (ResolveInfo resolveInfo : apps) {
            try {
                String packageName = resolveInfo.activityInfo.packageName;
                // 获取完整包信息
                PackageInfo pkgInfo = pm.getPackageInfo(packageName, 0);
                // 过滤系统应
                // if ((pkgInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
                JSONObject appJson = new JSONObject();
                // 应用名称
                appJson.put("SoftName", resolveInfo.loadLabel(pm).toString());
                // 版本信息
                appJson.put("VersionNum", pkgInfo.versionName);
            //    appJson.put("VersionCode", pkgInfo.versionCode);
                // 安装/更新时间
                appJson.put("InstallDate", sdf.format(new Date(pkgInfo.firstInstallTime)));
            //    appJson.put("UpdateDate", sdf.format(new Date(pkgInfo.lastUpdateTime)));
                // 包名
                appJson.put("PackageName", packageName);//PackageName

                appList.put(appJson);
            } catch (Exception e) {
                ToastUtil.errlog("获取应用列表失败：" + e.toString());
            }

        }
        return appList;

    }
    public JSONArray getAppListOld()
    {
        appList = new JSONArray();
        PackageManager pckMan = context.getPackageManager();

        List<PackageInfo> packageInfo = pckMan.getInstalledPackages(0);
//        Log.w("EMMMME","Packge数量："+packageInfo.size());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:SS");
        for (PackageInfo pInfo : packageInfo)
        {
            if((pInfo.applicationInfo.flags& ApplicationInfo.FLAG_SYSTEM)==0){//只收录非系统应用
                JSONObject jsonObject = new JSONObject();
                File file = new File(pInfo.applicationInfo.sourceDir);
                long modifiedTime = file.lastModified();
                String formatTime = sdf.format(modifiedTime);
//                Log.d("EMMMME","SoftName："+pInfo.applicationInfo.loadLabel(pckMan).toString()+"|"+formatTime+"|"+pInfo.packageName);
                try
                {
                    jsonObject.put("SoftName", pInfo.applicationInfo.loadLabel(pckMan).toString());
                    jsonObject.put("VersionNum", pInfo.versionName);
                    jsonObject.put("InstallDate", formatTime);
                    jsonObject.put("Publisher", pInfo.packageName);
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
                appList.put(jsonObject);
            }
        }
        ToastUtil.log("softlist:"+appList);
//        Log.w("EMMMME","appList："+appList.length());
        addLog("上传非系统应用数:" + appList.length());
        return appList;
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    public JSONObject getHardList()
    {
        SystemDataGet systemDataGet = new SystemDataGet();
        hardList = systemDataGet.get(context);
        ToastUtil.log("hardList:"+hardList.toString());
        return hardList;
    }
    /**
     * 判断手机是否拥有Root权限。
     *
     * @return 有root权限返回true，否则返回false。
     */
    public boolean isRoot() {
        boolean bool = false;
        try {
            bool = new File("/system/bin/su").exists() || new File("/system/xbin/su").exists();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bool;
    }

}
