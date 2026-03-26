package com.grampus.hualauncherkai.Data;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.util.Log;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.FloatWindow.EMMForbidWindowManager;
import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2026/3/2 16:51
 * @description
 */
public class WaterMarkData {

    private  boolean watermarkOn = false;
    private  String watermarkText = "ip:{ip.ip.ip.ip}\n用户:{用户名}\n设备:{设备名}\n部门:{部门}";
    private  String watermarkStyle = "";
    private  boolean watermarkChanged = false;

    private static WaterMarkData instance = null;
    public static WaterMarkData instance() {
        if (instance == null) {
            instance = new WaterMarkData();
        }
        return instance;
    }

    public boolean isWatermarkOn() {
        return watermarkOn;
    }

    public void setWatermarkOn(boolean watermarkOn) {
        this.watermarkOn = watermarkOn;
    }

    public String getWatermarkText() {
        return watermarkText;
    }

    // 替换  {ip}    {用户名}    {设备名}
    public void setWatermarkText(String watermarkText) {
        if(!watermarkOn)
            return;
        watermarkText = watermarkText.replace("{ip}",SystemDataGet.getIp(EMMApp.mApp));
        watermarkText = watermarkText.replace("{用户名}",NetDataHub.get().getUserInfo());
        watermarkText = watermarkText.replace("{设备名}",EMMApp.mApp.deviceName);
        watermarkText = watermarkText.replace("`$`","\n");
        if(this.watermarkText != watermarkText)
        {
            watermarkChanged = true;
            this.watermarkText = watermarkText;
        }
    }

    public String getWatermarkStyle() {
        return watermarkStyle;
    }

    //"60`18`1`0`0`#FF0000"
    public void setWatermarkStyle(String watermarkStyle) {
        if(!watermarkOn)
            return;
        if(this.watermarkStyle != watermarkStyle)
        {
            watermarkChanged = true;
            this.watermarkStyle = watermarkStyle;
            ToastUtil.showLog("watermarkStyle:" + watermarkStyle);
            parseConfig(watermarkStyle);
        }
    }

    public int typeStyle = Typeface.NORMAL;
    public int finalColor = 0x40FF0000;
    private int alpha = 60; //如果是0可能会崩溃
    public int textSize = 16;

    private boolean bold;
    private boolean italic;
    public boolean underline;
    private String textColor = "";

    public void parseConfig(String style) {

        if (style == null || style.isEmpty()) {
            return;
        }

        String[] arr = style.split("`");
        if (arr.length < 6) {
            return;
        }

        try {
            // 透明度
            alpha = Integer.parseInt(arr[0]);
            alpha = (int)((100 - alpha) * 255 /100.0);
            // 字体大小
            textSize = Integer.parseInt(arr[1]);
            // 粗体
            bold = "1".equals(arr[2]);
            // 斜体
            italic = "1".equals(arr[3]);
            // 下划线
            underline = "1".equals(arr[4]);
            // 颜色
            textColor = arr[5];

        } catch (Exception e) {
            // 解析异常，恢复默认值
            alpha = 60;
            textSize = 48;
            bold = false;
            italic = false;
            underline = false;
            textColor = "#FF0000";
        }
        applyStyle();
    }

    public void applyStyle()
    {
        // 颜色 + 透明度
        try {
            int baseColor = Color.parseColor(textColor);
            finalColor = Color.argb(
                    alpha,
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
            );
        } catch (Exception e) {
            finalColor = 0x40000000;
        }

        // 样式
        if (bold && italic) {
            typeStyle = Typeface.BOLD_ITALIC;
        } else if (bold) {
            typeStyle = Typeface.BOLD;
        } else if (italic) {
            typeStyle = Typeface.ITALIC;
        }
    }

    public void checkStautus(Handler handler) {

        try {

        if(EMMForbidWindowManager.isWatermarkShowing()&&
               (!watermarkOn || watermarkChanged) )
        {
            ToastUtil.showLog("水印需要关闭");
            handler.post(() -> EMMForbidWindowManager.removeWatermark(EMMApp.mApp.mainContext));
            return;
        }

        if(!watermarkOn || !watermarkChanged || watermarkText.isEmpty() || watermarkStyle.isEmpty())
            return;

        ToastUtil.showLog("watermark----checkStautus, change:" + watermarkChanged);
        //水印存在的情况下，水印没变化，返回    水印不存在的情况下，水印没变化，不创建
        //水印存在的情况下，水印变化，移除水印，重新创建水印
        //水印不存在的情况下，水印变化，创建水印

        //水印开关关闭的情况下，移除水印
        ToastUtil.showLog("开始创建水印");
        handler.postDelayed(() -> EMMForbidWindowManager.createWatermark(EMMApp.mApp.mainContext), 500);

        watermarkChanged = false;

        }catch (Exception e){
            ToastUtil.errlog("RefreshTask error---"+e.toString());
        }
    }

}
