package com.grampus.hualauncherkai.util;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Build;

import androidx.annotation.RequiresApi;

/**
 * @author fsy
 * @date 2025/8/4 10:47
 * @description
 */

//import android.content.Context;
//import android.hardware.camera2.CameraAccessException;
//import android.hardware.camera2.CameraCharacteristics;
//import android.hardware.camera2.CameraManager;
//import android.os.Build;
//import android.util.Log;

@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
public class FlashlightUtil {
    private static final String TAG = "FlashlightUtil";
    private static volatile FlashlightUtil instance;

    private CameraManager cameraManager;
    private String cameraId;
    private boolean isFlashOn = false;
    private Context appContext;

    private FlashlightUtil(Context context) {
        this.appContext = context.getApplicationContext();
        initCamera();
    }

    public static FlashlightUtil getInstance(Context context) {
        if (instance == null) {
            synchronized (FlashlightUtil.class) {
                if (instance == null) {
                    instance = new FlashlightUtil(context);
                }
            }
        }
        return instance;
    }


    private void initCamera() {
        try {
            cameraManager = (CameraManager) appContext.getSystemService(Context.CAMERA_SERVICE);
            if (cameraManager == null) {
                ToastUtil.errlog(TAG + ":Camera service not available");
                return;
            }

            for (String id : cameraManager.getCameraIdList()) {
                CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(id);
                Boolean hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (hasFlash != null && hasFlash && facing != null &&
                        facing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraId = id;
                    break;
                }
            }
        } catch (CameraAccessException | NullPointerException e) {
            ToastUtil.errlog(TAG + ":Camera initialization failed:" + e);
        }
    }

    public boolean isFlashAvailable() {
        return cameraId != null;
    }

    public boolean isFlashOn() {
        return isFlashOn;
    }

    public void toggle() {
        if (isFlashOn) {
            turnOff();
        } else {
            turnOn();
        }
    }

    public void turnOn() {
        if (!isFlashAvailable()) {
            ToastUtil.log(TAG + ":Flash not available");
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraManager.setTorchMode(cameraId, true);
                isFlashOn = true;
                ToastUtil.log(TAG + ":Flash turned ON");
            }
        } catch (CameraAccessException | SecurityException | NullPointerException e) {
            ToastUtil.errlog(TAG + ":Error turning flash ON:" + e);
        }
    }

    public void turnOff() {
        if (!isFlashAvailable()) {
            ToastUtil.log(TAG + ":Flash not available");
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraManager.setTorchMode(cameraId, false);
                isFlashOn = false;
                ToastUtil.log(TAG + ":Flash turned OFF");
            }
        } catch (CameraAccessException | SecurityException | NullPointerException e) {
            ToastUtil.errlog(TAG + ":Error turning flash OFF:" + e);
        }
    }

    public void release() {
        if (isFlashOn) {
            turnOff();
        }
        cameraManager = null;
        cameraId = null;
        instance = null;
    }
}