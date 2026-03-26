package com.grampus.hualauncherkai;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.deviceManage.HonorDeviceManager;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
* @author  fsy
* @date    2022/12/6 16:36
* @return
* @description  这里保存的静态数据都是比较简单的类型，
* 没有什么需要限制的地方，就不用private和get() set()了,简洁点
*/
public class EMMApp extends Application {

    public static EMMApp mApp;
    public static final String Allwinner_QUAD_CORE_A133 = "Allwinner-QUAD-CORE A133";  //南京市中心医院 设备timerRecive 不能正常启动
    public static final String HONOR_PAD_V7 = "HONOR-KRJ2-W09";  //荣耀平板V7    六院
    public static final String LOTV_400A = "Lotvevision-LOTV400A";  //南开一种大屏 要特殊处理
    public static final String XBH_V811 = "XBHV811-XBHV811";  		//淮安洪泽人民医院，大电视机型号，点亮屏幕会报错
    public static final String T982 = "Droidlogic-t982";       //吉化医院，安卓11，超大竖屏总是要横屏才能录制
    public static final String IDEA_HUB =  "HiDPT-IdeaHUB";
    public static final String MAXHUB_MAXHUB =  "Maxhub-Maxhub";  //投屏会议平板，悬浮框功能失效，检测到wifi黑名单直接跳转
    public static final String ANDROID_TV = "MStart-MStart Android TV";  //荣耀平板V7    六院
    public static final String HiDPT_TV = "HiDPT-HiDPTAndroid Hi3751V553";  //上海大华医院
    public static final String HUAWEI_KOB2KZ_AL00 = "HUAWEI-KOB2KZ-AL00";  //一款小平板，尺寸 400 x 640

    public static final int LOGON_PORT = 16671;
    public static final int LOGON_PORT_OLD = 6671;
    public static final int REMOTE_PORT = 6674;
    public static final int CLIENT_UPLOADFILE_PORT = 6678;  //通用跟服务器上传下载数据端口
    public static final int RUN_MANAGE_FILESYSTEM_PORT = 6684;  //运维管理-文件系统端口
    public static final int SWITCH_TRANSFER_LISTEN_PORT	= 6687; //通用服务器中转数据包端口

    public boolean bFirstStartMain = true;
    public int lyACHeightDP;//桌面ly_analogClock的dp高度，要记录一下
    public int tvMaxCusHeightPixel;
    public boolean hasfirstAutoStarted = false;
    public int viewWidth;//这是除以屏幕密度之后的值，就是dp
    public int viewHeight;//远程时想要展示的窗口大小，可以不是除以基础屏幕密度
    public float density;
    public int screenDpi;
    public int displayWidth;
    public int displayHeight;

    public int equipID ;
    public int manageID ;
    public int rotateType = 0 ;
    //SCREEN_ORIENTATION
    public int m_bOriScreenOrientation = 0;     //原先横屏为1，竖屏为2，默认为0
    public boolean canOnlySettings = false;    //add by fsy 2024.3.12 只允许设置查看，给更多设置里跳转准备的
    public Context mainContext;
    public boolean settingDesktop = true;
    public boolean screenLock = true;// true;
    public boolean shouldUpdate = false;
    public boolean canSendLog = false;
    public boolean canWriteLog = false;

    public boolean startControl =false;
    public boolean canRefreshDesk = false;//ReflashDesk

    public String serverIp ="";
    public String centerServerIp ="";
    public String macAddr = "";  //macAddr
    public String diskNum = "";  //用第一次保存下来的macAddr当diskNum。没有收到服务器的冲突更改命令，不会修改。
    public String simSerialNumber = "";  //sim卡的序列号，只记一个
    public int simStatus = 0;           //sim卡获取的状态
    public String servApkVersion = "";
    public String deviceName = "";
    public String manageIp = "";

    public int  textColor = -1;//-1  #FFFFFF #000000 Color.parseColor("#000000")
    public int resultCode = -1;
    public Intent resultData = null; //add by fsy 2021.9.20
    public int g_testCount = 0;//测试截屏前几帧打日志用的，平时用都注掉
    public int homeType = 0 ; //默认0，返回都使用辅助功能.  这是为了解决某些设备返回桌面，调用辅助功能会出错的问题，已经修改过多个版本，目前不确定是否可以取消。
    public boolean isTablet = false;//判断是否是平板，平板的辅助功能下拉控制时间延迟点
    public boolean useADB = false;
    public int viewDPI = 160;
    public boolean useOldTimer = false;
    public boolean notCheckAlly = false;
    public int remoteBackHome = 0;
    public int backHomeType = 0;
    public boolean noShowEula = false;
    public boolean isRoot = false;

    public boolean isTcpPolicy = false;

    public static boolean g_bUseHuaWeiMDM = false;//add by gwb;
    public static boolean s_bUseHonorMDM= false;//add by fsy;   g_bUseHonorMDM g_bUseHuaWeiMDM
    public static boolean s_bDeviceOwner = false;//add by fsy;

    //使用有线网络、mobile网络(数据)、wifi网络
    //用一个判断是否使用wifi的网络吧。
    /**
     * @author  fsy
     * @date 2025/1/21 11:39
     * @description
     * 如果获取到策略时，当前使用的是wifi，修改变量useWifi，同时记录到文件中
     * 后面判断
     *      是禁用wifi策略，两处处理：
     *          1 是获取策略后紧接着，就检测当前使用的useWifi是否为true，如果是，则改策略变量改为fale，不要生效
     *            如果当前useWifi为false，则关闭wifi，策略生效。如果有人手动开启了wif，触发2
     *          2 wifiHub中还是会一直检测，如果wifi变动，如果当前是禁用wifi生效状态下，则直接关闭wifi
     * 同时之前没生效的禁用移动网络
     *      如果当前开启了禁用移动网络的设置        使用useWifi呢还是另外用一个变量呢，主要怕不止wifi，移动网，还是有有线网
     *          1 获取策略时，检测当前使用的useWifi是否为fasle,如果时，则改变
     *
     * 至少要保证通过数据网络，能访问到服务器的情况下，获取到了策略，代表其是可以使用数据网络的，这时我才会禁用wifi。
     */
    public boolean useWifiWork= true;    //使用wfifi
    public boolean useNoWiFiNet = false;    //使用有线网络
//    public boolean useWiredNet = false;    //使用有线网络

    public String usbDeviceName = "";   //当前插入的USB名称，目前任务默认只会有一个USB插入
    public int nManageSock = 0; //add by fsy 2023.12.8 收到新的就会更新，这种变量只要唯一一个

    public int ScreenQuality;
    public final static int TYPE_NORMAL = 1;
    public final static int TYPE_HIGH = 2;

    public static boolean androidTvFocus = false; //电视tv需要 true
    public boolean useJPG = false;
    public boolean noScale = false;
    public boolean debugMode = false;

//    public static Handler handler = null;
    @Override
    public void onCreate() {
        super.onCreate();
        mainContext = getApplicationContext();
        mApp = this;

        //HonorDeviceManager mManger = new HonorDeviceManager();
        HonorDeviceManager mManger = HonorDeviceManager.getInstance();
        int magicOsVersion = mManger.getMagicOsVersion();
        s_bUseHonorMDM = magicOsVersion > 0;

        ToastUtil.log("app onCreate magicOsVersion:"+magicOsVersion);

 //*
        String desktopPackageName = MainActivity.getDesktopPackageName(this);
        if (getPackageName().equals(desktopPackageName)) {
            settingDesktop = true;
            ToastUtil.showLog("EMM onCreate-----是默认桌面" + desktopPackageName);
        } else {
            settingDesktop = false;
            ToastUtil.showLog("EMM onCreate-----不是默认桌面" +desktopPackageName);

            HuaWeiDeviceManager instance = HuaWeiDeviceManager.getInstance();
            if(instance.isHuaWeiDevice()){
                instance.initHemListen();
            }
        }
//*/

       // activeLicense();


        try {
            // 反射加载 IslandApplication 类
            Class<?> islandAppClass = Class.forName("com.grampus.hualauncherkai.island.IslandApplication");
            java.lang.reflect.Method initMethod = islandAppClass.getMethod("init", Application.class);
            initMethod.invoke(null, this);
            ToastUtil.log("初始化 IslandApplication 成功");
        } catch (ClassNotFoundException e) {
            ToastUtil.log("未找到 IslandApplication 类（非沙箱变体）");
        } catch (Exception e) {
            ToastUtil.log("初始化 IslandApplication 失败：" + e.getMessage());
        }
//        try {
//            IslandApplication.init(this);
//        } catch (Exception e) {
//            ToastUtil.log("初始化 IslandApplication 失败");
//        }
    }

    public void openFileWithChooser(Context context, Uri fileUri, String mimeType) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(fileUri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Intent chooser = Intent.createChooser(intent, "Open With");
        try {
            context.startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No suitable apps to open this file", Toast.LENGTH_SHORT).show();
        }
    }

    public void shareFileWithChooser(Context context, Uri fileUri, String mimeType) {
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.setType(mimeType);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Intent chooser = Intent.createChooser(shareIntent, "Share With");
        try {
            context.startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No suitable apps to share this file", Toast.LENGTH_SHORT).show();
        }
    }

    public boolean getYtConfigBool(String key)
    {
        SharedPreferences sp = getSharedPreferences("ytsysconfig", MODE_PRIVATE);
        String value = sp.getString(key, "0");
        ToastUtil.log("getConfig:"+key+" value:"+value);
        return !value.equals("0") ;
    }

    public int getYtConfigInt(String key)
    {
        SharedPreferences sp = getSharedPreferences("ytsysconfig", MODE_PRIVATE);
        String value = sp.getString(key, "0");
        int nValue = 0;
        try
        {
            nValue =Integer.parseInt(value) ;
        }catch(NumberFormatException e){
            ToastUtil.log("getConfigInt---error:"+e.toString());
            nValue = 0;
        }
        ToastUtil.log("getYtSysConfig:"+key+" value:"+value);
        return nValue ;
    }

    public float getYtConfigFloat(String key,String defValue)//"1.0f"
    {
        SharedPreferences sp = getSharedPreferences("ytsysconfig", MODE_PRIVATE);
        String value = sp.getString(key, defValue);
        float fValue = 1.0f;
        try
        {
            fValue = Float.parseFloat(value) ;
        }catch(NumberFormatException e){
            ToastUtil.log("getConfigInt---error:"+e.toString());
            fValue = 1.0f;
        }
        ToastUtil.log("getYtSysConfig:"+key+" value:"+value);
        return fValue ;
    }

    public int gestureType = 0;
    public int debugPort = 0;    // 用于 adb hdc 调试的端口
    public void getAllPara() {
        ToastUtil.showLog("getAllPara------reload");
        
        useJPG = getYtConfigBool("usejpg");
        if(!useJPG)
            useJPG = getYtConfigBool("use_jpg");
        noScale = getYtConfigBool("no_scale");
        rotateType = getYtConfigInt("rotate_type")  % 4;
        if(rotateType !=0)
            useJPG = true;

   //     orientation = getYtConfigInt("orientation");
        useADB = getYtConfigBool("use_adb");

        int view_dpi = getYtConfigInt("view_dpi");  //我可以手动设置远程时想要的 dpi 比例，以获得更好的视觉比例效果
        if(view_dpi >= 72)
            viewDPI = view_dpi;

        useOldTimer = getYtConfigBool("use_old_timer");  //手动设置是否采用旧的定时器方式
        notCheckAlly= getYtConfigBool("not_check_ally");

        remoteBackHome = getYtConfigInt("remote_back_home");
        backHomeType = getYtConfigInt("back_home_type");
        debugMode  = getYtConfigBool("debug_mode");
        gestureType  = getYtConfigInt("gesture_type");
        debugPort= getYtConfigInt("debug_port");
        noShowEula= getYtConfigBool("no_show_eula");
        isRoot = isRootAvailable();
    }

    //调整视频图片方向
    public void increRotateType(){
        SharedPreferences sp = getSharedPreferences("ytsysconfig", MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
//       edit.putInt("rotate_type", EMMApp.mApp.rotateType++);
        EMMApp.mApp.rotateType++;
        ToastUtil.showLog("nRotateType:" +  EMMApp.mApp.rotateType);
        edit.putString("rotate_type", String.valueOf( EMMApp.mApp.rotateType));
        edit.commit();//apply异步  commit阻塞
    }

    /**
     * @author  fsy
     * @date 2025/3/18 16:43
     * @description
     * Magisk 标准环境 su -c command
     * 旧版 SuperSU su 0 command
     * 华为/小米等定制 ROM su -- command
     * su root
     */
    public boolean isRootAvailable() {
        boolean isRoot = false;
        try {
            Process process = Runtime.getRuntime().exec("su 0 id");//-c
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            isRoot = (line != null && line.contains("uid=0"));//(root)
            process.waitFor();
        } catch (Exception e) {
            ToastUtil.log("isRootAvailable: error:" + e );
        }
        return isRoot;
    }

}
