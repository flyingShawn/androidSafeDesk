package com.grampus.hualauncherkai.Data;

/**
 * Created by Grampus on 2017/4/19.
 */

import static android.content.Context.TELEPHONY_SERVICE;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.telephony.TelephonyManager;
import android.text.format.Formatter;
import android.util.DisplayMetrics;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

public class SystemDataGet
{

    Activity context;

    JSONObject jsonObject;

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    public JSONObject get(Activity activity)
    {
        context = activity;
        TelephonyManager tm = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        String szBrand = android.os.Build.BRAND;// 手机品牌
        String szModel = android.os.Build.MODEL; // 手机型号
        jsonObject = new JSONObject();

        try
        {
            jsonObject.put("brand", szBrand); //设备品牌
            jsonObject.put("model", szModel); //设备型号
            jsonObject.put("sysVersion", getSysVersion());  //安卓系统版本，10.0  android 1

            ToastUtil.showLog("brand " + szBrand + ",model " + szModel + ",sysVersion " + getSysVersion() + ",cpu " + getCpuName() );
            jsonObject.put("cpu", getCpuName());//0
            jsonObject.put("memory", getTotalMemory(context) + "");//-
            jsonObject.put("storage", getRomTotalSize());//bushirom
            jsonObject.put("SDstorage", getSDTotalSize());
            jsonObject.put("screen", getScreen());

            jsonObject.put("manufacturer", szBrand);
            jsonObject.put("Telmodel", szModel);
            return jsonObject;
        } catch (JSONException e)
        {
            e.printStackTrace();
        }
        return null;
    }

    String getSysVersion()
    {
        return "Android " + Build.VERSION.RELEASE;
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    String getScreen()
    {
        DisplayMetrics metrics = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        int width = metrics.widthPixels;
        int height = metrics.heightPixels;
        return height + "*" + width;
    }

    private String getSDTotalSize()
    {
        File path = Environment.getExternalStorageDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSize();
        long totalBlocks = stat.getBlockCount();
        return Formatter.formatFileSize(context, blockSize * totalBlocks);
    }

    private String getRomTotalSize()
    {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSize();
        long totalBlocks = stat.getBlockCount();
        return Formatter.formatFileSize(context, blockSize * totalBlocks);
    }

    private static String getEthIpAddress() {
        String infaceName = "eth0";
        String ip = "127.0.0.1";
        try {
            Enumeration<NetworkInterface> netInterface = NetworkInterface.getNetworkInterfaces();
            while (netInterface.hasMoreElements()) {
                NetworkInterface inface = netInterface.nextElement();
                if (!inface.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> netAddressList = inface.getInetAddresses();
                while (netAddressList.hasMoreElements()) {

                    InetAddress inetAddress = netAddressList.nextElement();
                    // 获取IP4地址
                    if (inetAddress instanceof Inet4Address) {
                        //找到eth0就不找其它的了
                        if (infaceName.equals(inface.getDisplayName()))
                            return inetAddress.getHostAddress();
                        

                        if(!"127.0.0.1".equals(inetAddress.getHostAddress()))
                            ip = inetAddress.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {

        }
        return ip;
    }

    /**
     * @author  fsy
     * @date 2025/1/21 13:47
     * @description 非wifi的网络，还有蜂窝数据 有以太网 有蓝牙共享 usb共享 等其它分享
     * 返回结果可用  EMMApp.mApp.useNoWiFiNet 接受
     */
    static int getConnectionType(Context context)
    {
        ConnectivityManager netManager = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);

        Network activeNetwork = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {

//        Network[] networks = netManager.getAllNetworks();安卓5.0可用
//        for (Network network : networks) {

            activeNetwork = netManager.getActiveNetwork();
            if (activeNetwork != null ){
                NetworkCapabilities nc = netManager.getNetworkCapabilities(activeNetwork);
                if (nc != null) {
                    if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        ToastUtil.log(" Wi-Fi " );
                        return 0;
                    } else if (nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                        ToastUtil.log(" Mobile Data" );
                        return 1;
                    } else if (nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                        ToastUtil.log(" Ethernet" );
                        return 2;
                    }
                }
            }
        }
        else {
            NetworkInfo info = netManager.getActiveNetworkInfo();
            // 网络是否连接
            if (info != null && info.isConnected()) {
                if (info.getType() == ConnectivityManager.TYPE_WIFI) {
                    return 0;
                } else if (info.getType() == ConnectivityManager.TYPE_MOBILE) {
                    return 1;
                }
            }
        }
        return 0;
    }

    static public String getIp(Context context)
    {
        if(context == null)
            return "127.0.0.1";
        ConnectivityManager netManager = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = netManager.getActiveNetworkInfo();
        // 网络是否连接
        if (info != null && info.isConnected()) {

       //        ToastUtil.shortShow(" wifi type:" + info.getType());
            // wifi类型
            if (info.getType() == ConnectivityManager.TYPE_WIFI) {
                return getWifiIp(context);
            } else {
                // 其他类型
                return getEthIpAddress();
            }
        }
        return "127.0.0.1";
    }
    static public String getWifiIp(Context context)
    {
        String sIp = "";
        try
        {
            if(context!=null)
            {
                WifiManager wm = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
                //检查Wifi状态
                if (wm.isWifiEnabled())
                {
                    WifiInfo wi = wm.getConnectionInfo();
                    //获取32位整型IP地址
                    int ipAdd = wi.getIpAddress();
                    //把整型地址转换成“*.*.*.*”地址
                    sIp = (ipAdd & 0xFF) + "." +
                            ((ipAdd >> 8) & 0xFF) + "." +
                            ((ipAdd >> 16) & 0xFF) + "." +
                            (ipAdd >> 24 & 0xFF);
                }
            }
            if("0.0.0.0".equals(sIp)||"".equals(sIp))
            {
                sIp = DeviceInfoUtil.getPhoneIp();  //add by fsy 2021.12.09 使用另一种方式获取IP
            }
        }catch (Exception e){
     //     NetDataHub.get().addLog("getIp-----error:"+e.toString());
            sIp = DeviceInfoUtil.getPhoneIp();
        }
        return sIp;
    }

    /**
     *   获取android总运行内存大小
     *   @param context
     */
    public static  String getTotalMemory(Context context) {
        String str1 = "/proc/meminfo";// 系统内存信息文件
        String str2;
        String[] arrayOfString;
        long initial_memory = 0;
        try {
            FileReader localFileReader = new FileReader(str1);
            BufferedReader localBufferedReader = new BufferedReader(localFileReader, 8192);
            str2 = localBufferedReader.readLine();// 读取meminfo第一行，系统总内存大小
            arrayOfString = str2.split("\\s+");
            for (String num : arrayOfString) {
                Log.i(str2, num + "\t");
            }
            // 获得系统总内存，单位是KB
            int i = Integer.valueOf(arrayOfString[1]).intValue();
            //int值乘以1024转换为long类型
            initial_memory = new Long((long) i * 1024);
            localBufferedReader.close();
        } catch (IOException e) {
        }
        return Formatter.formatFileSize(context, initial_memory);// Byte转换为KB或者MB，内存大小规格化
    }

    private static String getMaxCpuFreq()
    {
        String result = "";
        ProcessBuilder cmd;
        try
        {
            String[] args = {"/system/bin/cat",
                    "/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq"};
            cmd = new ProcessBuilder(args);
            Process process = cmd.start();
            InputStream in = process.getInputStream();
            byte[] re = new byte[24];
            while (in.read(re) != -1)
            {
                result = result + new String(re);
            }
            in.close();
        } catch (IOException ex)
        {
            ex.printStackTrace();
            result = "N/A";
        }
        return result.trim() + "Hz";
    }

    // 获取CPU最小频率（单位KHZ）
    private static String getMinCpuFreq()
    {
        String result = "";
        ProcessBuilder cmd;
        try
        {
            String[] args = {"/system/bin/cat",
                    "/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq"};
            cmd = new ProcessBuilder(args);
            Process process = cmd.start();
            InputStream in = process.getInputStream();
            byte[] re = new byte[24];
            while (in.read(re) != -1)
            {
                result = result + new String(re);
            }
            in.close();
        } catch (IOException ex)
        {
            ex.printStackTrace();
            result = "N/A";
        }
        return result.trim() + "Hz";
    }

    // 实时获取CPU当前频率（单位KHZ）
    private static String getCurCpuFreq()
    {
        String result = "N/A";
        try
        {
            FileReader fr = new FileReader(
                    "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq");
            BufferedReader br = new BufferedReader(fr);
            String text = br.readLine();
            result = text.trim() + "Hz";
        } catch (FileNotFoundException e)
        {
            e.printStackTrace();
        } catch (IOException e)
        {
            e.printStackTrace();
        }
        return result;
    }

    static public String getMacAddress(Context context)
    {
        return DeviceInfoUtil.getWifiMacAddress();
    }

    private String getCpuName()
    {
        FileReader fr = null;
        BufferedReader br = null;
        try
        {
            fr = new FileReader("/proc/cpuinfo");
            br = new BufferedReader(fr);
            String tmp;
            while ((tmp = br.readLine()) != null)
            {
                if (tmp.contains("Hardware"))
                {
                    tmp = tmp.replace("Hardware", "");
                    tmp = tmp.replace(":", "");
                    tmp = tmp.replace("\t", "");
                    return tmp;
                }
            }
            return "null";
        } catch (FileNotFoundException e)
        {
            e.printStackTrace();
        } catch (IOException e)
        {
            e.printStackTrace();
        } finally
        {
            if (fr != null)
                try
                {
                    fr.close();
                } catch (IOException e)
                {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            if (br != null)
                try
                {
                    br.close();
                } catch (IOException e)
                {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
        }
        return null;
    }

    static public String getAndroidVersion()
    {
        return android.os.Build.VERSION.RELEASE;
    }
}

