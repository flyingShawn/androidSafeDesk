package com.grampus.hualauncherkai.Receiver;

import static com.grampus.hualauncherkai.Data.NetDataHub.NACAddr;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import android.util.Log;

import com.grampus.hualauncherkai.Data.AndroidPolicy;
import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMForbidWindowManager;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.util.HashMap;

/**
 * @author fsy
 * @date 2021/12/27 17:13
 */
public class ActionReceiver extends BroadcastReceiver {


    private static ActionReceiver mReceiver;

    public static synchronized ActionReceiver getInstance() {
        if (mReceiver == null) {
            mReceiver = new ActionReceiver();
        }
        return mReceiver;
    }


    private Handler handler;
    @Override
    public void onReceive(Context context, Intent intent) {
        // TODO Auto-generated method stub
        try {
            String action = intent.getAction();
            if ("com.grampus.hualauncherkai.action.STOP_RECEIVER".equals(action)) {
                Process.killProcess(Process.myPid());
            } else if ("android.net.wifi.WIFI_AP_STATE_CHANGED".equals(action)) {//add by gwb;2021.2.20  监听热点变化
                //便携式热点的状态为：10---正在关闭；11---已关闭；12---正在开启；13---已开启
                int state = intent.getIntExtra("wifi_state", 0);

               // NetDataHub.get().addLog("MainActivity-----onReceive---热点变化---wifi_state:" + state);
                if (state == 13) {
                    WifiHub.closeWifiAp(context);
                }
            }
            else if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                EMMApp.mApp.screenLock = false;
                NetDataHub.addLog1("亮屏 ACTIONoff.screenLock = "+EMMApp.mApp.screenLock );
               // if(AndroidPolicy.NACAddr0.equals(""))
                if(NetDataHub.NACAddr.equals(""))
                {
                    Object NACAddrObj = Save.readFile(context, "NACAddr");  //add by fsy 2021.12.20
                    if(NACAddrObj != null)
                    {
                        //AndroidPolicy.NACAddr0 = (String) NACAddrObj;
                        NetDataHub.NACAddr = (String) NACAddrObj;
                        Log.w("EMMA11y", "==NACAddr0 = " + NetDataHub.NACAddr);
                    }
                }
            }
            else if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {       //黑屏  一定程度上就是默认锁屏

                EMMApp.mApp.screenLock = true;
                Log.e("EMMA11y", "黑屏  screenLock = true");
                NetDataHub.addLog1("锁屏 ACTIONoff.screenLock = "+EMMApp.mApp.screenLock );
            }
            else if (Intent.ACTION_USER_PRESENT.equals(intent.getAction())) {       //解锁
                unLockScreenAction();
            }
            else if (Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(intent.getAction())) {
            //    Log.e("EMMA11y", "锁屏"); //这个好像是关机重启对话框
            }
            else if ("android.hardware.usb.action.USB_STATE".equals(action)) {
                boolean connected = intent.getExtras().getBoolean("connected");
                ToastUtil.showLog("USB_STATE connected:"+connected);
                //一家医院的离谱问题，拔出U盘桌面图标消失。
                if(handler != null)
                {
                    handler.removeMessages(1);
                    handler.sendEmptyMessageDelayed(1,4*1000);
                }
            }
            else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                attachedUsb(context);
            } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                ToastUtil.showLog("U 盘已拔出");
                NetCtrlHub.get().USBAlert(false);

                EMMForbidWindowManager.removeUSBWarnWindow(context);
                // U 盘已拔出
            }

            if ("android.intent.action.SIM_STATE_CHANGED".equals(intent.getAction())) {
                String simState = intent.getStringExtra("ss");
                ToastUtil.log("SIM State Changed: " + simState);

                // 获取当前SIM状态并处理
//                String currentSimState = DeviceInfoUtil.getSimState(context);
//                // 记录时间戳
//                long timestamp = System.currentTimeMillis();
//                // 执行记录逻辑，比如保存到数据库或者日志文件
//                logSimStateChange(currentSimState, timestamp);
            }

        }catch(Exception e){
            ToastUtil.showLog("ActionReceiver onReceive error:" + e.getMessage());
        //    Log.e("EMMA11y", "ActionReceiver onReceive error:" + e.getMessage());
        }
    }


    private void unLockScreenAction() {
        Log.e("EMMA11y", "解锁  screenLock = false");
        NetDataHub.addLog1("解锁---访问准入---检测更新版本");
        EMMApp.mApp.screenLock = false;

        //2024.9.27之前没有判断，为0也走了，影响未知
        if (NACAddr != null && !NACAddr.equals("") && !NACAddr.equals("0") && NACAddr.length() > 3
                && !NACAddr.equals("0.0.0.0") && !NACAddr.equals("255.255.255.255")) {

            //解锁之后进入桌面，才能有网络
            new Thread(new Runnable() {
                @Override
                public void run() {
                    String rs = AndroidPolicy.getNACCheck();
                    NetDataHub.get().addLog("ActionReceiver-----准入访问:【"+rs+"】连接中心服务器"+ DateUtil.getCurrentMillTime());

                    if(rs.isEmpty())
                    {
                        try {
                            Thread.sleep(5*1000);
                        } catch (InterruptedException e) {
                            NetDataHub.get().addLog(" Thread.sleep error "+ e.toString());
                        }

                        rs = AndroidPolicy.getNACCheck();
                        NetDataHub.get().addLog("ActionReceiver-----再次准入访问:【"+rs+"】"+ DateUtil.getCurrentMillTime());
                    }
                }
            }).start();

            NetDataHub.get().addLog("TimerCheckMain---准入地址：" + NACAddr);
        } else {
            NetDataHub.get().addLog("TimerCheckMain---准入地址为空：" + NACAddr);
        }

        if(EMMApp.mApp.shouldUpdate)
        {
            Log.w("EMMA11y", "亮屏需要下载更新，");
            Message message = new Message();
            message.what = 4;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                if(EMMAccessibilityService.isStart()){
                    message.what = 5;
                }
            }
            message.obj = EMMApp.mApp.servApkVersion;
            handler.sendMessage(message);
        }
        //add by fsy 2023.7.4 因为增加了未解锁下阻止一些操作，这里解锁后主动申请
        handler.sendEmptyMessageDelayed(10,500);
    }

    private void attachedUsb(Context context) {
        if(NetDataHub.isCtrlUSB)
        {
            boolean usbConnect = false;
            ToastUtil.showLog("U 盘已连接");
            UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
            HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
            for (UsbDevice device : deviceList.values()) {

                       /*
                        String deviceName = device.getDeviceName();
                        String serialNumber = device.getSerialNumber();
                        ToastUtil.testShow("USB deviceName:"+deviceName+"| serialNumber:"+serialNumber+"|"+device.getProductName()
                                +"|"+device.getManufacturerName()+"|"+device.toString());
                        EMMAccessibilityService.getInstance().lockScreen();
                        */// do something with deviceName and serialNumber

                int deviceClass = device.getDeviceClass();

                ToastUtil.showLog("USB info:"+device.toString());

                /*
                一个指纹识别设备
                USB:UsbDevice[mName=/dev/bus/usb/001/003,mVendorId=10473,mProductId=655,mClass=0,mSubclass=0,mProtocol=0,
                mManufacturerName=GDMicroelectronics,mProductName=HZFinger inAPPmode,mVersion=2.00,mSerialNumberReader=android.hardware.usb.IUsbSerialReader$Stub$Proxy@7220f00, mHasAudioPlayback=false, mHasAudioCapture=false, mHasMidi=false, mHasVideoCapture=false, mHasVideoPlayback=false, mConfigurations=[
                 */
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    String productName = device.getProductName();
                    if (productName != null && productName.contains("Finger")) {
                        ToastUtil.showLog("跳过指纹设备: " + productName);
                        continue; // 跳过当前设备，继续下一个
                    }
                }

                if (deviceClass == UsbConstants.USB_CLASS_PER_INTERFACE) {
                    // 设备可能是大容量存储设备。要确定这一点，我们需要检查它的接口。
                    for (int i = 0; i < device.getInterfaceCount(); i++) {
                        UsbInterface usbInterface = device.getInterface(i);
                        int interfaceClass = usbInterface.getInterfaceClass();
                        int interfaceSubClass = usbInterface.getInterfaceSubclass();
                        int interfaceProtocol = usbInterface.getInterfaceProtocol();

                        ToastUtil.showLog("USB interfaceClass:"+interfaceClass+"| interfaceSubClass:"+interfaceSubClass+"| interfaceProtocol:"+interfaceProtocol
                                +"|getDeviceName:"+device.getDeviceName()+"|");

                        // 大容量存储设备的标准类代码是 0x08。
                        if (interfaceClass == UsbConstants.USB_CLASS_MASS_STORAGE
                            //        && interfaceSubClass == UsbConstants.USB_INTERFACE_SUBCLASS_BOOT
                            //        && interfaceProtocol == UsbConstants.USB_CLASS_MASS_STORAGE
                        ) {
                            usbConnect = true;
                            // U盘已连接
                            ToastUtil.showLog("确认是U盘");
                            EMMForbidWindowManager.createUSBWarnWindow(context);
                            break; // 找到U盘后跳出循环
                        }
                    }
                }
            }
            if(usbConnect)
                NetCtrlHub.get().USBAlert(true);
        }
    }

    public Handler getHandler() {
        return handler;
    }

    public void setHandler(Handler handler) {
        this.handler = handler;
    }
}
