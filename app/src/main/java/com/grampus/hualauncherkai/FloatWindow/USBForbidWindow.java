package com.grampus.hualauncherkai.FloatWindow;

import android.annotation.SuppressLint;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.util.HashMap;

public class USBForbidWindow extends LinearLayout {
    private Context context;
    public static int viewWidth;                //记录小悬浮窗的宽度
    public static int viewHeight;               //记录小悬浮窗的高度
    private final String TAG = "USBForbidWindow";

    public USBForbidWindow(Context context) {
        this(context, null);
    }


    public USBForbidWindow(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        setupUI();
    }

    @SuppressLint("SetTextI18n")
    private void setupUI() {
        Log.w(TAG, "USBForbidWindow  setupUI");
//        mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        LayoutInflater.from(context).inflate(R.layout.forbid_usb_window, this);
        View view = findViewById(R.id.layout_warn);
        viewWidth = view.getLayoutParams().width;
        viewHeight = view.getLayoutParams().height;

        TextView tv_USB = findViewById(R.id.tv_USB);
        UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        for (UsbDevice device : deviceList.values()) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

                String productName = device.getProductName();
                if (productName != null && productName.contains("Finger")) {
                    ToastUtil.showLog("跳过指纹设备: " + productName);
                    continue; // 跳过当前设备，继续下一个
                }
                
                EMMApp.mApp.usbDeviceName = device.getManufacturerName();
                tv_USB.setText("U盘:" + device.getManufacturerName());
            }
            ToastUtil.showLog("USB deviceName:" + deviceList.toString());
            // do something with deviceName and serialNumber
        }
    }
}
