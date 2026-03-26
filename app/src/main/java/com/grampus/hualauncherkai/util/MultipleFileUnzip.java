package com.grampus.hualauncherkai.util;
import android.util.Log;

import com.grampus.hualauncherkai.Tools.FileExplorer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
/**
 * @author fsy
 * @date 2024/7/24 17:54
 * @description
 */

public class MultipleFileUnzip{

    public void unZip(String zipFilePath){
        ToastUtil.showLog("downFileCallBack   unzip 0");
        //定义解压的文件名
        OutputStream out = null ;   // 定义输出流，用于输出每一个实体内容
        InputStream input = null ;  // 定义输入流，读取每一个ZipEntry
        try {
            //待解压的zip文件，需要在zip文件上构建输入流，读取数据到Java中
            File file = new File(zipFilePath) ;   // 定义压缩文件名称
            File outFile = null ;   // 输出文件的时候要有文件夹的操作
            ZipFile zipFile = new ZipFile(file);

            ZipInputStream zipInput = null ;    // 定义压缩输入流


            ZipEntry entry = null ; // 每一个压缩实体
            zipInput = new ZipInputStream(new FileInputStream(file)) ;  // 实例化ZIpInputStream

            ToastUtil.showLog("downFileCallBack   unzip 1");
            //遍历压缩包中的文件
            while((entry = zipInput.getNextEntry())!=null){ // 得到一个压缩实体
                ToastUtil.showLog("EMM unzip 解压缩" + entry.getName() + "文件"); ;
                outFile = new File(FileExplorer.getFullPath("/yangtu/" + entry.getName())) ;   // 定义输出的文件路径
                if(!outFile.getParentFile().exists()){  // 如果输出文件夹不存在
                    outFile.getParentFile().mkdirs() ;
                    // 创建文件夹 ,如果这里的有多级文件夹不存在,请使用mkdirs()
                    // 如果只是单纯的一级文件夹,使用mkdir()就好了
                }
                if(!outFile.exists()){  // 判断输出文件是否存在
                    if(entry.isDirectory())
                    {
                        outFile.mkdirs();
                        ToastUtil.errlog("create directory...");
                    }
                    else
                    {
                        outFile.createNewFile() ;   // 创建文件
                        ToastUtil.errlog("create file...");
                    }
                }
                ToastUtil.showLog("downFileCallBack   unzip 2");
                if(!entry.isDirectory())
                {
                    input = zipFile.getInputStream(entry) ; // 得到每一个实体的输入流
                    out = new FileOutputStream(outFile) ;   // 实例化文件输出流
                    int temp = 0 ;
                    while((temp=input.read())!=-1){
                        out.write(temp) ;
                    }
                    input.close() ;     // 关闭输入流
                    out.close() ;   // 关闭输出流
                }

            }
            input.close() ;

        } catch (Exception e) {
            e.printStackTrace();
        }

        finally {
            try {
                if(input != null)
                    input.close();
                if(out != null)
                    out.close();   // 关闭输出流
                ToastUtil.showLog("downFileCallBack   close");
            } catch (Exception e) {
                Log.e("EMM","unZip error:"+e.toString());
            }
        }
    }


}