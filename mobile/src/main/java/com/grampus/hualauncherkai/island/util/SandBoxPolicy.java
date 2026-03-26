package com.grampus.hualauncherkai.island.util;

import android.content.Context;
import android.os.Environment;
import android.os.UserHandle;
import android.util.Log;

import com.grampus.hualauncherkai.island.shuttle.Shuttle;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SandBoxPolicy {
    private static final String TAG = "SandBoxPolicy";

    private static List<String> fixedPackageNames = new ArrayList<>();
    private static List<String> apkPackages = new ArrayList<>();

    private static String szUrl = "";
    private static final String LOCAL_APK_DIR = Environment.getExternalStorageDirectory() + "/yangtu/sandbox/apks";
    private static final String SERVER_PATH = "/teldown/encrypttemp/SandBoxSoftware/";

    public static void setUrl(String url) {
        szUrl = url;
    }

    public static String getUrl() {
        return szUrl;
    }

    public static void setFixedPackageNames(List<String> list) {
        fixedPackageNames = list;
    }

    public static List<String> getFixedPackageNames() {
        return fixedPackageNames;
    }

    public static void setApkPackages(List<String> list) {
        apkPackages = list;
    }

    public static List<String> getApkPackages() {
        return apkPackages;
    }

    /**
     * 设置跨资料限制
     *
     * @param context         调用方的上下文
     * @param disableCopyPaste true 表示禁止跨资料复制粘贴，false 表示允许
     * @param disableShareInto true 表示禁止个人向工作分享数据，false 表示允许
     * @return true 表示操作成功（已分派到工作资料并执行），false 表示前置条件不满足或调用失败
     */
    public static boolean setRestrictions(Context context,
                                          boolean disableCopyPaste,
                                          boolean disableShareInto) {
        if (!Users.isParentProfile() || !Users.hasProfile()) {
            Log.e(TAG, "前置条件不满足：非父用户或无工作资料");
            return false;
        }

        UserHandle target = Users.profile;
        if (target == null) {
            Log.e(TAG, "无法获取工作资料 UserHandle");
            return false;
        }

        Shuttle shuttle = new Shuttle(context, target);
        boolean launched = shuttle.launchNoThrows((Context profileContext) -> {
            DevicePolicies devicePolicies = new DevicePolicies(profileContext);
            if (devicePolicies.isProfileOwner()) {
                devicePolicies.setCrossProfileCopyPasteRestriction(disableCopyPaste);
                devicePolicies.setShareIntoManagedProfileRestriction(disableShareInto);
                Log.d(TAG, "工作资料内设置成功: copyPaste=" + disableCopyPaste
                        + ", shareInto=" + disableShareInto);
            } else {
                Log.w(TAG, "在工作资料中当前应用不是 Profile Owner");
            }
            return null;
        });

        if (!launched) {
            Log.e(TAG, "Shuttle 调用失败，可能工作资料未就绪");
        }
        return launched;
    }

    public static void downloadSandboxApks() {
        File dir = new File(LOCAL_APK_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        if (Objects.equals(szUrl, "")) return;

        for (String apkName : apkPackages) {
            String urlStr = szUrl + SERVER_PATH + apkName;
            downloadFile(urlStr, apkName, dir);
        }

        cleanupDirectory(dir, apkPackages);
    }

    /**
     * 实际下载文件
     */
    private static void downloadFile(String urlStr, String apkName, File targetDir) {
        File outputFile = new File(targetDir, apkName);
        if (outputFile.exists()) {
            Log.d(TAG, "文件已存在，跳过下载: " + outputFile.getAbsolutePath());
            return;
        }

        HttpURLConnection connection = null;
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        try {
            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.connect();

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "下载失败，响应码: " + connection.getResponseCode());
                return;
            }

            inputStream = connection.getInputStream();
            outputStream = new FileOutputStream(outputFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            Log.d(TAG, "下载完成: " + outputFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "下载异常: " + e.getMessage(), e);
            // 下载失败时删除可能不完整的文件
            if (outputFile.exists()) {
                outputFile.delete();
            }
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (outputStream != null) outputStream.close();
            } catch (Exception ignored) {}
            if (connection != null) connection.disconnect();
        }
    }

    /**
     * 清理目录中不在白名单中的文件
     */
    private static void cleanupDirectory(File dir, List<String> keepFileNames) {
        if (!dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isFile() && !keepFileNames.contains(file.getName())) {
                if (file.delete()) {
                    Log.d(TAG, "删除多余文件: " + file.getName());
                } else {
                    Log.w(TAG, "删除失败: " + file.getName());
                }
            }
        }
    }
}