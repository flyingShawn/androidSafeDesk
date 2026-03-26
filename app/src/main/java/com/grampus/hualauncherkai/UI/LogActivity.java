package com.grampus.hualauncherkai.UI;

import static com.grampus.hualauncherkai.Tools.DeviceUtils.setNavigationBarColor;
import static com.grampus.hualauncherkai.Tools.DeviceUtils.setStatusBarColor;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.ContentLoadingProgressBar;

import com.grampus.hualauncherkai.Data.AppDataHub;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.Tell;
import com.hjq.bar.OnTitleBarListener;
import com.hjq.bar.TitleBar;

public class LogActivity extends AppCompatActivity
{
    TitleBar titleBar;
    TextView log_textview;
    ContentLoadingProgressBar loadingBar;

    Handler handler = new Handler()
    {
        @Override
        public void handleMessage(Message msg)
        {
            if (msg.what == 1)
            {
                reflashLog();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        setStatusBarColor(this, R.color.brightBlue);
        setNavigationBarColor(this,R.color.brightBlue);


        loadingBar=findViewById(R.id.loadingBar);
        loadingBar.setVisibility(View.VISIBLE);

        init();

        Handler handler = new Handler();
        handler.postDelayed(new Runnable()
        {
            @Override
            public void run()
            {
                loadingBar.setVisibility(View.INVISIBLE);
            }
        }, 1000);

        reflashLog();
    }

    private void init()
    {
        titleBar=findViewById(R.id.phone_settings_titlebar);
        titleBar.setOnTitleBarListener(new OnTitleBarListener()
        {
            @Override
            public void onLeftClick(View v)
            {
                onBackPressed();
            }

            @Override
            public void onTitleClick(View v)
            {

            }

            @Override
            public void onRightClick(View v)
            {
                loadingBar.setVisibility(View.VISIBLE);

                Handler handler = new Handler();
                handler.postDelayed(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        loadingBar.setVisibility(View.INVISIBLE);
                    }
                }, 1000);

                reflashLog();
            }
        });

        log_textview=findViewById(R.id.log_textview);
        log_textview.setMovementMethod(ScrollingMovementMethod.getInstance());
    }

    private void reflashLog()
    {
        log_textview.setText(NetDataHub.get().getAllLog());
    }

    public void OnDeleteLogClick(View view){
        NetDataHub.get().deleteAllLog();
        Tell.toast("清理日志成功！", getApplicationContext());
        reflashLog();
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        AppDataHub.getInstance().isCanSetting = false;
    }

    @Override
    protected void onStop()
    {
        super.onStop();
        AppDataHub.getInstance().isCanSetting = false;
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        AppDataHub.getInstance().isCanSetting = false;
    }

    @Override
    protected void onStart()
    {
        super.onStart();
        AppDataHub.getInstance().isCanSetting = true;
    }

    @Override
    protected void onRestart()
    {
        super.onRestart();
        AppDataHub.getInstance().isCanSetting = true;
    }
}
