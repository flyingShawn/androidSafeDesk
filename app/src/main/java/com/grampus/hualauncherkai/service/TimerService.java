package com.grampus.hualauncherkai.service;

import android.app.IntentService;
import android.content.Intent;

import androidx.annotation.Nullable;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2023/8/24 10:22
 * @description
 * 2024.7.29 note:这个应该是不好用然后没用吧
 */
public class TimerService extends IntentService {
    public static int TimerCount = 0;

    public TimerService() {
        super("TimerService");
    }

    @Override
    protected void onHandleIntent(@Nullable @org.jetbrains.annotations.Nullable Intent intent) {

        ToastUtil.log("123123|TimerService onHandleIntent"+TimerCount);

        if(TimerCount++ > 100)
            TimerCount = 0;
        NetCtrlHub.get().TimerCheckMain(TimerCount);
    }
}
