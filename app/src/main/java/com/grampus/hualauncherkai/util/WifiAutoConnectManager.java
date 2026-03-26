package com.grampus.hualauncherkai.util;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.ScanResult;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.text.TextUtils;
import android.util.Log;

import com.grampus.hualauncherkai.EMMApp;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class WifiAutoConnectManager {

    public static WifiManager wifiManager = null;
    private static WifiAutoConnectManager mWifiAutoConnectManager;

    // 定义几种加密方式，一种是WEP，一种是WPA，还有没有密码的情况
    public enum WifiCipherType {
        WIFICIPHER_WEP, WIFICIPHER_WPA, WIFICIPHER_NOPASS, WIFICIPHER_INVALID
    }

    private BroadcastReceiver mWifiReceiver;
    // 构造函数
    public WifiAutoConnectManager(WifiManager wifiManager) {
        this.wifiManager = wifiManager;

        mWifiReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (WifiManager.NETWORK_STATE_CHANGED_ACTION.equals(action)) {
                    handleNetworkStateChanged(intent);
                } else if (WifiManager.SUPPLICANT_STATE_CHANGED_ACTION.equals(action)) {
                    handleSupplicantStateChanged(intent);
                    /*
                    int linkWifiResult = intent.getIntExtra(WifiManager.EXTRA_SUPPLICANT_ERROR, 123);
                    if (linkWifiResult == WifiManager.ERROR_AUTHENTICATING) {
                        ToastUtil.log("密码错误");
                    }
                    */

                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filter.addAction(WifiManager.SUPPLICANT_STATE_CHANGED_ACTION);
        EMMApp.mApp.registerReceiver(mWifiReceiver, filter);
    }

    private void handleNetworkStateChanged(Intent intent) {
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo != null && wifiInfo.getNetworkId() != -1) {
            // 连接到Wi-Fi
            ToastUtil.log("Connected to Wi-Fi: " + wifiInfo.getSSID());

            /*连接失败也会走，一连接就会走
            if(MainActivity.getInstance() != null && MainActivity.getInstance().handler != null) {
                Message message = new Message();
                message.what = 3;
                message.obj = "连接" + wifiInfo.getSSID() + "成功";
                MainActivity.getInstance().handler.removeMessages(3);
                MainActivity.getInstance().handler.sendMessageDelayed(message, 2000);
            }
            */
        } else {
            // 连接失败
            ToastUtil.log("Failed to connect to Wi-Fi");
        }
    }
    public void unregisterReceiver() {
        EMMApp.mApp.unregisterReceiver(mWifiReceiver);
    }

    private void handleSupplicantStateChanged(Intent intent) {
        SupplicantState state = intent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE);
        int errorCode = intent.getIntExtra(WifiManager.EXTRA_SUPPLICANT_ERROR, 0);

        ToastUtil.log("errorCode:"+errorCode);
        if (state == SupplicantState.INVALID) {
            switch (errorCode) {
                case WifiManager.ERROR_AUTHENTICATING:
                    ToastUtil.log("Error: Authentication failed (wrong password or other authentication issues)");
                    break;
                default:
                    ToastUtil.log( "Unknown error: " + errorCode);
                    break;
            }
        }
    }

    public static WifiAutoConnectManager newInstance(WifiManager wifiManager) {
        if (mWifiAutoConnectManager == null) {
            mWifiAutoConnectManager = new WifiAutoConnectManager(wifiManager);
        }
        return mWifiAutoConnectManager;
    }

    public void connectWifi(String SSID, String Password) {

    //    openWifi();
        WifiAutoConnectManager.WifiCipherType type = WifiAutoConnectManager.getCipherType(SSID);
        WifiConfiguration wifiConfig = mWifiAutoConnectManager.createWifiInfo(SSID, Password, type);
        if (wifiConfig == null) {
            Log.d("EMMwifi", SSID+"|wifiConfig is null!");
            return;
        }
        int netID = mWifiAutoConnectManager.wifiManager.addNetwork(wifiConfig);
        boolean enabled = mWifiAutoConnectManager.wifiManager.enableNetwork(netID, true);
        Log.d("EMMwifi", SSID+"|enabled "+enabled);
    }

    // 查看以前是否也配置过这个网络
    @SuppressLint("MissingPermission")
    public WifiConfiguration isExsits(String SSID) {
       List<WifiConfiguration> existingConfigs = wifiManager
                .getConfiguredNetworks();
        for (WifiConfiguration existingConfig : existingConfigs) {
            if (existingConfig.SSID.equals("\"" + SSID + "\"")) {
                return existingConfig;
            }
        }
        return null;
    }

    /**
     * 创建wifi配置文件
     *
     * @param SSID
     * @param Password
     * @param Type
     * @return
     */
    public WifiConfiguration createWifiInfo(String SSID, String Password, WifiCipherType Type) {
        WifiConfiguration config = new WifiConfiguration();
        config.allowedAuthAlgorithms.clear();
        config.allowedGroupCiphers.clear();
        config.allowedKeyManagement.clear();
        config.allowedPairwiseCiphers.clear();
        config.allowedProtocols.clear();
        config.SSID = "\"" + SSID + "\"";
        // config.SSID = SSID;
        // nopass
        if (Type == WifiCipherType.WIFICIPHER_NOPASS) {
            // config.wepKeys[0] = "";
            config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
            // config.wepTxKeyIndex = 0;
        } else if (Type == WifiCipherType.WIFICIPHER_WEP) {// wep
            if (!TextUtils.isEmpty(Password)) {
                if (isHexWepKey(Password)) {
                    config.wepKeys[0] = Password;
                } else {
                    config.wepKeys[0] = "\"" + Password + "\"";
                }
            }
            config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
            config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.SHARED);
            config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
            config.wepTxKeyIndex = 0;
        } else if (Type == WifiCipherType.WIFICIPHER_WPA) {// wpa
            config.preSharedKey = "\"" + Password + "\"";
            config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
            config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
            config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
            config.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
            config.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
            config.status = WifiConfiguration.Status.ENABLED;
        }
        return config;
    }

    public boolean reopenWifi() {
        boolean bRet = true;
        try
        {
            closeWifi();
            int i = 0;
            while (wifiManager.isWifiEnabled() && i++ < 8) {
                ToastUtil.log("closeWifi fail");
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {

                }
                bRet = wifiManager.setWifiEnabled(true);
            }
            ToastUtil.showLog("closeWifi ok");
        //    openWifi();
            i=0;
            while (!wifiManager.isWifiEnabled() && i++ < 8) {
                ToastUtil.log("closeWifi fail");
                bRet = wifiManager.setWifiEnabled(true);
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {

                }
            }

        } catch (Exception e) {
            ToastUtil.errlog("reopenWifi error:" + e);
        }
        return bRet;
    }
    // 打开wifi功能
    public boolean openWifi() {
        boolean bRet = true;

        if (!wifiManager.isWifiEnabled() ) {
            ToastUtil.log("openWifi");
            bRet = wifiManager.setWifiEnabled(true);
        }

        ToastUtil.log("not openWifi");

        return bRet;
    }

    // 关闭WIFI private
    public void closeWifi() {
        if (wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(false);
        }
    }

    private static boolean isHexWepKey(String wepKey) {
        final int len = wepKey.length();

        // WEP-40, WEP-104, and some vendors using 256-bit WEP (WEP-232?)
        if (len != 10 && len != 26 && len != 58) {
            return false;
        }

        return isHex(wepKey);
    }

    private static boolean isHex(String key) {
        for (int i = key.length() - 1; i >= 0; i--) {
            final char c = key.charAt(i);
            if (!(c >= '0' && c <= '9' || c >= 'A' && c <= 'F' || c >= 'a'
                    && c <= 'f')) {
                return false;
            }
        }

        return true;
    }

    /**
     * 根据给定的ssid信号量和总级别，判断当前信号量，在什么级别
     *
     * @param rssi
     * @param numLevels
     * @return
     */
    public static int getSignalNumsLevel(int rssi, int numLevels) {
        if (wifiManager == null) {
            return -1;
        }
        return WifiManager.calculateSignalLevel(rssi, numLevels);
    }

    /**
     * 获取ssid的加密方式
     */
    public static WifiCipherType getCipherType(String ssid) {
        if (wifiManager == null) {
            return null;
        }
        List<ScanResult> list = wifiManager.getScanResults();
        //获取当前可用wifi列表

        ToastUtil.errlog("list size:" + list.size());
        for (ScanResult scResult : list) {

            if (!TextUtils.isEmpty(scResult.SSID) && scResult.SSID.equals(ssid)) {
                String capabilities = scResult.capabilities;
                if (!TextUtils.isEmpty(capabilities)) {

                    if (capabilities.contains("WPA")
                            || capabilities.contains("wpa")) {
                        Log.e("wifidemo", "wpa");
                        return WifiCipherType.WIFICIPHER_WPA;
                    } else if (capabilities.contains("WEP")
                            || capabilities.contains("wep")) {
                        Log.e("wifidemo", "wep");
                        return WifiCipherType.WIFICIPHER_WEP;
                    } else {
                        Log.e("wifidemo", "no");
                        return WifiCipherType.WIFICIPHER_NOPASS;
                    }
                }
            }
        }
        return WifiCipherType.WIFICIPHER_INVALID;
    }

    /**
     * 获取 bssid 接入点的地址
     * @return
     */
    public static String getBSSID() {
        if (wifiManager == null) {
            return null;
        }
        WifiInfo info = wifiManager.getConnectionInfo();
        Log.e("wifidemo", "getBSSID" + info.getBSSID());
        if (info == null) {
            return null;
        }
        return info.getBSSID();
    }

    /**
     * 获取网关地址
     *
     * @return
     */
    public static String getGateway() {
        if (wifiManager == null) {
            return "";
        }
        InetAddress inetAddress = NetworkUtils.intToInetAddress(wifiManager.getDhcpInfo().gateway);
        if (inetAddress == null) {
            return "";
        }
        return inetAddress.getHostAddress();
    }

    /**
     * 获取ip地址
     * @return
     */
    public static String getIpAddress(){
        if (wifiManager == null) {
            return "";
        }
        InetAddress inetAddress = NetworkUtils.intToInetAddress(wifiManager.getConnectionInfo().getIpAddress());
        if (inetAddress == null) {
            return "";
        }
        return inetAddress.getHostAddress();
    }
    /**
     * 获取mac地址
     * @return
     */
    public static String getMacAddress(){
        if (wifiManager == null) {
            return "";
        }
        return wifiManager.getConnectionInfo().getMacAddress();
    }
    /**
     * 获取wifi名称
     *
     * @return
     */
    public static String getSSID() {
        if (wifiManager == null) {
            return null;
        }
        WifiInfo info = wifiManager.getConnectionInfo();
        String ssid = info.getSSID();
        if (ssid != null) {
            ssid = ssid.substring(1, ssid.length() - 1);
        }
        return ssid;
    }

    /**
     * 扫描WIFI AP
     */
    public static boolean startStan() {
        if (wifiManager == null) {
            return false;
        }
        return wifiManager.startScan();
    }

    /**
     * 获取所有WIFI AP
     */
    public static List<ScanResult> getScanResults() {
        List<ScanResult> srList = wifiManager.getScanResults();
        if (srList == null) {
            srList = new ArrayList<ScanResult>();
        }
        return srList;
    }

}

