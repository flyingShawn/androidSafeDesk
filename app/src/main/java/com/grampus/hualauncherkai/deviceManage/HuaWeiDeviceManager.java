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
import com.huawei.android.app.admin.DeviceControlManager;
import com.huawei.android.app.admin.DeviceRestrictionManager;
import com.huawei.android.app.admin.DeviceSettingsManager;
import com.huawei.android.app.admin.DeviceWifiPolicyManager;
import com.huawei.hem.license.HemLicenseManager;
import com.huawei.hem.license.HemLicenseStatusListener;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * @author fsy
 * @date 2023/2/20 9:52
 * @description  把本来应用中四处使用的华为方法整合到此类中，所有的实现类导包都是来自 com.huawei 不要和荣耀的搞混了
 */
public class HuaWeiDeviceManager {
    private static final String DEFAULT_LAUNCHER = "com.grampus.hualauncherkai.UI.MainActivity";
    private static final String DEFAULT_PACKAGE= "com.grampus.hualauncherkai";
    private static HuaWeiDeviceManager mHuaWeiDeviceManager;
    public static synchronized HuaWeiDeviceManager getInstance(){
        if(mHuaWeiDeviceManager == null){
            mHuaWeiDeviceManager = new HuaWeiDeviceManager();
        }
        return mHuaWeiDeviceManager;
    }
    private HemLicenseManager hemInstance;///h
    public boolean activeSuccess = true;//2024.9.18 之前是false，改成默认true看下，因为initHemListen不一定调用
    public static boolean isEMUI() {
        //emuiApiLevel>0 即华为系统
        int emuiApiLevel = 0;
        try {
            Class cls = Class.forName("android.os.SystemProperties");
            Method method = cls.getDeclaredMethod("get", String.class);
            emuiApiLevel = Integer.parseInt((String) method.invoke(cls, new Object[]{"ro.build.hw_emui_api_level"}));//string为"",报错捕获

            ToastUtil.showLog("EMMMain:isEMUI emuiApiLevel:" + emuiApiLevel);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return emuiApiLevel > 0;
    }
    /**
     * @author  fsy
     * @date    2023/2/13 11:21
     * @description  判断华为
     */
    public boolean isHuaWeiDevice() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false;
        }
        if (isEMUI() && "huawei".equalsIgnoreCase(Build.MANUFACTURER)) {//9.0以上华为才需要
            //new SampleEula(this, mDevicePolicyManager, mAdminName).show();
            EMMApp.g_bUseHuaWeiMDM = true;
        }
        return EMMApp.g_bUseHuaWeiMDM;
    }

    //怎么调整呢，这样，如果当前默认桌面已经是emm了，那么就不会启动initHemListen方法，
    //如果不是，还是华为设备，就会启动，启动失败设置为非华为模式
    public void initHemListen(){
        EMMApp.g_bUseHuaWeiMDM = false; //1以前没有这个
        try {
            //*///h
            hemInstance = HemLicenseManager.getInstance(EMMApp.mApp);
            //2000 3000 是激活、取消激活的正确回调，其他码认为是激活失败，采用普通版本设备管控
            hemInstance.setStatusListener(new HemLicenseStatusListener() {
                @Override
                public void onStatus(int errorCode, String msg) {
                    if (errorCode == 2000) {
                        // 成功，后续可以调用MDM
                        ToastUtil.showLog("EMMMain:listense success:" + msg);
                        ToastUtil.shortShow("鸿蒙认证成功，请重启设备刷新");
                        activeSuccess = true;
                        EMMApp.g_bUseHuaWeiMDM = true;
                        setHuaWeiDesktop(EMMApp.mApp);//激活成功，立刻设置一次桌面
                    }
                    if (errorCode == 1001) {
                        // 这是网络问题，不要设置false应用普通策略
                        ToastUtil.showLog("EMMMain:listense failed:" + msg);
                        activeSuccess = false;
                    } else if (errorCode == 3000) {
                        // 成功解绑
                        ToastUtil.showLog("EMMMain:listense deActiveLicense success:" + msg);
                        activeSuccess = false;
                    } else {
                        // 失败，请点击此处查看错误码    内网其实也会报这个错误，很麻烦
                        EMMApp.g_bUseHuaWeiMDM = false;
                        ToastUtil.showLog("EMMMain:listense error:" + errorCode + "|" + msg);
                    }
                }
            });
        }catch (Exception e){
            ToastUtil.errlog("EMMMain:listense error:" + e);
        }
  //*///h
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
    * @description  设置桌面 时，先重新激活一下license吧，防止之前没网等原因没激活，登录成功也会重新激活
    */
    public void setHuaWeiDesktop(Context context)
    {
        if(!isAdminActive(context))//|| !activeSuccess    2024.9.18 为了激活一次后能一直使用，不再监测此次是否激活
            return;

    //    EMMApp.mApp.activeLicense();
        try {
            ComponentName component  = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.setDefaultLauncher(component,DEFAULT_PACKAGE,DEFAULT_LAUNCHER);
            ToastUtil.showLog("HuaWeiDeviceManager---setHuaWeiDesktop---设置桌面---调用成功");
        }
        catch(Exception e){
            e.printStackTrace();
        //    EMMApp.g_bUseHuaWeiMDM = false;    //add by fsy 2021.12.22设置华为桌面失败，可能是未认证，取消华为模式。
            ToastUtil.showLog("HuaWeiDeviceManager---setHuaWeiDesktop---failed---强制使用非华为策略--"+e.toString());
        }
    }

    public void activeLicense() {
        try {
            ToastUtil.errlog("EMMMain:listense---------activeLicense()");
            hemInstance.activeLicense();///h 看起来这两方法没用了
        }
        catch (Exception e)
        {
            ToastUtil.showLog("EMMMain:listense activeLicense :error:"+e.toString());
        }
    }

    //直接在设备清楚策略时解除，需要实体机测试一下啊
    private void deActiveLicense() {
        try{
//            hemInstance.deActiveLicense();
        }
        catch (Exception e)
        {
            ToastUtil.showLog("EMMMain:listense deActiveLicense :error:"+e.toString());
        }

    }


    /**
    * @author  fsy
    * @date    2023/2/20 13:41
    * @description  清除桌面,从NetDataHub中移出来
    */
    public void clearHuaWeiDefaultDesktop(Context context){
        if(!isAdminActive(context))
            return;

        try {
            ComponentName component  = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.clearDefaultLauncher(component);
            NetDataHub.get().addLog("HuaWeiDeviceManager---clearHuaWeiDefaultDesktop------调用成功");
        }
        catch(Exception e){
            e.printStackTrace();
            NetDataHub.get().addLog("HuaWeiDeviceManager---clearDefaultLauncher---catch error---getmessage:"+e.getMessage());
        }
    }


    /**
     * @author  fsy
     * @date 2024/5/21 9:58
     * @description  设置系统时间
     */
    public void setSysTime(Context context,long millis) {
        try {
            if(!isAdminActive(context)){
                return;
            }
            ComponentName component  = new ComponentName(context, DeviceReceiver.class);
            DeviceControlManager dev = new DeviceControlManager();
            dev.setSysTime(component, millis);
            ToastUtil.showLog("HuaWeiDeviceManager----setSysTime----millis:"+millis);
        }
        catch(Exception e){
            e.printStackTrace();
            ToastUtil.showLog("HuaWeiDeviceManager---setSysTime---catch error:"+e.getMessage());
        }
    }

    /**
    * @author  fsy
    * @date    2023/2/20 13:39
    * @description  设置白名单
    */
    public void setHuaWeiWifiControl(Context context,JSONArray wifiList)
    {
        if(!isAdminActive(context))
            return;
        try {
            DeviceWifiPolicyManager wifiManager = new DeviceWifiPolicyManager();
            //ComponentName componet = new ComponentName("com.grampus.hualauncherkai", "com.grampus.hualauncherkai.UI.LoginSetting");
            ComponentName componet = new ComponentName(context, DeviceReceiver.class);//用这个就行，用上面的就不是成功。

            ArrayList<String> newArray = new ArrayList<String>();
            ArrayList<String> tmp = wifiManager.getSSIDWhiteList(componet);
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
                        wifiManager.removeSSIDFromWhiteList(componet, tmpDel);//先清理掉。
                    }
                }
            }
            //======================================================================================
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject jsonObject = wifiList.getJSONObject(i);
                String name = jsonObject.getString("Name1");
                newArray.add(name);
            }

            boolean bRet = wifiManager.addSSIDToWhiteList(componet, newArray);
            NetDataHub.get().addLog("华为--addSSIDToWhiteList添加到---bRet:" + bRet + "   wifiList:" + newArray.toString());

            ArrayList<String> tmp2 = wifiManager.getSSIDWhiteList(componet);
            if (tmp2 != null)
                NetDataHub.get().addLog("华为--getSSIDWhiteList--获取当前列表:" + tmp2.toString());
            else
                NetDataHub.get().addLog("华为--getSSIDWhiteList--获取当前列表为空.");

        } catch (Exception e) {
            NetDataHub.get().addLog("华为--addSSIDToWhiteList---catch error---getmessage:" + e.getMessage() + "tostring:" + e.toString());
            e.printStackTrace();
        }

    }

    /**
    * @author  fsy
    * @date    2023/2/20 14:07
    * @description  清理wifi列表
    */
    public void removeWifiList(Context context){
        try {
            DeviceWifiPolicyManager wifiManager = new DeviceWifiPolicyManager();
            //ComponentName componet = new ComponentName("com.grampus.hualauncherkai", "com.grampus.hualauncherkai.UI.LoginSetting");
            ComponentName componet = new ComponentName(context, DeviceReceiver.class);//用这个就行，用上面的就不是成功。

            ArrayList<String> tmp = wifiManager.getSSIDWhiteList(componet);
            if(tmp != null) {
                boolean bRet = wifiManager.removeSSIDFromWhiteList(componet,tmp);
                NetDataHub.get().addLog("取消wifi禁用--华为--removeSSIDFromWhiteList---bRet:" + bRet + "   wifiList:" + tmp.toString());
                ToastUtil.showLog("取消wifi禁用成功！ 之前白名单列表为:" + tmp);
            }
            else{
                ToastUtil.showLog("取消wifi禁用成功！之前白名单列表为空.");
            }

        } catch (Exception e) {
            ToastUtil.shortShow("取消wifi禁用异常！");
            NetDataHub.get().addLog("取消wifi禁用---华为-----catch error---getmessage:" + e.getMessage() + "tostring:" + e.toString());
            e.printStackTrace();
        }
    }

    /**
     * @author  fsy
     * @date    2023/12/14 14:07
     * @description  屏蔽下拉菜单
     */
    public void setStatusBarDisable(Context context,boolean isDisabled){
        try {
            if(!isAdminActive(context) ){//&& !activeSuccess    2024.9.18 为了激活一次后能一直使用，不再监测此次是否计划，不知道行不行
                return;
            }
            ToastUtil.showLog("setStatusBarDisable-----isDisable:" + isDisabled);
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

    public void setDeviceDisable(Context context,
                                 boolean isBluetoothDisabled,
                                 boolean isDataConnectDisabled,
                                 boolean isUsbDisabled,
                                 boolean isWifiAp){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("Huawei setDeviceDisable---- :" + isBluetoothDisabled + "|" + isDataConnectDisabled + "|"
                    + isUsbDisabled + "|" + "|" + isWifiAp + "|" + DateUtil.getCurrentTime());
            ComponentName component = new ComponentName(context, DeviceReceiver.class);
            DeviceRestrictionManager devRestrictionManager = new DeviceRestrictionManager();
            devRestrictionManager.setBluetoothDisabled(component,isBluetoothDisabled);
            devRestrictionManager.setDataConnectivityDisabled(component,isDataConnectDisabled);

            //禁用系统多窗口功能（包括分屏、一键分屏、悬浮窗口等，不包括画中画功能）可以去掉智慧多屏
            devRestrictionManager.setMultiWindowDisabled(component, NetDataHub.isCtrlApp);

            devRestrictionManager.setUSBDataDisabled(component,isUsbDisabled);
            devRestrictionManager.setWifiApDisabled(component,isWifiAp);

           // DeviceCameraManager deviceCameraManager = new DeviceCameraManager();
           // deviceCameraManager.setVideoDisabled(component,false);    华为的相机禁用好像不行了，这里没有方法。默认的也不行
           // deviceCameraManager.setFlashlightDisabled(component,false);

            DeviceSettingsManager deviceSettingsManager = new DeviceSettingsManager();
            deviceSettingsManager.setAllTetheringDisabled(component,isWifiAp);//这个可能才是共享禁用

            ToastUtil.showLog("Huawei setDeviceDisable-----------end");
        } catch(Exception e){
            ToastUtil.showLog("Huawei setDeviceDisable-----catch error:"+e.getMessage());
        }
    }
}
