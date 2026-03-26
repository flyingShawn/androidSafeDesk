package com.grampus.hualauncherkai.Data;

import static com.grampus.hualauncherkai.util.DeviceInfoUtil.getWifiMacAddress;

import android.util.Log;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Tools.HttpRequest;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * @author fsy
 * @date 2021/12/27 14:09
 * @desc 本来是打算把那些策略值变了都从NetCheck中抽离出来保存到这里，但是太多了，现在只抽离了NACCheck
 */
public class AndroidPolicy {

    public static String NACUrl0 = "";
   // public static String NACAddr0 = "";

    public static String getNACCheck() {
        String strRet = getNACCheckNew();
        if(StringUtil.isEmpty(strRet))
            strRet = getNACCheckOld();
        return strRet;
    }

    public static String getNACCheckOld(){

        try {
            NACUrl0 = "http://" + NetDataHub.NACAddr + "/TimerAction.php?ip=" + SystemDataGet.getIp(EMMApp.mApp.mainContext) + "&mac=" + getWifiMacAddress();//getPhoneIp()

            ToastUtil.showLog(DateUtil.getCurrentMillTime() +"[getNACCheckOld]:" + NACUrl0 );

            String rs = HttpRequest.httpGet(NACUrl0, null);

            ToastUtil.showLog(DateUtil.getCurrentMillTime()+"[getNACCheckOld]:" + NACUrl0 + "  rs:[" + rs + "]\n");

            Log.w("EMMNACUrl", "返回值：" + rs);
            return rs;
        } catch (Exception e) {
            ToastUtil.showLog("[getNACCheckOld---Catch Error]:" + NACUrl0 + "  " + e.toString() + "\n\n");
        }
        return "";
    }

    /**
     * @author  fsy
     * @date 2024/6/13 9:58
     * @description 新web接口，我传入ip地址，那边判断是准入还是 // http://localhost/zr/zrcheck
     */
    public static String getNACCheckNew() {

        String NACUrl = "http://" + NetDataHub.NACAddr + "/zr/zrcheck";
        String szCmd = String.format("%s#%s",SystemDataGet.getIp(EMMApp.mApp.mainContext),getWifiMacAddress());

        ToastUtil.showLog(DateUtil.getCurrentMillTime()+ ":new web NACUrl:" + NACUrl);
        String response = "";
        try {
            Map<String, String> postParams = new HashMap<>();
            postParams.put("message", szCmd); // 参数名和值
            response = HttpRequest.httpPost(NACUrl, postParams);
            ToastUtil.showLog(DateUtil.getCurrentMillTime()+ ":new response:" + response);

            // 处理响应
        } catch (Exception e) {
            ToastUtil.showLog(DateUtil.getCurrentMillTime()+ ":getNACCheckNew error:" + e.toString());
        }
// 2025.5.13 安卓4.4.4设备，用OkHttpClient的方法造成程序无响应了，OkDroid那个也不行
//        if( Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP )
//        {
//            return "";
//        }
//        RequestBody requestBody = new FormBody.Builder()
//                .add("message", szCmd)
//                .build();
//        HttpUtil httpUtil = new HttpUtil();
//        String response = httpUtil.doPost(NACUrl, requestBody);
//        ToastUtil.showLog(DateUtil.getCurrentTimeMills() + ":getNACCheckNew response:" + response);
        //新准入
        return response;
    }

}
