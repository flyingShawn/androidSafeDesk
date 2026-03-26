package com.grampus.hualauncherkai.Data;

import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @author fsy
 * @date 2023/10/24 10:34
 * @description 加载桌面图标需要用到，内部封装一层 ResolveInfo，用于显示基础的应用信息
 *          还有额外添加的管理员设置和应用商店以及快捷方式
 */
public class AppInfo {

    private boolean baseApp;
    private ResolveInfo resolveInfo;
    private String showName;
    private int resId;
    private Drawable drawable;
    View.OnClickListener clickListener;

    public Drawable getDrawable() {
        return drawable;
    }

    public AppInfo setDrawable(Drawable drawable) {
        this.drawable = drawable;
        return this;
    }


    public View.OnClickListener getClickListener() {
        return clickListener;
    }

    public void setClickListener(View.OnClickListener clickListener) {
        this.clickListener = clickListener;
    }


    public boolean isBaseApp() {
        return baseApp;
    }

    public AppInfo setBaseApp(boolean baseApp) {
        this.baseApp = baseApp;
        return this;
    }

    public String getShowName() {
        return showName;
    }

    public AppInfo setShowName(String showName) {
        this.showName = showName;
        return this;
    }

    public int getResId() {
        return resId;
    }

    public AppInfo setResId(int resId) {
        this.resId = resId;
        return this;
    }

    public ResolveInfo getResolveInfo() {
        return resolveInfo;
    }

    public AppInfo setResolveInfo(ResolveInfo resolveInfo) {
        this.resolveInfo = resolveInfo;
        return this;
    }
}
