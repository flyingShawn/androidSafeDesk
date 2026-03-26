package com.grampus.hualauncherkai.Data;

public class GlobalPara {
    public static final int PACK_XFCenterServIDENTIFY = 0x236511cc;
    public static final int PACK_IDENTIFY = 0x9a3c75b2;
    public static final int WM_USER = 1024;

    public static final int WM_MULTI_SCREEN_PARA = WM_USER + 5067;
    public static final int WM_CLIENT_SOFT_VERSION = WM_USER + 5086;
    public static final int WM_USE_NOTIFY_GET_CHANAGE_BUF = WM_USER + 5083;
    public static final int WM_SINGLE_CAPTURE_START = WM_USER + 5006;
    public static final int WM_TO_ANDROID_CMD_STRING = WM_USER + 5087;
    public static final int WM_SEND_IMAGE_DATA = WM_USER + 5002;
    public static final int WM_ALL_SCREEN_PARA = WM_USER + 5095;
    public static final int WM_CLIENT_OP_ADB = WM_USER + 5096;

    public static final int WM_CLIENT_LOGON_END = WM_USER + 2166;
    public static final int WM_ONLINE_TIMER = WM_USER + 2011;
    public static final int SCREEN_BEGIN = WM_USER + 8002;
    public static final int WM_SCREEN_SWITCH_CLIENT_LOGON = WM_USER + 5061;
    public static final int WM_CLIENT_UNIQUEID_DOUBLE = WM_USER + 2355;  //add by fsy 2022.4.18

    public static final int WM_EMM_ONLINE_LOG = WM_USER + 2664;
    public static final int WM_USB_NOTIFY_MANAGE = WM_USER + 2105; //add by fsy 2023.8.22

    //add by fsy 2023.11.13 管理器要求获取磁盘 桌面 等信息，这里我直接获得根路径  /Android/Data路径以及 emm 路径吧
    public static final int WM_CLIENT_REMOTEFILESYSTEM_GET_DRIVER = WM_USER + 2565;
    public static final int WM_CLIENT_REMOTEFILESYSTEM_GET_FILE_LIST = WM_USER + 2566;

    public static final int WM_CLIENT_REMOTEFILESYSTEM_CMD_ALL = WM_USER + 2567;       //执行文件传输命令
    public static final int WM_CLIENT_FILECMD_SERVER_TO_CLIENT = WM_USER + 2237;       //管理机发送到客户端
    public static final int WM_CLIENT_FILECMD_CLIENT_TO_SERVER = WM_USER + 2236;       //客户端发送到管理机

    public static final int WM_CLIENT_FILECMD_DELFILE = WM_USER + 2227;        //删除文件
    public static final int WM_CLIENT_FILECMD_DELDIR = WM_USER + 2228;         //删除目录
    public static final int WM_CLIENT_FILECMD_CREATE_DIR = WM_USER + 2233;     //创建文件目录

    // public static final int WM_REMOTESENDFILE_TO_MANAGE = WM_USER + 2568;
    public static final int WM_CLIENT_REMOTEFILECMD_MSG = WM_USER + 2569;      //发消息通知管理机
    public static final int WM_CLIENT_REMOTEFILEUPDATE_CMD = WM_USER + 2574;           //客户端上传管理端文件命令

    public static final int WM_TRANSFMSG_MANAGESOCK = WM_USER + 2630;
    public static final int WM_CLIENT_OFF = WM_USER + 2063;        //服务器检测不到收包，要断开客户端的连接先发一个这个 add by fsy 2023.8.24

    public static final int PACK_CMD_SEND_DATA = WM_USER + 102;
    public static final int PACK_CMD_SEND_FILE = WM_USER + 103;

    public static final int WM_MANAGE_ADD_TASKSEND_NOTIFY = WM_USER + 2490; //2024.7.31 移动端任务接受
    public static final int WM_CLIENT_SET_RUN_PARA_NEW = WM_USER + 2489;    //add by fsy 2024.8.30 设置客户端运行参数
    public static final int WM_GET_CLIENT_YTSYSCONFIG = WM_USER + 2267;    //add by fsy 2024.8.30 获取客户端运行参数

    public static final int WM_VIEW_CLIENT_LOG = WM_USER + 2724;
    public static final int WM_CLIENT_VIEW_ERROR = WM_USER + 2734;

    public static final int WM_NOTIFY_LOCK_SCREEN = WM_USER + 3006;
    public static final int WM_NOTIFY_UNLOCK_SCREEN = WM_USER + 3007;
    public static final int WM_REMOTE_UNINSTALL = WM_USER + 2012;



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
    public static final int WM_CLIENT_GET_SANDBOX_LIST = WM_USER + 3346;

}