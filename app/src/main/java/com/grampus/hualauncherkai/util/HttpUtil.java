package com.grampus.hualauncherkai.util;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * @author fsy
 * @date 2023/2/28 15:21
 */
public class HttpUtil {
    private OkHttpClient httpClient;

    public HttpUtil() {
        this.httpClient = new OkHttpClient();
    }

    // 同步（阻塞）GET请求
    public String doGet(String url) throws IOException {
        try {
            Request request = new Request.Builder().url(url).build();
            Call call = httpClient.newCall(request);
            Response response = call.execute();
            if (response.isSuccessful()) {
                return response.body().string();
            }
        }catch (Exception e)
        {
            ToastUtil.showLog("Exception:"+ e.toString() );
        }
        return "";
    }

    // 异步（非阻塞）GET请求
    public void doGetAsync(String url, Callback callback) {
        Request request = new Request.Builder().url(url).build();
        Call call = httpClient.newCall(request);
        call.enqueue(callback);
    }

    // 同步（阻塞）POST请求
    public String doPost(String url, Map<String, String> params) throws IOException {
        RequestBody formBody = buildRequestBody(params);
        return doPost(url,formBody);
    }

    // 同步（阻塞）POST请求  自定义RequestBody
    public String doPost(String url, RequestBody formBody){
        try {
            Request request = new Request.Builder().url(url).post(formBody).build();
            Call call = httpClient.newCall(request);
            Response response = call.execute();
            if (response.isSuccessful()) {
                return response.body().string();
            }
        }catch (Exception e)
        {
            ToastUtil.showLog("Exception:"+ e.toString() );
        }
        return "";
    }

    // 异步（非阻塞）POST请求
    public void doPostAsync(String url, Map<String, String> params, Callback callback) {
        RequestBody formBody = buildRequestBody(params);
        doPostAsync(url,formBody,callback);
    }

    // 异步（非阻塞）POST请求  自定义RequestBody
    public void doPostAsync(String url, RequestBody formBody, Callback callback) {
        Request request = new Request.Builder().url(url).post(formBody).build();
        Call call = httpClient.newCall(request);
        call.enqueue(callback);
    }

    private RequestBody buildRequestBody(Map<String, String> params) {
        FormBody.Builder formBuilder = new FormBody.Builder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            formBuilder.add(entry.getKey(), entry.getValue());
        }
        return formBuilder.build();
    }

    //我们的web通用返回节点
    private static class RecordResponseJson{
        int code;
        boolean success;
        String msg;
        int count;
        int data;//这里的data只是一个通话记录的id而已、

        //在内部类解析
        public static RecordResponseJson handleJson(String jsonResponse) throws Exception
        {
            ToastUtil.log("jsonResponse:"+ jsonResponse);

            Gson gson = new Gson();
            // ResponseJson responseJson = gson.fromJson(jsonResponse, ResponseJson.class);
            //{"code":0,"success":true,"msg":"请求成功","count":0,"data":24}
            RecordResponseJson responseJson = gson.fromJson(jsonResponse, RecordResponseJson.class);
            ToastUtil.log("code:"+ responseJson.code + "|success:" + responseJson.success + "|msg:"+ responseJson.msg + "|data:"+ responseJson.data );
            return responseJson;
        }
    }
}
