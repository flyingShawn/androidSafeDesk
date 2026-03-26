package com.grampus.hualauncherkai.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.ActivityManager.MemoryInfo;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.format.Formatter;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.TcpSock.FileTranObj;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.deviceManage.DeviceOwnerManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.UUID;

public class DeviceInfoUtil
{
    private static final String TAG = "EMMDeviceInfoUtil";

    /**
     * 获取当前可用内存大小
     *
     * @return
     */
    public static String getAvailMemory(Context context)
    {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        MemoryInfo mi = new MemoryInfo();
        am.getMemoryInfo(mi);
        return Formatter.formatFileSize(context, mi.availMem);
    }

    /**
     * 获得总内存
     *
     * @return
     */
    public static String getTotalMemory(Context context)
    {
        long mTotal;
        // /proc/meminfo读出的内核信息进行解释
        String path = "/proc/meminfo";
        String content = null;
        BufferedReader br = null;
        try
        {
            br = new BufferedReader(new FileReader(path), 8);
            String line;
            if ((line = br.readLine()) != null)
            {
                content = line;
            }
        }
        catch (FileNotFoundException e)
        {
            e.printStackTrace();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        finally
        {
            if (br != null)
            {
                try
                {
                    br.close();
                }
                catch (IOException e)
                {
                    e.printStackTrace();
                }
            }
        }
        // beginIndex
        int begin = content.indexOf(':');
        // endIndex
        int end = content.indexOf('k');
        // 截取字符串信息

        content = content.substring(begin + 1, end).trim();
        mTotal = Long.parseLong(content);
        return Formatter.formatFileSize(context, mTotal * 1024l);
    }

    /**
     * @return
     */
    public static String getSDCardAvailSize(Context context)
    {
        long sdCardInfo = 0l;
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(state))
        {
            File sdcardDir = Environment.getExternalStorageDirectory();
            StatFs sf = new StatFs(sdcardDir.getPath());
            long bSize = sf.getBlockSize();
            long availBlocks = sf.getAvailableBlocks();

            sdCardInfo = bSize * availBlocks;//可用大小   
        }
        return Formatter.formatFileSize(context, sdCardInfo);
    }

    /**
     * @return
     */
    public static String getSDCardTotalSize(Context context)
    {
        long sdCardInfo = 0l;
        String state = Environment.getExternalStorageState();
        try
        {
            if (Environment.MEDIA_MOUNTED.equals(state))
            {
                File sdcardDir = Environment.getExternalStorageDirectory();
                StatFs sf = new StatFs(sdcardDir.getPath());
                long bSize = sf.getBlockSize();
                long bCount = sf.getBlockCount();
                long availBlocks = sf.getAvailableBlocks();

                sdCardInfo = bSize * bCount;//总大小
            }
        }
        catch (Exception e)
        {
            // TODO: handle exception
            e.printStackTrace();
        }
        return Formatter.formatFileSize(context, sdCardInfo);
    }

    public static String getWifiIp(Context context)
    {
        if (NetWorkGPSUtil.isWifiConnected(context))
        {
            WifiManager wifi = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            WifiInfo info = wifi.getConnectionInfo();
            String macAddress = info.getMacAddress();
            String ipAddress = intToIp(info.getIpAddress());
            return ipAddress;
        }
        else
        {
            return null;
        }
    }

    private static String intToIp(int ip)
    {
        return (ip & 0xFF) + "." + ((ip >> 8) & 0xFF) + "." + ((ip >> 16) & 0xFF) + "."
                + ((ip >> 24) & 0xFF);
    }

    /**
    * @author  fsy
    * @date    2022/2/15 10:42
    * @return
    * @description  通过蓝牙获取名称，没有蓝牙则以厂商DEVICE为准；
    */
    public static String getDeviceName(){
  /*  鸿蒙下不能始终获取蓝牙权限，每调一次要申请一次，不用了
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        boolean isOpenOK = false;
        if (bluetoothAdapter == null) {
            Log.e(TAG, "--------------- 不支持蓝牙");
        }
        if(!bluetoothAdapter.isEnabled())
        {
            isOpenOK = bluetoothAdapter.enable();
            if(isOpenOK){
                Log.e(TAG, "--------------- 蓝牙开启成功");
            }else {
                Log.e(TAG, "--------------- 蓝牙开启失败");
            }
        }else if(bluetoothAdapter != null && bluetoothAdapter.isEnabled()){
            Log.e(TAG, "--------------- 蓝牙已开启");
        }else
            Log.e(TAG, "--------------- 蓝牙打开失败");

        if(isOpenOK)
            bluetoothAdapter.disable();
*/
        String szDeviceName = "";
        try{
            if(EMMApp.mApp.mainContext!=null) {

                szDeviceName = Settings.Secure.getString(EMMApp.mApp.mainContext.getContentResolver(), "bluetooth_name");
                Log.e(TAG,"bluetooth_name: "+szDeviceName + "|" + android.os.Build.DEVICE);
            }
        }catch (Exception e){
            Log.e(TAG, "获取蓝牙失败---------"+e.toString());
            if( NetDataHub.get()!=null)
                NetDataHub.get().addLog("获取蓝牙失败 :"+e.toString());
        }
        if(szDeviceName==null||szDeviceName.isEmpty()){
            szDeviceName = android.os.Build.DEVICE;
        }
        Log.e(TAG,"DeviceName: "+szDeviceName);

        if( NetDataHub.get()!=null)
            NetDataHub.get().addLog("getDeviceName :"+szDeviceName);
//      boolean disable = bluetoothAdapter.disable();

        if(szDeviceName.length() > 20)
            szDeviceName = szDeviceName.substring(0, 20);
        return szDeviceName;
    }

    public static String getPhoneIp()
    {
        try
        {
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements(); )
            {
                NetworkInterface intf = en.nextElement();
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements(); )
                {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof Inet4Address)
                    {
                        return inetAddress.getHostAddress();
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return "127.0.0.1";
    }

    /**
     * 原版自带的获取mac地址的方法
     * 因为可能获取到的是null，所以我不再采用这个方法
     *
     * @param context
     * @return
     */
    public static String getMacAddr(Context context)
    {
        return getWifiMacAddress();
    }


    public static int logNUm = 0;
    public static String getWifiMacAddress()
    {
        logNUm++;
        boolean isLog = logNUm % 100 == 5;//每100次调用方法才打印一次吧
        byte[] mac = null;

            String macAddress = getEthMac();
            ToastUtil.logTest("getWifiMacAddress macAddress:" + macAddress, isLog);
            if (macAddress != null) {
                return macAddress;
            }

            DeviceOwnerManager deviceOwnerManager = DeviceOwnerManager.getInstance();
            if (deviceOwnerManager.isDeviceOwner(EMMApp.mApp)) {
                macAddress = deviceOwnerManager.getMacAddress(EMMApp.mApp);
                ToastUtil.logTest("deviceOwnerManager getWifiMacAddress:" + macAddress, isLog);
            }

            if (macAddress == null) {

                try {
                    Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
                    if (networkInterfaces != null) {
                        while (networkInterfaces.hasMoreElements()) {
                            NetworkInterface intf = networkInterfaces.nextElement();
                            ToastUtil.logTest("getWifiMacAddress intf.getName " + intf.getName(), isLog);
                            if (intf.getName() != null && intf.getName().equalsIgnoreCase("wlan0")) {
                                mac = intf.getHardwareAddress();
                                break;
                            }
                        }
                    }

                }
                catch(SocketException ex)
                {
                    //AccountLog.e(TAG, "failed to get wifi Mac Address", ex);
                }

            if (mac != null) {
                StringBuilder buf = new StringBuilder();
                for (byte aMac : mac) {
                    buf.append(String.format("%02X:", aMac));
                }
                if (buf.length() > 0) {
                    buf.deleteCharAt(buf.length() - 1);
                }
                //    ToastUtil.testShow("getHardwareAddress:"+buf.toString());
                macAddress = buf.toString();
                ToastUtil.showLog("wlan0的mac:" + macAddress);
            }
        }
        //mac得到了就保存比较，没得到的情况下，EMMApp.mApp.macAddr就读取配置文件
        if (macAddress!=null ) {

            if (!macAddress.equals(EMMApp.mApp.macAddr))    //返回前比较mac
            {
                ToastUtil.showLog("保存的mac不相等,重新保存:" + macAddress + "|" + EMMApp.mApp.macAddr);
                //    Log.w("EMMmac","与保存的mac不相等,重新保存");
                EMMApp.mApp.macAddr = macAddress;//mac与存储的有不同，重新保存
                Save.fileSave(EMMApp.mApp.macAddr, EMMApp.mApp.mainContext, "macAddr");
            }
            return macAddress;
        }

        ToastUtil.logTest("getWifiMacAddress EMMApp.mApp.macAddr:"+ EMMApp.mApp.macAddr,isLog);

        //add by fsy 2022.1.20  getMacAddress
        //mac为空才会走下面，现在感觉可以不用读取了，用现在的就可以吧，反正diskNum是不变的
        if(EMMApp.mApp.macAddr.isEmpty())
        {
            if(EMMApp.mApp.mainContext!=null)
            {
                Object macAd = Save.readFile(EMMApp.mApp.mainContext, "macAddr");
                if (macAd != null) {
                    Log.w("EMMmac","readFile,(String)macAd:"+(String)macAd);
                    EMMApp.mApp.macAddr = (String)macAd;
                }
                else {

                    ToastUtil.showLog("macAddr is empty");
                    EMMApp.mApp.macAddr = "02:00:00:00:00:00";//这个不保存没关系，本身就是不对的
                }
            }
        }

        //Log.w("EMMmac","EMMApp:"+EMMApp.mApp.macAddr);
        return EMMApp.mApp.macAddr;
    }
    /**
    * @author  fsy
    * @date    2022/1/25 15:27
    * @return
    * @description  获取有线连接的MAC地址，大屏安卓
    */
    public static String getEthMac(){
        String strMacAddress = null;
        try {
            NetworkInterface eth0 = NetworkInterface.getByName("eth0");
            if(eth0!=null) {
                //MAXHUB_KL1 在这里竟然得到了,导致认为使用有线网，不进行白名单管控了
                String deviceBrand = Build.BRAND + "-" + Build.MODEL;
           //     ToastUtil.showLog("getWireMac deviceBrand:" + deviceBrand + "|"+EMMApp.MAXHUB_MAXHUB);
                if (EMMApp.MAXHUB_MAXHUB.equalsIgnoreCase(deviceBrand)) {
                    EMMApp.mApp.useNoWiFiNet = false;
                }
                else
                    EMMApp.mApp.useNoWiFiNet = true;

                byte[] b = eth0.getHardwareAddress();
                StringBuffer buffer = new StringBuffer();
                for (int i = 0; i < b.length; i++) {
                    if (i != 0) {
                        buffer.append(':');
                    }
                    //System.out.println("b:"+(b[i]&0xFF));
                    String str = Integer.toHexString(b[i] & 0xFF);
                    buffer.append(str.length() == 1 ? 0 + str : str);
                }

                strMacAddress = buffer.toString().toUpperCase();
           //     ToastUtil.showLog("getWireMac success:"+strMacAddress);
                updateMac(strMacAddress);
            }else
                EMMApp.mApp.useNoWiFiNet = false;
        } catch (Exception e) {
            ToastUtil.showLog("getWireMac error:"+e.toString());
        //    Log.d("EMMmac","getWireMac error:"+e.toString());
        }
        return strMacAddress;
    }

    /**
    * @author  fsy
    * @date    2022/1/25 15:38
    * @return
    * @description  和旧的MAC地址比较，不同则重新保存
    */
    public static void updateMac(String mac){
        try{
            if(mac.isEmpty())
                return;
            if(!mac.equals(EMMApp.mApp.macAddr))    //返回前比较mac
            {
                Log.w("EMMmac","与保存的mac不相等,重新保存");
                EMMApp.mApp.macAddr = mac;//add by fsy;2022.1.24 mac与存储的有不同，重新保存
                if(EMMApp.mApp.mainContext!=null) {
                    Save.fileSave(EMMApp.mApp.macAddr, EMMApp.mApp.mainContext, "macAddr");
                }
            }
        } catch (Exception e) {
            //     Log.d("EMMmac","getWireMac error:"+e.toString());
        }
    }

    /**
     * 判断当前设备是手机还是平板，代码来自 Google I/O App for Android
     *
     * @param context
     * @return 平板返回 True，手机返回 False
     */
    public static boolean isPad(Context context)
    {
        return false;//add by gwb;2020.9.21  现在相同处理。
       /* return (context.getResources().getConfiguration().screenLayout
                & Configuration.SCREENLAYOUT_SIZE_MASK)
                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
        */
    }

    /**
    * @author  fsy
    * @date    2022/2/17 15:53
    * @return
    * @description 设置桌面主题文字的颜色
    */
    public static void getTextColor(){
        try{
            if(EMMApp.mApp.mainContext!=null)
            {
                String colorItem = Save.getValue(EMMApp.mApp.mainContext, "TEXT_COLOR", "0");
                if( Integer.parseInt(colorItem) == 0){
                    EMMApp.mApp.textColor = Color.parseColor("#FFFFFF");//白色
                }else if( Integer.parseInt(colorItem) == 1){
                    EMMApp.mApp.textColor = Color.parseColor("#000000");//黑色
                }
            }
        }catch (Exception e){
            Log.e("EMMMain","getTextColor-e:"+e.toString());
        }
    }

    /**
     * @author  fsy
     * @date 2024/5/21 15:53
     * @description 查找到  /yangtu/ytdisk.ini 配置有数据返回true
     * 这里面如果获取到disknum，应当还要更新filesave
     */
    public static boolean checkYtDiskIni() {

        boolean checkOK = false;
        //String localFile = FileExplorer.getFullPath("/yangtu/ytdisk.ini");
        ToastUtil.showLog("checkYtDiskIni----begin");
        File diskFile = new File(FileExplorer.getDiskConfPath());
        try (FileInputStream fis = new FileInputStream(diskFile)) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));

            String line;
            if ((line = reader.readLine()) != null) {
                ToastUtil.showLog("读取到ytdisk.ini中记录"+ line);
                if(line.length()>16)
                {
                    ToastUtil.showLog("设置disknum");
                    EMMApp.mApp.diskNum = line;
                    checkOK = true;
                    //没给写权限的时候，下面应该会报错，但是获取已经成功了
                    Save.fileSave(EMMApp.mApp.diskNum, EMMApp.mApp.mainContext, "diskNum");
                 //   return true;
                }

                /*
                if (line.startsWith("disknum")) {
                    // 假设配置行是这样的：disknum=123
                    // 需要根据实际格式来解析
                    EMMApp.mApp.diskNum = line.split("=")[1].trim();
                    break;
                }
               */
            }

        }catch (Exception e) {
            //如果报错，比如读取文件权限错误，在首次安装时很正常，因为权限还没来得及赋予，这个运行太早了，不行。如果报错的话，就不要继续获取mac等相关了
            //
            ToastUtil.errlog("checkYtDiskIni error:"+ e.toString());
        }
        return checkOK;
    }

    /**
     * @author  fsy
     * @date 2024/5/21 16:42
     * @description disknum存一份在外部目录下
     */
    public static void writeDiskInfo(){
        ToastUtil.showLog("writeDiskInfo:"+EMMApp.mApp.diskNum);
        String path = FileExplorer.getDiskConfPath();
        File file = new File(path);
        if(file.exists())
        {
            file.delete();
        }
        FileTranObj fileObj = new FileTranObj();
        fileObj.writeData(EMMApp.mApp.diskNum.getBytes(StandardCharsets.UTF_8), path);
    }

    /**
     * @author  fsy
     * @date 2024/5/21 17:34
     * @description 设置guid
     */
    public static void setRandomDiskNum()
    {
        UUID uuid = UUID.randomUUID();
        String guid = uuid.toString();
        EMMApp.mApp.diskNum = String.format("{%s}-%s", EMMApp.mApp.macAddr,guid);
        Save.fileSave(EMMApp.mApp.diskNum, EMMApp.mApp.mainContext, "diskNum");
        NetDataHub.get().addLog("initDeviceInfo--diskNum = uuid:"+EMMApp.mApp.diskNum);
    }

    /**
     * @author  fsy
     * @date 2024/5/21 17:34
     * @description 读取disknum，应当
     * 先读取私有目录下的配置，如果存在。最好更新一下/yangtu/ytdisk.ini中的内容，清除策略时也要更新一下。
     * 如果不存在，先去读取/yangtu/ytdisk.ini中的内容,获取到就更新私有目录下的配置
     * 读取不到ytdisk.ini，就获取mac值。获取到就更新私有目录下的配置和/yangtu/ytdisk.ini
     * mac值不正确，就获取uuid。获取到就更新私有目录下的配置和/yangtu/ytdisk.ini
     * 刚启动的时候由于权限没有授予，导致即使有ytdisk.ini也没读取到，所以授权通过后再用这边方法
     *
     * 如果有读文件的权限，就可以走下面的流程，先读私有配置的disknum
     * 后面每次重启时，由于有权限，所以这里应该都正常。读写权限也是一起申请的
     */
    public static void initDiskNum() {
        if(EMMApp.mApp.mainContext == null) {
            return;
        }
        if (ContextCompat.checkSelfPermission(EMMApp.mApp.mainContext, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ToastUtil.showLog("initDiskNum-----no read permission");
            return ;
        }
        ToastUtil.showLog("initDiskNum-----begin");
        Object diskNum = Save.readFile(EMMApp.mApp.mainContext, "diskNum");
        if (diskNum != null&& !"02:00:00:00:00:00".equalsIgnoreCase(EMMApp.mApp.diskNum))
        {
            Log.w("EMMmac","readFile,(String)diskNum:"+diskNum);
            EMMApp.mApp.diskNum = (String)diskNum;
            NetDataHub.get().addLog("initDeviceInfo--从文件中读取到diskNum:"+EMMApp.mApp.diskNum);
        }
        else if(!checkYtDiskIni())  //没有ini的情况下，还是得获取mac            else//diskNum一开始没有，走下面*/
        {
            if(!EMMApp.mApp.macAddr.isEmpty() && !"02:00:00:00:00:00".equalsIgnoreCase(EMMApp.mApp.macAddr) )//基本上不会为空，不排除可能
            {
                EMMApp.mApp.diskNum = EMMApp.mApp.macAddr;//这种状态获取成功，保存到文件中2023.4.28
                Save.fileSave(EMMApp.mApp.diskNum, EMMApp.mApp.mainContext, "diskNum");
                NetDataHub.get().addLog("initDeviceInfo--diskNum = mac:"+EMMApp.mApp.diskNum);
            }//2023.2.28 那现在就是mac也为空了，使用 IMSI
            else
            {
                setRandomDiskNum();
            }
        }
        writeDiskInfo();
    }
    /**
    * @author  fsy
    * @date    2022/4/14 18:23
    * @return
    * @description 启动时获取一次，没获取到后面会定时器保证获取。
    * diskNum在读取文件授权通过之后才能获取。
    */
    public static void initDeviceInfo(){
        try{

            EMMApp.mApp.deviceName = getDeviceName();
            EMMApp.mApp.macAddr = getWifiMacAddress();
            //ToastUtil.log("initDeviceInfo macAddr:"+EMMApp.mApp.macAddr);
            if(EMMApp.mApp.diskNum.isEmpty())//最开始上来必定是空的
            {
                initDiskNum();
            }
        }catch (Exception e){
            ToastUtil.showLog("initDeviceInfo-e:"+e.toString());
        }
    }

    /**
    * @author  fsy
    * @date    2023/2/28 17:43
    * @description  用反射方法获取IMSI码，已知androi9及以下需要READ_PHONE_STATE  10及以上需要READ_PRIVILEGED_PHONE_STATE权限
    */
    public static String  getSubID(){
        String serial = "";
        try{
            ToastUtil.showLog("getSubID-----begin!!!!!!!!!!!!!!!!!!!!!!!!!!");
            // 获取TelephonyManager对象
            TelephonyManager tm = (TelephonyManager) EMMApp.mApp.getSystemService(Context.TELEPHONY_SERVICE);
            // 获取getSubscriberId方法
            Method method = tm.getClass().getMethod("getSubscriberId", int.class);
            int subId = 0; // 根据不同的版本，这个值可能是long或者int类型
            ToastUtil.showLog("getSubID-----getSubscriberId");
            Object obj = method.invoke(tm, subId);
            if(obj != null){
                serial = (String)obj;
                ToastUtil.showLog("SubscriberId:["+serial+"]");
            }
        }catch (Exception e){
            Log.e("EMMMain","setTextColor-e:"+e.toString());
        }
        if(serial == "")
            serial = getSerialNumber();
        ToastUtil.showLog("getSerialNumber----序列号serial：["+serial+"]");
        return serial;
    }

    /**
     * 获取手机序列号
     * @return 手机序列号
     */
    @SuppressLint({"NewApi", "MissingPermission"})
    public static String getSerialNumber() {
        String serial = "";
        try {
            ToastUtil.showLog("getSerialNumber---begin!" + Build.VERSION.SDK_INT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {//9.0+
                serial = Build.getSerial();
            } else if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) {//8.0+
                serial = Build.SERIAL;
            } else {//8.0-
                Class<?> c = Class.forName("android.os.SystemProperties");
                Method get = c.getMethod("get", String.class);
                serial = (String) get.invoke(c, "ro.serialno");
            }
        } catch (Exception e) {
            ToastUtil.showLog("getSerialNumber---读取设备序列号异常：" + e.toString());
        }
        return serial;
    }


    /**
     * @author  fsy
     * @date 2025/1/21 17:14
     * @description
     * 0是未知 1是存在sim卡 2是不存在sim卡
     *
     */
    public static int getSimState(Context context)
    {
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);

        if (telephonyManager == null) {
            ToastUtil.debugLog("getSimState---telephonyManager == null");
            return 0;
        }

        int nState = 0;
        // 检查SIM卡状态
        int simState = telephonyManager.getSimState();

        ToastUtil.debugLog("getSimState---simState:"+ simState);
        switch (simState) {
            case TelephonyManager.SIM_STATE_ABSENT:
                // SIM卡不存在
                nState = 2;
                break;
            case TelephonyManager.SIM_STATE_READY:
                // SIM卡存在并且已经准备好
                nState = 1;
                break;
            case TelephonyManager.SIM_STATE_PIN_REQUIRED:
                // SIM卡需要PIN码解锁
                nState = 1;
                break;
            case TelephonyManager.SIM_STATE_PUK_REQUIRED:
                // SIM卡被锁定并需要PUK码解锁
                nState = 1;
                break;
            case TelephonyManager.SIM_STATE_UNKNOWN:
                // SIM卡状态未知
                nState = 0;
                break;
            default:
                // 其他状态
                break;
        }
        return nState;
    }

    /**
     * @author  fsy
     * @date 2025/1/21 16:33
     * @description 从Android 10（API level 29）开始，普通应用无法再获取SIM卡的序列号（ICCID），
     * 除非应用是设备或配置文件所有者、托管服务提供者、默认的SMS应用、或者有特定权限的应用
     */
    public static String getSimSerialNumber(Context context) {

        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            return telephonyManager != null ? telephonyManager.getSimSerialNumber() : "Unknown";
        } else {
            // For Android 10 and above, you may not be able to get this information.
            //return "Not Available on this device.";
            return Build.getSerial();
//            UUID uuid = UUID.randomUUID();
//            String guid = uuid.toString();
//            return guid;
        }
    }

}
