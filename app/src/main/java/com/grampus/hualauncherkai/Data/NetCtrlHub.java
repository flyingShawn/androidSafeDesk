package com.grampus.hualauncherkai.Data;

import static com.grampus.hualauncherkai.Data.NetDataHub.NACAddr;
import static com.grampus.hualauncherkai.Data.NetDataHub.isCtrlBlueTooth;
import static com.grampus.hualauncherkai.Data.NetDataHub.isCtrlCamera;
import static com.grampus.hualauncherkai.Data.NetDataHub.isCtrlMobileNet;
import static com.grampus.hualauncherkai.Data.NetDataHub.isCtrlUSB;
import static com.grampus.hualauncherkai.Data.NetDataHub.isCtrlWifi;
import static com.grampus.hualauncherkai.Data.NetDataHub.isForbitSandBoxCopy;
import static com.grampus.hualauncherkai.Data.NetDataHub.isForbitSandBoxShare;
import static com.grampus.hualauncherkai.Data.NetDataHub.isSandBoxOn;
import static com.grampus.hualauncherkai.UI.MainActivity.androidv;
import static com.grampus.hualauncherkai.UI.MainActivity.szVersionNum;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.os.UserManager;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.core.util.Pair;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMFloatWindowService;
import com.grampus.hualauncherkai.Receiver.TimerReceiver;
import com.grampus.hualauncherkai.Receiver.WifiHub;
import com.grampus.hualauncherkai.TcpSock.CLogonSock;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.Tools.HttpRequest;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.amap.AMapLocations;
import com.grampus.hualauncherkai.db.RequestRepository;
import com.grampus.hualauncherkai.db.SimChangeHandler;
import com.grampus.hualauncherkai.deviceManage.DeviceOwnerManager;
import com.grampus.hualauncherkai.deviceManage.HonorDeviceManager;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.interfaces.DownloadCallback;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.FileManagerUtil;
import com.grampus.hualauncherkai.util.HttpDownloaderThread;
import com.grampus.hualauncherkai.util.NotificationUtil;
import com.grampus.hualauncherkai.util.ScreenUtils;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.grampus.hualauncherkai.util.ZipUtils;
import com.grampus.hualauncherkai.util.SandBoxPolicyReflect;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;

/**
 * Created by Grampus on 2017/5/10.
 */


public class NetCtrlHub {

    private static NetCtrlHub netCtrlHub;
    public static NetCtrlHub get() {
        return netCtrlHub;
    }

    private AMapLocations mapLocations = null;

    public String szUploadGPS_Url = "";
    private CLogonSock logonSock = null;
    public boolean bNotCheckWifi = false;

    public CLogonSock getLogonSock() {
        return logonSock;
    }

    public static void init(Activity activity, Handler handler) {
        if (netCtrlHub == null) {
            netCtrlHub = new NetCtrlHub();
            netCtrlHub.activity = activity;
            netCtrlHub.handler = handler;
            netCtrlHub.init();
        }
    }

    Activity activity;
    String serviceAd;
    Handler handler;

    private DevicePolicyManager devicePolicyManager = null;

    private void init() {
        //Save.putValue(activity, "service_ad", "172.31.10.234");
        //Save.putValue(activity, "admin_id", "admin");
        //Save.putValue(activity, "admin_pwd", "admin");//172.31.10.234

//        Save.putValue(activity, "service_ad", "172.18.3.226:16670");
//        Save.putValue(activity, "admin_id", "admin");
//        Save.putValue(activity, "admin_pwd", "Qlyy@1890");//172.31.10.234//

//        Save.putValue(activity, "service_ad", "10.10.3.123:16670");
//        Save.putValue(activity, "admin_id", "admin");
//        Save.putValue(activity, "admin_pwd", "admin");
        serviceAd = Save.getValue(activity, "service_ad", "");
        timerThink();
    }

    public void setServiceAd(String serviceAd) {
        Save.putValue(activity, "service_ad", serviceAd);
        this.serviceAd = serviceAd;
    }

    public String getServiceAd() {
        return serviceAd;
    }

    /**
     * @author  fsy
     * @date 2024/3/28 15:05
     * @description  获取桌面快捷方式
     */
    JSONArray getShortcutList() {
        return getJsonArryFromAction("shortcut");
    }
    JSONArray getWhiteList() {
        return getJsonArryFromAction("whiteapp");
    }
    JSONArray getWifiList() {
        return  getJsonArryFromAction("wifilist");
    }
    JSONArray getSandBoxSoftList() {
        return  getJsonArryFromAction("sandboxSoftlist");
    }

    /**
     * @author fsy
     * @date 2023/3/28 14:30
     * @description 无进度条下载，后台下载
     */
    public void downFileInvisible(Activity activity, String fileName,String fileMd5) {
        try {
        //    ScreenUtils.wakeAndUnlock(EMMApp.mApp);

            if (ScreenUtils.isScreenLocked(EMMApp.mApp)) {
                ToastUtil.log("锁屏时不下载安装");
                return;
            }
            String ServerIP = NetCtrlHub.get().getServiceAd();
            String urlStr = "http://" + ServerIP + "/teldown/encrypttemp/EMM-Wallpaper/" + fileName;
            ToastUtil.log( "downFileInvisible---url:" + urlStr);

            if (FileManagerUtil.hasSdcard()) {
/*
                File fileDir = activity.getExternalFilesDir("wallpaper");
                if(fileDir == null)
                    return;
                if (!fileDir.exists()) {
                    fileDir.mkdirs();
                }
                String szDirPath = fileDir.getPath();// +"/wallpaper";
                */

                String szDirPath = FileExplorer.getInstance().getWallpaperDir();
                ToastUtil.errlog("Wallpaper szDirPath:" +szDirPath);

            //    FileManagerUtil.deleteFolderFile(szDirPath, false);

                String fullFileName = szDirPath + "/" + fileName;
                ToastUtil.showLog("Wallpaper 文件名: " + fileName);

                String info = fileName + "|" + fileMd5;
                HttpDownloaderThread httpDownloader = new HttpDownloaderThread(urlStr, fullFileName, null, new DownloadCallback() {
                    @Override
                    public void onSuccess() {
                        NetDataHub.get().setWallpaperInfo(info);
                        handler.sendEmptyMessage(MainActivity.MSG_SET_DEFAULT_DESKTOP);
                        DownloadCallback.super.onSuccess();
                    }
                });

                httpDownloader.setDownPicInfo(info);
                httpDownloader.start(); //如果正在下载，再次点击会弹出进度条

                ToastUtil.log(  "downFileInvisible--------4");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                    if (EMMAccessibilityService.isStart()) {
                        EMMAccessibilityService.getInstance().isUpdateApk = true;
                    }
                }
            }

        } catch (Exception e) {
            NetDataHub.get().addLog("downFileInvisible-----error:" + e);
        }
    }

    /**
     * @author  fsy
     * @date 2024/3/28 15:05
     * @description  获取桌面背景
     */
    boolean checkBackGroundPic() {
        try {
            String rs = getInfoFromAction("backgroundpic");
            if (StringUtil.isEmpty(rs) || !rs.trim().startsWith("[")) {
                return false;
            }
            ToastUtil.log("EMMMain backgroundpic:" + rs);
            return applyBackgroundPicFromJson(rs);
        } catch (Exception e) {
            ToastUtil.errlog("EMMMain:checkBackGroundPic error:" + e);
            return false;
        }
    }

    public static String NACUrl = "";
    public static boolean bHaveGetPolicy = false;//add by gwb;

    public String getServerApkVersion()//获取服务器上APK版本号  add by gwb;
    {
        String szVersion = "";

        try {
            JSONArray jsonArray = getJsonArryFromAction("getServerApkVersion");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String name = jsonObject.getString("Name");
                if (name.equals("SafeDeskApkVersion")) {
                    if (jsonObject.getString("Value") != null) {
                        szVersion = jsonObject.getString("Value");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return szVersion;
    }


    /**
     * @description  获取服务器策略
     * @return
     */
    public boolean getConfiglist() {
        try
        {
            ToastUtil.showLog(DateUtil.getCurrentMillTime() + ":getconfiglist");
            String rs = getInfoFromAction("getconfiglist");
            ToastUtil.debugLog("EMM getConfiglist:" + rs);
            return NetDataHub.get().applyConfigListFromJson(rs);
        } catch (Exception e) {

            ToastUtil.showLog("getConfiglist error" + e.toString());
            return false;
        }
    }

    // ---------------------- TCP/HTTP 通用“下发 JSON”处理入口 ----------------------
    public void applyWifiListFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return ;
        JSONArray jsonArray = null;
        try {
            jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return ;
            NetDataHub.get().setWifiList(jsonArray);
        } catch (JSONException e) {
            ToastUtil.errlog("applyWifiListAndPersistFromJson error:" + e.toString());
        }
    }

    public void applyWhiteAppFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return ;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return ;
            NetDataHub.get().setWhiteApp(jsonArray);
        } catch (JSONException e) {
            ToastUtil.errlog("applyWhiteAppAndPersistFromJson error:" + e.toString());
        }
    }


    /**
     * @author  fsy
     * @date 2026/3/26 14:48
     * @description  php 和 tcp 通用解析
     */
    public void applyShortcutListFromJson(String content) {
    // Check if content is empty or doesn't start with "[" (indicating not a JSON array)
        if (StringUtil.isEmpty(content) || !content.trim().startsWith("[")) {
            return;
        }
        try {
        // Parse the JSON string into a JSONArray
            JSONArray jsonArray = new JSONArray(content);
        // Set the parsed JSONArray to the NetDataHub's shortcut array
            NetDataHub.get().setShortcutArray(jsonArray);
        } catch (JSONException e) {
        // Log any JSON parsing errors
            ToastUtil.errlog("applyShortcutListFromJson error:" + e.toString());
        }
    }

    /**
     * @author  fsy
     * @date 2026/3/26 14:48
     * @description  php 和 tcp 通用解析
     * 软件中心
     */
    public void applySoftWareList(String json) {

        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return ;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return;

            NetDataHub.get().setSoftWareList(jsonArray);
        } catch (Exception e) {
            ToastUtil.errlog("applySandboxSoftList error:" + e.toString());
        }
    }

    /**
     * @author  fsy
     * @date 2026/3/26 14:48
     * @description  php 和 tcp 通用解析
     */
    public boolean applyBackgroundPicFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return false;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return false;

            JSONObject jsonObject = jsonArray.getJSONObject(0);
            String picName = jsonObject.optString("Name2", "");
            String picMd5 = jsonObject.optString("Name3", "");

            if (picName == null) picName = "";
            if (picMd5 == null) picMd5 = "";

            if (picName.isEmpty()) {
                NetDataHub.get().setWallpaperInfo("");
                return true;
            }

            String info = NetDataHub.get().getWallpaperInfo();
            String[] parts = info.split("\\|");

            String localPicName = "";
            String localPpicMd5 = "";
            if (parts.length == 2) {
                localPicName = parts[0];
                localPpicMd5 = parts[1];
            }

            if (localPicName.equalsIgnoreCase(picName) && localPpicMd5.equalsIgnoreCase(picMd5)) {
                ToastUtil.showLog("EMM壁纸已是最新");
            } else {
                downFileInvisible(activity, picName, picMd5);
            }

            return true;
        } catch (Exception e) {
            ToastUtil.errlog("applyBackgroundPic error:" + e.toString());
            return false;
        }
    }

    /**
     * @author  fsy
     * @date 2026/3/26 14:48
     * @description  php 和 tcp 通用解析
     */
    public void applyServerTime(String servTimer) {
        if (servTimer == null || servTimer.trim().isEmpty())
            return;
        try {

            long ltime = Long.parseLong(servTimer);
            ToastUtil.showLog("syncServTime ltime"+ltime);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && EMMApp.mApp.s_bDeviceOwner) {
                DeviceOwnerManager.getInstance().setSysTime(EMMApp.mApp,ltime);
            }
            else {
                //微秒 ， 1000是 1秒，超过3分钟提醒一下
                long timeSp = ltime - System.currentTimeMillis();
                if( Math.abs(timeSp) > 60*1000 * 3 )
                {
                    String msg = "服务器时间:" + DateUtil.formateMillisToYYYYMMDDHHSS(ltime) + "\n" +
                            "当前时间:" + DateUtil.getCurrentTime() + "\n" + "不一致" ;
                    NotificationUtil.createNotifiction(activity,"服务器时间提示",msg,"EMMA_TIME");

                    Message message = new Message();
                    message.what = 15;
                    message.obj = msg;
                    handler.sendMessage(message);
                }
            }
            ToastUtil.showLog("syncServTime end servTimer:"+servTimer );
        } catch (Exception e) {
            ToastUtil.errlog("applyServerTimeFromJson error:" + e.toString());
        }
    }

    /**
     * @author  fsy
     * @date 2026/3/26 14:48
     * @description  php 和 tcp 通用解析
     */
    public void applyTaskRecvFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return ;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return ;

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                ToastUtil.log("TaskRecv jsonObject:" + jsonObject);
                String taskid = jsonObject.getString("ID");
                String taskGUID = jsonObject.getString("taskGUID");
                String filePath = jsonObject.getString("ziprelativepath");
                String filesize = jsonObject.getString("filesize");
                String isZip = jsonObject.getString("iszip");
                String tipOn = jsonObject.getString("btipon");
                String clienttips = jsonObject.getString("clienttips");

                filePath = filePath.replace("\\", "/");
                boolean bTipOn = "1".equals(tipOn);
                boolean bZip = "1".equals(isZip);
                downloadTask(taskid, taskGUID, filesize, filePath, bZip, bTipOn, clienttips);
            }
        } catch (JSONException e) {
            Tell.log("applyTaskRecvFromJson error:" + e.toString());
        }
    }


    public boolean applyIPMoveFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return false;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return false;

            String szMoveIp = "";
            String szType = "";
            String szMtName = "";
            List<String> ipRangeList = new ArrayList<>();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String name = jsonObject.getString("Name");
                String value = jsonObject.getString("Value");

                if (value == null || "null".equalsIgnoreCase(value)) {
                    value = "";
                }

                switch (name) {
                    case "MoveIp":
                        szMoveIp = value;
                        break;
                    case "Type":
                        szType = value;
                        break;
                    case "MtName":
                        szMtName = value;
                        break;
                    default:
                        if (name.startsWith("IP_RANGE_")) {
                            ipRangeList.add(value);
                        }
                        break;
                }
            }
            return checkIPMove(szMoveIp, szType, szMtName, ipRangeList);

        } catch (JSONException e) {
            ToastUtil.showLog("applyIPMoveFromJson error:" + e.toString());
            return false;
        }
    }

    public void syncServTime() {
        ToastUtil.showLog("syncServTime begin" );
        String servTimer = getInfoFromAction("getservTime");
        applyServerTime(servTimer);
    }

    public void downApkVersion(String szVersion , boolean bShowMsg) {
        try {

            if (szVersion == null || szVersion.length() < 1) {
                if (bShowMsg) {
                    Message message = new Message();
                    message.what = 2;
                    message.obj = "服务器没有升级包!";
                    handler.sendMessage(message);
                }
                return;
            }

            if (szVersion.compareToIgnoreCase(szVersionNum) != 0) {
                if (!bShowMsg) {
                    Message message = new Message();
                    message.what = 4;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                        if (EMMAccessibilityService.isStart()) {
                            message.what = 5;
                        }
                    }
                    EMMApp.mApp.shouldUpdate = true;
                    EMMApp.mApp.servApkVersion = szVersion;
                    message.obj = szVersion;
                    handler.sendMessage(message);
                }
            } else {
                if (bShowMsg) {
                    Message message = new Message();
                    message.what = 2;
                    message.obj = "当前已是最新版本，无需升级！";
                    handler.sendMessage(message);
                }
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("applyApkVersion error:" + e.toString());
        }
    }

    public void applyRunParaFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return;

            SharedPreferences sp = EMMApp.mApp.getSharedPreferences("ytsysconfig", Context.MODE_PRIVATE);
            SharedPreferences.Editor edit = sp.edit();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String setValue = jsonObject.getString("setvalue");
                ToastUtil.log("GetShouldSetRunPara jsonObject:" + jsonObject);
                if (setValue == null)
                    continue;

                String[] parts = setValue.split("#");
                if (parts.length == 2) {
                    String Name = parts[0];
                    String value = parts[1];
                    edit.putString(Name, value);
                }
            }
            edit.commit();
            EMMApp.mApp.getAllPara();
        } catch (JSONException e) {
            ToastUtil.errlog("applyRunParaFromJson error:" + e.toString());
        }
    }

    public void applySandboxListFromJson(String json) {
        if (json == null || json.trim().isEmpty() || !json.trim().startsWith("["))
            return;
        try {
            JSONArray jsonArray = new JSONArray(json);
            if (jsonArray == null || jsonArray.length() < 1)
                return;
            Tell.log("心跳：获取白名单成功");
            NetDataHub.get().sandboxSoftList = jsonArray;

        }catch (Exception e) {
            ToastUtil.errlog("applySandboxListFromJson error:" + e.toString());
        }
    }

    //终端迁移
    private boolean getIPMove() {

        ToastUtil.showLog(DateUtil.getCurrentMillTime() + ":getIPMove");
        String rs = getInfoFromAction("getIPMove");
        return applyIPMoveFromJson(rs);
    }

    public static String getInfoFromAction(String action) {
        try {
            String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s", NetCtrlHub.get().getServiceAd(), action,DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum);
            ToastUtil.debugLog("getInfoFromAction url:" + format);
            String rs = HttpRequest.httpGet(format, null);
            ToastUtil.debugLog("getInfoFromAction rs:" + rs);
            return rs;

        } catch (Exception e) {
            ToastUtil.log("getInfoFromAction error:" + e.toString());
            return "";
        }
    }

    public static JSONArray getJsonArryFromAction(String action) {
        try {
            String rs = getInfoFromAction(action);
            if(StringUtil.isEmpty(rs) || !rs.trim().startsWith("[")) //简单判断下，否则一直打catach报错
                return new JSONArray();
            return new JSONArray(rs);
        } catch (Exception e) {
            ToastUtil.errlog("getJsonArryFromAction error:" + e.toString());
            return new JSONArray();
        }
    }

    public static String getInfoFromAction(String action,String params) {
        try {
            String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s%s",
                    NetCtrlHub.get().getServiceAd(), action,DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum,params);
            String rs = HttpRequest.httpGet(format, null);
            return rs;

        } catch (Exception e) {
            ToastUtil.log("getInfoFromAction error:" + e.toString());
            return "";
        }
    }

    /**
     * @author  fsy
     * @date 2024/7/31 14:27
     * @description 接受任务推送，只有设备拥有者才能自动安装
     */
    public void checkTaskRecv() {
        try {
            String rs = getInfoFromAction("getTaskRecv");
            if (StringUtil.isEmpty(rs) || !rs.trim().startsWith("[")) {
                rs = "[]";
            }
            applyTaskRecvFromJson(rs);
        } catch (Exception e) {
            Tell.log("checkTaskRecv error:" + e.toString());
        }
    }

    /**
     * @author  fsy
     * @date 2024/7/31 14:28
     * @description 后台下载，自定义下载和回调
     */
    public void downloadTask(String taskid,String taskGUID,String filesize ,String filePath,boolean isZip,boolean bTipOn,String clienttips)
    {
        String ServerIP = NetCtrlHub.get().getServiceAd();
        String urlStr = "http://" + ServerIP + "/teldown" + filePath;
        ToastUtil.log( "TaskRecv---url:" + urlStr);

        String szDirPath = FileExplorer.getInstance().getTaskRecvDir(taskGUID);
        File file = new File(urlStr);
        String fileName = file.getName();

        String fullFileName = szDirPath + "/" + fileName;
        String taskBeginTime = DateUtil.getCurrentTime();

        ToastUtil.showLog(taskBeginTime + "TaskRecv downloadTask: " + fullFileName);
        //塞一个回调函数在完成后吧
        HttpDownloaderThread httpDownloader = new HttpDownloaderThread(urlStr, fullFileName, null,new DownloadCallback() {
            @Override
            public void onSuccess() {
                ToastUtil.showLog("TaskRecv downloadTask onSucces---begin");

                File downFile = new File(fullFileName);
                String localSize = String.valueOf(downFile.length());
                if(!filesize.equals(localSize) ){
                    downFile.delete();
                    ToastUtil.errlog("文件下载错误，大小不一致:" + filesize + "|" +localSize );
                    onFailure();
                    return;
                }

                String result ="";
                int execStat = 1;
                if(!EMMApp.s_bDeviceOwner) {
                    execStat = 0;
                    result = "分发完成，非系统管理员不能安装";
                }
                String recvEndTime = DateUtil.getCurrentTime();

                if(isZip) {
                    boolean bUnzipOk = ZipUtils.unzip(fullFileName, szDirPath);
                    List<String> strings = FileExplorer.listFiles(szDirPath);
                    if (!bUnzipOk && strings.size() < 2) {//有一个文件是压缩包
                        execStat = 0;
                        result = "解压失败";
                        ToastUtil.errlog("TaskRecv 解压失败");
                    }
                    else if(EMMApp.s_bDeviceOwner){
                       for (String apkFile : strings) {

                           if(!apkFile.toLowerCase().endsWith(".apk"))    //只安装apk文件
                               continue;

                           ToastUtil.errlog("TaskRecv before install apkFile:" + apkFile + "|" + DateUtil.getCurrentTime());
                           DeviceOwnerManager.getInstance().installPackage(activity, apkFile);
                         //  boolean bOk= InstallManager.installForP(activity,apkFile);

                           ToastUtil.errlog("TaskRecv delete 阻塞安装" + DateUtil.getCurrentTime());

                           File file1 = new File(apkFile);
                           String baseName = file1.getName();
                           if(!result.isEmpty())
                               result += "|";
                           result += baseName + "安装成功";
                           //在这外面立刻删除会导致那个
                       }
                   }
                }
                else
                    DeviceOwnerManager.getInstance().installPackage(activity,fullFileName);

                downFile.delete();
                ToastUtil.showLog("下载安装完成，删除原文件");

                String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s&taskID=%s&sendOK=%d&sendOKTime=%s&taskBeginTime=%s&execStat=%d&result=%s&taskGUID=%s"
                        , serviceAd, "commitTask", DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum, taskid, 1, recvEndTime,taskBeginTime, execStat, result,taskGUID);

                ToastUtil.showLog("TaskRecv format:"+format);
                String rs = HttpRequest.httpGet(format, null);
                ToastUtil.showLog("TaskRecv rs:"+rs);
                if(bTipOn){
                    String msg = clienttips;
                    if(execStat == 0)
                        msg = result + "|" + clienttips;
                    NotificationUtil.createNotifiction(activity,"应用安装提示",msg,"EMMA11y_INSTALL");
                }
                ToastUtil.showLog("TaskRecv downloadTask onSucces end");
            }
            @Override
            public void onFailure() {

                ToastUtil.showLog("onFailureeeee");
                String result = "下载失败";
                String recvEndTime = DateUtil.getCurrentTime();
                int execStat = 0;
                String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s&taskID=%s&sendOK=%d&sendOKTime=%s&taskBeginTime=%s&execStat=%d&result=%s&taskGUID=%s"
                        , serviceAd, "commitTask",DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum,taskid,0,recvEndTime,taskBeginTime,execStat,result,taskGUID);
                String rs = HttpRequest.httpGet(format, null);
                ToastUtil.showLog("TaskRecv onFailure rs:"+rs);

                if(bTipOn){
                    String msg = result + "|" + clienttips;
                    NotificationUtil.createNotifiction(activity,"应用安装提示",msg,"EMMA11y_INSTALL");
                }
            }
        });
        httpDownloader.start();
    }

    public String upDataSucceful() {
        try {
            String rs = getInfoFromAction("PolicyChangeOK");
            return rs;
        } catch (Exception e) {
            Tell.log("PolicyChangeOK" + e.toString());
            return "";
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    public String upHardlist() {
        try {
            String rs = HttpRequest.httpPost("http://" + serviceAd + "/TelSafeDesk.php?Action=hardlist" +
                            "&Mac=" + DeviceInfoUtil.getWifiMacAddress() + "&DiskNum=" + EMMApp.mApp.diskNum,
                    null, NetDataHub.get().getHardList().toString());

            return rs;
        } catch (Exception e) {
            NetDataHub.get().addLog("EMMHardlist---error:" + e.toString());
            return "";
        }
    }


    public String upSoftlist() {
        try {
      //      ToastUtil.showLog(NetDataHub.get().getAppList().toString());
            String rs = HttpRequest.httpPost("http://" + serviceAd + "/TelSafeDesk.php?Action=softlist" +
                            "&Mac=" + DeviceInfoUtil.getWifiMacAddress() + "&DiskNum=" + EMMApp.mApp.diskNum,
                    null, NetDataHub.get().getAppList().toString());

            ToastUtil.showLog("!!!!upSoftlist:"+rs);
            return rs;

        } catch (Exception e) {
            ToastUtil.errlog("upSoftlist error" + e.toString());
            return "";
        }
    }

    /**
     * @author  fsy
     * @date 2023/8/22 15:40
     * @description  U盘报警通知，PHP保存数据库，插入通知管理机
     */
    public void USBAlert(boolean isInsert) {
        try {
            if(!NetDataHub.get().isUSBAlertON())
                return;

            new Thread(() -> {
                //通知XFServer进而通知管理机  WM_USB_NOTIFY_MANAGE
                if(logonSock != null && isInsert)
                {
                    logonSock.SendUSBAlertInfo(EMMApp.mApp.usbDeviceName);
                }

                int nInsert = isInsert ? 1 : 0;
                String postUrl = "http://" + serviceAd + "/TelSafeDesk.php?Action=USBAlert" +
                        "&Mac=" + DeviceInfoUtil.getWifiMacAddress() + "&DiskNum=" + EMMApp.mApp.diskNum + "&isInsert=" + nInsert
                        + "&usbDeviceName=" +  EMMApp.mApp.usbDeviceName + "&time=" +  DateUtil.getCurrentTime();;// +

                ToastUtil.log("EMMmain:"+postUrl);
                HttpRequest.httpGet(postUrl, null);
            }).start();

        } catch (Exception e) {
            ToastUtil.showLog("USBAlert error:" + e.toString());
        }
    }


    /**
     * 获取系统开机时间(精确到秒)
     *
     * @return
     */
    public static long getBootTime() {
        long ut = SystemClock.elapsedRealtime() / 1000;
        if (ut == 0) {
            ut = 1;
        }
        return ut;
    }

    /**
     * @author  fsy
     * @date 2023/10/23 11:48
     * @description 获取app白名单列表和wifi白名单列表，这里再加一个获取桌面链接列表gol
     */
    public boolean GetServerPolicy() {
        try {
            ToastUtil.log("EMM GetServerPolicy");
            //是否控制wifi和App
            boolean getConfigOK = getConfiglist();//一定要先得一下开关，再得具体内容。
            if(EMMApp.mApp.canRefreshDesk)
            {
                ToastUtil.log("GetServerPolicy-----send refresh");
                handler.removeMessages(1);
                handler.sendEmptyMessageDelayed(1,1000);
            }
            checkForbitWifi();

            if(NetDataHub.get().isCtrlMobileNet)//安卓版本稍高根本不提供禁用移动网络的方法
            {

            }
            checkBackGroundPic();
			//这里获取一下桌面快捷方式
            String shortcutJson = getInfoFromAction("shortcut");
            applyShortcutListFromJson(shortcutJson);

            if (getConfigOK) {
                //app白名单
                String whiteJson = getInfoFromAction("whiteapp");
                Tell.log("心跳：获取白名单成功");
                applyWhiteAppFromJson(whiteJson);
                //wifi白名单列表
                String wifiJson = getInfoFromAction("wifilist");
                applyWifiListFromJson(wifiJson);

                String sandboxJson = getInfoFromAction("sandboxSoftlist");
                applySandboxListFromJson(sandboxJson);

                NetDataHub.get().saveWifiListAndWhiteApp();//add by gwb;2020.10.15  一起保存。
            //    handler.sendEmptyMessage(1);
            } else {
                NetDataHub.get().addLog("GetServerPolicy----调用getIsCtrlWifiAndApp获取策略返回异常!");
                return false;//add by gwb;2020.9.15 此时可能与服务器不通。
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("GetServerPolicy------执行catch 异常!" + e.toString());
            return false;
        }
        return true;
    }

    public void checkForbitWifi() {
        try{
            if(NetDataHub.get().isForbitWifi())
            {
                WifiManager wifiManager = (WifiManager) EMMApp.mApp.getSystemService(Context.WIFI_SERVICE);
                if (wifiManager != null) {
                    if (wifiManager.getWifiState() != WifiManager.WIFI_STATE_ENABLED) {
                        return;//wifi未开启，不需要关闭
                    }
                }

                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && EMMApp.mApp.s_bDeviceOwner)
                    DeviceOwnerManager.getInstance().setWifiDisable(EMMApp.mApp,true);
                else
                    wifiManager.setWifiEnabled(false);

                Message message = new Message();
                message.what = 3;
                message.obj = "管理员禁止使用wifi";
                NetCtrlHub.get().handler.sendMessage(message);
            }
            else
                DeviceOwnerManager.getInstance().setWifiDisable(EMMApp.mApp,false);

        } catch (Exception e) {

            NetDataHub.get().addLog("checkForbitWifi------执行catch 异常!" + e.toString());
        }
    }

    public String CheckUpdateVersion(boolean bShowMsg) {
        String szVersion = "";
        try {
            szVersion = getServerApkVersion();
            if (szVersion.length() < 1) {
                if (bShowMsg) {
                    Message message = new Message();
                    message.what = 2;
                    message.obj = "服务器没有升级包!";
                    NetCtrlHub.get().handler.sendMessage(message);
                    //Toast.makeText(activity, "服务器没有升级包！", Toast.LENGTH_SHORT).show();
                }
                return "";
            }
            Log.w("EMM-Version", szVersionNum + "|服务器上最新版本:" + szVersion);
            if (szVersion.compareToIgnoreCase(szVersionNum) != 0) {
                NetDataHub.get().addLog("CheckUpdateVersion---当前服务器上版本与本地不同，需要升级：" + szVersion + "|"+ bShowMsg);

                if (!bShowMsg) {
                    Message message = new Message();
                    message.what = 4;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                        if (EMMAccessibilityService.isStart()) {
                            message.what = 5;
                        }
                    }
                    EMMApp.mApp.shouldUpdate = true;
                    EMMApp.mApp.servApkVersion = szVersion;
                    message.obj = szVersion;
                    Log.w("EMMA11y", "shouldUpdate = true，message.obj =" + message.obj);
                    NetCtrlHub.get().handler.sendMessage(message);

                }

            } else {
                NetDataHub.get().addLog("CheckUpdateVersion---当前已是最新版本:" + szVersion + "，无需升级.");
                if (bShowMsg) {
                    Message message = new Message();
                    message.what = 2;
                    message.obj = "当前已是最新版本，无需升级！";
                    NetCtrlHub.get().handler.sendMessage(message);
                }
                szVersion = "";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return szVersion;
    }

    private boolean checkIPMove(String szMoveIp, String szType, String szMtName, List<String> ipRangeList) {
        final String TAG = "IPMoveCheck";

        try {
            if (szMoveIp == null || szMoveIp.trim().isEmpty() || "0.0.0.0".equals(szMoveIp.trim())) {
                Log.e(TAG, "ClientMoveIPSet-----迁移服务器IP为空[" + szMoveIp + "],不处理");
                return false;
            }

            String m_szServIP = "";
            int m_szPort = 16670;
            String szUrlIP = NetCtrlHub.get().getServiceAd();
            if (szUrlIP.indexOf(":") > 0) {
                m_szServIP = szUrlIP.substring(0, szUrlIP.indexOf(":"));
                String portStr = szUrlIP.substring(szUrlIP.indexOf(":") + 1);
                if (portStr.matches("\\d+")) {
                    m_szPort = Integer.parseInt(portStr);
                }
            }else {
                m_szServIP = szUrlIP;
            }

            if (szMoveIp.trim().equals(m_szServIP)) {
                Log.e(TAG, "ClientMoveIPSet-----迁移服务器IP[" + szMoveIp + "]与现连接服务器IP[" + m_szServIP + "]一致,不处理");
                return false;
            }

            Log.i(TAG, "ClientMoveIPSet-----迁移服务器IP:[" + szMoveIp + "]");
            szMoveIp = szMoveIp.trim();

            boolean isConn = false;
            if(m_szPort > 0)
                isConn = isPortOpen(m_szServIP, m_szPort, 3000);
            else
                isConn = pingIpAddress(m_szServIP);
            String szMoveAd = szMoveIp+":"+m_szPort;
            switch (szType) {
                case "1":
                    if (isConn) {
                        Log.i(TAG, "ClientMoveIPSet-----开始更改服务器IP:[" + szMoveIp + "]");
                        NetCtrlHub.get().setServiceAd(szMoveAd);
                        return true;
                    } else {
                        Log.e(TAG, "ClientMoveIPSet----迁移失败---连接服务器IP:" + szMoveIp + " 与" + m_szPort + "端口不通!");
                        return false;
                    }
                case "2":
                    String localMtName = android.os.Build.BRAND + "-" + EMMApp.mApp.deviceName;
                    localMtName.trim();
                    localMtName = localMtName.replaceAll(" ", "-");
                    Log.i(TAG, "ClientMoveIPSet----按机器名[" + szMtName + "]迁移所有客户端");
                    // 校验机器名非空
                    if (szMtName == null || szMtName.trim().isEmpty() || localMtName == null || localMtName.trim().isEmpty()) {
                        Log.e(TAG, "ClientMoveIPSet-----需迁移的客户端机器名为空，异常！localmtName[" + localMtName + "]-szMtName[" + szMtName + "]");
                        return false;
                    }
                    if (localMtName.equals(szMtName.trim())) {
                        if (isConn) {
                            Log.i(TAG, "ClientMoveIPSet-----开始更改服务器IP地址");
                            NetCtrlHub.get().setServiceAd(szMoveAd);
                            return true;
                        } else {
                            Log.e(TAG, "ClientMoveIPSet----迁移失败---连接服务器IP与" + m_szPort + "端口不通!");
                            return false;
                        }
                    } else {
                        Log.i(TAG, "ClientMoveIPSet----本地机器名[" + localMtName + "]不包含目标机器名[" + szMtName + "]，无需迁移");
                        return false;
                    }
                default:
                    if (ipRangeList == null || ipRangeList.isEmpty()) {
                        Log.e(TAG, "ClientMoveIPSet-----需迁移的客户端IP范围为空，异常！");
                        return false;
                    }
                    String localIp = SystemDataGet.getIp(EMMApp.mApp);
                    if (localIp == null || localIp.trim().isEmpty()) {
                        Log.e(TAG, "ClientMoveIPSet-----获取本地IP失败，无法执行IP区间校验");
                        return false;
                    }
                    long localIpLong = ipToLong(localIp.trim());
                    if (localIpLong == -1) {
                        Log.e(TAG, "ClientMoveIPSet-----本地IP[" + localIp + "]格式非法，无法转换");
                        return false;
                    }

                    int nFlag = 0;
                    for (String ipRange : ipRangeList) {
                        String[] ipParts = ipRange.split("-");
                        if (ipParts.length == 2) {
                            String startIp = ipParts[0].trim();
                            String endIp = ipParts[1].trim();

                            long startIpLong = ipToLong(startIp);
                            long endIpLong = ipToLong(endIp);

                            if (startIpLong == -1 || endIpLong == -1) {
                                Log.w(TAG, "ClientMoveIPSet-----IP区间[" + ipRange + "]格式非法，跳过校验");
                                continue;
                            }
                            if (localIpLong >= startIpLong && localIpLong <= endIpLong) {
                                nFlag = 1;
                                Log.i(TAG, "ClientMoveIPSet-----loaclIP[" + localIp + "],BIP[" + startIp + "],EIP[" + endIp + "]----IP在范围内!");
                                break; // 匹配成功，退出循环
                            } else {
                                Log.i(TAG, "ClientMoveIPSet-----loaclIP[" + localIp + "],BIP[" + startIp + "],EIP[" + endIp + "]----IP不在范围内!");
                            }
                        } else {
                            Log.w(TAG, "ClientMoveIPSet-----IP区间[" + ipRange + "]格式错误（非起始IP-结束IP），跳过校验");
                        }
                    }

                    if (nFlag == 1) {
                        if (isConn) {
                            Log.i(TAG, "ClientMoveIPSet-----开始更改服务器IP地址");
                            NetCtrlHub.get().setServiceAd(szMoveAd);
                            return true;
                        } else {
                            Log.e(TAG, "ClientMoveIPSet----迁移失败---连接服务器IP与" + m_szPort + "端口不通!");
                            return false;
                        }
                    } else {
                        Log.i(TAG, "ClientMoveIPSet-----本地IP[" + localIp + "]不在任何迁移区间内，无需迁移");
                        return false;
                    }
            }
        } catch (Exception e) {
            Log.e("IPMoveCheck", "ClientMoveIPSet---catch Error:" + e.getMessage(), e);
            return false;
        }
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

    private long ipToLong(String ip) {
        try {
            String[] ipParts = ip.split("\\.");
            if (ipParts.length != 4) {
                return -1;
            }
            long ipLong = 0;
            for (int i = 0; i < 4; i++) {
                int part = Integer.parseInt(ipParts[i]);
                if (part < 0 || part > 255) {
                    return -1;
                }
                ipLong += ((long) part) << (24 - 8 * i);
            }
            return ipLong;
        } catch (Exception e) {
            return -1;
        }
    }

    public void ytStopLocation() {
        try {
            // 停止定位
            if (mapLocations != null) {
                mapLocations.stopLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ytStartLocation() {
        try {
            // 停止定位
            if (mapLocations != null) {
                mapLocations.startLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ytInitLocationFun() {
        try {
            if (!serviceAd.equals("") && mapLocations == null) {
                mapLocations = new AMapLocations(activity, serviceAd);
                mapLocations.initLocation();
                mapLocations.startLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void CheckEquipManage() {
        try {

            //设置成功，之后可能要改成不每次都更新
            devicePolicyManager = (DevicePolicyManager) activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName componentName = new ComponentName(activity, DeviceReceiver.class);

            NetDataHub.get().addLog("CheckEquipManage----begin-----");

//            devicePolicyManager.setDeviceOwner(componentName,0);


            if (devicePolicyManager.isAdminActive(componentName)) {

                if (isCtrlUSB) {
                    NetDataHub.get().addLog("CheckEquipManage----开始USB禁用.");
                    UsbSetting.DisallowUseUsb();

                    NetDataHub.get().addLog("----------------------------------2");
                } else {
                    NetDataHub.get().addLog("CheckEquipManage----取消USB禁用!!");
                    UsbSetting.AllowUseUsb();

                }
            } else {
                NetDataHub.get().addLog("CheckEquipManage----没有设备管理权限!");
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("CheckEquipManage----catch error:" + e.toString());

        }
    }

    public void CheckCenterServOK() {
        String szServerIP = "";
        try {

            String szUrlIP = NetCtrlHub.get().getServiceAd();
            //szUrlIP = "192.168.1.51";
            if (szUrlIP.indexOf(":") > 0)
                szServerIP = szUrlIP.substring(0, szUrlIP.indexOf(":"));
            else
                szServerIP = szUrlIP;

            if (!szServerIP.equals("")) {
                EMMApp.mApp.centerServerIp = szServerIP;
                if (logonSock == null) {
                    logonSock = new CLogonSock(InetAddress.getByName(szServerIP), EMMApp.LOGON_PORT);
                    logonSock.start();
                    logonSock.init(activity, handler);  //让CLogonSock也能发送桌面提示
                } else {
                    InetAddress serverAddress = InetAddress.getByName(szServerIP);
                    if(!serverAddress.equals(logonSock.getLogonHost()))
                    {
                        ToastUtil.log("server ip change,logonSock shutdown");
                        //如果服务器地址发生变动，和之前的不一样，在此结束之前的线程，重新开辟一个
                        logonSock.shutdown();

                        try {
                            // 等待线程结束，设置最大等待时间为5秒
                            if (logonSock.isAlive()) {
                                ToastUtil.log("old sock alive, join ");
                                logonSock.join(5000); // 最多等待5秒
                            }
                            ToastUtil.log("join wait end");
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt(); // 恢复中断状态
                            ToastUtil.showLog("Interrupted while waiting for the thread to finish: " + e.toString());
                        }

                        logonSock = new CLogonSock(InetAddress.getByName(szServerIP), EMMApp.LOGON_PORT);
                        logonSock.start();
                        logonSock.init(activity, handler);  //让CLogonSock也能发送桌面提示

//                        logonSock.setlogonHost(serverAddress);
                    }else
                        logonSock.SendTimerCmdToServ();
                }
            } else
                NetDataHub.get().addLog("CheckCenterServOK------中心服务器IP为空！！");
        } catch (Exception e) {
            NetDataHub.get().addLog("CheckCenterServOK------catch Error！！szServerIP:" + szServerIP);
            e.printStackTrace();
        }
    }

    private void CheckGPSPosition() {
        try {
            if (NetDataHub.m_bUseGpsPos) {
                //if (true) {
                NetCtrlHub.get().ytInitLocationFun();
                NetCtrlHub.get().ytStartLocation();
                if (szUploadGPS_Url.length() > 0) {
                    String rs = HttpRequest.httpGet(szUploadGPS_Url, null);//必须放到线程中去执行才会提交成功，新的android这样。
                    szUploadGPS_Url = "";
                }
            } else {
                NetCtrlHub.get().ytStopLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String checkUserPwd(String UserNum,String UserPwd)
    {
        String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s&UserNum=%s&UserPwd=%s",
                serviceAd, "checkUserPwd", DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum,UserNum,UserPwd);
        String rs = HttpRequest.httpGet(format, null);
        return rs;
    }

    public String goLogin(String serviceAd,String adminId,String adminPwd){

        DeviceInfoUtil.initDeviceInfo();
        // DeviceInfoUtil.initDiskNum();
        String szHostName = android.os.Build.BRAND + "-" + EMMApp.mApp.deviceName;// 手机品牌+手机型号
        szHostName.trim();
        ToastUtil.showLog("go_login---trim[" + szHostName + "]");
        szHostName = szHostName.replaceAll(" ", "-");//发现如果里面有空格，则认证一定不成功。
        String url = "http://" + serviceAd + "/TelSafeDesk.php?Action=login&Mac=" +
                DeviceInfoUtil.getWifiMacAddress()
                + "&Ip=" + SystemDataGet.getIp(activity.getApplicationContext())
                + "&TelVersion=" + szHostName
                + "&UserName=" + adminId
                + "&Pwd=" + adminPwd
                + "&DiskNum=" + EMMApp.mApp.diskNum;   //add by fsy 2022.4.22

        ToastUtil.debugLog("go_login---url[" + url + "]");
        String result = HttpRequest.httpGet(url, null);
        ToastUtil.showLog("go_login---result[" + result + "]");
        return result;

    }

    boolean g_bStopCheck = false;

    /**
     * 只定时检测各项策略对应的控制，没有定时请求服务器数据。
     * @param k
     * @return
     */
    public boolean newTimerCheckMain(int k)
    {
        CheckCenterServOK();//这里有定时给服务器发通知，想黑屏离线省电就放到下面

        if(EMMApp.mApp.screenLock && k > 10)
        {
            if(!g_bStopCheck)
                ToastUtil.showLog("锁屏，暂停检测");
            g_bStopCheck = true ;
            return true;
        }
        else
        {
            if(g_bStopCheck)
                ToastUtil.showLog("解屏，继续检测");
            g_bStopCheck = false ;
        }

        if (NACAddr != null && NACAddr.length() > 3 && !NACAddr.equals("0.0.0.0") && !NACAddr.equals("255.255.255.255")) {
            AndroidPolicy.getNACCheck();
            NetDataHub.get().addLog("TimerCheckMain---nacadda：" + NACAddr);
        }

        checkSimChange();
        checkForbitWifi();//检测是否要禁止使用wifi
        NetCtrlHub.get().CheckUpdateVersion(false);
        getIPMove();

        if (k % 20 == 1)
        {
            syncServTime();
        }

        //转向tcp提交
        if (k % 60 == 1 )
        {
            upHardlist();
            upSoftlist();
        }

        //主动刷新获取ip mac 设备名信息等，重要的
        DeviceInfoUtil.initDeviceInfo();
        //新服务器以tcp下发策略的不处理。保留前面的与服务器定时通知
        NetDataHub.get().saveWifiListAndWhiteApp();

        return deviceManageControl();
    }

    private boolean deviceManageControl() {

        NetDataHub.get().addLog("EMMMain-----androidv:" + androidv + "|Honor:" + EMMApp.s_bUseHonorMDM+ "|Huawei:" + EMMApp.g_bUseHuaWeiMDM);//测试
        try {

            devicePolicyManager = (DevicePolicyManager) activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName componentName = new ComponentName(activity, DeviceReceiver.class);

            //move by fsy 2023.8.23 就这个相机禁用有用，别的都不行
            if (devicePolicyManager.isAdminActive(componentName)) {

                ToastUtil.showLog("TimerCheckMain-----已获得设备管理权限!isCtrlCamera:"+isCtrlCamera);
                if (isCtrlCamera) {
                    devicePolicyManager.setCameraDisabled(componentName, true);
                } else {
                    devicePolicyManager.setCameraDisabled(componentName, false);
                }
            }

        } catch (Exception e) {
            ToastUtil.errlog("禁用相机error:"+e.toString());
        }

        //再加个水印好了，检查水印开启时，启动服务
        if (WaterMarkData.instance().isWatermarkOn() && !EMMFloatWindowService.isStart())
        {
            new Thread(() -> {
                Intent intent = new Intent(activity, EMMFloatWindowService.class);
                activity.startService(intent);
            }).start();
        }

        //isCtrlMonet = true;
        if(EMMApp.s_bUseHonorMDM)
        {
            //HonorDeviceManager.getInstance().disallowedHndockbar(EMMApp.mApp,isCtrlApp);//自动在下面方法里实现
            HonorDeviceManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
            NetDataHub.get().addAllLog();//策略加入Log
            return true;
        }

        if(EMMApp.g_bUseHuaWeiMDM)
        {
            HuaWeiDeviceManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
            NetDataHub.get().addAllLog();//策略加入Log
            return true;
        }

        //设备拥有者    控制禁用蓝牙  usb  相机  热点
        if(EMMApp.s_bDeviceOwner)
        {
            //HonorDeviceManager.getInstance().disallowedHndockbar(EMMApp.mApp,isCtrlApp);//自动在下面方法里实现
            DeviceOwnerManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
            NetDataHub.get().addAllLog();//策略加入Log
        }

        if (isCtrlWifi) {
            if (NetDataHub.get().isUseWifiWhite()) {
                if (!EMMFloatWindowService.isShowWifiControl())  //服务未开启
                    // 匿名类的Runnable接口
                    new Thread(() -> {
                        Intent intent = new Intent(activity, EMMFloatWindowService.class);
                        activity.startService(intent);
                    }).start();
            }
        }

        //点击选择wifi时，跳过下一次的定时检测wifi,如果回到了桌面会直接恢复这个值
        if(!bNotCheckWifi)
            WifiHub.wifiThink(activity);
        bNotCheckWifi = false;

        //    EMMFloatWindowService.getInstance().getWiFiNow(activity);
        WifiHub.closeWifiAp(activity);//add by gwb;2021.2.20  禁用热点。
        //------------add by gwb;2020.12.2 定位处理----------------
        CheckGPSPosition();
        //-------------------------------------
        CheckEquipManage();//add by gwb;2021.7.15
        //-----------------------------------
        if(isSandBoxOn){
            boolean success = SandBoxPolicyReflect.setRestrictions(activity, isForbitSandBoxCopy, isForbitSandBoxShare);

            JSONArray jsonArray = NetDataHub.get().sandboxSoftList;
            List<String> pkgList = new ArrayList<>();
            List<String> apkList = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    String pkg = obj.optString("Name2");
                    String nType = obj.optString("nType");
                    if (!pkg.isEmpty() && nType.equals("1")) {
                        pkgList.add(pkg);
                    } else if (!pkg.isEmpty() && nType.equals("0")){
                        apkList.add(pkg);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            String szUrl = "http://" + NetCtrlHub.get().getServiceAd();
            SandBoxPolicyReflect.setUrlViaReflection(szUrl);
            SandBoxPolicyReflect.setFixedPackageNames(pkgList);
            SandBoxPolicyReflect.setApkPackages(apkList);
            new Thread(SandBoxPolicyReflect::downloadSandboxApksReflection).start();

        }else{
            boolean success = SandBoxPolicyReflect.setRestrictions(activity, false, false);
            List<String> emptyList = new ArrayList<>();
            SandBoxPolicyReflect.setFixedPackageNames(emptyList);
        }

        NetDataHub.get().addAllLog();//策略加入Log
        return true;
    }

    public boolean TimerCheckMain(int k) {

        NetDataHub.get().addLog("\n"+ DateUtil.getCurrentTime() + "TimerCheckMain---sys:" + Build.VERSION.RELEASE + "-----begin:" + k);
        //------------------------------------------------------------------------

        //if (!NetCtrlHub.get().getServiceAd().equals("") && 1==0)
        if (!NetCtrlHub.get().getServiceAd().equals("")) {
            ToastUtil.showLog("心跳：地址存在");

            CheckCenterServOK();//这里有定时给服务器发通知，想黑屏离线省电就放到下面

            if(EMMApp.mApp.screenLock && k > 10)
            {
                if(!g_bStopCheck)
                    ToastUtil.showLog("锁屏，暂停检测");
                g_bStopCheck = true ;
                return true;
            }
            else
            {
                if(g_bStopCheck)
                    ToastUtil.showLog("解屏，继续检测");
                g_bStopCheck = false ;
            }
            //必须放在最前面，否则下面的可能被阻断。/准入地址不为空
            if (NACAddr != null && NACAddr.length() > 3
                    && !NACAddr.equals("0.0.0.0") && !NACAddr.equals("255.255.255.255")) {

                //getNACCheck();
                AndroidPolicy.getNACCheck();
                NetDataHub.get().addLog("TimerCheckMain---nacadda：" + NACAddr);
            } else {
                NetDataHub.get().addLog("TimerCheckMain---准入地址为空：" + NACAddr);
            }
            checkSimChange();

            checkForbitWifi();//检测是否要禁止使用wifi

            //新服务器以tcp下发策略的不处理。保留前面的与服务器定时通知
            if(EMMApp.mApp.isTcpPolicy)
                return true;
//            DeviceOwnerManager.getInstance().setWifiDisable(EMMApp.mApp,true);
//              simChangeEvent("插入sim卡，序列号是123456");
            try {
                JSONArray timeRs = null;
                try {
                    long bootTime1 = getBootTime(); // 获取系统开机时间(精确到秒)
                    if (bootTime1 > 180) {
                        NetDataHub.get().bOpenMachineRightNowNoWifiControl = false;
                    }
                    ToastUtil.showLog("\r\n bootTime1:" + bootTime1);

                    //----------------End.
                    //定时监测失败，重新login一次， 作用是给自动填写服务器账号密码的设备用的，第二次才开始这样，防止第一次太快initDeviceInfo没获取到
                    String timerCheck = getInfoFromAction("TimerCheck");
                    if(k < 3)
                        ToastUtil.showLog("timerCheck:" + timerCheck);
                    if(timerCheck.contains("current client not in datebase") && k > 1) {

                        ToastUtil.showLog("goLogin!");
                        String adminPwd = Save.getValue(EMMApp.mApp.mainContext, "admin_pwd", "");//客户端登录密码也可以清除策略了
                        String adminId = Save.getValue(EMMApp.mApp.mainContext, "admin_id", "");//客户端登录密码也可以清除策略了
                        goLogin(serviceAd,adminId,adminPwd);
                        timerCheck = getInfoFromAction("TimerCheck");
                    }

                    timeRs = new JSONArray(timerCheck);
                    if (timeRs == null) {
                        NetDataHub.get().addLog("TimerCheckMain----getTimerCheck 失败，直接返回.");
                        CheckGPSPosition();//add by gwb;2020.12.9 当没有wifi网，与服务器不通时也要检查GPS位置，但是也提交不了啊？？？？？？？？
                        return false;
                    }
                    commitHistoryRecord();

                    //  NetDataHub.get().addLog("EMM---Time---k="+k);
                    //  Tell.toast("k="+k, g_context);
                    ToastUtil.showLog("EMMTimerCheckMain---k = " + k);
                    if (k % 4 == 2) {
                        NetCtrlHub.get().CheckUpdateVersion(false); //add by fsy 2021.12.24 定期检查版本更新时间缩短
                        getIPMove();
                    }

                    if (k % 20 == 1 && NetDataHub.get().isTimerSyncEnable()) {
                        syncServTime(); //测试下现在管理员身份运行，是否能保证30秒一次，这里是10分钟一次
                    }

                    if(k % 40 == 1)
                        checkTaskRecv();
                    //------add by gwb;2020.9.14  先这样处理，这里最好是通过MD5判断策略有没有变化。
                    //定时任务受系统影响后台会推迟，60次并不能代表60个30秒，缩短点
                    if (k % 60 == 1 || NetCtrlHub.bHaveGetPolicy == false) {
                        ToastUtil.showLog("TimerCheckMain-----强制获取策略。");
                        if (GetServerPolicy()) {

                            // NetCtrlHub.get().CheckUpdateVersion(false);//检查升有版本
                            NetCtrlHub.bHaveGetPolicy = true;
                            NetDataHub.get().addLog("TimerCheckMain----第一次提交资产信息---begin.!");
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                NetCtrlHub.get().upHardlist();
                            }
                            NetCtrlHub.get().upSoftlist();
                            NetDataHub.get().addLog("TimerCheckMain----第一次提交资产信息---end.!");
                        } else {
                            NetDataHub.get().addLog("TimerCheckMain----GetServerPolicy 失败，直接返回.");
                            return false;
                        }
                    }

                    if (k > 1)//在1的时候处理
                    {
                        if (NetDataHub.m_ManagerLogon) {
                            NetDataHub.m_ManagerLogon = false;

                            NetCtrlHub.get().CheckUpdateVersion(false);//检查升有版本

                            NetDataHub.get().addLog("TimerCheckMain----登陆管理员设置----强制上传资产---begin.!");
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                                NetCtrlHub.get().upHardlist();
                            }
                            NetCtrlHub.get().upSoftlist();
                            NetDataHub.get().addLog("TimerCheckMain---登陆管理员设置---强制上传资产---end.!");
                        }

                        //add by fsy 2022.4.14 防止之前没获取到，定时再获取
                        DeviceInfoUtil.initDeviceInfo();
                    }
                    //-------------End.
                } catch (Exception e) {
                    ToastUtil.showLog("TimerCheckMain---Error:" + e.toString() + "\r\n|rs:" + timeRs);
                }

                if (timeRs != null) {
                //    Tell.log("TimerCheckMain--------心跳：获取心跳信息成功");
                    for (int i = 0; i < timeRs.length(); i++) {
                        JSONObject jsonObject = timeRs.getJSONObject(i);
                        String name = jsonObject.getString("Name");

                        if (name.equals("PolicyChange")) {
                            String value = jsonObject.getString("Value");
                            if (value.equals("1")) {
                                NetDataHub.get().setPolicyChange("1");
                                if (GetServerPolicy())
                                    upDataSucceful();
                            }
                        } else {
                            //其他事项
                            NetDataHub.get().setPolicyChange("0");
                        }
                    }
                }
                return  deviceManageControl();
            } catch (Exception e) {
                NetDataHub.get().addLog("timer error" + e.toString());//策略加入Log
                return false;
            }
        }else{
            //离线安装不联网固定管控策略
            String assetFileName = "offPolicy.json";
            //File targetFile = new File(FileExplorer.getFullPath("/yangtu/offpolicy/"), assetFileName);
            File targetFile = new File(EMMApp.mApp.mainContext.getFilesDir(), assetFileName);

//            if (targetFile.exists() && targetFile.isFile()) {
//                Log.i("OfflinePolicy", "私有目录已存在offPolicy.json，无需复制");
//            } else {
                InputStream is = null;
                FileOutputStream fos = null;
                try {
                    is = EMMApp.mApp.mainContext.getAssets().open(assetFileName);
                    fos = new FileOutputStream(targetFile);

                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                    fos.flush();

                    Log.i("OfflinePolicy", "assets中offPolicy.json成功复制到私有目录：" + targetFile.getAbsolutePath());
                } catch (IOException e) {
                    Log.e("OfflinePolicy", "复制离线策略文件失败：" + e.getMessage(), e);
                } finally {
                    try {
                        if (fos != null) fos.close();
                        if (is != null) is.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            //}

            String jsonContent = readFileToString(targetFile);
            if (jsonContent.trim().isEmpty()) {
                Log.e("OfflinePolicy", "离线策略文件为空或解析失败");
                return false;
            }

            try {
                JSONObject policyJson = new JSONObject(jsonContent);
                boolean isUseOfflinePolicy = policyJson.optBoolean("isUse", false);
                if (!isUseOfflinePolicy) {
                    Log.i("OfflinePolicy", "离线策略isUse=false，不启用离线管控策略");
                    return false;
                }
                boolean isCtrlBlueTooth = policyJson.optBoolean("isCtrlBlueTooth", false);
                NetDataHub.get().setCtrlBlueTooth(isCtrlBlueTooth);
                boolean isCtrlCamera = policyJson.optBoolean("isCtrlCamera", false);
                NetDataHub.get().setCtrlCamera(isCtrlCamera);
                boolean isCtrlUSB = policyJson.optBoolean("isCtrlUSB", false);
                NetDataHub.get().setCtrlUSB(isCtrlUSB);
                boolean isCtrlMobileNet = policyJson.optBoolean("isCtrlMobileNet", false);
                NetDataHub.get().setCtrlMobileNet(isCtrlMobileNet);
                boolean forbitWifi = policyJson.optBoolean("forbitWifi", false);
                NetDataHub.get().setForbitWifi(forbitWifi);
                boolean protectSetting = policyJson.optBoolean("protectSetting", false);
                NetDataHub.get().setProtectSetting(protectSetting);
                boolean showSN = policyJson.optBoolean("showSN", false);
                NetDataHub.get().setShowSN(showSN);
                boolean showIP = policyJson.optBoolean("showIP", false);
                NetDataHub.get().setShowIP(showIP);
                boolean showMAC = policyJson.optBoolean("showMAC", false);
                NetDataHub.get().setShowMAC(showMAC);
                boolean showUser = policyJson.optBoolean("showUser", false);
                NetDataHub.get().setShowUser(showUser);
                boolean showFlash = policyJson.optBoolean("showFlash", false);
                NetDataHub.get().setShowFlash(showFlash);
                boolean showWiFiSet = policyJson.optBoolean("showWiFiSet", false);
                NetDataHub.get().setShowWiFiSet(showWiFiSet);

                String autoStartAppName = policyJson.optString("autoStartAppName", "");
                NetDataHub.get().setAutoStartAppName(autoStartAppName);
                String customInfo = policyJson.optString("customInfo", "");
                NetDataHub.get().setCustomInfo(customInfo);
                String customColor = policyJson.optString("customColor", "");
                NetDataHub.get().setCustomColor(customColor);
                String customTextSize = policyJson.optString("customTextSize", "");
                NetDataHub.get().setCustomTextSize(customTextSize);
                String userInfo = policyJson.optString("userInfo", "");
                NetDataHub.get().setUserInfo(userInfo);

                JSONArray whiteAppArray = policyJson.optJSONArray("whiteApp");
                NetDataHub.get().setWhiteApp(whiteAppArray);

                if(EMMApp.mApp.canRefreshDesk)
                {
                    ToastUtil.log("GetServerPolicy-----send refresh");
                    handler.removeMessages(1);
                    handler.sendEmptyMessageDelayed(1,1000);
                }

                JSONArray whiteList = getWhiteList();
                if (whiteList != null) {
                    Tell.log("心跳：获取白名单成功");
                    NetDataHub.get().setWhiteApp(whiteList);
                }

                NetDataHub.get().saveWifiListAndWhiteApp();

                try {

                    devicePolicyManager = (DevicePolicyManager) activity.getSystemService(Context.DEVICE_POLICY_SERVICE);
                    ComponentName componentName = new ComponentName(activity, DeviceReceiver.class);

                    //move by fsy 2023.8.23 就这个相机禁用有用，别的都不行
                    if (devicePolicyManager.isAdminActive(componentName)) {

                        ToastUtil.showLog("TimerCheckMain-----已获得设备管理权限!isCtrlCamera:"+isCtrlCamera);
                        if (isCtrlCamera) {
                            devicePolicyManager.setCameraDisabled(componentName, true);
                        } else {
                            devicePolicyManager.setCameraDisabled(componentName, false);
                        }
                    }

                } catch (Exception e) {
                    ToastUtil.errlog("禁用相机error:"+e.toString());
                }

                //isCtrlMonet = true;
                if(EMMApp.s_bUseHonorMDM)
                {
                    //HonorDeviceManager.getInstance().disallowedHndockbar(EMMApp.mApp,isCtrlApp);//自动在下面方法里实现
                    HonorDeviceManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
                    NetDataHub.get().addAllLog();//策略加入Log
                    return true;
                }

                if(EMMApp.g_bUseHuaWeiMDM)
                {
                    HuaWeiDeviceManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
                    NetDataHub.get().addAllLog();//策略加入Log
                    return true;
                }

                //设备拥有者    控制禁用蓝牙  usb  相机  热点
                if(EMMApp.s_bDeviceOwner)
                {
                    //HonorDeviceManager.getInstance().disallowedHndockbar(EMMApp.mApp,isCtrlApp);//自动在下面方法里实现
                    DeviceOwnerManager.getInstance().setDeviceDisable(EMMApp.mApp,isCtrlBlueTooth, isCtrlMobileNet,isCtrlUSB,NetDataHub.m_bForbitAP);
                    NetDataHub.get().addAllLog();//策略加入Log
                }

                //-------------------------------------
                CheckEquipManage();//add by gwb;2021.7.15
                //-----------------------------------

                NetDataHub.get().addAllLog();//策略加入Log

            } catch (Exception e) {
                Log.e("OfflinePolicy", "解析离线策略JSON失败：" + e.getMessage(), e);
            }
        }
        return true;

    }

    private String readFileToString(File file) {
        if (!file.exists() || !file.isFile()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                sb.append(new String(buffer, 0, len, "UTF-8"));
            }
        } catch (Exception e) {
            Log.e("OfflinePolicy", "读取策略文件失败：" + e.getMessage());
        } finally {
            try {
                if (fis != null) fis.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return sb.toString();
    }

    private void commitHistoryRecord() {
        new Thread(() -> {
//            List<Pair<String, String>> pending = new RequestRepository(EMMApp.mApp).getAllRequests();
            List<Pair<Long, String>> pending = new RequestRepository(EMMApp.mApp).getAllRequests();
            if (!pending.isEmpty()) {
                new SimChangeHandler(EMMApp.mApp).retryPendingRequests();
            }
        }).start();
    }

    /**
     * @author  fsy
     * @date 2025/1/21 17:00
     * @description
     * 先判断sim卡是否存在，和上次的状态进行比较，
     *  如果
     *      当前不存在，上次也不存在，无区别
     *  如何
     *      当前不存在，上次存在，序列号是xxx，则记录日志 sim移除，(原来sim序列号是xxxx)
     *  如果
     *      当前存在，上次也存在，序列号一致，不动，
     *      序列号不一致，记录日志，xxxsim卡发生变动
     *  如果
     *      当前存在，上次不存在，则记录日志，sim卡插入，序列号是xxx
     *
     */
    private void checkSimChange() {

        if( !NetDataHub.get().isSimRecordON() )
            return;
        String msg = "";
        int simState = DeviceInfoUtil.getSimState(activity);
//        EMMApp.mApp.simStatus = 1;
//        simState =1;
        if(simState == 2)
        {
            if(EMMApp.mApp.simStatus == 1 )
            {
                msg = "sim卡移除 ";
                if(!EMMApp.mApp.simSerialNumber.isEmpty())
                {
                    msg += ",原sim卡序列号为" + EMMApp.mApp.simSerialNumber;
                }
            }
        }
        else if(simState == 1)
        {
            String simSerialNumber = DeviceInfoUtil.getSimSerialNumber(activity);
            ToastUtil.showLog("simSerialNumber:" + simSerialNumber + ",oldsimState:"+ EMMApp.mApp.simStatus );
            if (EMMApp.mApp.simStatus == 1 )
            {
                if( !EMMApp.mApp.simSerialNumber.equalsIgnoreCase(simSerialNumber))
                {
                    msg = "sim卡序列号发生变动，原来序列号为：" + EMMApp.mApp.simSerialNumber+ "，变更后为：" + simSerialNumber;
                }
            }
            else if (EMMApp.mApp.simStatus == 2 )
            {
                msg = "sim卡插入 ";
                if(!simSerialNumber.isEmpty())
                {
                    msg += ",序列号为" + simSerialNumber;
                }
            }
            EMMApp.mApp.simSerialNumber = simSerialNumber;
        }
        EMMApp.mApp.simStatus = simState;

        if(!msg.isEmpty() )
        {
            ToastUtil.showLog("checkSimChange---info:" + msg);
            simChangeEvent(msg);
        }
    }


    public void simChangeEvent(String msg) {

        SimChangeHandler handler = new SimChangeHandler(EMMApp.mApp);
        handler.handleSimChange(msg);
/*
        new Thread(() -> {
            //通知XFServer进而通知管理机  WM_USB_NOTIFY_MANAGE
        //            if(logonSock != null && isInsert)
        //            {
        //                logonSock.SendUSBAlertInfo(EMMApp.mApp.usbDeviceName);
        //            }
        //            int nInsert = isInsert ? 1 : 0;

            String postUrl = "http://" + serviceAd + "/TelSafeDesk.php?Action=simChange" +
                    "&Mac=" + DeviceInfoUtil.getWifiMacAddress() + "&DiskNum=" + EMMApp.mApp.diskNum //+ "&isInsert=" + nInsert
                    + "&simSerialNumber=" +  EMMApp.mApp.simSerialNumber
                    + "&eventInfo=" +  msg
                    + "&time=" +  DateUtil.getCurrentTime();// +

            ToastUtil.log("EMMmain:"+postUrl);

            String rs = HttpRequest.httpGet(postUrl, null);
            if("ok".equalsIgnoreCase(rs))
            {
                ToastUtil.log("EMMmain:simChangeEvent:"+rs);
            }
            else
            {
                //提交失败要保存下来，以后再提交
            }


        }).start();
*/
    }

    public void timerThink() {

        boolean bUseTask = true;
        //------add by fsy 2025.11.13 南京市中心医院，安卓10，但是设备timerRecive不能正常启动    Allwinner    QUAD-CORE A133
        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        if(EMMApp.Allwinner_QUAD_CORE_A133.equalsIgnoreCase(deviceBrand) || EMMApp.mApp.useOldTimer)
        {
            ToastUtil.showLog("timerThink-----使用线程sleep:" +deviceBrand + "|useOldTimer:"+ EMMApp.mApp.useOldTimer);
            bUseTask = false;
        }
        //----------------------------------
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && bUseTask) {
            newTimerTask2();    //用这个模式，发出去的广播后，就空指针异常，找问题可找坏了！！！！记住这里，有一类设备可能都一样，什么桌面刷新问题，辅助功能开关获取都有关系
        }
        else
        {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    int i = 0;

                    while (true) {
                        i++;//add by gwb;2020.9.14 控制第一次必须从服务器获取策略，因为如果手机第一次安装，管理机不设置是得不到策略的。

                        boolean checkOk = TimerCheckMain(i);
                        //add 2024.7.29 最可能是网络导致检测失败，此时count-1下次重新检测
                        if(!checkOk && i > 0)
                            i--;

                        if (i == 2 * 60 * 3)//add by gwb;3小时一个轮回。
                            i = 0;

                        try {
                            Thread.sleep(30000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }).start();
        }
        ToastUtil.log("timerThink start end");
    }

    //第一个测试是ssetRepeating重复触发闹钟
    @RequiresApi(api = Build.VERSION_CODES.M)
    void newTimerTask(){
        // 获取 AlarmManager
        AlarmManager alarmManager = (AlarmManager) EMMApp.mApp.mainContext.getSystemService(Context.ALARM_SERVICE);

        // 创建一个 PendingIntent，用于启动定时任务
        Intent intent = new Intent(EMMApp.mApp.mainContext, TimerReceiver.class);
        EMMApp.mApp.mainContext.sendBroadcast(intent);//先启动一次，后面再定时器
        PendingIntent pendingIntent = PendingIntent.getBroadcast(EMMApp.mApp.mainContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        // 设置定时任务的间隔时间为 20 秒，不求精准的话，时间误差较大。但定时任务能执行就好，这里稍微设置短一点时间
        long intervalMillis = 20 * 1000;
        // 设置重复执行定时任务，根据实际需求选择合适的重复类型，这里使用 RTC_WAKEUP 实现精确唤醒
       // alarmManager.setAndAllowWhileIdle();setRepeating
        ToastUtil.log("12312311111");//还没试过 setInexactRepeating
        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis(), intervalMillis, pendingIntent);
    }

    /**
     * @author  fsy
     * @date 2023/8/28 18:06
     * @description  只是暂时这样，用一段时间看看效果
     * 第二个测试是只触发一次闹钟触发最后开启Timer服务，服务中重复任务，疑惑：这样我好像也不需要这个闹钟啊
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    void newTimerTask2(){

        ToastUtil.log("newTimerTask2 AlarmManager TimerReceiver");//还没试过 setInexactRepeating
        // 获取 AlarmManager
        AlarmManager alarmManager = (AlarmManager) EMMApp.mApp.mainContext.getSystemService(Context.ALARM_SERVICE);
        // 创建一个 PendingIntent，用于启动定时任务
        Intent intent = new Intent(EMMApp.mApp.mainContext, TimerReceiver.class);
        EMMApp.mApp.mainContext.sendBroadcast(intent);//先启动一次，后面再定时器

        if(1==1)
            return;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(EMMApp.mApp.mainContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        // 设置定时任务的间隔时间为 20 秒，不求精准的话，时间误差较大。但定时任务能执行就好，这里稍微设置短一点时间
        long intervalMillis = 20 * 1000;
        // 设置重复执行定时任务，根据实际需求选择合适的重复类型，这里使用 RTC_WAKEUP 实现精确唤醒
        // alarmManager.setAndAllowWhileIdle();setRepeating
        ToastUtil.log("1231234444444");//还没试过 setInexactRepeating
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + intervalMillis, pendingIntent);
        }

    }
}

class UsbSetting {
    final private static String TAG = "UsbSetting";

    public static void AllowUseUsb() {    //允许使用USB
        Command.command("setprop persist.sys.usb.config mtp,adb");
        NetDataHub.get().addLog("CheckEquipManage----允许使用USB!");
    }

    public static void DisallowUseUsb() {   //禁止使用USB
        Command.command("setprop persist.sys.usb.config none");
        NetDataHub.get().addLog("CheckEquipManage----禁止使用USB!");
    }
}

class Command {
    final private static String TAG = "Command";

    public static void command(String com) {
        try {
            Log.i(TAG, "Command : " + com);
            Runtime.getRuntime().exec(com);
            //          NetDataHub.get().addLog("CheckEquipManage---111111111111111111111");
        } catch (IOException e) {
            // TODO Auto-generated catch block
            NetDataHub.get().addLog("CheckEquipManage---" + e.toString());
            e.printStackTrace();
        }
    }
}