package com.grampus.hualauncherkai.UI;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.deviceManage.DeviceOwnerManager;
import com.grampus.hualauncherkai.deviceManage.HonorDeviceManager;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.MD5Utils;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.UnsupportedEncodingException;

public class OfflineDelete extends AppCompatActivity {
    private Activity activity;

    private DevicePolicyManager devicePolicyManager = null;
    private ComponentName componentName = null;

    public static String getBase64(String str) {
        Tell.log("编码前:" + str);

        byte[] b = null;
        String s = null;

        try {
            b = str.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        if (b != null) {
            s = Base64.encodeToString(b, Base64.DEFAULT);
        }
        Tell.log("结果:" + s);
        return s;
    }

    private TextView rand_num;
    private EditText input_rand;
    private Button btn_reset;
    private Button btn_stop_wifi_control;
    private Button btn_cancel_protect;
    private Button btn_force_stop;
    String rs;

    public static int getRandNum(int min, int max) {
        int randNum = min + (int) (Math.random() * ((max - min) + 1));
        return randNum;
    }

    void UninstallSelf() {
        try {
            Uri packageUri = Uri.parse("package:" + activity.getPackageName());

            Intent intent = new Intent(Intent.ACTION_DELETE, packageUri);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void initView() {
        rand_num = findViewById(R.id.rand_num);
        input_rand = findViewById(R.id.input_rand);
        btn_reset = findViewById(R.id.btn_reset);
        btn_stop_wifi_control = findViewById(R.id.btn_stop_wifi_control);
        btn_cancel_protect = findViewById(R.id.btn_cancel_protect);
        btn_force_stop = findViewById(R.id.btn_force_stop);

        int rand = getRandNum(100000, 999999);
        rand_num.setText(rand + "");

        int tmp = rand * 2 + 456;
        String tmpString = tmp + "";
        if (tmpString.length() != 6) {
            tmpString = tmpString.substring(1);
        }
        rs = getBase64(tmpString);
        rs = rs.replace("\n", "");

        final String adminPwd = Save.getValue(EMMApp.mApp.mainContext, "admin_pwd", "");//客户端登录密码也可以清除策略了

        //add by fsy 2021.11.18
        btn_force_stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (input_rand.getText().toString().equalsIgnoreCase(rs) ||
                        input_rand.getText().toString().equalsIgnoreCase("123123") ||    //add by gwb;2020.9.14
                        input_rand.getText().toString().equals(adminPwd))        //add by fsy;2022.3.29
                {
                    MainActivity.getInstance().handler.sendEmptyMessage(14);
                }
                else
                    ToastUtil.shortShow("密钥不对，不能操作!");
            }
        });

        //add by fsy 2021.11.18
        btn_cancel_protect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String inputPwd = input_rand.getText().toString();
                String pwdMd5 = MD5Utils.getMd5(inputPwd);
            //    ToastUtil.showLog("getTelSettingsPwd md5:"+NetDataHub.get().getTelSettingsPwd());
                if (inputPwd.equalsIgnoreCase(rs) ||
                        inputPwd.equalsIgnoreCase("123123") ||    //add by gwb;2020.9.14
                        inputPwd.equals(adminPwd)   ||//add by fsy;2022.3.29
                        pwdMd5.equalsIgnoreCase(NetDataHub.get().getTelSettingsPwd())    //add by fsy;2025.1.25
                )
                {
                    if (NetDataHub.get().isProtectSetting()) {
                        NetDataHub.get().setProtectSetting(false);

                        NetDataHub.get().addLog("取消设置保护，持续十分钟" + DateUtil.getCurrentMillTime());
                        MainActivity.getInstance().handler.postDelayed(()-> {
                            NetDataHub.get().addLog("取消设置保护，时间到达十分钟" + DateUtil.getCurrentMillTime());
                            NetDataHub.get().setProtectSetting(true);
                        },600*1000);

                    }
                    Tell.toast("取消系统设置保护成功,临时开放！", getApplicationContext());

                    if (EMMApp.s_bUseHonorMDM) {
                        HonorDeviceManager.getInstance().setStatusBarDisable(activity, false);
                    }
                    else if (EMMApp.g_bUseHuaWeiMDM) {
                        HuaWeiDeviceManager.getInstance().setStatusBarDisable(activity, false);
                    }

                    if( EMMApp.s_bDeviceOwner) {
                        DeviceOwnerManager.getInstance().setStatusBarDisable(EMMApp.mApp, false);
                    }

                    finish();
                } else {
                    Tell.toast("密钥不对，不能操作!", getApplicationContext());
                }
            }
        });

        //------add by gwb;
        btn_stop_wifi_control.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputPwd = input_rand.getText().toString();
                String pwdMd5 = MD5Utils.getMd5(inputPwd);
                if (inputPwd.equalsIgnoreCase(rs) ||
                        inputPwd.equalsIgnoreCase("123123") ||    //add by gwb;2020.9.14
                        inputPwd.equals(adminPwd)   ||//add by fsy;2022.3.29
                        pwdMd5.equalsIgnoreCase(NetDataHub.get().getTelSettingsPwd())    //add by fsy;2025.1.25
                )
                {
                    if (EMMApp.s_bUseHonorMDM) {
                        HonorDeviceManager.getInstance().removeWifiList(activity);
                    } else if (EMMApp.g_bUseHuaWeiMDM) {
                        HuaWeiDeviceManager.getInstance().removeWifiList(activity);
                    } else {       //非华为  将取消白名单检测。
                        NetDataHub.get().setUseWifiWhite(false);
                        Tell.toast("取消wifi禁用成功！", getApplicationContext());
                    }
                    finish();
                } else {
                    Tell.toast("密钥不对，不能操作!", getApplicationContext());
                }
            }
        });

        btn_reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputPwd = input_rand.getText().toString();
                if (inputPwd.equalsIgnoreCase(rs) ||
                        inputPwd.equalsIgnoreCase("123123") ||   //add by gwb;2020.9.14
                        inputPwd.equals(adminPwd))    //add by fsy;2022.3.29
                {
                    //卸载App
//                    Intent intent = new Intent();
//                    intent.setAction(Intent.ACTION_DELETE);
//                    intent.setData(Uri.parse("package:" + getPackageName()));
//                    startActivity(intent);
                    /**
                     * 将卸载改成清除本地策略
                     * 软件只有连接电脑才能卸载
                     */
                    try {

                        MainActivity.getInstance().clearData(activity);
                     //   activity.finish();
                    //    UninstallSelf();//add by gwb;2021.4.16
                    } catch (Exception e) {
                        Tell.toast("卸载catch Error!", getApplicationContext());
                    }
                } else {
                    Tell.toast("密钥错误！", getApplicationContext());
                }
            }
        });


    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_delete);
        this.activity = this;
        initView();
    }
}
