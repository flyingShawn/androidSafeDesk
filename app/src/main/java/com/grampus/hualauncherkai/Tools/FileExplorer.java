package com.grampus.hualauncherkai.Tools;

import android.os.Environment;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.TcpSock.FileTranObj;
import com.grampus.hualauncherkai.structure.ClientLocalDriver;
import com.grampus.hualauncherkai.structure.FileAttrib;
import com.grampus.hualauncherkai.structure.PROCESS_LISTINFO;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * @author fsy
 * @date 2023/11/13 9:22
 * @description
 */
public class FileExplorer {
    private static File mRootDir = Environment.getExternalStorageDirectory();
    private static FileExplorer mFileExplorer;

    public String getTaskRecvDir(String taskGUID){
//        return  EMMApp.mApp.getExternalFilesDir("taskrecv/"+taskGUID).toString();
        return  getFullPath("/yangtu/taskrecv/"+taskGUID);
    }

    public String getWallpaperDir(){
        return  EMMApp.mApp.getExternalFilesDir("wallpaper").toString();
    }

    public FileExplorer() {
    }

    public String getManageDownPath(){
    //   return EMMApp.mApp.getExternalFilesDir(null) + "/downfrommanage";
       return  EMMApp.mApp.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS).toString();
    }

    public static String getDiskConfPath()
    {
        return getFullPath("/yangtu/.ytdisk.ini");
    }

    public static String getLogPath()
    {
        Date date = new Date();
        String date1 = DateUtil.formatDate(date);
        return getFullPath("/yangtu/log/emmlog[" + date1 + "].txt");
    }

    public static String getBootLogPath()
    {
        return getFullPath("/yangtu/log/emmbootlog.txt");
    }

    public static String getFullPath(String path)
    {
        if(path.contains(mRootDir.getPath()))
            return path;
        else if(path.startsWith("//")){
            path = path.substring(1);
        }
        return mRootDir + path;
    }

    public static synchronized FileExplorer getInstance(){
        if( mFileExplorer == null ) {
            mFileExplorer = new FileExplorer();
        }
        return  mFileExplorer;
    }
    
    public static int countFiles(String directoryPath) {
        int totalCount = -1;
        File directory = new File(directoryPath);
        totalCount = countFilesRecursive(directory, totalCount);
        ToastUtil.errlog("countFiles "+totalCount);
        return totalCount;
    }

    private static int countFilesRecursive(File directory, int count) {
        if (directory.isHidden()) {
            ToastUtil.errlog("directory Hidden ");
            return count;
        }
        if (directory.isFile()) {
            return ++count;
        }

        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                count = countFilesRecursive(file, count);
            }
        }
        return count;
    }

    public static List<String> listFiles(String directoryPath) {
        List<String> resultList = new ArrayList<>();
        File directory = new File(directoryPath);
        listFilesRecursive(directory, resultList);
        return resultList;
    }

    public static String getFirstFile(String directoryPath) {

        //String fileName = "";
        File directory = new File(directoryPath);
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                ToastUtil.errlog("file " + file.getName() );
                if (file.isFile()) {
                    ToastUtil.errlog("file path:" + file.getAbsolutePath());
                    return file.getAbsolutePath();
                }
            }
        }
        return "";
    }
    /**
     * @author  fsy
     * @date 2023/11/30 11:56
     * @description 循环添加文件，只添加非隐藏文件
     */
    public static void listFilesRecursive(File directory, List<String> resultList) {

        if (directory.isHidden()) {
            ToastUtil.errlog("directory Hidden ");
            ToastUtil.log("getName "+ directory.getName());
            return;
        }
        if (directory.isFile()) {
            resultList.add(directory.getAbsolutePath());
            return;
        }
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                ToastUtil.errlog("file " + file.getName());
                listFilesRecursive(file, resultList);
            }
        }
    }

    public List<File> getFilesInDirectory(File directory) {
        List<File> fileList = new ArrayList<>();
        File[] files = directory.listFiles();
        ToastUtil.log("getAbsolutePath:" + directory.getAbsolutePath()  );
        if (files != null) {
            for (File file : files) {

                ToastUtil.log("filename:" + file.getName() + "|" +  file.isDirectory() + "|"+ file.isFile());
                //隐藏文件不显示
                if(file.getName().startsWith("."))
                {
                    ToastUtil.log("跳过隐藏文件" );
                    continue;
                }
                printFile(file);
            }
        }
        return fileList;
    }

    public void printFile(File f)
    {
        if (f.exists()) {
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(f);
                String time = new SimpleDateFormat("yyyy-MM-dd")
                        .format(new Date(f.lastModified()));

                ToastUtil.log("文件文件创建时间" + time);
                ToastUtil.log("文件大小:" + showLongFileSzie(f.length()));// 计算文件大小
                // B,KB,MB,
                ToastUtil.log("文件大小:" + fis.available() + "B");
                ToastUtil.log("文件名称：" + f.getName());
                ToastUtil.log("文件是否存在：" + f.exists());
                ToastUtil.log("文件的相对路径：" + f.getPath());
                ToastUtil.log("文件的绝对路径：" + f.getAbsolutePath());
                ToastUtil.log("文件可以读取：" + f.canRead());
                ToastUtil.log("文件可以写入：" + f.canWrite());
                ToastUtil.log("文件上级路径：" + f.getParent());
                ToastUtil.log("文件大小：" + f.length() + "B");
                ToastUtil.log("文件最后修改时间：" + new Date(f.lastModified()));
                ToastUtil.log("是否是文件类型：" + f.isFile());
                ToastUtil.log("是否是文件夹类型：" + f.isDirectory());

                getFileType(f.getName());
/*
                mTextView.setText("文件文件创建时间:" + time + "\n" + "文件大小:"
                        + ShowLongFileSzie(f.length()) + "\n" + "文件名称："
                        + f.getName() + "\n" + "文件是否存在：" + f.exists() + "\n"
                        + "文件的相对路径：" + f.getPath() + "\n" + "文件的绝对路径："
                        + f.getAbsolutePath() + "\n" + "文件可以写入：" + f.canWrite()
                        + "\n" + "是否是文件夹类型：" + f.isDirectory());
*/
            } catch (Exception e) {
                ToastUtil.log(e.toString());
                //e.printStackTrace();
            }
        }
        else
            ToastUtil.log("文件不存在！") ;
    }

    public String getFileType(String fileName)
    {
        String fileAttrib = "";
        int index = fileName.lastIndexOf(".");
        if( index > 0) {
            String suffix = fileName.substring(index);

            fileAttrib = suffix;
        }
        return  fileAttrib;
    }
    /**
     * @author  fsy
     * @date 2023/11/13 10:04
     * @description
     */
    public String showLongFileSzie(Long length) {
        if (length >= 1048576) {
            return (length / 1048576) + "MB";
        } else if (length >= 1024) {
            return (length / 1024) + "KB";
        } else if (length < 1024) {
            return length + "B";
        } else {
            return "0KB";
        }
    }
    /*
          typedef struct tag_ClientLocalDriver
          {
              char sDeskTopDir[1024];
              char sDocumentsDir[1024];
              char sUserDir[1024];
              char sLocalDriver[1024];
              DWORD dwLocalDriver;    4字节
          }CLIENTLOCALDRIVER;
*/
    public ClientLocalDriver getLocalDriver(){
        ClientLocalDriver clientLocalDriver = new ClientLocalDriver();

        //根目录和应用目录
        String filePath = EMMApp.mApp.getExternalFilesDir(null).getAbsolutePath();
        clientLocalDriver.sUserDir = getRelativePath(filePath);
        clientLocalDriver.sLocalDriver = "/";
        clientLocalDriver.sDocumentsDir = "/yangtu";

       // File musicPath = EMMApp.mApp.getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        File downloadPath = EMMApp.mApp.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        /*
        EMMApp.mApp.getFilesDir();
        /data/user/0/com.grampus.hualauncherkai/files

        EMMApp.mApp.getExternalFilesDir(null)
        /storage/emulated/0/Android/data/com.grampus.hualauncherkai/files

        Environment.getExternalStoragePublicDirectory(null) 报错
        Environment.getExternalStorageDirectory()
        /storage/emulated/0
        */

        ToastUtil.log(
                //"musicPath:" + musicPath +
                "\ndownloadPath:" + downloadPath +
                    "\nrootDirectory:"+ mRootDir +
              //      "\ngetDataDirectory:"+ Environment.getDataDirectory() +
                   // "\ngetExternalStoragePublicDirectory():"+Environment.getExternalStoragePublicDirectory(null)+
                    "\ngetExternalFilesDir:"+ EMMApp.mApp.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) +
                    "\ndocumentsPath2:"+Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS));

        return clientLocalDriver;
    }

    public String getRelativePath(String fullPath) {
        String prefixToRemove = mRootDir.toString();
        if (fullPath.startsWith(prefixToRemove)) {
            return fullPath.substring(prefixToRemove.length());
        } else {
            return fullPath;
        }
    }

    /**
     * @author  fsy
     * @date 2023/11/14 16:56
     * @description 把文件属性列表 压缩再拼接到 PROCESS_LISTINFO结构体中
     */
    public byte[] getFileListBuf(List<FileAttrib> fileList) throws UnsupportedEncodingException {
        int nCount = fileList.size();

        ToastUtil.log("getFileListBuf:" + nCount);
        ByteBuffer buffer = ByteBuffer.allocate( FileAttrib.SIZE * nCount);
        for (FileAttrib file: fileList) {
            //ToastUtil.log("FileAttrib file: fileList:" + file.fileName);
            byte[] bytes = file.getBytes();
            buffer.put(bytes);
        }

        byte[] uncompressedData = buffer.array();
        byte[] compressedData = FileTranObj.getZipData(uncompressedData);
        int compressedDataLength = compressedData.length;
        //    PROCESS_LISTINFO listinfo = new PROCESS_LISTINFO();
        PROCESS_LISTINFO info = new PROCESS_LISTINFO();
        info.nProcessCount = nCount; // 文件列表数量
        //int nBufLen = nCount * FileAttrib.SIZE; 这个和下面length应该是一样的
        info.nUnzipSize = uncompressedData.length;
        info.nZipSize = compressedDataLength;//+ 200;

        byte[] infoBytes = info.getBytes();
        byte[] finalData = new byte[infoBytes.length + compressedDataLength];

        System.arraycopy(infoBytes, 0, finalData, 0, infoBytes.length);
        System.arraycopy(compressedData, 0, finalData, infoBytes.length, compressedDataLength);
        ToastUtil.log("infoBytes.length:" + infoBytes.length + "|compressedDataLength:"+ compressedDataLength);

        return finalData;
    }

    public List<FileAttrib> getFileList(String dir) {

        List<FileAttrib> fileList = new ArrayList<>();
        try {
            File directory = new File(mRootDir + dir);
            File[] files = directory.listFiles();
            ToastUtil.errlog("getFileList:" + directory.getAbsolutePath() );
            if (files != null) {
                for (File file : files) {

                    FileAttrib fileAttrib = new FileAttrib();
                    ToastUtil.log("filename:" + file.getName() + "|" +  file.isDirectory() + "|"+ file.isFile());

                    String fileName = file.getName();
                    //隐藏文件不显示
                    if(fileName.startsWith("."))
                    {
                        if(!".".equalsIgnoreCase(fileName) && !"..".equalsIgnoreCase(fileName))
                        ToastUtil.log("跳过隐藏文件" );
                        continue;
                    }
                    String attrib = file.isDirectory() ? "文件夹" : getFileType(fileName);

                    String len =  showLongFileSzie(file.length());
                    Date callDayTime = new Date(file.lastModified());
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    String formattedDate = sdf.format(callDayTime);

                    //1.直接转gb2312,不转宽字节   不行
                    //先转宽字节，再上述操作1      不行
                    //先操作转gb2312,再转
                    //fileAttrib.attrib = gStr;
                    //fileAttrib.attrib = attrib;
                    fileAttrib.setAttrib(attrib);
                    fileAttrib.setFileName(fileName);//filename = StringUtil.string2Unicode(fileName);
                    fileAttrib.setLen(len);
                    fileAttrib.setTime(formattedDate);
/*
                    fileAttrib.attrib = gStr;
                    fileAttrib.len = len;
                    fileAttrib.time = formattedDate;

                    ToastUtil.log("fileName：" + fileName +
                                "\n attrib：" + fileAttrib.attrib +
                                "\n len：" + len +
                                "\n Date：" + formattedDate
                            );
 */
                    //ToastUtil.log("文件的相对路径：" + file.getPath());
                    //ToastUtil.log("文件的绝对路径：" + file.getAbsolutePath());
                    //ToastUtil.log("文件可以读取：" + file.canRead());
                    //ToastUtil.log("文件可以写入：" + file.canWrite());
                    //ToastUtil.log("文件上级路径：" + file.getParent());;

                    fileList.add(fileAttrib);
                }
            }
        } catch (Exception e) {
            ToastUtil.errlog("fileList error:"+e.toString());
        }
        return fileList;
    }
}
