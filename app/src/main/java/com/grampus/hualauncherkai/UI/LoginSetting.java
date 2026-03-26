package com.grampus.hualauncherkai.UI;

import android.app.admin.DevicePolicyManager;
import android.bluetooth.BluetoothAdapter;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.DeviceReceiver;
import com.grampus.hualauncherkai.Tools.DeviceUtils;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.deviceManage.HuaWeiDeviceManager;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.grampus.hualauncherkai.util.XClickUtil;

public class LoginSetting extends AppCompatActivity implements View.OnFocusChangeListener
{


    Button go_login;
    EditText admin_id;
    EditText admin_pw;
    EditText service_ad;
    Button go_offline_delete;
    Button btn_view_policy;
    private Button btn_more_setting;

    private androidx.core.widget.ContentLoadingProgressBar loginLoadingBar;
    private FrameLayout loginView;


    private MediaProjectionManager mediaProjectionManager;

    String ad;
    String id;
    String pw;

    Handler handler = new Handler(Looper.getMainLooper())
    {
        @Override
        public void handleMessage(Message msg)
        {
            if (msg.what == 1)
            {
                Tell.toast("登录成功", getApplicationContext());

                loginOK();
                DeviceInfoUtil.writeDiskInfo();//登录成功的时候，把diskNum也存一下，第一次启动的时候可能没给权限
                new Thread(NetCtrlHub.get()::GetServerPolicy).start();

                if(EMMApp.g_bUseHuaWeiMDM){

                 //   NetDataHub.get().setHuaWeiDesktop(LoginSetting.this);//add by gwb;2020.10.9
                 //   HuaWeiDeviceManager.getInstance().setHuaWeiDesktop(LoginSetting.this);
                    HuaWeiDeviceManager.getInstance().activeLicense();//进行激活
                }
            }
            else if (msg.what == 2)
            {
                Tell.toast((String) msg.obj, getApplicationContext());
                //ToastUtil.longShow((String) msg.obj);
            }
        }
    };

    void initView()
    {
        go_offline_delete = findViewById(R.id.go_offline_delete);
        btn_view_policy = findViewById(R.id.view_policy);
        go_login = findViewById(R.id.go_login);
        admin_id = findViewById(R.id.admin_id);
        admin_pw = findViewById(R.id.admin_pw);
        service_ad = findViewById(R.id.service_ad);
        service_ad.setText(NetCtrlHub.get().getServiceAd());
        loginLoadingBar = findViewById(R.id.login_loadingBar);
        loginLoadingBar.getIndeterminateDrawable().setColorFilter(ContextCompat.getColor(LoginSetting.this, R.color.brightBlue), PorterDuff.Mode.MULTIPLY);

        loginView = findViewById(R.id.login_view);

        btn_more_setting = findViewById(R.id.btn_more_setting);

/*
        go_login.setFocusable(true);
        go_login.setFocusableInTouchMode(true);

        btn_view_policy.setFocusable(true);
        btn_view_policy.setFocusableInTouchMode(true);

        go_offline_delete.setFocusable(true);
        go_offline_delete.setFocusableInTouchMode(true);

        btn_more_setting.setFocusable(true);
        btn_more_setting.setFocusableInTouchMode(true);


        go_login.setOnFocusChangeListener(this);
        btn_view_policy.setOnFocusChangeListener(this);
        go_offline_delete.setOnFocusChangeListener(this);
        btn_more_setting.setOnFocusChangeListener(this);
*/


        btn_more_setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(XClickUtil.isFastDoubleClick(btn_more_setting,1000))
                    return;

                Intent intent = new Intent(LoginSetting.this, MoreSettingActivity.class);
                startActivity(intent);

            }
        });


        go_offline_delete.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if(XClickUtil.isFastDoubleClick(go_offline_delete,1000))
                    return;
                startActivity(new Intent(LoginSetting.this, OfflineDelete.class));
                finish();
            }
        });
        btn_view_policy.setOnClickListener(new View.OnClickListener()//add by gwb;2020.10.15
        {
            @Override
            public void onClick(View v)
            {
                if(XClickUtil.isFastDoubleClick(btn_view_policy,1000))
                    return;


//                Intent intent = new Intent(LoginSetting.this,LockScreenActivity.class);
//                startActivity(intent);

                String adminid = "";
                String adminpwd = "";

                adminid = Save.getValue(LoginSetting.this, "admin_id", "");
                adminpwd = Save.getValue(LoginSetting.this, "admin_pwd", "");

                id = admin_id.getText().toString();
                pw = admin_pw.getText().toString();
                if ( id.equals(adminid)  && pw.equals(adminpwd))
                {
                    startActivity(new Intent(getApplicationContext(), SettingsPhone.class));
                    finish();
                }
                else {
                    Tell.toast("用户名或密码不对，请使用上次成功登陆的帐号和密码重试！", getApplicationContext());
                    return;
                }
            }
        });

        go_login.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {

                if(XClickUtil.isFastDoubleClick(go_login,1000))
                    return;
                if(EMMApp.mApp.startControl){
                    handler.sendEmptyMessage(1);
                }

                ad = service_ad.getText().toString();

                if(ad.compareToIgnoreCase("log") == 0)//add by gwb;2020.10.12
                {
                    Intent intent = new Intent(LoginSetting.this,LogActivity.class);
                    startActivity(intent);
                    finish();
                    return ;
                }

                //添加默认不输入端口的判断
                if (ad.indexOf(":") == -1)
                {
                    ad = ad + ":16670";
                }

                id = admin_id.getText().toString();
                pw = admin_pw.getText().toString();
                if (ad.equals("") || id.equals("") || pw.equals(""))    //密码可为空
                {
                    Tell.toast("不能有空项", getApplicationContext());

                    Log.w("EMMLogin","不能有空项");
                    return;
                }

             //   loginLoadingBar.setVisibility(View.VISIBLE);

                new Thread(new Runnable(){
                    @Override
                    public void run()
                    {
                        try
                        {
                            //Log.w("EMMLogin","Login url:"+url);
                            ToastUtil.showLog("HttpUtil--HttpGet---0:"+ "|"+ DateUtil.getCurrentMillTime());

                        //    String result = HttpRequest.httpGet(url, null);
                            String result = NetCtrlHub.get().goLogin(ad,id,pw);

                            ToastUtil.showLog("HttpUtil--HttpGet---1:"+ result + "|" + DateUtil.getCurrentMillTime());

                            //2021.3.17 注意：服务器php文件必须是没有UTF8 3个字节头的文件，否则这边一直会判断失败，应该返回的数据CHECKOK前面多了UTF8头了。
                            String re = result; // 如果结果为空，则直接赋值

                            if (result != null && !result.isEmpty()) { // 检查字符串是否为空
                                // 检查是否有 UTF-8 BOM
                                if (65279 == (int) result.charAt(0)) {
                                    re = result.substring(1);
                                } else {
                                    re = result;
                                }
                            }
                            if ("CHECKOK".equals(re))
                            {
                                Log.w("EMMLogin","CHECKOK");
                                handler.sendEmptyMessage(1);

                                Save.putValue(LoginSetting.this, "admin_id", id);//add by gwb;2020.10.15
                                Save.putValue(LoginSetting.this, "admin_pwd", pw);
                            }
                            else
                            {
                                Log.w("EMMLogin","CHECKError");
                                //System.out.println("登陆-----CHECKError.");
                                Message message = new Message();
                                if (re != null && re.length() > 0)
                                {
                                    Log.w("EMMLogin","用户名或密码错误");
                                    Tell.toast("登录失败" , getApplicationContext());
                                    message.obj = "登录失败：用户名或密码错误["+re+"]";
                                }
                                else
                                {
                                    Log.w("EMMLogin","登录失败");
                                    message.obj = "登录失败!";
                                }
                                message.what = 2;
                                handler.sendMessage(message);
                            }

                        }
                        catch (Exception e)
                        {
                            ToastUtil.showLog("登录失败--e:"+e.toString());
                         //   Tell.log(e.toString());
                            Message message = new Message();
                            message.what = 2;
                            //message.obj = e.toString();
                            message.obj = "登录失败：网络连接异常！";
                            handler.sendMessage(message);
                            //loginLoadingBar.setVisibility(View.INVISIBLE); del by gwb;2020.9.23 当登陆失败时，好像调用到这个会报错。线程里能直接调用界面吗？
                        }
                    }
                }).start();
                Log.w("EMMLogin","Login end");

            }
        });


        admin_pw.setOnEditorActionListener(new TextView.OnEditorActionListener()
        {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event)
            {
                if (actionId == EditorInfo.IME_ACTION_NEXT)
                {//判断动作标识是否匹配
                    // To do something
                }
                if (actionId == EditorInfo.IME_ACTION_GO)
                {
                    go_login.performClick();
                }
                return false;
            }
        });
    }


    /**
     * 添加平板和手机的判定
     */
    void loginOK()
    {
        NetCtrlHub.get().setServiceAd(ad);

        NetDataHub.m_ManagerLogon = true;//add by gwb;2020.9.16  刚登陆成功。
        sendBroadcastInfo();
        loginLoadingBar.setVisibility(View.INVISIBLE);

        startActivity(new Intent(getApplicationContext(), SettingsPhone.class));
        finish();
//        startActivity(new Intent(getApplicationContext(), Setting.class));
//        finish();
    }

    private void sendBroadcastInfo()
    {
        Intent intent = new Intent();
        intent.setAction("com.grampus.hualauncherkai.action.START_RECEIVER");
        sendBroadcast(intent);
    }

    /*
    @SuppressLint("RestrictedApi")
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // 检查事件是否为按键按下动作
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int keyCode = event.getKeyCode();

            // 使用switch语句来检查按下的键码
            switch (keyCode) {
                // 如果按下的是以下任一按键，则直接返回super.dispatchKeyEvent(event)
                // 这样，这些按键将不会触发recyclerView的显示逻辑

                case KeyEvent.KEYCODE_DPAD_UP:             // 方向键上
                case KeyEvent.KEYCODE_DPAD_DOWN:           // 方向键下
                case KeyEvent.KEYCODE_BACK:                // 返回键
                case KeyEvent.KEYCODE_POWER:               // 电源键
                case KeyEvent.KEYCODE_VOLUME_UP:           // 音量增大键
                case KeyEvent.KEYCODE_VOLUME_DOWN:         // 音量减小键
                case KeyEvent.KEYCODE_MUTE:                // 静音键
                case KeyEvent.KEYCODE_CHANNEL_UP:          // 频道增大键
                case KeyEvent.KEYCODE_CHANNEL_DOWN:        // 频道减小键
                case KeyEvent.KEYCODE_HOME:                // 主菜单键
                case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:    // 播放/暂停键

                case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:  // 快进键
                case KeyEvent.KEYCODE_MEDIA_REWIND:        // 倒退键
                case KeyEvent.KEYCODE_TV_INPUT:            // 输入源切换键
                case KeyEvent.KEYCODE_0:                   // 数字键0
                case KeyEvent.KEYCODE_1:                   // 数字键1
                case KeyEvent.KEYCODE_2:                   // 数字键2
                case KeyEvent.KEYCODE_3:                   // 数字键3
                case KeyEvent.KEYCODE_4:                   // 数字键4
                case KeyEvent.KEYCODE_5:                   // 数字键5
                case KeyEvent.KEYCODE_6:                   // 数字键6
                case KeyEvent.KEYCODE_7:                   // 数字键7
                case KeyEvent.KEYCODE_8:                   // 数字键8
                case KeyEvent.KEYCODE_9:                   // 数字键9
                    return super.dispatchKeyEvent(event);
                case KeyEvent.KEYCODE_DPAD_CENTER:  //确认？
                {
                    View focusedView = getCurrentFocus();
                    if (focusedView != null && focusedView.isEnabled()) {
                    //    ToastUtil.shortShow("focus enable2!" + focusedView.getAccessibilityClassName());
                        focusedView.performClick();
                        return true;
                    }
                }
                break;
                case KeyEvent.KEYCODE_MEDIA_STOP:          // 停止播放键
                    ToastUtil.shortShow("stop");
                {
                    View focusedView = getCurrentFocus();
                    if (focusedView != null && focusedView.isEnabled()) {
                        focusedView.performClick();
                        return true;
                    }
                }
                default:

                    break;
            }
        }
        return super.dispatchKeyEvent(event);
    }
    */


    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_login);

        Log.w("EMMLogin", "LoginSetting------onCreate---");
       // g_context= getApplicationContext();
        initView();

       // acquireDeviceAdmin();
        DeviceUtils.setStatusBarColor(this, R.color.brightBlue);
//       setNavigationBarColor(this, R.color.brightBlue);
    }

    public void acquireDeviceAdmin() {

        try {
            DevicePolicyManager devicePolicyManager = (DevicePolicyManager)getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName componentName = new ComponentName(this, DeviceReceiver.class);

            //BluetoothManager
            if(!devicePolicyManager.isAdminActive(componentName))
            {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                // 指定需要激活的组件
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "(激活窗口中的描述信息)");
                startActivityForResult(intent, 777);
            }
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                devicePolicyManager.setBluetoothContactSharingDisabled(componentName, true);
            }
            //  devicePolicyManager.setBluetoothDisabled(adminName, true);
        } catch (Exception e) {
            ToastUtil.errlog(e.toString());
        }

   //     disableBluetooth(this);

// 检查是否有权限

    }

    public static boolean disableBluetooth(Context context) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null ){//&& bluetoothAdapter.isEnabled()) {
            ToastUtil.log("bluetoothAdapter!= null  isEnabled");
            return bluetoothAdapter.disable();
        }else
            ToastUtil.log("bluetoothAdapter == null");
        return false;
    }
   @Override
    protected void onActivityResult(int requestCode, int resultCode,Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
       if (requestCode == 777) {
           MainActivity.getInstance().settingDefaultDesk();
       }
    }


    @Override
    public void onFocusChange(View v, boolean hasFocus) {

        if (v instanceof Button) {
            Button nowBtn = (Button)v;
            if (hasFocus) {
                nowBtn.setTextColor(Color.rgb(255, 0, 0));
            }else {
                nowBtn.setTextColor(Color.rgb(255, 255, 255));
            }

        }
    }
}
