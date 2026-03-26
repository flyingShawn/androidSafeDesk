package com.grampus.hualauncherkai.service;

import static com.grampus.hualauncherkai.UI.MainActivity.g_bAllowSetting;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.Instrumentation;
import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMFloatWindowService;
import com.grampus.hualauncherkai.Receiver.WifiHub;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.NotificationUtil;
import com.grampus.hualauncherkai.util.ScreenUtils;
import com.grampus.hualauncherkai.util.ToastUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.util.List;

/**
 * 这个服务属于系统级别辅助服务 需要在设置里去手动开启 和平常app里
 * 经常使用的service 是有很大不同的 非常特殊
 * add by fsy 2021.8.8
 */
@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
public class EMMAccessibilityService extends AccessibilityService {
    public EMMAccessibilityService() {
    }

    public static EMMAccessibilityService mService;

    public static synchronized EMMAccessibilityService getInstance(){
        if(mService == null){
            ToastUtil.errlog("error!!! ---- 辅助服务未启动！！！");
            mService = new EMMAccessibilityService();
            ToastUtil.errlog("error!!! ---- 辅助服务未启动！！！");
        }
        return mService;
    }

    public static void GlobalBackToHome() {
        if(mService != null)
            mService.performGlobalAction(GLOBAL_ACTION_HOME);
    }

    private final String TAG = "EMMA11yService";
    private void setForeground() {
        try {
            Notification notification = NotificationUtil.createServiceNotifiction(this,"终端管理辅助功能","正在运行中","EMMA11y_service");

            startForeground(11, notification);

        }catch (Exception e) {
            Log.e(TAG, "setForeground------error:"+e.toString() );
        }
    }

    private void readNACAndConnect() {

        try {
            //测试 在服务中 读取文件中的策略      //测试无问题
            Object NACAddrObj = Save.readFile(this, "NACAddr");  //add by fsy 2021.12.20
            if (NACAddrObj != null) {
           //     AndroidPolicy.NACAddr0 = (String) NACAddrObj;
            //    Log.w(TAG, "==NACAddr0 = " + AndroidPolicy.NACAddr0);

                NetDataHub.NACAddr = (String) NACAddrObj;
                Log.w(TAG, "==NACAddr0 = " + NetDataHub.NACAddr);
            }

        } catch (Exception e) {
            Log.w(TAG, "EMMA11y error " + e.toString());
        }

    }
    public void openMainActivity () {
        MainActivity.startActivity(this);
    }

    /**
     * AccessibilityService 这个服务可以关联很多属性，这些属性 一般可以通过代码在这个方法里进行设置，
     * 如果很复杂比如需要初始化广播之类的工作 都可以在这个方法里写。
     */
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.w(TAG, "EMMAccessibilityService---onServiceConnected---- " );
        setForeground();
        mService = this;
        openMainActivity();
        EMMApp.mApp.hasfirstAutoStarted = false;

        readNACAndConnect();  //显注掉，几次辅助服务起来后面就无效了，不知是否这里原因
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.w(TAG, "EMMAccessibilityService---onStartCommand---- " );
        return super.onStartCommand(intent, flags, startId);
    }

    public static boolean isStart() {
        return mService != null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "EMMAccessibilityService---onCreate--");
    }
    @Override
    public void onInterrupt() {
        Log.i(TAG, "EMMAccessibilityService---onInterrupt--" );
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.w(TAG, "EMMAccessibilityService--------onUnbind-- ");
        mService = null;

        stopForeground(true);

        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "MyAccessibilityService------onDestroy ------ ");
        mService = null;
        stopForeground(true);
    }

    public boolean isAutoAgree = false;
    /**
     * 当你这个服务正常开启的时候，就可以监听事件了，当然监听什么事件，监听到什么程度 都是由给这个服务的属性来决定的，
     * 监控时不需要用这个监听，我会主动发起调用
     */
    //@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        try{
            //辅助服务开启，一个扩展坞上的鼠标键盘都不能控制了
            if("XBHV811".equalsIgnoreCase(Build.BRAND))
                return;
               switch (event.getEventType()) {
                //typeNotificationStateChanged|typeWindowStateChanged|typeWindowContentChanged
                //原来是TYPE_WINDOWS_CHANGED
                //TYPE_VIEW_CLICKED  TYPE_VIEW_TEXT_CHANGED
/*
                case AccessibilityEvent.TYPE_ANNOUNCEMENT://TYPE_VIEW_CLICKED 有些设备的默认桌面也是有这个格式的，导致在默认桌面上不能滑动
                    NetDataHub.addLog1("forbidUI----TYPE_ANNOUNCEMENT");
                    if(NetDataHub.get() != null) {
                        if (!NetDataHub.get().isfilterAndBack())
                            return;
                    }
                    for (int i = 0; i < 5 ; i++) {
                        performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
                        Thread.sleep(100);
                    }
                    return;

                case AccessibilityEvent.TYPE_VIEW_HOVER_ENTER://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_VIEW_HOVER_ENTER");
                case AccessibilityEvent.TYPE_VIEW_HOVER_EXIT:
                    NetDataHub.addLog1("forbidUI----TYPE_VIEW_HOVER_EXIT");
                case AccessibilityEvent.TYPE_VIEW_SELECTED://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_VIEW_SELECTED");
                case AccessibilityEvent.TYPE_TOUCH_EXPLORATION_GESTURE_START://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_VIEW_HOVER_EXIT");
                case AccessibilityEvent.TYPE_TOUCH_EXPLORATION_GESTURE_END://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_TOUCH_EXPLORATION_GESTURE_END");

                case AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY");
                case AccessibilityEvent.TYPE_GESTURE_DETECTION_START://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_GESTURE_DETECTION_START");
                case AccessibilityEvent.TYPE_GESTURE_DETECTION_END://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_GESTURE_DETECTION_END");
                case AccessibilityEvent.TYPE_TOUCH_INTERACTION_START://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_TOUCH_INTERACTION_START");
                case AccessibilityEvent.TYPE_TOUCH_INTERACTION_END://TYPE_VIEW_CLICKED
                    NetDataHub.addLog1("forbidUI----TYPE_TOUCH_INTERACTION_END");

                case AccessibilityEvent.TYPE_VIEW_CLICKED://TYPE_VIEW_CLICKED

                case AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED://TYPE_VIEW_CLICKED  //typeAllMask
 */          //     case AccessibilityEvent.TYPES_ALL_MASK:
                    //Test 测试，测试在mainActivity不在活动的情况下
              //      testBack("打印");

                    //     findEMMClick(getRootInActiveWindow(),"EMM");
                case AccessibilityEvent.TYPE_ANNOUNCEMENT: //Honeywell 禁用
                    if (!Build.BRAND.equalsIgnoreCase("Honeywell") ) //不是honeywell ，结束，意思就是 honeywell惠州下面的禁用判断
                        break;
//                    if (!Build.BRAND.equalsIgnoreCase("Hisense") )
//                        break;
                case AccessibilityEvent.TYPE_WINDOWS_CHANGED://TYPE_VIEW_CLICKED
                    if(isAutoAgree)
                    {
                        Log.i(TAG, "isAutoAgree = true ");
                        return;
                    }
                    if(EMMApp.g_bUseHuaWeiMDM||EMMApp.s_bUseHonorMDM )//|| EMMApp.s_bDeviceOwner
                    {
                        Log.i(TAG, "设备管理员==================== ");
                        /*
                        AccessibilityNodeInfo info = getRootInActiveWindow();
                        if(!"com.grampus.hualauncherkai".equals(info.getPackageName()))
                            NetDataHub.get().addLog("forbidUI1----fbdText：" + info.getText()+"|"+info.getClassName()+"|"+info.getViewIdResourceName()+"|P:"+info.getPackageName());
                        */
                    //    if("com.hihonor.hndockbar".equals(info.getViewIdResourceName())  || "com.hihonor.hndockbar:id/fl_floatwindow".equalsIgnoreCase(info.getViewIdResourceName()))
                    //        return;
                        return;
                    }

//                    Log.i(TAG, "TYPE_WINDOWS_CHANGED");
                    if(NetDataHub.get() != null){

                        if(!NetDataHub.get().isProtectSetting())
                            return;
                        if(NetDataHub.get().isCtrlApp()||NetDataHub.get().isCtrlWifi()) {
/*
*/
// 2022.11.30 六院测试
                            runForbidSystemUI();
                        }
                    }
            }
        }catch (Exception e){
            Log.e(TAG, "onAccessibilityEvent error---"+e.toString());
        }
    }

    /**
    * @author  fsy
    * @date    2022/12/6 13:38
    * @return
    * @description  方法移出来，走循环就是因为下拉界面，可以手按着不松，需要一直需要返回
    */
    private void runForbidSystemUI() {
        if(EMMApp.mApp.homeType == 0) {
            //startForbidSystemUI();
            new Thread(new Runnable() { // 匿名类的Runnable接口
                @Override
                public void run() {
                    startForbidSystemUI();
                }
            }).start();

        }else if(EMMApp.mApp.homeType == 1) {
            AccessibilityNodeInfo rowNode = getRootInActiveWindow();
            forbidSystemUI(rowNode);
        }
    }

    public void startForbidSystemUI() {
        AccessibilityNodeInfo rowNode1 = getRootInActiveWindow();
        int i=0;

        int nSleepTime =  EMMApp.mApp.isTablet ? 500 : 50;
        int nMaxCount =  200;
        NetDataHub.addLog1("forbidUI1----break test1 " + DateUtil.getCurrentMillTime());
        //  NetDataHub.addLog1("forbidUI1-----break test2 " );

        //如果黑屏---跳过管控
        if(rowNode1!=null&&"com.android.systemui".equals(rowNode1.getPackageName())){

            while (forbidSystemUI(rowNode1)&& !EMMApp.mApp.screenLock ) {
                if(i++>nMaxCount) {//防止循环太多次出故障 1000   00
                    NetDataHub.addLog1("forbidUI1----break nMaxCount：" + nMaxCount);
                    break;
                }
                //---解锁再恢复，参数在 ActionReceiver 中监听改动
                rowNode1 = getRootInActiveWindow();
                try {
                    Thread.sleep(nSleepTime);
                } catch (InterruptedException e) {
                    ToastUtil.errlog("forbidUI1----error InterruptedException");
                    //    Log.e(TAG, "TYPE_WINDOWS_CHANGED error---"+e.toString());
                }
                NetDataHub.addLog1("forbidUI1----while sleep end " + DateUtil.getCurrentMillTime() );
            }
            NetDataHub.addLog1("forbidUI1----out break i：" + i+"|"+"|time:"+ DateUtil.getCurrentMillTime());
        }
        else
            forbidSystemUI(rowNode1);
        NetDataHub.addLog1("forbidUI1----out if i：" + i+"|"+"|time:"+ DateUtil.getCurrentMillTime());
    }


    /**
     * @author  fsy
     * @description  首先判断包名时systemui和settings相关才会进入
     * 下拉界面以wifi_combo辨认，未连接wifi时显示为"WLAN"
     * 非白名单下的wifi界面以 白名单内的wifi+android:id/title辨认，为例适配多种设备，这里的逻辑非常麻烦，处理不好就会造成某些情况失效或者无限返回
     * 如果有循环查找，返回false会结束，return true会终止遍历
     */
    public boolean forbidSystemUI(AccessibilityNodeInfo info){
        try{
            //Log.i(TAG, "fbdText：" + info.getText()+"|"+info.getClassName()+"|"+info.getViewIdResourceName()+"|P:"+info.getPackageName());
            if(info==null)
                return false;

            NetDataHub.addLog1("forbidUI1----fbdText：" + info.getText()+"|"+info.getClassName()+"|"+
                    info.getViewIdResourceName()+"|P:"+info.getPackageName()+"|time:"+ DateUtil.getCurrentMillTime());
            String packageName = (String) info.getPackageName();

//            if("com.android.packageinstaller".equals(packageName))
//            {
//                g_bAllowSetting = false;
//            }
            //五官科 Honeywell 要求取消掉安装完成阻止设置，只能在这里取消
            if("com.android.packageinstaller".equals(packageName)) {
                NetDataHub.addLog1("packageinstaller---return---fbdText：" + info.getText()+"|"+info.getClassName()+"|"+
                        info.getViewIdResourceName()+"|time:"+ DateUtil.getCurrentMillTime());
                EMMApp.mApp.canOnlySettings = true;

                /**
                 * 如果有人在安装其它应用结束，不进我们的界面，是可以进设置的。
                 * 如果有人发现了，再改，这里改了是不是可能触发空指针异常、泄露之类的，因为这两生命周期不同
                 */
                //    if(MainActivity.getInstance() != null)
                //        MainActivity.getInstance().allowSetting(60*1000);
                return true;
            }


            //Log.i(TAG, "g_bAllowSetting|"+ g_bAllowSetting +"|");
            //锁屏界面可以通过广播状态来判断，不需要这个wifi_combo了吧//暂时还得要
            if ("com.android.systemui".equals(packageName)||packageName.indexOf("systemui.plugin")>1)
            {
                if("输入密码".equals(info.getText())||"紧急呼叫".equals(info.getText())) {

                    NetDataHub.addLog1("输入密码----防止return" + ScreenUtils.isScreenLocked(EMMApp.mApp));
                    return false;
                }

                String viewIdResourceName = info.getViewIdResourceName();

                //Log.i(TAG, "g_bAllowSetting|"+ g_bAllowSetting +"|1111");
                //NetDataHub.addLog1("EMMService screenLock = "+EMMApp.getInstatnce().screenLock +"getViewIdResourceName = "+info.getViewIdResourceName()+"|||"+info.getText());
                //    if(!EMMApp.getInstatnce().screenLock)//麻烦，联新PDA不能用这个简单的方式  //22.9.9联想也不能走这个
                //    {
                //*2022.7.14 外星人用下面这个不好用         //联想的一定要走下面这个  新发现 wifi关闭状态下不是这个控件
                if("com.android.systemui:id/wifi_combo".equals(viewIdResourceName) || "com.android.systemui:id/slider".equals(viewIdResourceName)
                    || "com.android.systemui:id/expandableNotificationRow".equals(viewIdResourceName)  //大连
                )
                {
                    //Log.i(TAG, "wifi_combo----g_bAllowSetting|"+ g_bAllowSetting +"|2222");
                    //*/

                    NetDataHub.addLog1("forbidUI1--返回桌面--GLOBAL_ACTION_BACK:" + viewIdResourceName);
                    backToHome();
                    return true;
                }
                else if("com.android.systemui:id/notification_panel".equals(viewIdResourceName) && ScreenUtils.isScreenLocked(this)) {//屏幕亮度   android.widget.SeekBar
                    NetDataHub.addLog1("forbidUI3---返回桌面--GLOBAL_ACTION_BACK ScreenLocken");
                    backToHome();
                    return true;
                }
                //
                //wifi未连接时候的样子 add by fsy 2022.11.28    contentEquals括号里为null是竟然还会报错，不如用equals
                else if("WLAN".equals(info.getText())&&"com.android.systemui:id/tile_label".equals(viewIdResourceName))
                {
                    NetDataHub.addLog1("WLAN----返回桌面----g_bAllowSetting|"+ g_bAllowSetting +"|33333");
                    backToHome();
                    return true;
                }
                else if("移动终端安全管理系统".equals(info.getText()))//通知栏，必定有我们的通知
                {
                    NetDataHub.addLog1("EMM-----返回桌面----g_bAllowSetting|"+ g_bAllowSetting +"|33333");
                    backToHome();
                    return true;
                }
                else if( ScreenUtils.isScreenLocked(this) && Build.BRAND.equalsIgnoreCase("Honeywell"))//锁屏状态下直接接着锁屏,honeywell先这样测试一下
                {//honeywell 锁屏状态下
                //    lockScreen();
                }
                //*           //2022.3.2 联新PDA上，判断EMMApp.getInstatnce().screenLock，在多任务界面不行，判断有误
                for (int i = 0; i < info.getChildCount(); i++) {

                    //返回false就是没找到，继续遍历找下一个，一直找完
                    if(forbidSystemUI(info.getChild(i)))
                        return true;
                }
//*/
            }
            else if ("com.android.settings".contentEquals(packageName)) {   //找到wifi设置界面则返回false
            //    Log.i(TAG, "getPackageName|"+ info.getPackageName() +"|");
                NetDataHub.addLog1("EMM-----settings|"+ packageName + "|allow:" + g_bAllowSetting);
                if(EMMApp.mApp.canOnlySettings)
                    return true;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    NetDataHub.addLog1("forbidUI1----getWindow：" + info.getWindow()+"|"+info.getWindowId()+"|"+
                            info.getActions());
                    AccessibilityWindowInfo window = info.getWindow();
                    if(window.getTitle().equals("日期和时间")){
                          //  g_bAllowSetting = true;
                        NetDataHub.addLog1("forbidUI1----getWindow：日期和时间" );
                        return true;
                    }
                    //五官科----音量设置，名称是设置面板
                    else if(window.getTitle().equals("设置面板")){
                          //  g_bAllowSetting = true;
                            NetDataHub.addLog1("forbidUI1----getWindow：音量---设置面板" );
                            return true;
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    NetDataHub.addLog1("forbidUI1----getPaneTitle：" + info.getPaneTitle());
                }

                //note by fsy 2025.1.9 这里好像也做个允许悬浮框的作用了，已经没啥用了的样子， 不要去细理解里面的代码了，可以改掉
                if(g_bAllowSetting) {          //非白名单  或者是申请悬浮请求  还有跳转设置wifi的时候 跳转设置时间和日期的时候 if(!g_isWhiteWifi|| g_bAllowSetting)

                    if(info.getText()!=null) {
                        filterAndBack(info);       //例外在这里设置，找到例外，return fasle，文件文字节点就在这找，不会再往下一层了
                        return false;
                    }
//*
                    //未找到，继续遍历子窗口，无子窗口则返回true;
                    for (int i = 0; i < info.getChildCount(); i++) {
                        if(info.getChild(i)!=null){
                            if(!forbidSystemUI(info.getChild(i)))
                                return false;
                        }
                    }
//*/
/*直接允许控制
                    for (int i = 0; i < info.getChildCount(); i++) {
                        if(info.getChild(i)!=null){
                        //    Log.i(TAG, "i|"+ i +"|Count|"+ info.getChildCount());
                            if(filterAndBack(info.getChild(i)))
                                return true;
                        }
                    }
                    NetDataHub.addLog1("-在白名单外，发现setting,返回true,继续执行,找一下有无wifi界面" );
                    //*/
                    return true;
                }
                backToHome();
                return true;//该改false吧      好像不用
            }
        }catch (Exception e){
            Log.e(TAG, "forbidSystemUI error---"+e.toString());
        }
    //    NetDataHub.addLog1("--Text：" + info.getText()+"|"+info.getPackageName()+"无发现，返回false");
        return false;
    }

    private void turnBack() {
        if(EMMApp.mApp.homeType == 0){
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
        }else if(EMMApp.mApp.homeType == 1){
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
            openMainActivity();//12.5test
        }
    }
    private void backToHome() {
        if(EMMApp.mApp.screenLock)
        {
            ToastUtil.debugLog("锁屏界面，不触发返回");
            return;
        }
        if(EMMApp.mApp.homeType == 0){
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
            performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);//2022.11.30  12.5原来从设置返回不要回桌面的
        }else if(EMMApp.mApp.homeType == 1){
        //    performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
        //    performGlobalAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS);
            openMainActivity();//12.5test
        }
    }

    //测试失败，先搁置
    private void showWarnWindow() {
        Log.e(TAG, "forbidSystemUI -----------showWarnWindow");
     //   EMMForbidWindowManager.createSysuiWarnWindow(EMMApp.getInstatnce().mainContext);
    }

    /**
    * @author  fsy
    * @date    2022/12/6 14:41
    * @description  设置检测，检测到wifi白名单内容信息，允许输入密码，不会阻止。其他例外也可以加在这里
    */
    private void filterAndBack(AccessibilityNodeInfo info) {
        try {
           // Log.w(TAG, "ViewIdResourceName：" + info.getViewIdResourceName() + "|WifiHub.wifiSsid:" + WifiHub.wifiSsid + "|getText:" + info.getText());
           // NetDataHub.get().addLog("Text：" + info.getText() + "|" + info.getClassName() + "|" + info.getViewIdResourceName() + "|D:" + info.getContentDescription());
            //测试四台不同品牌设备，WIFI界面内部是title
            String title = (String) info.getText();
            ///*如果标题是 白名单内的 ，不返回，这是为了输密码界面

            if (checkInWiFiList(title)) {
                if (EMMFloatWindowService.isShowWifiControl())
                    EMMFloatWindowService.getInstance().reqShow = false;
                //      NetDataHub.addLog1("emm发现设置wifi界面--返回fasle,不再执行" );

            } else if (WifiHub.wifiSsid.equals(title) && ("android:id/title").equals(info.getViewIdResourceName())) {

                if (EMMFloatWindowService.isShowWifiControl())
                    EMMFloatWindowService.getInstance().reqShow = false;
                NetDataHub.addLog1("emm发现设置wifi界面-----不再执行" );
                  //如果再子窗口找到了wifi名，不处理，如果遍历完都没有，则响应返回；
            } //在测试的荣耀设备上是这样，未有更多机型测试
            else if ("WLAN".equals(title) && ("android:id/action_bar_title".equals(info.getViewIdResourceName()))) {

                if (EMMFloatWindowService.isShowWifiControl())
                    EMMFloatWindowService.getInstance().reqShow = false;
                NetDataHub.addLog1("emm发现设置action_bar_title---不再执行" );

            } else if ("显示在其他应用的上层".equals(title)) {
                NetDataHub.addLog1("emm发现显示在其他应用的上层---不再执行");

            } else {
                // Log.w(TAG, "---直接返回--");
                //部分横屏过宽，可以左侧选项，右侧设置，左右侧设置不同，以后再考虑
                NetDataHub.addLog1("emm未发现设置wifi界面--返回桌面---不再执行");
                backToHome();
            }
        } catch (Exception e){
            Log.e(TAG, "filterAndBack error---"+e.toString());
        }
    }

    private boolean checkInWiFiList(String wifiName) {
        try {
            if(wifiName==null||wifiName.isEmpty())
                return false;
            String wifiListString = (String) Save.readFile(EMMApp.mApp.mainContext, "wifiList");
            JSONArray wifiList = new JSONArray(wifiListString);
            if(wifiList.length()<1) {
                return true;//未设置白名单？
            }

            for (int i = 0; i < wifiList.length(); i++)
            {
                JSONObject one = wifiList.getJSONObject(i);
                String name1=one.getString("Name1");
                if(wifiName.equalsIgnoreCase(name1))
                {
                    return true;
                }
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("CheckInWiFiList error：" + e.getMessage());
        }
        return false;
    }

    // 使用Root权限执行input命令
    private void executeWithRoot(int x, int y, int xPos, int yPos, int duration) {
        try {

            // 坐标约束逻辑（与原方法保持一致）
            float nDensity = EMMApp.mApp.density;
            if (EMMApp.mApp.noScale) nDensity = 1.0f;

            // 处理X坐标
            x = Math.max(15, x);
            xPos = Math.max(15, xPos);
            int xMax = (int)(EMMApp.mApp.viewWidth * nDensity) - 15;
            xPos = Math.min(xPos, xMax);

            // 处理Y坐标
            yPos = Math.max(15, yPos);
            int yMax = (int)(EMMApp.mApp.viewHeight * nDensity) - 15;
            yPos = Math.min(yPos, yMax);

            // 构建命令
            String command;
            if (x == xPos && y == yPos) {
                // 点击操作
                command = String.format("input tap %d %d", x, y);
            } else {
                // 滑动操作（duration单位为ms）
                command = String.format("input swipe %d %d %d %d %d",
                        x, y, xPos, yPos, duration);
            }

            ToastUtil.log("command: " + command);
            // 执行Root命令
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());

//            os.writeBytes("setenforce 0\n"); // 临时关闭SELinux限制
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            process.waitFor();
        } catch (Exception e) {
            ToastUtil.showLog("Root command failed: " + e.getMessage());
        }
    }

    public void handleSwipe(int nDirection)
    {
        DisplayMetrics dm =new DisplayMetrics();
        WindowManager manager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        manager.getDefaultDisplay().getRealMetrics(dm);

        int midPixelY = dm.heightPixels / 2;
        int midPixelX = dm.widthPixels / 2;
        int nTime = 500;
        if(nDirection==0)   //左滑
        {
            dispatchGesture( dm.widthPixels*2/3, midPixelY, 0, midPixelY, nTime);
        }
        else if(nDirection==1)//这是滑到左边页，其实是从左往右滑动  是右滑
        {
            dispatchGesture(dm.widthPixels/3, midPixelY, dm.widthPixels, midPixelY, nTime);
        }
        else if(nDirection==2)
        {
            dispatchGesture( midPixelX, dm.heightPixels*2/3, midPixelX, dm.heightPixels/3, nTime);
        }
        else if(nDirection==3)//这是滑倒上面，其实是从上往下滑   下滑
        {
            dispatchGesture( midPixelX, dm.heightPixels/3, midPixelX, dm.heightPixels*2/3, nTime);
        }
    }

    AccessibilityNodeInfo findNodeByXY(AccessibilityNodeInfo node, int x, int y) {
        if (node == null) return null;

        Rect rect = new Rect();
        node.getBoundsInScreen(rect);

        if (!rect.contains(x, y)) return null;

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            AccessibilityNodeInfo result = findNodeByXY(child, x, y);
            if (result != null) return result;
        }

        return node;
    }

    //  使用Instrumentation（需要INSTRUMENTATION权限）
    private void injectWithInstrumentation(int x, int y, int xPos, int yPos) {
        try {
            Instrumentation instrumentation = new Instrumentation();

            ToastUtil.debugLog("injectWithInstrumentation" );
            // 注入按下事件
            instrumentation.sendPointerSync(MotionEvent.obtain(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis(),
                    MotionEvent.ACTION_DOWN,
                    x, y, 0
            ));

            // 滑动中间点
            if (x != xPos || y != yPos) {
                instrumentation.sendPointerSync(MotionEvent.obtain(
                        SystemClock.uptimeMillis(),
                        SystemClock.uptimeMillis() + 100,
                        MotionEvent.ACTION_MOVE,
                        xPos, yPos, 0
                ));
            }

            // 注入抬起事件
            instrumentation.sendPointerSync(MotionEvent.obtain(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis() + 200,
                    MotionEvent.ACTION_UP,
                    xPos, yPos, 0
            ));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 滑动轨迹
     * 注意7.0以上的手机才有此方法，请确保运行在7.0手机上
     * 2021.11.13 更新滑动时间由管理机传递过来
     */
    public void dispatchGesture(int x, int y, int xPos, int yPos, int nTime) {
        try {
            if (EMMApp.mApp.isRoot) {
                ToastUtil.debugLog("isRootAvailable: true" );
                executeWithRoot(x, y, xPos, yPos, nTime);
                return;
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                return;
            }

            if(EMMApp.mApp.gestureType == 2)
            {
	  			AccessibilityNodeInfo root = getRootInActiveWindow();
	            if(root == null)
                	ToastUtil.debugLog("dispatchGesture  getRootInActiveWindow failed" );

                AccessibilityNodeInfo node = findNodeByXY(root, x, y);
                while (node != null && !node.isClickable()) {
                    node = node.getParent();
                }
                if(node != null)
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return;
            }

            if(EMMApp.mApp.gestureType == 3)
            {
                injectWithInstrumentation(x, y, xPos, yPos);
            }

            GestureDescription.Builder gestureBuilder = new GestureDescription.Builder();
            Path path = new Path();
            if(nTime != 500)
                nTime = nTime / 2;
     //       if(nTime>200)
     //           nTime -= 100;

            nTime = Math.max(nTime, 50);

            if (x == xPos && y == yPos) {
                // Tap
                path.moveTo(x, y);
                if(EMMApp.mApp.gestureType == 1)    //尝试“微小滑动代替点击”
                    path.lineTo(x + 1, y + 1);

                GestureDescription.StrokeDescription clickStroke =
                        new GestureDescription.StrokeDescription(path, 0, nTime);
                gestureBuilder.addStroke(clickStroke);

            }
            else
            {
                float nDensity  = EMMApp.mApp.density;
                if(EMMApp.mApp.noScale)
                {
                    nDensity = 1.0f;
                }

                int xMax = (int)(EMMApp.mApp.viewWidth * nDensity)-15;
                int yMax = (int)(EMMApp.mApp.viewHeight *nDensity)-15;

                x = Math.max(15, Math.min(x, xMax));
                y = Math.max(15, Math.min(y, yMax));
                xPos = Math.max(15, Math.min(xPos, xMax));
                yPos = Math.max(15, Math.min(yPos, yMax));

                path.moveTo(x , y);
                path.lineTo(xPos, yPos);

                ToastUtil.debugLog("Simulating line gesture---x=" + x + ", y=" + y + "|xPos=" + xPos + ", yPos=" + yPos + ", duration=" + nTime);
                GestureDescription.StrokeDescription clickStroke;
                //听说 有些 ROM 对 非 0 的 startTime 处理有问题
                if(EMMApp.mApp.gestureType == 1)
                    clickStroke = new GestureDescription.StrokeDescription(path, 0, nTime);
                else
                    clickStroke = new GestureDescription.StrokeDescription(path, 10, nTime);

                gestureBuilder.addStroke(clickStroke);
            }
            boolean result = dispatchGesture(
                    gestureBuilder.build(),
                    null,
                    null
            );
            ToastUtil.debugLog( "Gesture dispatched, result=" + result);
        }catch (Exception e) {
            ToastUtil.showLog("dispatchGesture--exception:" + e.toString());
        }
    }

    /**
     * 长按指定位置
     * 注意7.0以上的手机才有此方法，请确保运行在7.0手机上
     */
    public void dispatchGestureLongClick(int x, int y) {
        try {

            Path path = new Path();
            path.moveTo(x - 1, y - 1);
            path.lineTo(x, y - 1);
            path.lineTo(x, y);
            path.lineTo(x - 1, y);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription
                        (path, 0, 800)).build(), null, null);
            }
        }catch (Exception e) {
            ToastUtil.showLog("dispatchGestureLongClick---exception:" + e.toString());
            Log.e(TAG, "dispatchGestureLongClick-------- "+e.toString() );
        }
    }


    //时间再延长，到3秒钟
    public boolean rycleFindClick(String... text){
        try {
            for (int i = 0; i <30 ; i++) {
                for(String temp:text)
                    if(findTextClick(getRootInActiveWindow(),temp))
                        return true;
                if(i==29) {
                  //  Log.w(TAG, "查找------" + text + "------ 失败");
                    return false;
                }
                Thread.sleep(100);
            }
            Log.w(TAG, "return------ true=" );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean isUpdateApk = false;
    public void autoUpdate() {
        // AccessibilityNodeInfo nodeInfo = getRootInActiveWindow(); //当前窗口根节点
        try
        {
            Thread.sleep(1000);
            rycleFindClick("安装","继续安装");

            Thread.sleep(500);
            rycleFindClick("允许");

            Thread.sleep(500);
            rycleFindClick("继续安装","安装");

            Thread.sleep(1000);
            rycleFindClick("由系统确定");
            Thread.sleep(2000);
            rycleFindClick("打开");
        }catch (Exception e){

        }
    }

    public void findReboot( AccessibilityNodeInfo info) {

        ToastUtil.log("findReboot Text：" + info.getText()+"|"+info.getClassName()+"|"+info.getViewIdResourceName()+"|P:"+info.getPackageName()+"|:"+info.getChildCount());

        ToastUtil.log("findReboot info：" + info.isEnabled()+"|"+ info.isClickable() );
        for (int i = 0; i < info.getChildCount(); i++) {

            info.performAction(AccessibilityNodeInfo.ACTION_CLICK);
    //        findReboot(info.getChild(i));
   //         if(findReboot(info.getChild(i)))
   //             return true;
        }

    //    info.performAction(AccessibilityNodeInfo.ACTION_CLICK);

    }

    public boolean autoShutdown() {

        // AccessibilityNodeInfo nodeInfo = getRootInActiveWindow(); //当前窗口根节点
        try
        {
            Thread.sleep(1000);

            ToastUtil.log( "autoShutdown   1 ");
            AccessibilityNodeInfo nodeInfo = getRootInActiveWindow();
            ToastUtil.log( "autoShutdown   2 ");
            if (nodeInfo == null)
                    return false;

            List<AccessibilityNodeInfo> nodes = nodeInfo.findAccessibilityNodeInfosByViewId("androidhwext:id/hw_new_global_actions_view");
            ToastUtil.log( "autoShutdown   3 ");
            if (nodes == null || nodes.isEmpty())
                return false;
            ToastUtil.log( "autoShutdown: " + nodes + ", " + nodes.size() + ", ");

            for (AccessibilityNodeInfo node : nodes) {
                ToastUtil.log("000000Text：" + node.getText()+"|"+"|"+node.getViewIdResourceName() + "|P:"+node.getPackageName()+"|:"+getPackageName());
                ToastUtil.log("node：" + node.isEnabled()+"|"+ node.isClickable() +"|"+ node.getChildCount() );
                if (node.isEnabled() && node.isClickable()) {
                //    node.performAction(AccessibilityNodeInfo.ACTION_CLICK);

                    for (int i = 0; i < node.getChildCount(); i++) {
                        findReboot(node.getChild(i));
                  //      if(findReboot(node.getChild(i)))
                  //          return true;
                    }

                    ToastUtil.log("Text：" + node.getText()+"|"+"|"+node.getViewIdResourceName()+"|P:"+node.getPackageName()+"|:"+getPackageName());
                    return true;
                }
            }

        }catch (Exception e){
            ToastUtil.log( "autoShutdown error " + e);
        }
        return false;
    }


    public void  agreeScreenCast() {

        try{
            ToastUtil.showLog("agreeScreenCast---begin");
            if(!rycleFindClick("立即开始","允许")){
                Log.w(TAG, "agreeScreenCast---继续" );
            }
            Thread.sleep(1800);
            rycleFindClick("立即开始","允许");

        } catch (Exception e) {
            Log.e(TAG,"agreeScreenCast----- error"+e.toString());
        }finally {
            isAutoAgree = false;
            Log.w(TAG,"agreeScreenCast----- end----isAutoAgree设置为false");
        }
    }


    public boolean findKey(AccessibilityNodeInfo info,String... text) {

        if(info==null)
        {
            Log.d(TAG,"(info==null)"+text);
            return false;
        }

        Log.i(TAG, "findKeyText："+ text+"|"+ info.getText()+"|"+info.getClassName()+"|P:"+info.getPackageName());

        for(String temp:text)
        {
            if(temp.equals(info.getText()))
            {
                Log.w(TAG,"findKey --成功-- "+temp);
                info.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
        }
        for (int i = 0; i < info.getChildCount(); i++) {
         if(findKey(info.getChild(i),text))
            return true;
        }
        return false;
    }

    /**
    * @author  fsy
    * @date    2022/1/11 13:22
    * @return
    * @description  做了修改，传输不定数量的Text
    */
    private boolean findTextClick(AccessibilityNodeInfo nodeInfo, String text) {

        try {
            if (nodeInfo == null)
                return false;

                List<AccessibilityNodeInfo> nodes = nodeInfo.findAccessibilityNodeInfosByText(text);

                Log.i(TAG, "findTextClick: " + text + ", "  + " ViewIdResourceName:"+nodeInfo.getViewIdResourceName());
                if (nodes == null || nodes.isEmpty())
                    return false;
                Log.i(TAG, "findTextClick: " + text + ", " + nodes.size() + ", ");
                for (AccessibilityNodeInfo node : nodes) {
                    if (node.isEnabled() && node.isClickable()) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);

                        Log.i(TAG, "Text：" + node.getText()+"|"+"|"+node.getViewIdResourceName()+"|P:"+node.getPackageName()+"|:"+getPackageName());
                        return true;
                    }
                }

        }catch (Exception e)
        {
            Log.e(TAG,"findTxtClick---"+text+"---error:"+e.toString());
        }
        return false;
    }


    public void lockScreen() {
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            if (!powerManager.isInteractive()) {
                return;
            }
        }
        performGlobalAction(GLOBAL_ACTION_POWER_DIALOG);

        try {
            Thread.sleep(500);//等待1s
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
    }

    /**
    * @author  fsy
    * @date    2022/1/7 9:17
    * @return
    * @description  自动同意开启悬浮框，设计的不好用
    */
    public void autoAgree() {

        try
        {
            Log.i(TAG, "autoAgree: EMM 悬浮框1");

            AccessibilityNodeInfo nodeInfo = getRootInActiveWindow();
            if (nodeInfo == null)
                return  ;

            rycleFindClick("EMM");
            Log.i(TAG, "autoAgree: EMM 悬浮框2");
            rycleFindClick("允许显示在其他应用上层");

            Log.i(TAG, "autoAgree: EMM" + ", "  + " ViewIdResourceName:"+nodeInfo.getViewIdResourceName());

        }catch (Exception e){

        }
    }

}
