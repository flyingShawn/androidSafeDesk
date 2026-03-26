package com.grampus.hualauncherkai.deviceManage;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.hihonor.android.app.admin.DeviceControlManager;
import com.hihonor.android.app.admin.DevicePackageManager;
import com.hihonor.android.app.admin.DeviceRestrictionManager;
import com.hihonor.android.app.admin.DeviceSettingsManager;
import com.hihonor.android.app.admin.DeviceWifiPolicyManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * @author fsy
 * @date 2023/2/16 11:52
 * @description  所有的实现类导包都是来自 com.hihonor 不要和华为的搞混了
 */
public class HonorDeviceManager {

    private static final String DEFAULT_LAUNCHER = "com.grampus.hualauncherkai.UI.MainActivity";
    private static final String DEFAULT_PACKAGE= "com.grampus.hualauncherkai";

    private static final String HIHONOR_HNDOCKBAR = "com.hihonor.hndockbar";
    private static final String HIHONOR_CAMERA =  "com.hihonor.camera";


    private static HonorDeviceManager mHonorDeviceManager;

    public static synchronized HonorDeviceManager getInstance(){
        if(mHonorDeviceManager == null){
            mHonorDeviceManager = new HonorDeviceManager();
        }
        return mHonorDeviceManager;
    }
    /**
     * @author  fsy
     * @date    2023/2/13 11:19
     * @description  荣耀官网判断荣耀设备的方法
     */
    private boolean isHonorDevice() {
        return Build.MANUFACTURER.equalsIgnoreCase("HONOR");
    }

    /**
     * @author  fsy
     * @date    2023/2/13 11:21
     * @description  判断MagicOS 版本
     */
    public int getMagicOsVersion() {
        if (!isHonorDevice()) {
            // 非荣耀设备，暂不支持
            return -1;
        }
        // Android S及以上版本取用MAGIC_SDK_INT值
        if (Build.VERSION.SDK_INT >= 31) {
            return com.hihonor.android.os.Build.VERSION.MAGIC_SDK_INT;
        }
        // Android R版本对应MagicUI 5.0
        if (Build.VERSION.SDK_INT == 30) {
            return 31;
        }
        // Android Q版本对应MagicUI 4.0
        if (Build.VERSION.SDK_INT == 29) {
            return 26;
        }
        // Android Q以下版本返回-1
        return -1;
    }

    private boolean isAdminActive(Context context) {
        ComponentName component = new ComponentName(context, DeviceReceiver.class);
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if(devicePolicyManager!=null)
            return devicePolicyManager.isAdminActive(component);
        else return false;
    }
    /**
     * @author  fsy
     * @date    2023/2/20 11:44
     * @description  设置默认桌面
     */
    public void setHonorDesktop(Context context){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.setDefaultLauncher(component, DEFAULT_PACKAGE, DEFAULT_LAUNCHER);
            ToastUtil.shortShow("设置荣耀桌面成功!");
        }catch (Exception e)
        {
            ToastUtil.showLog("设置荣耀桌面componet错误:"+e.toString());
            EMMApp.s_bUseHonorMDM = false;
        }
    }
    /**
    * @author  fsy
    * @date    2023/2/20 13:41
    * @description  清除桌面
    */
    public void clearHonorDefaultDesktop(Context context){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ComponentName component  = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.clearDefaultLauncher(component);
            ToastUtil.showLog("HonorDeviceManager----clearDefaultLauncher----调用成功");
   //         NetDataHub.get().addLog("clearHuaWeiDefaultDesktop-----clearDefaultLauncher----调用成功");
        }
        catch(Exception e){
            e.printStackTrace();
            ToastUtil.showLog("clearDefaultLauncher-----catch error:"+e.getMessage());
        }
    }

    /**
     * @author  fsy
     * @date 2024/5/21 9:57
     * @description 设置系统时间
     */
    public void setSysTime(Context context,long millis) {
        try {
            if(!isAdminActive(context)){
                return;
            }
            ComponentName component  = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.setSysTime(component, millis);
            ToastUtil.showLog("HonorDeviceManager----setSysTime----millis:"+millis);
        }
        catch(Exception e){
            e.printStackTrace();
            ToastUtil.showLog("HonorDeviceManager---setSysTime---catch error:"+e.getMessage());
        }

    }
    /**
    * @author  fsy
    * @date    2023/2/20 13:39
    * @description  设置白名单
    */
    public void setHonorWifiControl(Context context,JSONArray wifiList){
        try {
            if(!isAdminActive(context)){
                return;
            }
            DeviceWifiPolicyManager wifiManager = new DeviceWifiPolicyManager();
            ComponentName componet = new ComponentName(context, DeviceReceiver.class);

            ArrayList<String> newArray = new ArrayList<String>();
            ArrayList<String> tmp = wifiManager.getSsidTrustList(componet);
            if (tmp != null) {
                for (int i = 0; i < tmp.size(); i++) {
                    String szwifiName = tmp.get(i);
                    boolean bFind = false;
                    for (int k = 0; k < wifiList.length(); k++) {
                        JSONObject jsonObject = wifiList.getJSONObject(k);
                        String newName = jsonObject.getString("Name1");
                        if (newName.compareToIgnoreCase(szwifiName) == 0) {
                            bFind = true;
                            break;
                        }
                    }
                    if (!bFind) {
                        ArrayList<String> tmpDel = new ArrayList<String>();
                        tmpDel.add(szwifiName);
                        wifiManager.removeSsidFromTrustList(componet, tmpDel);//先清理掉。
                    }
                }
            }
            //======================================================================================
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject jsonObject = wifiList.getJSONObject(i);
                String name = jsonObject.getString("Name1");
                newArray.add(name);
            }
            boolean bRet = wifiManager.addSsidToTrustList(componet, newArray);
            ToastUtil.showLog("荣耀-addSSIDToWhiteList添加到---bRet:" + bRet + " wifiList:" + newArray.toString());

            ArrayList<String> tmp2 = wifiManager.getSsidTrustList(componet);
            if (tmp2 != null)
                ToastUtil.showLog("荣耀--getSSIDWhiteList--获取当前列表:" + tmp2.toString());
            else
                ToastUtil.showLog("荣耀--getSSIDWhiteList--获取当前列表为空.");

        } catch (Exception e) {
            ToastUtil.showLog("荣耀--addSSIDToWhiteList---catch error---getmessage:" + e.getMessage() + "tostring:" + e.toString());
            e.printStackTrace();
        }
    }

    /**
    * @author  fsy
    * @date    2023/2/20 14:07
    * @description  取消wifi禁用，不再控制
    */
    public void removeWifiList(Context context){
        try {
            if(!isAdminActive(context)){
                return;
            }
            DeviceWifiPolicyManager wifiManager = new DeviceWifiPolicyManager();
            //ComponentName componet = new ComponentName("com.grampus.hualauncherkai", "com.grampus.hualauncherkai.UI.LoginSetting");
            ComponentName componet = new ComponentName(context, DeviceReceiver.class);//用这个就行，用上面的就不是成功。

            ArrayList<String> tmp = wifiManager.getSsidTrustList(componet);
            if(tmp != null) {
                boolean bRet = wifiManager.removeSsidFromTrustList(componet,tmp);
                ToastUtil.shortShow("取消wifi禁用" + bRet +" 之前白名单列表为:" + tmp);
            }
            else{
                ToastUtil.shortShow("取消wifi禁用成功！,之前白名单列表为空.");
            }
        } catch (Exception e) {
            ToastUtil.showLog("测试 ----- removeWifiList 出错");
        }
    }

    /**
    * @author  fsy
    * @date    2023/3/10 13:32
    * @description  设置下拉状态栏的禁止与启用 禁止非系统应用的通知
    */
    public void setStatusBarDisable(Context context,boolean isDisabled){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("setStatusBarDisable---2:" + isDisabled);

            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DeviceRestrictionManager devRestrictionManager = new DeviceRestrictionManager();
            devRestrictionManager.setStatusBarExpandPanelDisabled(component,isDisabled);

            devRestrictionManager.setSendNotificationDisabled(component, isDisabled);

            //	setTaskButtonDisabled(ComponentName admin, boolean disabled)启用禁用任务键
        //    devRestrictionManager.setStatusBarDisabled(componentName,isDisabled);
        } catch(Exception e){
            ToastUtil.showLog("setStatusBarDisable-----catch error:"+e.getMessage());
        }
    }
    /**
    * @author  fsy
    * @date    2023/3/21 11:14
    * @description  禁用设置，禁用之后就进不去了 现在是不用的
    */
    public void setSettingsAppDisabled(Context context,boolean isDisabled){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("setSettingsAppDisabled-----");
            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DeviceRestrictionManager devRestrictionManager = new DeviceRestrictionManager();
            devRestrictionManager.setSettingsApplicationDisabled(component,isDisabled);
            //    devRestrictionManager.setStatusBarDisabled(componentName,isDisabled);
        } catch(Exception e){
            ToastUtil.showLog("setStatusBarDisable-----catch error:"+e.getMessage());
        }
    }

    /**
    * @author  fsy
    * @date    2023/3/21 11:19
    * @description  升级要用到 要调整好多处 现在先不用
    * https://developer.hihonor.com/cn/kitdoc?category=System&kitId=11015&navigation=ref&docId=com.hihonor.android.app.admin%2FDevicePackageManager.md
    *   packagePath 需要使用 File Content Provider 的格式，并仅限应用数据目录下文件
    *   而且需要会话授权，允许系统进程访问该文件
    */
    public void installPackage(Context context,String path){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("Honor----installPackage-----begin " + path);
            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DevicePackageManager devPackageManager = new DevicePackageManager();
            devPackageManager.installPackage(component,path);
            ToastUtil.showLog("Honor----installPackage-----end ");
            //    devRestrictionManager.setStatusBarDisabled(componentName,isDisabled);
        } catch(Exception e){
            ToastUtil.showLog("setStatusBarDisable-----catch error:"+e.getMessage());
        }
    }

    //MDM_APP_MANAGEMENT setSettingsApplicationDisabled APP看可能得用这个

    //setNotificationDisabled
    //禁用掉右侧划出的
    /*
    辅助功能的智慧多窗   setMultiWindowDisabled MDM_DEVICE_MANAGER
    接口全称
    boolean setMultiWindowDisabled(ComponentName admin, boolean disabled)
    禁用系统多窗口功能（包括分屏、一键分屏、悬浮窗口等，不包括画中画功能）。
    注意：需要申请 com.hihonor.permission.sec.MDM_DEVICE_MANAGER 权限。
     */

    //DeviceSettingsManager setSearchIndexDisabled  ?
    //setApplicationLockDisabled


    //静默是不是也要设置，反正都在DeviceRestrictionManager里
    //禁用蓝牙      MDM_BLUETOOTH
    //DeviceRestrictionManager setBluetoothDisabled(ComponentName admin, boolean disabled)

    /**
     * @author  fsy
     * @date 2023/8/31 18:12
     * @description  智慧多窗是要单独处理的禁用，只要设置了app禁用，这个就禁用
     */
    public void disallowedHndockbar(Context context,boolean isAPPCtrl){
/*
        ComponentName component = new ComponentName(context, DeviceReceiver.class);
        DeviceApplicationManager deviceApplicationManager = new DeviceApplicationManager();
        List<String> disAllowPackageNames = new ArrayList<>();
        disAllowPackageNames.add(HIHONOR_HNDOCKBAR);
        if(isAPPCtrl)
            deviceApplicationManager.addDisallowedRunningApp(component,disAllowPackageNames);
        else
            deviceApplicationManager.removeDisallowedRunningApp(component,disAllowPackageNames);
 */
    }

    /**
     * @author  fsy
     * @date 2023/8/30 15:40
     * @description  设备管控里的五项设置都在这了，蓝牙，数据网，USB，相机，热点
     */
    public void setDeviceDisable(Context context,
                                 boolean isBluetoothDisabled,
                                 boolean isDataConnectDisabled,
                                 boolean isUsbDisabled,
                                 boolean isWifiAp){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("setDeviceDisable---- :" + isBluetoothDisabled + "|" + isDataConnectDisabled + "|"
                    + isUsbDisabled + "|" + "|" + isWifiAp + "|" +DateUtil.getCurrentTime());
            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DeviceRestrictionManager devRestrictionManager = new DeviceRestrictionManager();
            devRestrictionManager.setBluetoothDisabled(component,isBluetoothDisabled);
            devRestrictionManager.setDataConnectivityDisabled(component,isDataConnectDisabled);

            //禁用系统多窗口功能（包括分屏、一键分屏、悬浮窗口等，不包括画中画功能）可以去掉智慧多屏
            devRestrictionManager.setMultiWindowDisabled(component, NetDataHub.isCtrlApp);

            devRestrictionManager.setUSBDataDisabled(component,isUsbDisabled);
            devRestrictionManager.setWifiApDisabled(component,isWifiAp);

            //相机禁用用原生的
//            DeviceCameraManager deviceCameraManager = new DeviceCameraManager();
//            deviceCameraManager.setVideoDisabled(component,isCameraDisabled);
//            deviceCameraManager.setFlashlightDisabled(component,isCameraDisabled);//用了就无限崩溃

            DeviceSettingsManager deviceSettingsManager = new DeviceSettingsManager();
            deviceSettingsManager.setAllTetheringDisabled(component,isWifiAp);//这个可能才是共享禁用

            ToastUtil.showLog("setDeviceDisable-----------end");
        } catch(Exception e){
            ToastUtil.showLog("setDeviceDisable-----catch error:"+e.getMessage());
        }
    }

    //禁用数据网络   MDM_CONNECTIVITY 用移动数据后，并不会同时打开数据连接功能，需要手动在设置或状态栏中打开此功能。
    //DeviceRestrictionManager  setDataConnectivityDisabled(ComponentName admin, boolean disabled)


    //禁用USB      MDM_USB 禁用/启用 USB 数据传输功能，仅保持充电功能；
    //注意：禁用 USB 后，再启用 USB，需要重新拔插启用才能生效，同时需要重新手动打开 USB 调试功能；
    //DeviceRestrictionManager setUSBDataDisabled

    //禁用相机  MDM_CAMERA
    //DeviceCameraManager  setVideoDisabled(ComponentName admin, boolean disabled)

    //禁用网络共享  热点  MDM_SETTINGS_RESTRICTION
    /*
    DeviceSettingsManager setAllTetheringDisabled(ComponentName admin, boolean disabled)
   设置移动共享网络功能禁用状态。移动共享网络功能禁用时，移动网络共享功能关闭，且用户不可开启。
若当前已经开启了其中任意一个（便携式WLAN热点、蓝牙共享、USB共享）网络共享，会被关闭。
     */

    //DeviceRestrictionManager	setWifiApDisabled(ComponentName admin, boolean disabled)这又是什么    isWifiApDisabled(ComponentName admin)


    //setBluetoothTetheringDisabled(ComponentName admin, boolean disabled)
    //setUSBTetheringDisabled(ComponentName admin, boolean disabled)
}
