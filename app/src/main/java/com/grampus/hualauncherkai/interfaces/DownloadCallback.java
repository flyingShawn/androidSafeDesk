package com.grampus.hualauncherkai.interfaces;

import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2024/7/24 13:26
 * @description
 */
public interface DownloadCallback {

    default void onSuccess() // 下载成功的回调
    {
        ToastUtil.showLog("下载成功");
    }
    default  void onFailure() // 下载失败的回调
    {
        ToastUtil.showLog("下载失败");
    }
}
