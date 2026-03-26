package com.grampus.hualauncherkai.TcpSock;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.util.FileManagerUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.File;

/**
 * @author fsy
 * @date 2023/11/16 15:42
 * @description
 */
public class FileTranTh  extends Thread{

    public String serverIp;     //传输目标ip，一般指的都是管理机
    public String fileName1;    //管理机上的文件路径
    public String fileName2;    //客户端本地文件，经常是目录
    private FileOpera opera;

    public void setOpera(FileOpera opera) {
        this.opera = opera;
    }

    public enum FileOpera
    {
        DOWNLOAD, UPFILE, CREATE, DELETE, DOWNFROMSERVER;
    }

    public FileTranTh(String serverIp, String fileName1, String fileName2) {
        this.serverIp = serverIp;
        this.fileName1 = fileName1;
        this.fileName2 = fileName2;
    }

    @Override
    public void run() {
        switch (opera){
            case DOWNLOAD:
                downFileFromManager();
                break;
            case UPFILE:
                sendFiletoManager();// FILE_EXECMD:FILE_EXECMD{nCmd=3260, nFlag=1, cCmdStr='server-client', fileName1='C:\log', fileName2='/Download/YT$Folder$List.ini|/Download/DecodeH264.log|/Download/NetBase.log|', cRefreshPath='', nError=0, SIZE=932}
                break;
            case CREATE:
                createDir();
                break;
            case DELETE:
                deleteFile();
                break;
            case DOWNFROMSERVER:
                downFileFromServer();
                break;
            default:
                break;
        }
        super.run();
    }
    public void downFileFromManager(){
        FileTranObj fileTranObj = new FileTranObj();
        ToastUtil.errlog("FileTranTh DownFileFromManager 2");
        if (!fileTranObj.initConnect(serverIp, EMMApp.RUN_MANAGE_FILESYSTEM_PORT)){
            ToastUtil.errlog("FileTranTh DownFileFromManager initConnect error");
            return;
        }

        //将ini文件统一下载到私有目录吧  downFile(fileName1,fileName2))
        String manageDownPath = FileExplorer.getInstance().getManageDownPath();
        if(!fileTranObj.downFile(fileName1,manageDownPath)){
            ToastUtil.errlog("FileTranTh DownFileFromManager error 2");
        }
        fileTranObj.recvFile();
        ToastUtil.errlog("FileTranTh DownFileFromManager recvFile 1111 " );

        fileTranObj.close();
        // fileTranObj.readLines(fileTranObj.fileName); //下载的配置文件内容
    }

    private void sendFiletoManager() {
        ToastUtil.errlog("FileTranTh UPFILE:" + fileName2);
        FileTranObj fileTranObj = new FileTranObj();
        if (!fileTranObj.initConnect(serverIp, EMMApp.RUN_MANAGE_FILESYSTEM_PORT)){
            ToastUtil.errlog("FileTranTh sendFiletoManager initConnect error");
            return;
        }
        String[] parts = fileName2.split("\\|");
       // ToastUtil.log("sendFiletoManager======parts数量应该多余了一个:" + parts.length);
        //管理机已经改了，不放心可以把fileName2中所有的 \\替换成/
        int nFileCount = parts.length;

        for (int i = 0; i < parts.length; i++) {
            String filePath = parts[i];
            filePath = FileExplorer.getFullPath(filePath);
            nFileCount += FileExplorer.countFiles(filePath);
        }
        CLogonSock.getInstance().sendFileMsg("FileCount|" + nFileCount);
        //String msg;
        //int nErrorCount = 0;
        for (int i = 0; i < parts.length; i++) {
            String filePath = parts[i];
            filePath = FileExplorer.getFullPath(filePath);

            fileTranObj.upFile(fileName1,filePath);
        }
        fileTranObj.commitResult(nFileCount);

    }

    /**
     * @author  fsy
     * @date 2023/12/1 9:22
     * @description 文件和文件夹都删除了，这样是不是有点危险呢？
     */
    private void deleteFile() {
        ToastUtil.errlog("FileTranTh DeleteFile:" + fileName1);
        fileName1 = FileExplorer.getFullPath(fileName1);
        File file = new File(fileName1);
        ToastUtil.errlog("FileTranTh File:" + fileName1);
        if (file.exists())
        {
            ToastUtil.errlog("file.exists:" + fileName1);
            FileManagerUtil.deleteFolderFile(fileName1, true);
            if(file.exists())
            {
                ToastUtil.errlog("删除失败");
            }
        }
    }

    private void createDir() {
        ToastUtil.errlog("FileTranTh CreateDir:" + fileName1);
        fileName1 = FileExplorer.getFullPath(fileName1);
        File dir = new File(fileName1);
        dir.mkdir();
        if (dir.exists())
        {
            ToastUtil.log("!!!!!!!!!!!!!!!!!!!!---ok" );
        }
    }


    /**
     * 使用6678端口下载服务器上的壁纸、apk新版本、应用商店软件
     */
    public void downFileFromServer(){
        FileTranObj fileTranObj = new FileTranObj();
        ToastUtil.errlog("FileTranTh downFileFromServer 2");
        if (!fileTranObj.initConnect(serverIp, EMMApp.CLIENT_UPLOADFILE_PORT)){
            ToastUtil.errlog("FileTranTh downFileFromServer initConnect error");
            return;
        }

        //将ini文件统一下载到私有目录吧  downFile(fileName1,fileName2))
//        String manageDownPath = FileExplorer.getInstance().getManageDownPath();
        if(!fileTranObj.downFile(fileName1,fileName2)){
            ToastUtil.errlog("FileTranTh downFileFromServer error 2");
        }
        fileTranObj.recvFile();
        ToastUtil.errlog("FileTranTh downFileFromServer recvFile end " );

        fileTranObj.close();
        // fileTranObj.readLines(fileTranObj.fileName); //下载的配置文件内容
    }

}
