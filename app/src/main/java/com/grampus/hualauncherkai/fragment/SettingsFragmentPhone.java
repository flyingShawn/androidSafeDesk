package com.grampus.hualauncherkai.fragment;

import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.preference.Preference;
import android.preference.PreferenceFragment;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.UI.AppWhiteListActivity;
import com.grampus.hualauncherkai.UI.LogActivity;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.UI.ShowAdminRightActivity;
import com.grampus.hualauncherkai.UI.ShowDeviceManageActivity;
import com.grampus.hualauncherkai.UI.WiFiWhiteListActivity;

public class SettingsFragmentPhone extends PreferenceFragment implements Preference.OnPreferenceClickListener
{
    private Preference whiteList;
    private Preference deviceManage;
    private Preference viewLog;
    private Preference adminSettings;

    private Preference appwhiteList;
    private Preference wifiwhiteList;

    private Preference updateVersion;


    //---------add by gwb;2020.10.21    //Looper.getMainLooper() 2022.12.29
    public Handler handler = new Handler(Looper.getMainLooper())
    {
        @Override
        public void handleMessage(Message msg)
        {
            super.handleMessage(msg);
            if (msg.what == 10)
            {
                System.out.println("SettingsFragmentPhone---收到消息了");
                if(MainActivity.getInstance()!=null)
                    MainActivity.getInstance().showDialog(SettingsFragmentPhone.this.getActivity(),(String)msg.obj);
                //SettingsFragmentPhone.this.getActivity().finish();
            }
        }
    };
    //-----------------------

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        // TODO Auto-generated method stub
        super.onCreate(savedInstanceState);

        //--------add by gwb;2020.9.24
        addPreferencesFromResource(R.xml.leftfrag2);

        appwhiteList=findPreference("whiteApp_list");
        appwhiteList.setOnPreferenceClickListener(this);

        wifiwhiteList=findPreference("whiteWifi_list");
        wifiwhiteList.setOnPreferenceClickListener(this);

        deviceManage=findPreference("device_manage");
        deviceManage.setOnPreferenceClickListener(this);

        viewLog=findPreference("view_log");
        viewLog.setOnPreferenceClickListener(this);

        adminSettings=findPreference("admin_settings");
        adminSettings.setOnPreferenceClickListener(this);

        updateVersion=findPreference("update_self");
        updateVersion.setOnPreferenceClickListener(this);



        //-------------------end.
    }
    @Override
    public boolean onPreferenceClick(Preference preference)  //add by gwb;2020.9.24
    {
        FragmentManager manager = getFragmentManager();
        FragmentTransaction transaction=manager.beginTransaction();

        if (appwhiteList!=null && appwhiteList.equals(preference))
        {
            Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(), AppWhiteListActivity.class);
            startActivity(intent);
        }
        else if (wifiwhiteList!=null && wifiwhiteList.equals(preference))
        {
            Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(), WiFiWhiteListActivity.class);
            startActivity(intent);
        }
        else if (deviceManage!=null && deviceManage.equals(preference))
        {
           // Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(),admin_devicemanage.class);
            Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(), ShowDeviceManageActivity.class);

            startActivity(intent);
        }
        else if (viewLog.equals(preference))
        {
            Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(), LogActivity.class);
            startActivity(intent);
        }
        else if(adminSettings.equals(preference)) {
            Intent intent = new Intent(SettingsFragmentPhone.this.getActivity(), ShowAdminRightActivity.class);
            startActivity(intent);
        }
        else if(updateVersion.equals(preference)) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    String szServerVersion = NetCtrlHub.get().CheckUpdateVersion(false);//检查升级   不能在主线程里面访问网络
//                    if(szServerVersion.length()>0) {//需要升级
//                        Message message = new Message();
//                        message.what = 5;
//                        message.obj = szServerVersion;
//                        handler.sendMessage(message);
//                    }
                }
            }).start();
            //NetCtrlHub.get().CheckUpdateVersion(true);//检查升级   不能在主线程里面访问网络
        }


        return true;
    }


}
