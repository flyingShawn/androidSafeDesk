package com.grampus.hualauncherkai.deviceManage;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.UserManager;
import android.provider.Settings;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.Tools.InstallManager;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.File;
import java.lang.reflect.Method;

/**
 * @author fsy
 * @date 2023/2/16 11:52
 * @description  所有的实现类导包都是来自 com.hihonor 不要和华为的搞混了
 */
public class DeviceOwnerManager {

    private static final String DEFAULT_LAUNCHER = "com.grampus.hualauncherkai.UI.MainActivity";
    private static final String DEFAULT_PACKAGE= "com.grampus.hualauncherkai";

    private static DeviceOwnerManager mHonorDeviceManager;

    public static synchronized DeviceOwnerManager getInstance(){
        if(mHonorDeviceManager == null){
            mHonorDeviceManager = new DeviceOwnerManager();
        }
        return mHonorDeviceManager;
    }

    private ComponentName component;
    private DevicePolicyManager devicePolicyManager ;
    private boolean isAdminActive(Context context) {
        component = new ComponentName(context, DeviceReceiver.class);
        devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if(devicePolicyManager!=null)
            return devicePolicyManager.isAdminActive(component);
        else
            return false;
    }

    public boolean isDeviceOwner(Context context) {
        component = new ComponentName(context, DeviceReceiver.class);
        devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if(devicePolicyManager!=null)
            return devicePolicyManager.isDeviceOwnerApp(DEFAULT_PACKAGE);
        else
            return false;
    }

    public void clearDeviceOwner(Context context){
        ToastUtil.showLog("clearDeviceOwner-----begin");
        if(!isDeviceOwner(context)){
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return;
        }
        devicePolicyManager.clearDeviceOwnerApp(DEFAULT_PACKAGE);
        ToastUtil.showLog("clearDeviceOwner-----end");
    }

    public String getMacAddress(Context context) {
        try {
            // 使用反射调用隐藏方法
            Method method = devicePolicyManager.getClass().getMethod("getWifiMacAddress", ComponentName.class);
            return (String) method.invoke(devicePolicyManager, component);
        } catch (Exception e) {
            ToastUtil.log("Failed to get MAC via DPM" + e);
            return null;
        }
    }

    public void setDesktop(Context context){
    }

    public void clearDefaultDesktop(Context context){
    }

    /**
     * @author  fsy
     * @date 2024/5/21 9:57
     * @description 设置系统时间  关闭系统中的自动设置时间，才可以生效
     * 安卓9，以下的版本还没判断
     */
    public void setSysTime(Context context,long millis) {
        try {
            if(!isDeviceOwner(context)){
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                devicePolicyManager.setAutoTimeRequired(component,false);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                devicePolicyManager.setAutoTimeEnabled(component,false);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

                boolean autoTimeRequired = devicePolicyManager.getAutoTimeRequired();
                ToastUtil.showLog("DeviceOwner----autoTimeRequired:"+autoTimeRequired);
                devicePolicyManager.setTime(component, millis);
            }

            ToastUtil.showLog("DeviceOwner----setSysTime----millis:"+millis);
        }
        catch(Exception e){
            e.printStackTrace();
            ToastUtil.showLog("DeviceOwner---setSysTime---catch error:"+e.getMessage());
        }
    }

    public void disableWifi(Context context) {
        try {
            if(!isDeviceOwner(context)){
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ToastUtil.showLog("DeviceOwner----disableWifi---1" );
                devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_CONFIG_WIFI);
//                devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_CHANGE_WIFI_STATE);
            }

            // 禁用Wi-Fi
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ToastUtil.showLog("DeviceOwner----disableWifi---2" );
                devicePolicyManager.setSecureSetting(component, Settings.Global.WIFI_ON, "0");
            }
        } catch(Exception e){
            ToastUtil.showLog("DeviceOwner---disableWifi--catch error:"+e.getMessage());
        }
    }

    public void setWifiDisable(Context context,boolean isDisabled) {
        try {
            if(!isDeviceOwner(context)){
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

                ToastUtil.showLog("DeviceOwner----setWifiDisable---1:" + isDisabled);
                if (isDisabled) {
                    devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_CONFIG_WIFI);
                } else
                    devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_CONFIG_WIFI);

                String value = isDisabled ? "0" : "1" ;
                ToastUtil.showLog("DeviceOwner----setWifiDisable---2 value:"+value );
                devicePolicyManager.setSecureSetting(component, Settings.Global.WIFI_ON, value);
            }
        } catch(Exception e){
            ToastUtil.showLog("DeviceOwner---setWifiDisable--catch error:"+e.getMessage());
        }
    }


    /**
    * @author  fsy
    * @date    2023/3/10 13:32
    * @description  设置下拉状态栏的禁止与启用 禁止非系统应用的通知   true是禁用
    */
    public void setStatusBarDisable(Context context,boolean isDisabled){
        try {
            ToastUtil.showLog("setStatusBarDisable---1");
            if(!isDeviceOwner(context)){
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                return;
            }
            ToastUtil.showLog("setStatusBarDisable---2:" + isDisabled);
            devicePolicyManager.setStatusBarDisabled(component, isDisabled);

        } catch(Exception e){
            ToastUtil.showLog("setStatusBarDisable-----catch error:"+e.getMessage());
        }
    }

    /**
    * @author  fsy
    * @date    2023/3/21 11:19
    * @description  有系统通知，管理员安装了xx软件
    */
    public void installPackage(Context context,String path){
        try {
            if(!isDeviceOwner(context)){
                return;
            }

            ToastUtil.showLog("installPackage----begin:"+ path);
            new Thread(new Runnable() {
                @Override
                public void run() {

                    /*
                    Uri apkUri = Uri.fromFile(new File(path));
                    ToastUtil.showLog("Honor----installPackage----111-begin " + apkUri.toString());
                   // String packageName = "com.yangtu.phonecalllistener";
                    boolean bOk= devicePolicyManager.installExistingPackage(component, apkUri.toString());
                    ToastUtil.showLog("installExistingPackage----can ?: bOk" + bOk);

                    Intent intent = new Intent(Intent.ACTION_INSTALL_PACKAGE, Uri.fromFile(new File(path)));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                //*/
                    boolean bOk= InstallManager.installForP(context,path);

                    File file = new File(path);
                    file.delete();

                    ToastUtil.showLog("installPackage----can ?: bOk" + bOk);
                }
            }).start();
            ToastUtil.showLog("installPackage----2 ");

            //    devRestrictionManager.setStatusBarDisabled(componentName,isDisabled);
        } catch(Exception e){
            ToastUtil.showLog("setStatusBarDisable-----catch error:"+e.getMessage());
        }
    }


    /**
     * @author  fsy
     * @date 2023/8/30 15:40
     * @description  设备管控里的五项设置都在这了，蓝牙，数据网，USB，相机，热点
     * note：这是还没处理的，所以没用上
     */
    public void setDeviceDisable(Context context,
                                 boolean isBluetoothDisabled,
                                 boolean isDataConnectDisabled,
                                 boolean isUsbDisabled,
                                 boolean isWifiApDisabled){
        try {
            if(!isAdminActive(context)){
                return;
            }
            ToastUtil.showLog("setDeviceDisable--1-- :" + isBluetoothDisabled + "|" + isDataConnectDisabled + "|"
                    + isUsbDisabled + "|" + "|" + isWifiApDisabled + "|" +DateUtil.getCurrentTime());
            ComponentName component = new ComponentName(context, DeviceReceiver.class);

            DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            if (devicePolicyManager == null) {
                ToastUtil.showLog("setDeviceDisable---- DevicePolicyManager is null");
                return;
            }
            //安卓
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    if (isBluetoothDisabled) {
                        //DISALLOW_CONFIG_BLUETOOTH
                         devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_BLUETOOTH);

                        // 额外设置：关闭蓝牙
                        //devicePolicyManager.setSecureSetting(component, Settings.Global.BLUETOOTH_ON, "0");

                    } else {
                        devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_BLUETOOTH);
                        // 允许蓝牙
                        //devicePolicyManager.setSecureSetting(component, Settings.Global.BLUETOOTH_ON, "1");
                    }
                    ToastUtil.showLog("setDeviceDisable---- Bluetooth: " + isBluetoothDisabled);
                } catch (Exception e) {
                    ToastUtil.showLog("setDeviceDisable---- Bluetooth error: " + e.getMessage());
                }
            }

            // 2. USB设置  安卓 6
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    if (isUsbDisabled) {
                        devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_USB_FILE_TRANSFER);
                        // 禁用USB调试
                        devicePolicyManager.setSecureSetting(component, Settings.Global.ADB_ENABLED, "0");
                    } else {
                        devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_USB_FILE_TRANSFER);
                        // 启用USB调试
                        devicePolicyManager.setSecureSetting(component, Settings.Global.ADB_ENABLED, "1");
                    }
                    ToastUtil.showLog("setDeviceDisable---- USB: " + isUsbDisabled);
                } catch (Exception e) {
                    ToastUtil.showLog("setDeviceDisable---- USB error: " + e.getMessage());
                }
            }
            /*/ 3. 相机设置
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                try {
                    if (isCameraDisabled) {
                        devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_CAMERA);
                        // 设置相机禁用
                        devicePolicyManager.setCameraDisabled(component, true);
                    } else {
                        devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_CAMERA);
                        // 设置相机启用
                        devicePolicyManager.setCameraDisabled(component, false);
                    }
                    ToastUtil.showLog("setDeviceDisable---- Camera: " + isCameraDisabled);
                } catch (Exception e) {
                    ToastUtil.showLog("setDeviceDisable---- Camera error: " + e.getMessage());
                }
            }


             // 4. 移动数据网络设置
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    if (isDataConnectDisabled) {
                        devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_MOBILE_DATA);
                        // 额外设置：关闭移动数据
                        devicePolicyManager.setSecureSetting(component, Settings.Global.MOBILE_DATA, "0");
                    } else {
                        devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_MOBILE_DATA);
                        // 启用移动数据
                        devicePolicyManager.setSecureSetting(component, Settings.Global.MOBILE_DATA, "1");
                    }
                    ToastUtil.showLog("setDeviceDisable---- Mobile Data: " + isDataConnectDisabled);
                } catch (Exception e) {
                    ToastUtil.showLog("setDeviceDisable---- Mobile Data error: " + e.getMessage());
                }
            }

*/
            // 5. 热点设置
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    if (isWifiApDisabled) {
                        devicePolicyManager.addUserRestriction(component, UserManager.DISALLOW_CONFIG_TETHERING);
                        // 关闭WiFi热点
                        //devicePolicyManager.setSecureSetting(component, Settings.Global.TETHER_SUPPORTED, "0");
                    } else {
                        devicePolicyManager.clearUserRestriction(component, UserManager.DISALLOW_CONFIG_TETHERING);
                        // 启用WiFi热点
                        //devicePolicyManager.setSecureSetting(component, Settings.Global.TETHER_SUPPORTED, "1");
                    }
                    ToastUtil.showLog("setDeviceDisable---- WiFi Hotspot: " + isWifiApDisabled);
                } catch (Exception e) {
                    ToastUtil.showLog("setDeviceDisable---- WiFi Hotspot error: " + e.getMessage());
                }
            }

 /*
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
*/
            ToastUtil.showLog("setDeviceDisable-----------end");
        } catch(Exception e){
            ToastUtil.showLog("setDeviceDisable-----catch error:"+e.getMessage());
        }
    }
}
