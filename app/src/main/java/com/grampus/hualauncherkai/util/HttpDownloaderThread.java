package com.grampus.hualauncherkai.util;

import android.app.ProgressDialog;
import android.util.Log;

import com.grampus.hualauncherkai.Data.AppItemRes;
import com.grampus.hualauncherkai.interfaces.DownloadCallback;

import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 *  @author fsy
 *  @date 2021/12/23 16:02
 * Http下载线程，目前两个地方用到
 * 软件商店和APK升级
 */
public class HttpDownloaderThread extends Thread{
    private URL url = null;
    private final String TAG = "EMMDownloaderThread";

    private String urlStr;
    private String path;
    private String fullFileName;

    private ProgressDialog updateDialog;
    private AppItemRes appItem;
    private int apkSize;
    private String downPicInfo;
    private DownloadCallback callback;


    public HttpDownloaderThread(String urlStr, String path, AppItemRes appItem) {
        this.urlStr = urlStr;
        this.path = path;
        this.appItem = appItem;
        this.fullFileName = appItem.getApkName();
        this.updateDialog = appItem.getAppDialog();
    }
    public HttpDownloaderThread(String urlStr,String fullFileName,ProgressDialog updateDialog) {
        this.urlStr = urlStr;
        this.fullFileName = fullFileName;
        this.updateDialog = updateDialog;
    }
    public HttpDownloaderThread(String urlStr, String fullFileName, ProgressDialog updateDialog, DownloadCallback callback) {
        this.urlStr = urlStr;
        this.fullFileName = fullFileName;
        this.updateDialog = updateDialog;
        this.callback = callback;
    }

    public String getUrlStr() {
        return urlStr;
    }

    public void setUrlStr(String urlStr) {
        this.urlStr = urlStr;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public AppItemRes getAppItem() {
        return appItem;
    }

    public void setAppItem(AppItemRes appItem) {
        this.appItem = appItem;
    }

    public String getDownPicInfo() {
        return downPicInfo;
    }
    public void setDownPicInfo(String downPicInfo) {
        this.downPicInfo = downPicInfo;
    }

    /**
     * @param urlStr   网址
     * @param localFullFile 本地保存的全路径文件名
     * @param updateDialog 进度条对话框
     * @return  -1，代表下载失败。返回0代表文件已经存在，应该是走不到的。返回1，代表成功。
     */
    public boolean downlaodApk(String urlStr, String localFullFile,ProgressDialog updateDialog) {

        Log.w(TAG,"updateApk--------3" +localFullFile);
       // InputStream input = null;
        try (InputStream input = getInputStearmFormUrl(urlStr);){
            FileUtil fileUtil = new FileUtil();
            fileUtil.setUpdateDialog(updateDialog);

            File file = new File(localFullFile);
            if(!file.getParentFile().exists()){  // 如果输出文件夹不存在
                file.getParentFile().mkdirs() ;
            }
            if (file.exists()) {
                ToastUtil.errlog("downlaodApk----file exist  delete");
                file.delete();
           //     return false;
            }

            boolean bsucess  = fileUtil.write2SDFromInput(localFullFile,input,apkSize);
            return bsucess;

        } catch (Exception e) {
            Log.e("EMM","downlaodFile1 error"+e.toString());
            return false;
        }
    }

    /**
    * @author  fsy
    * @date    2021/12/23 18:30
    * @return
    * @description
    */
    public boolean downlaodFile(String urlStr, String path, AppItemRes appItem) {

        InputStream input = null;
        try {
//            FileUtil fileUtil = new FileUtil();
            FileUtil fileUtil = new FileUtil(appItem);
            String localFullFile = path + "/"+appItem.getApkName();
            File file = new File(localFullFile);
            if(!file.getParentFile().exists()){  // 如果输出文件夹不存在
                file.getParentFile().mkdirs() ;
            }
            if (file.exists()) {
                Log.w("EMM","downlaodFile----isFileExist");
                return false;
            } else {
                input = getInputStearmFormUrl(urlStr);
            //    boolean bsucess = fileUtil.write2SDFromInput(path,appItem.getApkName(),input,apkSize);
                boolean bsucess = fileUtil.write2SDFromInput(localFullFile,input,apkSize);
                return bsucess;
            }
        } catch (Exception e) {
            Log.e("EMM","downlaodFile1 error"+e.toString());
            e.printStackTrace();
            return false;
        }
        finally {
            try {
                input.close();
            } catch (Exception e) {
                Log.e("EMM","downlaodFile error:"+e.toString());
                e.printStackTrace();
            }
        }
    }

    public InputStream getInputStearmFormUrl(String urlStr) throws Exception {
        InputStream input = null;

        url = new URL(urlStr);
        HttpURLConnection urlConn = (HttpURLConnection) url.openConnection();
        input = urlConn.getInputStream();
        apkSize = urlConn.getContentLength();
        Log.d("EMM","getInputStearmFormUrl----size:"+apkSize);

        return input;
    }

    @Override
    public void run() {
        if(appItem!=null)
        {
            downlaodFile(urlStr, path, appItem);
            //  downlaodFile(urlStr,path,appItem,fileName,updateDialog);
            //downlaodFile(urlStr,path,fileName,updateDialog);
        }else
        {
            boolean nOK = downlaodApk(urlStr, fullFileName, updateDialog);

            if (callback != null) {
                if(nOK)
                    callback.onSuccess();
                else
                    callback.onFailure();
            }

        }
    }
}