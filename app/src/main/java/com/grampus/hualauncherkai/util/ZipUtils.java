package com.grampus.hualauncherkai.util;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author fsy
 * @date 2024/7/25 9:47
 * @description
 */

public class ZipUtils {

    public static boolean unzip(String zipFilePath, String destDir) {

        ToastUtil.showLog("ZipUtils TaskRecv unzip:" + zipFilePath + "|" + destDir );
        File destDirFile = new File(destDir);
        if (!destDirFile.exists()) {
            destDirFile.mkdirs();
        }

        try (InputStream is = new FileInputStream(zipFilePath);
            ZipInputStream zis = new ZipInputStream(is)) {//, Charset.forName("UTF-16LE")
            ToastUtil.showLog("ZipUtils TaskRecv InputStream 1111");

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                ToastUtil.showLog("ZipUtils TaskRecv entry Name:" + entry.getName());

                File entryFile = new File(destDirFile, entry.getName());

                if (entry.isDirectory()) {
                    if (!entryFile.exists()) {
                        entryFile.mkdirs();
                    }
                } else {
                    File parentDir = entryFile.getParentFile();
                    if (!parentDir.exists()) {
                        parentDir.mkdirs();
                    }

                    try (FileOutputStream fos = new FileOutputStream(entryFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                    ToastUtil.showLog("ZipUtils TaskRecv InputStream 3 end");
                }
                zis.closeEntry();
            }
        } catch (Exception e) {
           ToastUtil.errlog("ZipUtils unzip TaskRecv error:" + e.toString());
           return false;
        }
        return true;
    }
}