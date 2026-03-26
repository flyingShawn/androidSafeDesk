package com.grampus.hualauncherkai.UI;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.grampus.hualauncherkai.util.WifiAutoConnectManager;

public class SettingWIFIPassword extends AppCompatActivity
{
    private TextView tv_wifi_name;
    private Button btn_ok;
    private Button btn_cancel;
    private CheckBox cb_remember;
    private EditText et_wifi_password;
    private String wifiName;

    public static void  actionStart(Context context,String wifiName)
    {
        Intent intent = new Intent(context, SettingWIFIPassword.class);
        intent.putExtra("wifi_name",wifiName);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_wifi_password);

        btn_ok = findViewById(R.id.btn_ok);
        btn_cancel = findViewById(R.id.btn_cancel);
        cb_remember = findViewById(R.id.cb_remember);

        wifiName = getIntent().getStringExtra("wifi_name");

        tv_wifi_name = findViewById(R.id.tv_wifi_name);
        tv_wifi_name.setText(wifiName);
        btn_ok.setOnClickListener(v->{
            intputPassword(wifiName);
        });
        btn_cancel.setOnClickListener(v->{
            finish();
        });

        ToastUtil.log("SettingWIFIPassword: onCreate");
        et_wifi_password = findViewById(R.id.et_wifi_password);
        et_wifi_password.requestFocus();
        loadConfig();
    }

    private void loadConfig() {
        SharedPreferences sp = EMMApp.mApp.getSharedPreferences("wificonfig", Context.MODE_PRIVATE);
        String wifiPassword = sp.getString(wifiName, "");
        Boolean isRemember = sp.getBoolean("remember", true);
        cb_remember.setChecked(isRemember);
        if(isRemember)
        {
            et_wifi_password.setText(wifiPassword);
        }
        ToastUtil.log("wificonfig isRemember:" + isRemember +"|pwd:"+ wifiPassword );
    }

    private void intputPassword(final String wifi){

        ToastUtil.log("wificonfig wifi:" + wifi);
        String password = et_wifi_password.getText().toString();
        if (password.length() < 8) {
            ToastUtil.shortShow("密码长度不能小于8位");
            return;
        }
        SharedPreferences sp = EMMApp.mApp.getSharedPreferences("wificonfig", Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        //保存配置
        if(cb_remember.isChecked())
        {
            edit.putString(wifiName,password);
        }
        edit.putBoolean("remember",cb_remember.isChecked());
        edit.commit();//apply异步  commit阻塞

        ToastUtil.longShow("正在连接WIFI:"+wifi);

        WifiManager wifiManager = (WifiManager) EMMApp.mApp.mainContext.getSystemService(Context.WIFI_SERVICE);
        //如果不先关闭wifi再连接的话，一些设备总是不能切换wifi,连接上哪个就一直不会断开
        WifiAutoConnectManager.newInstance(wifiManager).reopenWifi();
        WifiAutoConnectManager.newInstance(wifiManager).connectWifi(wifi,password);


        String result = "connect end";
        Intent data = new Intent();
        data.putExtra("result", result);
        // 设置结果
        setResult(Activity.RESULT_OK, data);
        ToastUtil.log("result:"+result);
        finish(); // 关闭当前Activity

    }
}
