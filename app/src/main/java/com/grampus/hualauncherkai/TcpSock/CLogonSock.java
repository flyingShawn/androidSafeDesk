package com.grampus.hualauncherkai.TcpSock;


import static com.grampus.hualauncherkai.util.DeviceInfoUtil.getWifiMacAddress;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.Data.GlobalPara;
import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.Data.SystemDataGet;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.service.ScreenCastService;
import com.grampus.hualauncherkai.structure.ClientLocalDriver;
import com.grampus.hualauncherkai.structure.FILE_EXECMD;
import com.grampus.hualauncherkai.structure.FileAttrib;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;

public class CLogonSock extends Thread{


    //private Context context = null;

    private final String TAG = "EMMCLogonSock";

    private Socket m_socket;
    private OutputStream outputStream;
    private InputStream inputStream;
    public static CLogonSock mLogonSock;

    private BufferedOutputStream bufferedOutputStream;
    private Handler handler;

    public Handler getHandler() {
        return handler;
    }

    public static CLogonSock getInstance(){
        return mLogonSock;
    }

    public void sendFileMsg(String msg){

        sendMsg(msg,GlobalPara.WM_CLIENT_REMOTEFILECMD_MSG);
    }
    public void sendMsg(String msg, int msgWhat){

        Message message = Message.obtain();
        message.what = msgWhat;
        message.obj = msg;
        handler.sendMessage(message);
    }

    public InetAddress getLogonHost() {
        return logonHost;
    }

    public void setlogonHost(InetAddress logonHost) {
        this.logonHost = logonHost;
    }

    private InetAddress logonHost;
    private int logonPort;
    public int m_nEquipID = 0;
    public int m_nTimerCount = 0;

    private CPacket m_pack = null;

    public CPacket getPack() {
        return m_pack;
    }

    public CLogonSock(InetAddress logonHost, int logonPort) {
        super( "CLogonSock");
        try {
            this.logonHost = logonHost;
            this.logonPort = logonPort;
            mLogonSock = this;
            EMMApp.mApp.centerServerIp = logonHost.getHostAddress();
        }
        catch(Exception e) {

        }
    }

    private Activity mActivity;
    private Handler mHandler2;

    public void init(Activity activity, Handler handler)
    {
        mActivity = activity;
        mHandler2 = handler;
    }

    public String inet_ntoa(long raw) {
        /*
        return ((add & 0xff000000) >> 24) + "." + ((add & 0xff0000) >> 16)
                + "." + ((add & 0xff00) >> 8) + "." + ((add & 0xff));
                */
            byte[] b = new byte[] {(byte)(raw >> 24), (byte)(raw >> 16), (byte)(raw >> 8), (byte)raw};
            try {
                return InetAddress.getByAddress(b).getHostAddress();
            } catch(Exception e) {
                //No way here
                return null;
            }
    }

    public void OnReceiveCenterServPack(int nHeadCmd,long nReserved,ByteBuffer bodyBuf,int nManageID) {

        //System.out.println("OnReceivePack------nHeadCmd:"+nHeadCmd);

        try {
            String szManageIP = inet_ntoa(nReserved);
            if (szManageIP.equals("127.0.0.1")) {
                szManageIP = logonHost.getHostAddress();
            }
            if(!"0.0.0.0".equals(szManageIP))
                EMMApp.mApp.manageIp = szManageIP;
            EMMApp.mApp.manageID = nManageID;

            ToastUtil.log("OnReceiveCenterServPack-----nHeadCmd:" + (nHeadCmd - 1024) + "|"+ szManageIP );
            switch (nHeadCmd){

                case GlobalPara.WM_REMOTE_UNINSTALL:

                    ToastUtil.showLog("OnReceiveCenterServPack---接收卸载客户端命令");

                    mHandler2.sendEmptyMessage(MainActivity.MSG_CLEAR_DATA);
                    break;
                case GlobalPara.WM_CLIENT_LOGON_END:

                    bodyBuf.position(0);
                    m_nEquipID = bodyBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();//取四个字节，并将其转为int类型的数字
                    m_pack.m_nUniqueID = m_nEquipID;
                    NetDataHub.get().g_nEquipID = m_nEquipID;
                    Log.i("EMMScreen", "收到服务器定时器消息------WM_CLIENT_LOGON_END.");
                    NetDataHub.get().addLog("OnReceiveCenterServPack---接收登陆成功---nEquipID:" + m_nEquipID + "---------WM_CLIENT_LOGON_END.");
                    //Log.i("OnReceiveCenterServPack","-----nEquipID:" + m_nEquipID + "---------WM_CLIENT_LOGON_END.");
                    break;
                case GlobalPara.WM_ONLINE_TIMER:
                    m_nTimerCount = 0;
                    NetDataHub.get().addLog("SendTimerCmdToServ---收到定时器消息---WM_ONLINE_TIMER.");
                    break;
                case  GlobalPara.WM_CLIENT_OFF:
                    NetDataHub.get().addLog("123123 WM_CLIENT_OFF---能否收到这个消息,主动断开重连服务器");
                /*
                    Intent intent = new Intent(EMMApp.mApp.mainContext, TimerReceiver.class);
                    EMMApp.mApp.mainContext.sendBroadcast(intent);
                */
                    //    close();
                    //xfserver发来消息，现在原理，直接发一个广播，因为这个广播重复启动可能是五分钟一次，这里主动调用一次是为了速度
                    //这里主动掉用，立马就能走到发送错误，重来。
                    //正常发送错误重来，不要用sleep了，或者一个变量控制，第一次重来直接进，再来就要sleep？
//                    close();
//                    BeginConnectAndRecvTh();
                    handler.sendEmptyMessage(MSG_RESTART);
                    break;
                case GlobalPara.SCREEN_BEGIN:
                    StartScreen(szManageIP,nManageID);
                    break;
                case GlobalPara.WM_CLIENT_SET_RUN_PARA_NEW:
                    GetShouldSetRunPara();
                    break;
                case GlobalPara.WM_GET_CLIENT_YTSYSCONFIG:
                    SendClientYtSysconfigFile();
                    break;
                case GlobalPara.WM_VIEW_CLIENT_LOG:
                    ToastUtil.showLog("WM_VIEW_LOG_BEGIN");
                    uploadLogFile();
                    break;
                case GlobalPara.WM_NOTIFY_LOCK_SCREEN: {
                    ToastUtil.showLog("WM_NOTIFY_LOCK_SCREEN");

                    mHandler2.sendEmptyMessage(16);
                    break;
                }
                case GlobalPara.WM_NOTIFY_UNLOCK_SCREEN: {
                    ToastUtil.showLog("WM_NOTIFY_UNLOCK_SCREEN");
                    mHandler2.sendEmptyMessage(MainActivity.MSG_REMOVE_LOCK_WINDOW);
                    break;
                }

                case GlobalPara.WM_MANAGE_ADD_TASKSEND_NOTIFY:
                    ToastUtil.showLog("WM_MANAGE_ADD_TASKSEND_NOTIFY");
                    if(NetCtrlHub.get() != null)
                        NetCtrlHub.get().checkTaskRecv();
                    break;
                case GlobalPara.WM_CLIENT_UNIQUEID_DOUBLE:   // add by fsy 2022.4.15 DiskNum标识重复的消息
                    try {
                        NetDataHub.get().addLog("OnReceiveCenterServPack---DiskNum:" + EMMApp.mApp.diskNum);
                        if (EMMApp.mApp.mainContext != null) {
                            EMMApp.mApp.macAddr = getWifiMacAddress();//重新获取一下MAC
                            DeviceInfoUtil.setRandomDiskNum();   //设置guid
                        }
                        NetDataHub.get().addLog("OnReceiveCenterServPack---DiskNum重新获取---DiskNum:" + EMMApp.mApp.diskNum);
                    } catch (Exception e) {
                        NetDataHub.get().addLog("GlobalPara.WM_CLIENT_UNIQUEID_DOUBLE---error" + e.toString());
                    }
                    break;
                case GlobalPara.WM_CLIENT_REMOTEFILESYSTEM_GET_DRIVER:{

                    //获取文档  、图片所在位置
                    ClientLocalDriver cld= FileExplorer.getInstance().getLocalDriver();
                    ToastUtil.log("ClientLocalDriver cld " + cld);

                    if(m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_CLIENT_REMOTEFILESYSTEM_GET_DRIVER,cld.getBytes())){
                        ToastUtil.log(" DRIVER to server success " + DateUtil.getCurrentTime());
                    }
                    else
                        ToastUtil.log(" DRIVER  to server error " + DateUtil.getCurrentTime());
                }
                    break;
                case GlobalPara.WM_CLIENT_REMOTEFILESYSTEM_GET_FILE_LIST: {
                        String fileDir = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                        ToastUtil.log("m_dwCurrentPackBodySize" + m_dwCurrentPackBodySize + "| sDeskTopDir:" + fileDir + "|len:" + fileDir.getBytes().length);

                        //String fileDir = StringUtil.unicode2String(new String(buffer.array()));
                        List<FileAttrib> fileList = FileExplorer.getInstance().getFileList(fileDir);
                        byte[] fileData = FileExplorer.getInstance().getFileListBuf(fileList);
                        if (m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_CLIENT_REMOTEFILESYSTEM_GET_FILE_LIST, fileData)) {
                            ToastUtil.log(" FILE_LIST to server success " + DateUtil.getCurrentTime());
                        } else
                            ToastUtil.log(" FILE_LIST  to server error " + DateUtil.getCurrentTime());
                    }
                    break;

                case GlobalPara.WM_TRANSFMSG_MANAGESOCK: {

                        String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                        String[] parts = content.split("\\`");
                        ToastUtil.errlog("WM_TRANSFMSG_MANAGESOCK new String GBK:" + content + "|+len:" + parts.length );
                        if(parts.length == 2)
                        {
                           String strSendContent = parts[1];
                           EMMApp.mApp.nManageSock = Integer.parseInt(strSendContent);
                        }
                }
                    break;
                case GlobalPara.WM_CLIENT_REMOTEFILEUPDATE_CMD: {
                    ToastUtil.errlog("不处理这个消息了，搞得太乱了");
                }
                    break;
                case GlobalPara.WM_CLIENT_REMOTEFILESYSTEM_CMD_ALL: {

                    ByteBuffer buffer = ByteBuffer.wrap(bodyBuf.array());
                    buffer.order(ByteOrder.LITTLE_ENDIAN);
                    byte[] dirBytes = new byte[ m_dwCurrentPackBodySize];
                    buffer.get(dirBytes, 0, dirBytes.length);

                    FILE_EXECMD cmd = FILE_EXECMD.fromBytes(dirBytes);

                    ToastUtil.errlog("FILE_EXECMD:" + cmd.toString());
                    FileTranTh fileTranTh = new FileTranTh(EMMApp.mApp.manageIp,cmd.fileName1,cmd.fileName2);

                    switch (cmd.nCmd)
                    {
                        case GlobalPara.WM_CLIENT_FILECMD_SERVER_TO_CLIENT://3061
                            fileTranTh.setOpera(FileTranTh.FileOpera.DOWNLOAD);
                            break;
                        case GlobalPara.WM_CLIENT_FILECMD_CLIENT_TO_SERVER://3060
                            fileTranTh.setOpera(FileTranTh.FileOpera.UPFILE);
                            break;
                        case GlobalPara.WM_CLIENT_FILECMD_CREATE_DIR://创建文件目录
                            fileTranTh.setOpera(FileTranTh.FileOpera.CREATE);
                            break;
                        case GlobalPara.WM_CLIENT_FILECMD_DELFILE:  //删除文件
                            fileTranTh.setOpera(FileTranTh.FileOpera.DELETE);
                            break;
                        case GlobalPara.WM_CLIENT_FILECMD_DELDIR:   //删除目录
                            fileTranTh.setOpera(FileTranTh.FileOpera.DELETE);
                            break;
                    }
                    fileTranTh.start();

                    /*
                    FILE_UPDOWN file_updown = new FILE_UPDOWN();
                    file_updown.ManageIP = EMMApp.mApp.manageIp;
                    file_updown.fileName1 = cmd.fileName1;
                    file_updown.fileName2 = cmd.fileName2;
                    file_updown.ManageID = nManageID;
                    file_updown.bIsDir = cmd.nError;*/
                    //我只要 ip filename1 filename2 ，这个结构体看起来也没用啊？
                    //memcpy(cmd, pHead->pData, sizeof(FILE_EXECMD));

                }
                    break;
                /* 这几个都接受处理下
    public static final int WM_CLIENT_POLICY_CHANGE = WM_USER + 3333;
    public static final int WM_CLIENT_GET_CONFIG_LIST = WM_USER + 3334;
    public static final int WM_CLIENT_GET_WIFI_LIST = WM_USER + 3335;
    public static final int WM_CLIENT_GET_APP_LIST = WM_USER + 3336;
    public static final int WM_CLIENT_GET_SOFT_LIST = WM_USER + 3337;
    public static final int WM_CLIENT_GET_SHORT_CUT = WM_USER + 3339;
    public static final int WM_CLIENT_GET_BACKGROUD_PIC = WM_USER + 3340;
    public static final int WM_CLIENT_GET_SERVER_TIME = WM_USER + 3341;
    public static final int WM_CLIENT_GET_TASK_RECV = WM_USER + 3342;
    public static final int WM_CLIENT_GET_IP_MOVE = WM_USER + 3343;

    public static final int WM_CLIENT_GET_APK_VERSION = WM_USER + 3344;
    public static final int WM_CLIENT_GET_RUN_PARA = WM_USER + 3345;
                    */

                // 要么用一个新结构体  struct 移动端命令         int policy_cmd   int flag    int size   char* pData   windwos最好直接发utf8吧，省的信创服务器还要转
//                case GlobalPara.WM_CLIENT_POLICY_CHANGE://举例子，收到策略发送变化的通知，向服务器去请求，不对啊，管理机直接向服务器请求呢，不行，得在线。
//                {
//                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
//                    getAllPolicy(content);
//                }
//                break; 这个先不要了，服务器不打算做这个

                case GlobalPara.WM_CLIENT_GET_CONFIG_LIST:
                {
                    EMMApp.mApp.isTcpPolicy = true;
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    handleGetConfigList(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_WIFI_LIST:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_WIFI_LIST content: " + content);
                    NetCtrlHub.get().applyWifiListFromJson(content);
//                    getJsonArryFromAction("wifilist")
                }
                break;
                case GlobalPara.WM_CLIENT_GET_APP_LIST:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_APP_LIST content: " + content);
                    NetCtrlHub.get().applyWhiteAppFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_SOFT_LIST:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_SOFT_LIST content: " + content);
                    NetCtrlHub.get().applySoftWareList(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_SHORT_CUT:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_SHORT_CUT content: " + content);
                    NetCtrlHub.get().applyShortcutListFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_BACKGROUD_PIC:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_BACKGROUD_PIC content: " + content);
                    NetCtrlHub.get().applyBackgroundPicFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_SERVER_TIME:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_SERVER_TIME content: " + content);
                    NetCtrlHub.get().applyServerTime(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_TASK_RECV: //这是完整的
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_TASK_RECV content: " + content);
                    NetCtrlHub.get().applyTaskRecvFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_IP_MOVE:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_IP_MOVE content: " + content);
                    NetCtrlHub.get().applyIPMoveFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_APK_VERSION: //这个合并到 get config list 之中最好，也不需要特殊处理了
                {
                    //感觉服务器不用发移动端版本，通知需要升级就行,  还要发移动端版本，szVersion
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    //这里应该不发json,直接发 版本号 数据，拼接文件名还要用
                    ToastUtil.log("WM_CLIENT_GET_APK_VERSION content: " + content);
                    NetCtrlHub.get().downApkVersion(content, false);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_RUN_PARA:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_RUN_PARA content: " + content);
                    NetCtrlHub.get().applyRunParaFromJson(content);
                }
                break;
                case GlobalPara.WM_CLIENT_GET_SANDBOX_LIST:
                {
                    String content = getBodyString(bodyBuf, m_dwCurrentPackBodySize);
                    ToastUtil.log("WM_CLIENT_GET_SANDBOX_LIST content: " + content);
                    NetCtrlHub.get().applySandboxListFromJson(content);
                }
                break;

                default:
                    break;
            }
        }catch (Exception e)
        {
            ToastUtil.errlog("OnReceiveCenterServPack---nHeadCmd:" + nHeadCmd + "|e:" + e.toString());
        }
    }

    //向服务器请求获取全部的策略，不用吧，管理机改直接让服务器发，客户端登录也是服务器直接发，不要单独请求吧。
    public void getAllPolicy(String content){}

    /**
     * 辅助方法：从Socket包体中提取UTF-16LE编码的字符串
     * @param bodyBuf 包体缓冲区
     * @param bodySize 包体大小
     * @return 解析后的字符串，失败返回空字符串
     */
    private String getBodyString(ByteBuffer bodyBuf, int bodySize) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(bodyBuf.array());
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            byte[] dirBytes = new byte[bodySize];
            buffer.get(dirBytes, 0, dirBytes.length);
            return new String(dirBytes, Charset.forName("UTF-16LE")).trim();
        } catch (Exception e) {
            ToastUtil.errlog("解析包体字符串失败: " + e.toString());
            return "";
        }
    }


    private void handleGetConfigList(String content) {
        ToastUtil.log("WM_CLIENT_GET_CONFIG_LIST content: " + content);
        try {
            boolean ok = NetDataHub.get().applyConfigListFromJson(content);
            if (ok) {
                //策略全部获取完再保存吧，这下面应该先去掉吧，或者这个后获取。
                NetDataHub.get().saveWifiListAndWhiteApp();
                if (mHandler2 != null) {
                    mHandler2.removeMessages(1);
                    mHandler2.sendEmptyMessageDelayed(1, 1000);
                }
            }
        } catch (Exception e) {
            ToastUtil.errlog("解析ConfigList失败: " + e.toString());
        }
    }

    //这有问题的应该
    private void handleGetSoftList(String content) {


    }

    /**
     * @author  fsy
     * @date 2024/7/31 14:30
     * @description 上传日志到服务器，只传当前的日志。可以手动开启日志记录，用文件传输传的记录更多
     */
    private void uploadLogFile() {

        if(NetDataHub.get() == null)
            return;
        byte[] logBytes = NetDataHub.get().getAllLog().getBytes(Charset.forName("UTF-8"));

        if(logBytes.length > 4 << 20)//4 *1024 *1024
        {
            ToastUtil.errlog("log is too large---size:" + logBytes.length );
            return;
        }
        if(m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_VIEW_CLIENT_LOG,logBytes)){
            ToastUtil.log("WM_VIEW_CLIENT_LOG---success!" );
        }
        else
            ToastUtil.log("WM_VIEW_CLIENT_LOG---error!");

        ToastUtil.errlog("WM_VIEW_CLIENT_LOG---log size3:" + logBytes.length );
    }


    	/**
         * @author  fsy
         * @date 2023/11/13 17:14
         * @description 较长的方法都移出来
         */
    public void StartScreen( String szManageIP,int nManageID) {
        try {
            mHandler2.sendEmptyMessage(6);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                NetDataHub.get().addLog(DateUtil.getCurrentTime() +":OnReceiveCenterServPack---SCREEN_BEGIN---安卓版本>=5");

                // boolean isMainThread = Looper.myLooper() == Looper.getMainLooper();
                Log.i("EMMScreen", "收到服务器消息------SCREEN_BEGIN--- ");
               // String szManageIP = inet_ntoa(nReserved);
                if (szManageIP.equals("127.0.0.1")) {
                    szManageIP = logonHost.getHostAddress();
                }
                //String szManageIP = logonHost.toString();
                EMMApp.mApp.serverIp = szManageIP;

                if (ScreenCastService.mScreenCastService != null) {

                    NetDataHub.get().addLog("SCREEN_BEGIN---当前设备已在远程中，来自IP" + szManageIP + "的管理机远程失败");

//                    String errorMsg = "该设备已被其他管理机的远程";
//                    sendViewErrorMsg(errorMsg);
                    ScreenCastService.mScreenCastService.stopScreenCapture();
//                    return;
                }
                EMMApp.mApp.g_testCount = 0;
                EMMApp.mApp.equipID = m_nEquipID;
                EMMApp.mApp.manageID = nManageID;

                beginService();
                NetDataHub.get().addLog("EMMLogonSock---接收到开始屏幕监视消息--nManageID:" + nManageID + "  管理机IP:" + szManageIP);
            } else {
                NetDataHub.get().addLog("EMMLogonSock---接收开始屏幕监视消息----安卓版本<5  不能屏幕监视.");
            }
            // Window window = MainActivity.activity.getWindow();
            //window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (Exception e) {
            NetDataHub.get().addLog("nHeadCmd ==GlobalPara.SCREEN_BEGIN---error" + e.toString());
            Log.e(TAG, "OnReceiveCenterServPack----error:" + e.toString());
        }
    }

    /**
    * @author  fsy
    * @date    2022/1/6 14:50
    * @return
    * @description   辅助服务新增openMainActivity（），可以达成效果，应用在后台并未获取截屏权限且非默认桌面下
     * 仍然可自动跳转打开同意权限，连上远程。安卓务必开启自启动和允许后台弹出
    */
    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    private void beginService() {
        try{
            int stateResultCode = Activity.RESULT_OK;
          //  Intent stateResultData = EMMApp.getInstatnce().resultData;

            NetDataHub.get().addLog("EMMLogonSock---收到屏幕监视消息"+DateUtil.getCurrentTime());
            if (stateResultCode != 0 && EMMApp.mApp.resultData != null) {
                NetDataHub.get().addLog("EMMLogonSock---收到屏幕监视消息11111111");
                startScreenServices(EMMApp.mApp.resultData);
                NetDataHub.get().addLog("EMMLogonSock---收到屏幕监视消息2222");

//                mHandler2.sendEmptyMessageDelayed(MainActivity.MSG_START_MEDIA_PROJECTION_ANDROID_13,800); //命令MainActivity启动截屏框
                if(Build.VERSION.SDK_INT >= 33 && EMMAccessibilityService.isStart()) //安卓13对应 SDK_INT 值是33
                    new Thread(() -> EMMAccessibilityService.getInstance().agreeScreenCast()).start();
            }else {
                NetDataHub.get().addLog("EMMLogonSock---收到屏幕监视消息3333");
                if(EMMAccessibilityService.isStart()) {
                    new Thread(() -> {
//                    EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);//GLOBAL_ACTION_HOME

                        NetDataHub.get().addLog("EMMLogonSock---收到屏幕监视消息4444");
                        EMMAccessibilityService.getInstance().openMainActivity();

                        mHandler2.sendEmptyMessageDelayed(MainActivity.MSG_START_MEDIA_PROJECTION,800); //命令MainActivity启动截屏框
                        Log.w("EMMLogonSock", "EMMAccessibilityService------已启用");

                        for (int i = 0; i < 100 ; i++) {
                            if(EMMApp.mApp.resultData != null) {
                                startScreenService(EMMApp.mApp.resultData);
                                return;
                            }
                            try {
                                sleep(30);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        showViewError();

                    }).start();
                }
                else
                {
                    showViewError();
                }

                Log.w("EMMLogonSock", "startService------启动服务---失败");
                NetDataHub.get().addLog("startService---启动服务---失败");
            }
        }catch (Exception e){
            Log.e("EMMScreen","startService---: "+e.toString());
            NetDataHub.get().addLog("startService---error"+e.toString());
        }
    }

    public void showViewError(){
        Message message = new Message();
        message.what = 3;
        message.obj = "远程功能需先获取截屏权限";
        mHandler2.sendMessage(message);

        String errorMsg = "该设备尚未获取截屏权限";
        sendViewErrorMsg(errorMsg);
    }

    //
    /**
     * @author  fsy
     * @date 2025/11/14 13:12
     * @description
     * remote_back_home 1远程是自动回到桌面再回到之前的应用
     * 2 远程是自动回到桌面，不动了
     *
     * back_home_type 0是默认用跳转回到桌面  1是用另一种方式返回
     */
    private void startScreenServices(Intent stateResultData)
    {
        //
    //    boolean needBack= EMMApp.mApp.getYtConfig("remote_back_home");
//        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
//        if(EMMApp.Allwinner_QUAD_CORE_A133.equalsIgnoreCase(deviceBrand))

        int needBack = EMMApp.mApp.remoteBackHome;

        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        if(EMMApp.Allwinner_QUAD_CORE_A133.equalsIgnoreCase(deviceBrand))
        {
            needBack = 1;
        }

        if(needBack == 0) {
            startScreenService(stateResultData); //stateResultData
        }
        else
        {
            ToastUtil.showLog("startScreenServices---Allwinner_QUAD_CORE---收到屏幕监视消息");
            int backType= EMMApp.mApp.backHomeType;
            int finalNeedBack = needBack;
            new Thread(() -> {
                NetDataHub.get().addLog("EMMLogonSock---回到桌面 back_home_type:" + backType);
                boolean neadBackBack = false;
                if( finalNeedBack == 1 && !MainActivity.getInstance().isForeground)
                {
                    neadBackBack = true;
                }
                if(backType == 1)
                    MainActivity.startActivity(EMMApp.mApp.mainContext);
                else {
                    if (EMMAccessibilityService.isStart()) {
                        EMMAccessibilityService.GlobalBackToHome();
                    }
                    else
                        MainActivity.startActivity(EMMApp.mApp.mainContext);
                }
//              ToastUtil.showLog("openMainActivity------end");
                if(neadBackBack)
                    mHandler2.sendEmptyMessageDelayed(MainActivity.MSG_START_MEDIA_PROJECTION, 2000);

                try {
                    Thread.sleep(500);//大屏反应慢，多sleep一会
                } catch (InterruptedException e) {
                    ToastUtil.errlog("startScreenServices-----error:"+e.toString());
                }
                startScreenService(stateResultData); //stateResultData
            }).start();
        }
    }

	//add by fsy 2021.11.11有默认桌面的话，开着辅助服务应该可以自动弹出并同意
    private void startScreenService(Intent stateResultData)
    {
        Context contex = EMMApp.mApp.mainContext;
        Intent intent;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            intent = new Intent(contex, ScreenCastService.class);
            NetDataHub.get().addLog("startScreenService---启动服务---");
            //intent.putExtra(ExtraIntent.RESULT_CODE.toString(), stateResultCode);
            intent.putExtra("RESULT_DATA", stateResultData);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            contex.startService(intent);


            SharedPreferences sp = EMMApp.mApp.getSharedPreferences("remote_control", Context.MODE_PRIVATE);
            SharedPreferences.Editor edit = sp.edit();
            edit.putString("manageIp",EMMApp.mApp.manageIp);
            edit.putInt("manageId",EMMApp.mApp.manageID);
            edit.commit();//apply异步  commit阻塞
        }
    }

    int m_dwCurrentPackBodySize = 0;
    private void WhileRecvDataTh(){
        System.out.println("WhileRecvDataTh--------begin  threadid:"+android.os.Process.myTid());
        NetDataHub.get().addLog("CLogonSock----WhileRecvDataTh---");
        int SOCK_MAX_PACKSIZE = 20*1024*1024;
        int nPackBodySize = 1024*100;
        ByteBuffer headBuf = ByteBuffer.allocate(100);
        ByteBuffer bodyBuf = ByteBuffer.allocate(nPackBodySize);

        boolean m_bPackHeadRevEnd = false;
        boolean m_bCurrentPackRevEnd = false;

        int m_nCurrentPackRevSize = 0;
        int m_nHeadCmd = 0;
        long m_nReserved = 0;
        int nManageID = 0;

        try {
            //int nRead = inputStream.read(readBuf);
            //System.out.println("ReadBuf----------nRead:"+nRead);
            ToastUtil.showLog("ClogonSock-----running:" + running);
            while (running) {
                int HeadLen = 17 * 4;
                if (!m_bPackHeadRevEnd) {
                    int nRec = inputStream.read(headBuf.array(), m_nCurrentPackRevSize, HeadLen - m_nCurrentPackRevSize);
                    if (nRec <= 0) {
                        System.out.println("WhileRecvDataTh---sock read header error3");
                        break;
                    } else {
                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == HeadLen)//包头接全了
                        {
                            m_bPackHeadRevEnd = true;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            m_nHeadCmd = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();

                            headBuf.position(8);
                            int nPackFlag = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );
                            //int nPackFlag = SockTransfer.int32Reverse(headBuf.getInt());
                            m_nReserved = headBuf.order(ByteOrder.BIG_ENDIAN).getInt( );

                            if (nPackFlag != GlobalPara.PACK_XFCenterServIDENTIFY) {
                                System.out.println("WhileRecvDataTh---packHead.nPackFlag != PACK_IDENTIFY error.");
                                close();
                                break;
                            }

                            headBuf.position(12*4);
                            //m_dwCurrentPackBodySize = SockTransfer.int32Reverse(headBuf.getInt());
                            m_dwCurrentPackBodySize = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( )-HeadLen;

                            headBuf.position(15*4);
                            nManageID = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );

                            //最后是一段buff   headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );
                            if (m_dwCurrentPackBodySize == (HeadLen) ) {
                                m_bPackHeadRevEnd = false;
                                m_bCurrentPackRevEnd = false;
                                bodyBuf.rewind();
                                headBuf.rewind();

                                OnReceiveCenterServPack(m_nHeadCmd,m_nReserved,bodyBuf,nManageID);
                                m_nCurrentPackRevSize = 0;
                                continue;
                            }

                            if (m_dwCurrentPackBodySize > SOCK_MAX_PACKSIZE) {
                                System.out.println("WhileRecvDataTh---pack too large error.");
                                break;
                            }
                            else if (m_dwCurrentPackBodySize > nPackBodySize) {
                                ToastUtil.log("m_dwCurrentPackBodySize > nPackBodySize:" + m_dwCurrentPackBodySize + ">" + nPackBodySize);
                                bodyBuf = ByteBuffer.allocate(m_dwCurrentPackBodySize);
                                nPackBodySize = m_dwCurrentPackBodySize;
                            }
                        }
                    }
                } else if (!m_bCurrentPackRevEnd) {
                    int nRec = inputStream.read(bodyBuf.array(), m_nCurrentPackRevSize, m_dwCurrentPackBodySize - m_nCurrentPackRevSize);
                    if (nRec <= 0) {
                        System.out.println("WhileRecvDataTh---sock read body error4");
                        break;
                    } else {
                        //WriteLogEx(_T("RecvDataTh--Body----m_hsock:%d---接包身 nRec:%d"),nRec,m_hsock);

                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == m_dwCurrentPackBodySize)//接全包身
                        {
                            //WriteLogEx(_T("RecvDataTh--Body----nRec:%d---m_hsock:%d---包身接成功"),nRec,m_hsock);

                            m_bPackHeadRevEnd = false;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            OnReceiveCenterServPack(m_nHeadCmd,m_nReserved,bodyBuf,nManageID);

                            for (int i = 0; i < m_dwCurrentPackBodySize; i++) {
                                bodyBuf.array()[i] = 0;
                            }
                           

                            //bodyBuf.reset();
                            //bodyBuf.rewind();
                            headBuf.rewind();
                        }
                    }
                }
            }
        }
        catch(IOException e){
            NetDataHub.get().addLog("CLogonSock---WhileRecvDataTh---异常出错:"+e.toString());
            e.printStackTrace();
        }
        close();
    }

/**
 * Method to initiate connection and receive data thread
 * Handles the socket connection, authentication, and starts the data receiving thread
 */
    void BeginConnectAndRecvTh(){

        try {
            // Log connection attempt with timestamp
            NetDataHub.get().addLog("BeginConnectAndRecvTh---Connect XFServer："+logonHost.toString()+" Begin【" +  DateUtil.getCurrentTime() + "】");
            m_nTimerCount = 0;
//            boolean isConnectOK = false;
            try {
                m_socket = new Socket();
                //  remotePort = 6666;
                logonPort = EMMApp.LOGON_PORT;
                SocketAddress socAddress = new InetSocketAddress(logonHost, logonPort);
                m_socket.connect(socAddress, 3000);
                ToastUtil.log("logonSock initConnect---connect ok");

//                isConnectOK = true;
                outputStream = m_socket.getOutputStream();
                inputStream = m_socket.getInputStream();
            }catch(Exception e) {
                //超时也会走这里，直接返回失败了
                ToastUtil.errlog("logonSock BeginConnectAndRecvTh---initConnect error " + e.toString());
//                isConnectOK = false;
                try {
                    m_socket = new Socket();
                    logonPort = EMMApp.LOGON_PORT_OLD;
                    SocketAddress socAddress = new InetSocketAddress(logonHost, logonPort);
                    m_socket.connect(socAddress, 3000);
//                    isConnectOK = true;
                    outputStream = m_socket.getOutputStream();
                    inputStream = m_socket.getInputStream();
                } catch (Exception ex) {
                    ToastUtil.showLog("logonSock ip获取不正确2 Error:" + ex.toString());
                    return ;
                }
            }
            ToastUtil.showLog("logonSock initConnect---connect " + logonHost + ":" + logonPort + " ok");
            if(m_pack == null) {
                m_pack = new CPacket();
            }

            DeviceInfoUtil.initDeviceInfo();
        //    DeviceInfoUtil.initDiskNum();

            String szIP = SystemDataGet.getIp(EMMApp.mApp);//SystemDataGet.getIp(EMMApp.mApp);//getPhoneIp();
            String szMac = EMMApp.mApp.macAddr;
            String szDiskNum = EMMApp.mApp.diskNum;
//            String szHostName =   android.os.Build.BRAND+"-" +android.os.Build.MODEL;// 手机品牌+手机型号

            String szHostName =  android.os.Build.BRAND+"-" + EMMApp.mApp.deviceName;// 手机品牌+手机型号

            NetDataHub.get().addLog("BeginConnectAndRecvTh---PhoneIp:"+szIP+" Mac:"+szMac + " HostName:"+szHostName);
            szHostName = szHostName.replaceAll(" ", "-");//空格去除
            if(m_pack.SendLogonToCenterServ(outputStream,szIP,szMac,szDiskNum,szHostName) == false)
            {
                NetDataHub.get().addLog("BeginConnectAndRecvTh---连接中心服务器失败 logonHostIp:"+logonHost+" Mac:"+szMac + " HostName:"+szHostName);
                EMMApp.mApp.canSendLog = false;
            }else {
                NetDataHub.get().addLog("BeginConnectAndRecvTh---连接中心服务器成功 logonHostIp:"+logonHost+" Mac:"+szMac + " HostName:"+szHostName);
 			//	EMMApp.mApp.canSendLog = true;
                m_nTimerCount = 0;
            }
            //m_pack.SendCmdToCenterServ(outputStream,GlobalPara.WM_ONLINE_TIMER);
            // 匿名类的Runnable接口
            running = true;
            new Thread(() -> WhileRecvDataTh()).start();

        }catch (Exception e) {
            NetDataHub.get().addLog("BeginConnectAndRecvTh---catch Error:"+e.toString());
            Log.e(TAG, "Socket creation failed - " + e.toString());
            m_socket = null;
            outputStream = null;
            bufferedOutputStream = null;
        }
    }
    private static final int MSG_QUIT = 0;
    private static final int MSG_RESTART = 1;
    private volatile boolean running = true;
    public void shutdown() {
        running = false;
        if (handler != null) {
            handler.sendEmptyMessage(MSG_QUIT);
        }
    }
    @SuppressLint("HandlerLeak")
    @Override
    public void run() {
        try {
            BeginConnectAndRecvTh();

            Looper.prepare();
            handler = new Handler() {
                @Override
                public void handleMessage(Message message) {
                    try {
                        if (!running && message.what == MSG_QUIT) {
                            ToastUtil.showLog("ClogonSock-----MSG_QUIT");
                            Looper.myLooper().quit();
                            return;
                        }
                        if(message.what == MSG_RESTART) {
                            ToastUtil.showLog("ClogonSock-----MSG_RESTART");
                            close();
                            BeginConnectAndRecvTh();
                        }
                        else {
                            String msg = (String) message.obj;
                            m_pack.SendDataToCenterServ(outputStream, message.what, StringUtil.UTF8toUnicode(msg));
                        }
                    } catch (Exception e) {
                        ToastUtil.errlog(e.toString());
                        close();
                    }
                }
            };
            Looper.loop();

        } catch (Exception e) {
            Log.e(TAG, "CLogon create failed - " + e.toString());
            NetDataHub.get().addLog("CLogonSock建立连接异常：" + e.toString());
            close();
        }
    }

    public void close() {
        ToastUtil.log("ClogonSock-----close");
        running = false;
        if (m_socket != null) {
            try {
                m_socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            m_socket = null;
        }
        outputStream = null;
        bufferedOutputStream = null;
    }

    public void SendTelLogToServ(String data){
        try{
           // String d = "\nsendok";
            m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_EMM_ONLINE_LOG,data.getBytes());
        }catch (Exception e){
            Log.e(TAG,"SendTelLogToServ error"+e.toString());
        }

    }
    public boolean SendTimerCmdToServ()
    {
        boolean bOK = false;
        try {
            if(handler == null || m_socket == null || outputStream == null) {
                NetDataHub.get().addLog("SendTimerCmdToServ---连接存在异常！！！");
            }
            else
            {
                m_nTimerCount++;//发送给服务器
                //给服务器发送一次timer ，服务器回复一次timer清空此值，如果连续三次发送没有返回，则重连
                if(m_nTimerCount <= 3 )
                {
                    NetDataHub.get().addLog("EMM SendTimerCmdToServ---发送定时器到XFServer---m_nTimerCount:" + m_nTimerCount);
                    //System.out.println("SendTimerCmdToServ---------发送定时器到XFServer.");
                    Log.w(TAG,outputStream.toString());
                    bOK = m_pack.SendCmdToCenterServ(outputStream, GlobalPara.WM_ONLINE_TIMER);
                }
                else
                    ToastUtil.showLog("error!!! SendTimerCmdToServ 无回复");
				//EMMApp.mApp.canSendLog = true;
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("EMM SendTimerCmdToServ---catch Error："+e.toString());
            EMMApp.mApp.canSendLog = false;
            e.printStackTrace();
        }

        if(!bOK)
            handler.sendEmptyMessage(MSG_RESTART);
        return bOK;
    }

    public void SendUSBAlertInfo(String usbDeviceName)
    {
        if(m_pack.SendUSBAlertInfo(outputStream,usbDeviceName)){
            ToastUtil.log(" USBAlert to server success " + DateUtil.getCurrentTime());
        }
        else
            ToastUtil.log(" USBAlert  to server error " + DateUtil.getCurrentTime());
    }

    //这个类是连接服务器，以及接受来自服务器的数据消息
    public void GetShouldSetRunPara()
    {
        /*
        String szSql = "select ID,SetValue from syspara where nFlag =" + m_nEquipID +" and SetName = 'RunParaSet' ";
        String format = String.format("http://%s/TelSafeDesk.php?Action=%s&Mac=%s&DiskNum=%s", NetCtrlHub.get().getServiceAd(), "searchRecord",DeviceInfoUtil.getWifiMacAddress(), EMMApp.mApp.diskNum);
        String rs = HttpRequest.httpGet(format, null);
        */

        String rs = NetCtrlHub.get().getInfoFromAction("getRunPara");
        NetCtrlHub.get().applyRunParaFromJson(rs);
    }

    private void SendClientYtSysconfigFile() {

        if(NetDataHub.get() == null)
            return;
        String szLine = "";
        SharedPreferences sharedPreferences = EMMApp.mApp.getSharedPreferences("ytsysconfig", Context.MODE_PRIVATE);
        Map<String, ?> allEntries = sharedPreferences.getAll();

        if (allEntries != null) {
            for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                // 根据类型转换为相应的数据类型	其实存储的都是String
                if (value instanceof String) {
                    String stringValue = (String) value;
                    ToastUtil.log("SharedPreferences---String--Key: " + key + ", Value: " + stringValue);
                    szLine += key +"="+ stringValue + "\n";
                } else if (value instanceof Integer) {
                    int intValue = (Integer) value;
                    szLine += key +"="+ intValue + "\n";
                    ToastUtil.log("SharedPreferences---int---Key: " + key + ", Value: " + intValue);
                } else if (value instanceof Boolean) {
                    boolean boolValue = (Boolean) value;
                    ToastUtil.log("SharedPreferences---bool---key: " + key + ", Value: " + boolValue);
                } else {
                    ToastUtil.log("SharedPreferences----Unsupported type for key: " + key);
                }
            }
        } else {
            Log.i("SharedPreferences", "No entries found.");
        }

//        String szLine = "usejpg=" + EMMApp.mApp.useJPG + "\n";
        byte[] confBytes = szLine.getBytes(Charset.forName("UTF-8"));

        ToastUtil.errlog("SendClientYtSysconfigFile---conf size:" + confBytes.length );
        if(confBytes.length < 1 || confBytes.length > 4 << 20)//4 *1024 *1024
        {
            ToastUtil.errlog("log size:" + confBytes.length );
            return;
        }
        if(m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_VIEW_CLIENT_LOG,confBytes)){
            ToastUtil.log("WM_VIEW_CLIENT_LOG---success!" );
        }
        else
            ToastUtil.log("WM_VIEW_CLIENT_LOG---error!");
    }
    public void sendViewErrorMsg(String errorMsg){
//        String errorMsg = "该设备已被其他管理机的远程";
//        byte[] logBytes = errorMsg.getBytes(Charset.forName("UTF-16LE"));
//        if(m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_CLIENT_VIEW_ERROR,logBytes)){
        if(m_pack.SendDataToCenterServ(outputStream, GlobalPara.WM_CLIENT_VIEW_ERROR,StringUtil.UTF8toUnicode(errorMsg))){
            ToastUtil.log("WM_CLIENT_VIEW_ERROR---success!" );
        }
        else
            ToastUtil.log("WM_CLIENT_VIEW_ERROR---error!");
    }
}
