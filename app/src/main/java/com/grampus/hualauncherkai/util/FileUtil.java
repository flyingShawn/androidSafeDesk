package com.grampus.hualauncherkai.util;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.grampus.hualauncherkai.Data.AppItemRes;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;



/**
 *  @author fsy
 *  @date 2021/12/23 16:02
 *  目前是Http下载线程用的文件下载工具，目前两个地方用到
 * 软件商店和APK升级
 */
public class FileUtil {


    private AppItemRes appItem;

    private ProgressDialog updateDialog;
    public FileUtil( AppItemRes appItem) {
        this.appItem = appItem;
        updateDialog = appItem.getAppDialog();
    }

    public FileUtil() {
    }

    public ProgressDialog getUpdateDialog() {
        return updateDialog;
    }

    public void setUpdateDialog(ProgressDialog updateDialog) {
        this.updateDialog = updateDialog;
    }

    /**
     * 在SD卡上创建目录
     * @param dirName 目录名字
     * @return 文件目录
     */
    public File createDir(String dirName){
        Log.w("EMM","createDir-------");
        File dir = new File(dirName);
        dir.mkdir();
        return dir;
    }

    /**
     * 判断文件是否存在
     * @param fileName
     * @return
     */
    public boolean isFileExist(String path,String fileName){
        Log.w("EMM","isFileExist-------");
        File file = new File(path + "/"+fileName);
        return file.exists();
    }

    public boolean write2SDFromInput(String fullFileName,InputStream input,int apkSize){

        File file = new File(fullFileName);
        Log.d("EMM","FileUtil---------write2SDFromInput");
        try(OutputStream output = new FileOutputStream(file)) {

            byte [] buffer = new byte[16 * 1024];

            int initial = 0;
            int totalSize = 0;
            while(true){

                int nRead = input.read(buffer);
                if(nRead<1)
                    break;
    //            Log.w("EMM","nRead :"+nRead+" apkSize :"+apkSize);
                totalSize += nRead;
                int n = 100*totalSize/apkSize;
                if(n>1) {
                    initial += n;
                    totalSize = 0;
                    if(updateDialog !=null)
                        updateDialog.setProgress(initial);
                }

                output.write(buffer,0,nRead);
                output.flush();
            }
            if(appItem!=null)
            {
                appItem.setDownLoading(false);
                appItem.setPath(file.getAbsolutePath());
            }
            if(updateDialog !=null)
                updateDialog.dismiss();

            ToastUtil.showLog("EMMPath----path:"+file.getAbsolutePath());
            if(updateDialog !=null) //静默下载壁纸的不需要安装
                inStallFile(file);  //下载完成安装

            Log.e("EMMPath","end path:"+file.getAbsolutePath());
        } catch (Exception e) {
            Log.e("EMMPath","write2SDFromInput1 error"+e.toString());
            return false;
        }

        return true;
    }

    public static void installApk(File file) {
        Uri uri = null;
        try {

            NetDataHub.get().addLog("installApk-----下载完成，开始执行安装:"+file.getPath());
            EMMApp.mApp.canRefreshDesk = true;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                        if(EMMAccessibilityService.isStart()){
                            if(EMMAccessibilityService.getInstance().isUpdateApk == true)
                                EMMAccessibilityService.getInstance().autoUpdate();
                            EMMAccessibilityService.getInstance().isUpdateApk = false;
                        }
                    }
                }
            }).start();

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//为intent 设置特殊的标志，会覆盖 intent 已经设置的所有标志。
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {//7.0 以上版本利用FileProvider进行访问私有文件
                uri = FileProvider.getUriForFile(EMMApp.mApp.mainContext, "com.grampus.hualauncherkai.fileprovider", file);
            } else {
                //直接访问文件
                uri = Uri.fromFile(file);
            }
            intent.setAction(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            EMMApp.mApp.mainContext.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void inStallFile(File file)
    {
        try {
            if(file == null) {
                Log.i("EMM", "开始安装---file == null:");
                return;
            }
            if (!file.exists()) {
                NetDataHub.get().addLog("inStallFile----下载完成，但是文件不存在"+file.getPath());
                return;
            }
            //TODO Honor
            if(EMMApp.s_bUseHonorMDM)
            {
            //    HonorDeviceManager.getInstance().installPackage(EMMApp.mApp,file.getPath());
            //    return;
            }

            //申请安装前，可能会监测权限，然后被阻止，所以可以给5秒允许操作时间
            EMMApp.mApp.canOnlySettings = true;
            ToastUtil.showLog("EMM 开始安装---SDK_INT:"+Build.VERSION.SDK_INT);
            Log.i("EMM", "开始安装---1");
            if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
                boolean installAllowed =true;
                if(EMMApp.mApp.mainContext != null)
                {
                    Log.i("EMM","开始安装---EMMApp.getInstatnce().mainContext != null");
                    if(EMMApp.mApp.mainContext.getPackageManager()!=null) {
                        installAllowed = EMMApp.mApp.mainContext.getPackageManager().canRequestPackageInstalls();//是否允许安装包
                        Log.i("EMM","开始安装---getPackageManager != null");
                    }
                }

                NetDataHub.get().addLog("EMM 开始安装---installAllowed:"+installAllowed);
                if(installAllowed){
                    installApk(file);//允许，安装
                }else {

                    //sleep 1000,然后再来一次？
                    //跳转到设置页面，设置成允许安装
                    if(MainActivity.getInstance()!=null) {
                        MainActivity.getInstance().allowSetting(4*1000);
                    }

                    Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + EMMApp.mApp.mainContext.getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    EMMApp.mApp.mainContext.startActivity(intent);
                    installApk(file);
                    return;
                }
            }
            //版本低于8.0
            else {
                installApk(file);
            }
        }
        catch(Exception e) {
            Log.i("EMM","inStallFile-----安装下载文件失败!!!:"+e.toString());
//            System.out.println("inStallFile-----安装下载文件失败!!!");
        }
    }
}