package com.grampus.hualauncherkai.UI;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Receiver.WifiHub;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.adapter.WifiListAdapter;
import com.grampus.hualauncherkai.util.ToastUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/**
 * @author fsy
 * @date 2024/9/30 11:55
 * @description
 */
public class WifiSettingsActivity  extends AppCompatActivity {

    private WifiSettingsActivity activity;
    private ListView lv_white_list;
    private Button close_button;
    private TextView tv_cur_wifi;

    Handler mHandler = new Handler(Looper.getMainLooper())
    {
        @Override
        public void handleMessage(Message msg)
        {
            if (msg.what == 1)
            {
                String curWifi = WifiHub.getWifiSSID(activity);
                tv_cur_wifi.setText(curWifi);
            }
            else if (msg.what == 2)
            {
                finish();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi_settings);
        this.activity = this;

        lv_white_list = findViewById(R.id.lv_white_list);
        close_button = findViewById(R.id.close_button);
        tv_cur_wifi = findViewById(R.id.tv_cur_wifi);

        close_button.setOnClickListener((v)->{
            finish();
        });
        listWIFI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String curWifi = WifiHub.getWifiSSID(this);
        tv_cur_wifi.setText(curWifi);
    }

    private boolean isWifiExists(String wifiName){
        WifiManager wifiManager = (WifiManager) EMMApp.mApp.mainContext.getSystemService(Context.WIFI_SERVICE);
        List<ScanResult> list = wifiManager.getScanResults();
       // ToastUtil.errlog("list size:" + list.size());
        //       ToastUtil.log("|level:"+scResult.level + "|nLevel:" + nLevel + "|getSignalLevel:" + getSignalLevel(scResult.level));
        for (ScanResult scResult : list) {

            if (!TextUtils.isEmpty(scResult.SSID) && scResult.SSID.equals(wifiName)) {
             //   int nLevel = wifiManager.calculateSignalLevel(scResult.level,5);
                return true;
            }

        }
        return false;
    }

    /**
     * @author  fsy
     * @date    2022/11/14 14:56
     * @return
     * @description  设置wifi白名单内的连接
     */
    private void listWIFI()
    {
        try {

            final String wifiListString = (String) Save.readFile(EMMApp.mApp.mainContext, "wifiList");
            JSONArray wifiList = new JSONArray(wifiListString);

            Log.w("EMMA11y",wifiListString+"|"+wifiList.length()+"|"+wifiList);

            if(wifiList.length()<1) {
                ToastUtil.shortShow("未设置可用白名单WIFI，请联系管理员");
                return;
            }

                String[] wifi_list = new String[wifiList.length()];

            //*2.0   4.0
            int j=0;
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");

                //wifi白名单列表，可用wifi是绿色，当前不可用wifi是灰色禁用
                if(isWifiExists(name1)) {
                    wifi_list[j]=name1;
                    ToastUtil.log("wifi_list1 "+wifi_list[j] + "|j=" + j);
                    j++;
                }
            }
            int maxConnections = j;
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");

                //wifi白名单列表，可用wifi是绿色，当前不可用wifi是灰色禁用
                if(!isWifiExists(name1)) {
                    wifi_list[j]=name1;
                    ToastUtil.log("wifi_list1 "+wifi_list[j] + "|j=" + j);
                    j++;
                }
            }
            // */
            /*/3.0
            for (int i = 0; i < wifiList.length(); i++) {
                JSONObject one = wifiList.getJSONObject(i);
                String name1 = one.getString("Name1");
                wifi_list[i]=name1;
                ToastUtil.log("wifi_list1 "+wifi_list[i] + "|i=" + i);
            }

            */
            //这里适配器中，只有wifi文字，最好是
            //        final ArrayAdapter<String> wifiAdapter = new ArrayAdapter<>(getActivity(), R.layout.item_select_wifi, wifi_list);
            //2.0        final CustomWifiAdapter wifiAdapter = new CustomWifiAdapter(getActivity(), R.layout.item_select_wifi, wifi_list,maxConnections);
            //3.0        final CustomWifiAdapter wifiAdapter = new CustomWifiAdapter(getActivity(), R.layout.item_select_wifi, wifi_list);
            //3.0        int maxConnections = wifiAdapter.getCount();
            final WifiListAdapter wifiAdapter = new WifiListAdapter(this, R.layout.item_wifi, wifi_list,maxConnections);


            lv_white_list.setAdapter(wifiAdapter);
//            lv_white_list.setPadding(120,30,0,0);
//            lv_white_list.setDivider(null);
//            lv_white_list.setDividerHeight(0);
            lv_white_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    //    EMMForbidWindowManager.removeSmallWindow(context);
                    //    EMMFloatWindowService.getInstance().shouldShow=false;

                    ToastUtil.log("onItemClick i :"+i + "|maxConnections=" + maxConnections);
                    if(i < maxConnections) {
                    //    SettingWIFIPassword.actionStart(activity, wifi_list[i]);

                        Intent intent = new Intent(activity, SettingWIFIPassword.class);
                        intent.putExtra("wifi_name", wifi_list[i]);
                        startActivityForResult(intent, 101);
                    }

//                    intputPassword(wifi_list[i]);
                    //   settingWifiDialog.dismiss();
                    //   settingWifiDialog.cancel();
                }
            });
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

    //    ToastUtil.log("onActivityResult:"+requestCode);
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                mHandler.sendEmptyMessageDelayed(1,3000);
            }
        }
    }

    //如果没设置过wifi密码的，首次点击，要设置wifi，如果设置过的，点击就连接，那如何知道连接是否成功呢，

}
