package com.grampus.hualauncherkai.db;

import android.content.Context;

import androidx.core.util.Pair;

import com.grampus.hualauncherkai.Data.NetCtrlHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

/**
 * @author fsy
 * @date 2025/2/19 14:14
 * @description
 */
public class SimChangeHandler {
    private final RequestRepository repository;
    private final Context context;

    public SimChangeHandler(Context context) {
        this.context = context;
        this.repository = new RequestRepository(context);
    }

    // 处理SIM卡变更事件
    public void handleSimChange(String msg) {
        // 构建参数字符串（注意URL编码）
//        String params = "&simSerialNumber=" + encode(EMMApp.mApp.simSerialNumber) +
//                "&eventInfo=" + encode(msg) +
//                "&time=" + encode(DateUtil.getCurrentTime());

        String params = "&simSerialNumber=" + EMMApp.mApp.simSerialNumber +
                "&eventInfo=" + msg +
                "&time=" + DateUtil.getCurrentTime();
        new Thread(() -> {
            // 使用现有的网络请求类
//            boolean success = YourHttpClient.post("simChange", params);
            String rs = NetCtrlHub.getInfoFromAction("simChange", params);

            if(!"ok".equalsIgnoreCase(rs)){
                ToastUtil.showLog("retryPendingRequests---提交失败，save");
                repository.saveRequest("simChange", params);
            } else {
                // 提交成功后处理历史记录
           //     retryPendingRequests();
            }
        }).start();
    }

    // 重试所有未成功的请求
    public void retryPendingRequests() {
        new Thread(() -> {
            ToastUtil.showLog("retryPendingRequests---load history");
//            List<Pair<String, String>> pendingRequests = repository.getAllRequests();
            List<Pair<Long, String>> pendingRequests = repository.getAllRequests();
            for (Pair<Long, String> request : pendingRequests) {

                Long id = request.first;
                String actionParams = request.second;

                ToastUtil.showLog("\nretryPendingRequests---size:" + pendingRequests.size());
//                if (YourHttpClient.post(action, params)) {
                String rs = NetCtrlHub.getInfoFromAction(actionParams);

                repository.deleteRequestById(id);
//                if("ok".equalsIgnoreCase(rs)){
//                    repository.deleteRequest(action, params);
//                }
            }
        }).start();
    }


    // URL编码工具方法
    private String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }
}
