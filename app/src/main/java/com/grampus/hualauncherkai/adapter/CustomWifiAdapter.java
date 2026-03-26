package com.grampus.hualauncherkai.adapter;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.text.TextUtils;
import android.widget.ArrayAdapter;

import com.grampus.hualauncherkai.Data.WifiInfo;
import com.grampus.hualauncherkai.EMMApp;

import java.util.ArrayList;
import java.util.List;

/**
 * @author fsy
 * @date 2024/9/27 16:53
 * @description
 */
public class CustomWifiAdapter extends ArrayAdapter<String> {

    private final Context context;

    WifiInfo wifiInfo;
    List<WifiInfo> wifiInfoList;

    public CustomWifiAdapter(Context context,int resource, String[] list)
    {
        super(context, resource, list);
        this.context = context;
        checkWifiInfo(list);

    }

    private void checkWifiInfo(String[] wifiList){
        wifiInfoList = new ArrayList<>();

        WifiManager wifiManager = (WifiManager) EMMApp.mApp.mainContext.getSystemService(Context.WIFI_SERVICE);
        List<ScanResult> list = wifiManager.getScanResults();

        for (String wifiName : wifiList )
            for (ScanResult scResult : list) {
                if (!TextUtils.isEmpty(scResult.SSID) && scResult.SSID.equals(wifiName)) {
                    int nSignalLevel = wifiManager.calculateSignalLevel(scResult.level,5);
//                    R.drawable.ic_wifi_signal_0
                    wifiInfo = new WifiInfo();
                    wifiInfo.setAvalible(true);
                    wifiInfo.setWifiName(wifiName);
                    wifiInfo.setSignalLevel(nSignalLevel);
                    wifiInfoList.add(wifiInfo);
                    break;
                }
            }
        //先把可用wifi加一遍，再把不可用的也加一遍，信号也填上
        for (String wifiName : wifiList ) {
            for (ScanResult scResult : list) {
                if (!TextUtils.isEmpty(scResult.SSID) && scResult.SSID.equals(wifiName)) {
                    break;
                }
            }
            wifiInfo = new WifiInfo();
            wifiInfo.setWifiName(wifiName);
            wifiInfo.setAvalible(false);
            wifiInfo.setSignalLevel(0);
            wifiInfoList.add(wifiInfo);
        }


    }







/*
    private final int maxConnections;
    private final Context context;
    private final String[] wifiList;


    public CustomWifiAdapter(Context context,int resource, String[] wifiList, int maxConnections)
    {
        super(context, resource, wifiList);
        this.context = context;
        this.wifiList = wifiList;
        this.maxConnections = maxConnections;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable @org.jetbrains.annotations.Nullable View convertView, @NonNull ViewGroup parent) {

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.item_select_wifi, parent, false);

        TextView textView = (TextView) rowView.findViewById(R.id.tv_wifi);
        textView.setText(wifiList[position]);

        if (position < maxConnections) {
            ToastUtil.log("position "+position + "|maxConnections=" + maxConnections);
            // 设置可点击的颜色
            textView.setTextColor(context.getResources().getColor(R.color.clickable_color));
            textView.setEnabled(true);
        } else {
            // 设置不可点击的颜色
            textView.setTextColor(context.getResources().getColor(R.color.not_clickable_color));
            textView.setEnabled(false);
        }

        return rowView;


  //      return super.getView(position, convertView, parent);
    }

 */
}
