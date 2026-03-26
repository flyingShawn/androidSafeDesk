package com.grampus.hualauncherkai.Data;

/**
 * @author fsy
 * @date 2024/9/27 17:41
 * @description
 */
public class WifiInfo {

    //信号不足1也是不可以用吗？
    private boolean avalible;
    private String wifiName;
    private int signalLevel;    //信号强度这里分五级

    public boolean isAvalible() {
        return avalible;
    }

    public void setAvalible(boolean avalible) {
        this.avalible = avalible;
    }

    public String getWifiName() {
        return wifiName;
    }

    public void setWifiName(String wifiName) {
        this.wifiName = wifiName;
    }

    public int getSignalLevel() {
        return signalLevel;
    }

    public void setSignalLevel(int signalLevel) {
        this.signalLevel = signalLevel;
    }
}
