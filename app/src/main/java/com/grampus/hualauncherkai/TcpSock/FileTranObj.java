package com.grampus.hualauncherkai.TcpSock;

import com.grampus.hualauncherkai.Data.GlobalPara;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.Tools.FileExplorer;
import com.grampus.hualauncherkai.structure.ADO_SEARCH_REQ;
import com.grampus.hualauncherkai.structure.P_FILEHEAD;
import com.grampus.hualauncherkai.structure.P_PACKHEAD;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.Deflater;

/**
 * @author fsy
 * @date 2023/11/16 15:03
 * @description
 */
public class FileTranObj {
    Socket mSocket;
    boolean isConnectOK;
    OutputStream outputStream;
    InputStream inputStream;
    CPacket m_PackOp;

    void linkSwitchCenter(String szServIP, int nHostPort) throws Exception {

        ToastUtil.errlog("FileTranObj---linkSwitchCenter  " + szServIP + "|port:" +nHostPort);
        mSocket = new Socket();
        SocketAddress socAddress = new InetSocketAddress(szServIP, nHostPort);
        mSocket.connect(socAddress, 3000);
        isConnectOK = true;
        outputStream = mSocket.getOutputStream();
        inputStream = mSocket.getInputStream();
        String szContent = "clientsendto@" + EMMApp.mApp.nManageSock;
      //  int nRet = m_PackOp.SendDataToServ(outputStream, szContent);
    //    outputStream.write(StringUtil.UTF8toUnicode(szContent));
        outputStream.write(szContent.getBytes());

    }

    boolean initConnect(String szServIP, int nHostPort){

        ToastUtil.log("FileTranObj---initConnect: " + szServIP + "|" + nHostPort);
        if(m_PackOp == null) {
            m_PackOp = new CPacket();
        }

        try {
            mSocket = new Socket();
            //  remotePort = 6666;
            SocketAddress socAddress = new InetSocketAddress(szServIP, nHostPort);
            mSocket.connect(socAddress, 500);
            ToastUtil.log("initConnect---connect ok");

            isConnectOK = true;
            outputStream = mSocket.getOutputStream();
            inputStream = mSocket.getInputStream();
        }catch(Exception e) {
            //超时也会走这里，直接返回失败了
            ToastUtil.errlog("FileTranObj---initConnect error " + e.toString());
            isConnectOK = false;
            try {
                linkSwitchCenter(EMMApp.mApp.centerServerIp,EMMApp.SWITCH_TRANSFER_LISTEN_PORT);
            } catch (Exception ex) {
                ToastUtil.showLog("ip获取不正确2 Error:" + ex.toString());
                return false;
            }
        }
        //int nUniqueID = NetDataHub.get().g_nEquipID;
        //文件传输 不需要首包吧 远程也没有
        //m_PackOp.SendFirstPack(outputStream);
        return true;
    }

    public boolean SendSockData(OutputStream bufferOutputStream, byte[] pData,int nSize){
        try {
            ByteBuffer sendBuf = ByteBuffer.allocate(nSize);
            sendBuf.put( pData);

            bufferOutputStream.write(sendBuf.array());
        } catch (Exception e) {
            ToastUtil.errlog("SendSockData error :" + e.toString());
            return false;
        }

        return true;
    }

    boolean recvOK = false;

    /**
     * @author  fsy
     * @date 2023/11/29 13:21
     * @description 先收取文件名再
     */
    public void recvFile(){
        boolean ret = whileRecv();
        if(ret && fileName.contains("YT$Folder$List.ini")) {
            ToastUtil.errlog("文件名单下载应该是结束了，读取数据 ");
            readLines();//
        }
    }
    public boolean whileRecv() {

        ToastUtil.errlog("recvFile----------begin");
        recvOK = false;
        int SOCK_MAX_PACKSIZE = 20*1024*1024;
        int nPackBodySize = 1024*100;
        ByteBuffer headBuf = ByteBuffer.allocate(100);
        ByteBuffer bodyBuf = ByteBuffer.allocate(nPackBodySize);

        boolean m_bPackHeadRevEnd = false;
        boolean m_bCurrentPackRevEnd = false;
        int m_nCurrentPackRevSize = 0;
        int m_dwCurrentPackBodySize = 0;
        int m_dwUnZipBodySize = 0;
        int m_bIsZip = 0;

        try {
            //int nRead = inputStream.read(readBuf);
            //System.out.println("ReadBuf----------nRead:"+nRead);
            while (true) {
                int HeadLen = 5 * 4;//sizeof(P_PACKHEAD);
                if (!m_bPackHeadRevEnd) {
                    int nRec = inputStream.read(headBuf.array(), m_nCurrentPackRevSize, HeadLen - m_nCurrentPackRevSize);
                    ToastUtil.log("********nRec " + nRec);
                    if (nRec <= 0) {
                        NetDataHub.get().addLog("WhileRecvDataTh---sock read header error.");
                        break;
                    } else {
                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == HeadLen)//包头接全了
                        {
                            //oastUtil.log("********包头接全了 " + m_nCurrentPackRevSize);
                            m_bPackHeadRevEnd = true;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            int nPackFlag = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );
                            //int nPackFlag = SockTransfer.int32Reverse(headBuf.getInt());

                            if (nPackFlag != GlobalPara.PACK_IDENTIFY) {
                                NetDataHub.get().addLog("WhileRecvDataTh---packHead.nPackFlag != PACK_IDENTIFY error.");
                                break;
                            }
                            headBuf.position(8);
                            m_bIsZip = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();
                            m_dwUnZipBodySize = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();

                            headBuf.position(16);
                            //m_dwCurrentPackBodySize = SockTransfer.int32Reverse(headBuf.getInt());
                            m_dwCurrentPackBodySize = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );

                            //todo  if (pHead->nHeadCmd == PACK_CMD_SEND_FIRST)

                            if (m_dwCurrentPackBodySize == 0) {
                            /*//todo
                                if (pHead->nHeadCmd == PACK_CMD_SEND_TIMER)
                                {
                                    P_PACKHEAD head;
                                    memset(&head, 0, sizeof(head));
                                    head.nPackFlag = PACK_IDENTIFY;
                                    head.nHeadCmd = PACK_CMD_SEND_TIMER;
                                    SendRawData((BYTE*)&head, sizeof(head));
                                    printf("CFileSQLObj::RecvFile()---PACK_CMD_SEND_TIMER---Send Timer To Client\n");
                                }*/

                                m_bPackHeadRevEnd = false;
                                m_bCurrentPackRevEnd = false;
                                m_nCurrentPackRevSize = 0;
                                headBuf.position(0);

                                ToastUtil.log("********m_dwCurrentPackBodySize == 0");
                            //    m_PackOp.OnReceivePack(bodyBuf);
                                continue;
                            }

                            //todo 这里是做什么走到这的
                            if (m_dwCurrentPackBodySize > nPackBodySize) {
                                bodyBuf = ByteBuffer.allocate(m_dwCurrentPackBodySize);
                                nPackBodySize = m_dwCurrentPackBodySize;
                            } else if (m_dwCurrentPackBodySize > SOCK_MAX_PACKSIZE) {
                                NetDataHub.get().addLog("WhileRecvDataTh---pack too large error.");
                                break;
                            }
                        }
                    }
                } else if (!m_bCurrentPackRevEnd) {

                    if (m_dwCurrentPackBodySize == 0)
                    {
                        ToastUtil.errlog("CFileSQLObj::RecvFile--Body---dwCurrentPackBodySize=0  error\n");
                        break;
                    }


                    int nRec = inputStream.read(bodyBuf.array(), m_nCurrentPackRevSize, m_dwCurrentPackBodySize - m_nCurrentPackRevSize);
                    //ToastUtil.log("********!m_bCurrentPackRevEnd nRec " + nRec + "|" + m_dwCurrentPackBodySize);

                    if (nRec <= 0) {
                        ToastUtil.errlog("WhileRecvDataTh---sock read body error.");
                        break;
                    } else {
                        //WriteLogEx(_T("RecvDataTh--Body----m_hsock:%d---接包身 nRec:%d"),nRec,m_hsock);

                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == m_dwCurrentPackBodySize)//接全包身
                        {
                            //WriteLogEx(_T("RecvDataTh--Body----nRec:%d---m_hsock:%d---包身接成功"),nRec,m_hsock);

                            m_bPackHeadRevEnd = false;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            if(m_bIsZip==1 && m_dwUnZipBodySize>0){
                                ByteBuffer unzipByteBuf = ByteBuffer.allocate(m_dwUnZipBodySize);
                                unzipByteBuf.put(TcpSocketClient.decompress(bodyBuf.array()));//??


                                OnRecvFilePack(unzipByteBuf, m_dwUnZipBodySize);
                            //    m_PackOp.OnReceivePack(unzipByteBuf);
                            }
                            else {

                                OnRecvFilePack(bodyBuf, m_dwCurrentPackBodySize);
                            //    m_PackOp.OnReceivePack(bodyBuf);
                            }
                            //todo
                            ToastUtil.log(m_bIsZip + "**************m_dwCurrentPackBodySize:" + m_dwCurrentPackBodySize + "|UnZipBodySize:" + m_dwUnZipBodySize);
                            for (int i = 0; i < m_dwUnZipBodySize; i++) {
                                bodyBuf.array()[i] = 0;
                            }
                            //bodyBuf.rewind();
                            headBuf.rewind();

                            if(recvOK)
                            {
                                System.gc();
                                return true;
                            }
                        }
                    }
                }
            }
        }
        catch(IOException e){
            //close();
            ToastUtil.errlog("TCPsocket -socket["+mSocket+"]---error--" + e.toString());
            e.printStackTrace();
        }
        return false;
    }

  /*  #define P_PACK_FILE_NAME			2
    #define P_PACK_HEAD_BEGIN			3
    #define P_PACK_HEAD_BODY			4
    #define P_PACK_HEAD_END				5
    #define P_PACK_TAIL_DATA			6
    */
    public static final int P_PACK_FILE_NAME = 2;
    public static final int P_PACK_HEAD_BEGIN = 3;
    public static final int P_PACK_HEAD_BODY = 4;
    public static final int P_PACK_HEAD_END = 5;
    public static final int P_PACK_TAIL_DATA = 6;
    public String fileName = "";
    private void OnRecvFilePack(ByteBuffer bodyBuf, int m_dwUnZipBodySize) {
        try {
            /*
            ByteBuffer buffer = ByteBuffer.wrap(bodyBuf.array());
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            byte[] dirBytes = new byte[ m_dwUnZipBodySize];
            buffer.get(dirBytes, 0, dirBytes.length);
            P_FILEHEAD packHead = P_FILEHEAD.fromBytes(dirBytes);
             */
            P_FILEHEAD packHead = P_FILEHEAD.fromBytes(bodyBuf.array());

            ToastUtil.log("OnRecvFilePack=======packHead " + packHead.toString());

            switch (packHead.nPackMask){
                case P_PACK_FILE_NAME:{
                    String name = packHead.getpData();
                    fileName = name.replace('\\', '/');
                    //fileName = Environment.getExternalStorageDirectory() + fileName;
                    fileName = FileExplorer.getFullPath(fileName);
                    ToastUtil.log("OnRecvFilePack======fileName full path:" + fileName);
                }
                    break;
                case P_PACK_HEAD_BEGIN:
                    ToastUtil.log("OnRecvFilePack=========begin " );
                    File file = new File(fileName);
                    if(file.exists())
                    { file.delete(); }
                    WriteRecvFile( packHead,packHead.pData,fileName);
                    break;
                case P_PACK_HEAD_BODY:
                    ToastUtil.log("OnRecvFilePack=========body？ " );
                    WriteRecvFile( packHead,packHead.pData,fileName);
                    break;
                case P_PACK_HEAD_END:
                    ToastUtil.log("OnRecvFilePack=========end？ " );
                    WriteRecvFile( packHead,packHead.pData,fileName);
                    break;
                case P_PACK_TAIL_DATA:
                    ToastUtil.log("OnRecvFilePack=========尾部数据？ " );
                    break;
                default:    //0我就先当结束了
                {
                    ToastUtil.log("OnRecvFilePack=========" + packHead.nPackMask + "|" + packHead.nCommand);
                //    if(packHead.nCommand == 60)
               //         recvOK =true;
                }
                    break;
            }
        }
        catch (Exception e) {
            ToastUtil.errlog("OnRecvFilePack---error" + e.toString());
        }
    }


    public void  WriteRecvFile( P_FILEHEAD packHead,byte[] dirBytes,String fileName)
    {
        ToastUtil.log("WriteRecvFile------nPackCount:"+packHead.nPackCount+"|"+packHead.nPackIndex);
        if (packHead.nPackCount == packHead.nPackIndex)//一个文件传输完成
        {
            ToastUtil.log("WriteDataToFile------File Trans Done");
            recvOK =true;
        }
        writeData(packHead.pData,fileName);
    }
    /**
     * @author  fsy
     * @date 2023/11/30 11:11
     * @description 写入到文件中，不存在的文件和上级目录都会被创建
     */
    public void writeData(byte[] dirBytes,String fileName) {

        File file = null;
        OutputStream output = null;
        try {
            file =new File(fileName);
            if (!file.exists()) {
                // 创建上级目录，如果上级目录不存在会自动创建
                if (!file.getParentFile().exists()) {
                    ToastUtil.log("writeData---createParentFile" );
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
                ToastUtil.errlog("writeData---createNewFile:" + fileName);
            }
            output = new FileOutputStream(file,true);
            output.write(dirBytes,0,dirBytes.length);
            output.flush();

        } catch (Exception e) {
            ToastUtil.errlog("writeData---error" + e.toString());
        }
        finally {
            try {
                if(output !=null) {
                    output.close();
                }
            } catch (IOException e) {
                ToastUtil.errlog("writeData---catch catch error" + e.toString());
            }
        }
    }

    /**
     * @author  fsy
     * @date 2023/11/23 11:40
     * @description 前一步下载出 ini 配置文件，这里开始读取文件内容 ，如 C:/tempfile.ini|/Download，继续调用 fileTranObj.DownFile(本地路径, 服务器文件)，recv数据
     * 管理端写入文件还是 unicode的
     */
    public void readLines() {
        try {
            // 用 FileInputStream 打开文件
            InputStream inputStream = new FileInputStream(fileName);
            // 创建 BufferedReader，并指定 UTF-16LE 字符集
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, Charset.forName("UTF-16"))//LE
            );
            //fileName = "";
            String line;
            ArrayList<String> downList = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                // 输出读取到的每一行
               // ToastUtil.log(line);
                downList.add(line);
            }
            reader.close(); // 关闭流
            int nFileCount = downList.size();
            int nErrorCount = 0;
            String msg;
            CLogonSock.getInstance().sendFileMsg("FileCount|" + nFileCount);
            for (int i = 0; i < nFileCount; i++) {
                String content = downList.get(i);
                String[] parts = content.split("\\|");
                ToastUtil.log("readLines======parts:" + parts.length);
                if (parts.length == 2) {
                    String serverFile = parts[0];
                    String clientPath = parts[1];
                    downFile(serverFile,clientPath);
                    boolean ret = whileRecv();
                    msg = "OneOK|1";
                    if(!ret) {
                        nErrorCount++;
                        msg = "error|1";
                    }
                    ToastUtil.errlog( clientPath + "|" + msg);
                    CLogonSock.getInstance().sendFileMsg(msg);
                }
            }
            if(nErrorCount > 0)
                msg = String.format("success|%d个文件传输成功，%d个文件传输失败",nFileCount- nErrorCount,nErrorCount);
            else
                msg = "success|文件传输已完成!";
            CLogonSock.getInstance().sendFileMsg(msg);

        } catch (Exception e) {
            ToastUtil.errlog("readLines======error:" + e.toString());
        }
    }

    public void close() {
        if (mSocket != null) {
            try {
                mSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                mSocket = null;
                outputStream = null;
            }
        }
    }


    /**
     * @author  fsy
     * @date 2023/11/16 15:54
     * @description
     * 指定从服务器上下载的哪个文件名称 路径可以是绝对的
     * 本地保存的位置，填写 路径 即可，名字应该是工具服务器上的名字来的
     */
    public boolean downFile(String strServerFileName,String strLocalSaveDir) {

        if (strLocalSaveDir == "" || strServerFileName == "")
            return false;
        if(new File(strLocalSaveDir).exists())
        {
            strLocalSaveDir = FileExplorer.getFullPath(strLocalSaveDir);//选择在这里拼接好
            ToastUtil.log("FileTranObj::DownFile----getFullPath:"+ strLocalSaveDir);
        }

        String strCmdString = strServerFileName + "|" + strLocalSaveDir;

        ToastUtil.log("FileTranObj::DownFile----szCmdString:"+ strCmdString);
        boolean nRet = ytDownLoadFileUnicode(strCmdString);
        //WriteLogInfo("CFileSQLObj::DownFile-------nRet:%d---End\n", nRet);
        return nRet;
    }

    /**
     * @author  fsy
     * @date 2023/11/17 14:18
     * @description 只是发送一个请求字符串，还没有下载
     */
    private boolean ytDownLoadFileUnicode(String strCmdString) {

        boolean nRet = false;
        try {
            ToastUtil.log("FileTranObj::ytDownLoadFileUnicode----1");
            //   byte[] gb2312Cmd = strCmdString.getBytes(Charset.forName("UTF_16LE"));
            byte[] gb2312Cmd = strCmdString.getBytes(Charset.forName("GB2312"));
           // byte[] gb2312Cmd =StringUtil.UTF8toUnicode(strCmdString);
            int nAllLen = (gb2312Cmd.length + 1) * 2 + ADO_SEARCH_REQ.SIZE;

            ADO_SEARCH_REQ req= new ADO_SEARCH_REQ();
            req.getSearchHead();
            req.nSize = nAllLen;
            req.cSql = gb2312Cmd;

            //sendBuf.put(SockTransfer.toLH(PACK_IDENTIFY));
            ToastUtil.log("FileTranObj::ytDownLoadFileUnicode----szCmdString:"+ strCmdString);
            nRet = m_PackOp.SendDataToServ(outputStream, new P_PACKHEAD(GlobalPara.PACK_CMD_SEND_DATA,req.getBytes()));
        } catch (Exception e) {
            ToastUtil.log("ytDownLoadFileUnicode error:%s"+ e.toString());
        }
//        SendSockData(outputStream,req.getBytes(),req.nSize);
        return nRet;
    }

    /**
     * @author  fsy
     * @date 2023/11/30 13:56
     * @description 进行之前的判断之后，才走到这里，都是绝对路径。
     */
    public void upFileAbsolute(String serverFile,String localFile){

        boolean ret = false;
        if(!submitFilePath(serverFile))
            return;

//        int  nPackBodySize = 100 * 1024 - sizeof(P_FILEHEAD) - sizeof(P_PACKHEAD);
        int  nPackBodySize = 10 * 1024 - P_FILEHEAD.SIZE - 20;

        localFile = FileExplorer.getFullPath(localFile);
        File clientFile = new File(localFile);

        //大小为0的，通知创建一个空文件就结束了
        if(clientFile.length() ==0)
            return;
        try (FileInputStream fis = new FileInputStream(localFile)) {
            // 定义每次最多读取的byte大小
            byte[] buffer = new byte[nPackBodySize];
            int bytesRead;

            int nPackCount = (int)((clientFile.length() - 1) / nPackBodySize) + 1;
            int nPackIndex=0;
            int nPackMask;
            // 循环读取文件内容
            while ((bytesRead = fis.read(buffer)) != -1) {

                //bytesRead 值就是本次读取到大小吗？
                int nPackSize = bytesRead + P_FILEHEAD.SIZE - 1;
                nPackIndex++;
                if (1 == nPackIndex)
                    nPackMask = P_PACK_HEAD_BEGIN;
                else if (nPackIndex == nPackCount)
                    nPackMask = P_PACK_HEAD_END;
                else
                    nPackMask = P_PACK_HEAD_BODY;

                ByteBuffer buf = ByteBuffer.wrap(buffer);
                buf.order(ByteOrder.LITTLE_ENDIAN);
                byte[] bytes = new byte[bytesRead];
                buf.get(bytes, 0, bytes.length);
                //时间参数ftFile就不写了吧
                P_FILEHEAD p_filehead = new P_FILEHEAD(0, 0, null, nPackCount,
                        nPackIndex, nPackSize, nPackMask, (int) clientFile.length(),bytes);

                ToastUtil.log("p_filehead----" + p_filehead.toString());
                byte[] zipData = getZipData(p_filehead.getBytes());
//                boolean ret= m_PackOp.SendZipDataToServ(outputStream, GlobalPara.PACK_CMD_SEND_FILE, zipData,nPackSize);
                ret= m_PackOp.SendDataToServ(outputStream, new P_PACKHEAD(GlobalPara.PACK_CMD_SEND_FILE,zipData,1,nPackSize));
                //失败直接返回
                if(!ret)
                    return;
            }
        } catch (Exception e) {
            ToastUtil.errlog("upFile error:"+ e.toString());

        }finally { //返回之前发送消息
            String msg = "OneOK|1";
            if(!ret) {
                msg = "error|1";
                nErrorCount++;
                ToastUtil.errlog("upFile localFile error:"+ localFile);
            }
            CLogonSock.getInstance().sendFileMsg(msg);
        }
        return;
    }

    int nErrorCount;
    /**
     * @author  fsy
     * @date 2023/11/28 17:33
     * @description 上传文件，使用决定路径吧
     * 管理机上的路径
     * 本地的文件
     */
    public boolean upFile(String serverFile, String localFile)  {

        ToastUtil.errlog(String.format("upFile %s|%s",serverFile,localFile));
        File file = new File(localFile);
        if(!file.exists())
        {
            ToastUtil.errlog("收到的文件信息出错了！不存在" + localFile);
            return false;
        }
        String fileName = file.getName();
        if(serverFile.endsWith("\\"))
            serverFile += fileName;
        else
            serverFile += "\\" + fileName;

        ToastUtil.errlog(String.format("upFile server %s|%s",serverFile,fileName));

        //是目录的话，就遍历内部文件
        if(file.isDirectory()){
            List<String> resultList = new ArrayList<>();
            FileExplorer.listFilesRecursive(file,resultList);

            for (int i = 0; i < resultList.size(); i++) {
                String fullName = resultList.get(i);

                int length = localFile.length();

                String substring = fullName.substring(length);
                ToastUtil.errlog(String.format("upFile fullName %s|localFile.length %d|substring %s", fullName, length, substring));

                //windows 管理机只能接受\做路径的
                String serverFullName = serverFile + substring.replace('/', '\\');
                ToastUtil.errlog(String.format("upFile serverFullName %s", serverFullName));
                upFileAbsolute(serverFullName, fullName);
            }
        }else
            upFileAbsolute(serverFile, localFile);
        return false;
    }

    public void commitResult(int nTototalCount) {

        String msg = "success|文件传输已完成!";
        if(nErrorCount > 0)
            msg = String.format("success|%d个文件传输成功，%d个文件传输失败",nTototalCount - nErrorCount,nErrorCount);
//            msg = String.format("success|文件传输完成，%d个文件传输失败",nErrorCount);

        ToastUtil.errlog("FileTranTh sendFiletoManager:" + msg);
        CLogonSock.getInstance().sendFileMsg(msg);
    }

    private boolean submitFilePath(String serverFile) {

        boolean bOK = false;
        try {
//            byte[] gb2312Cmd = serverFile.getBytes(Charset.forName("UTF_16LE"));
            byte[] gb2312Cmd = StringUtil.UTF8toUnicode(serverFile);

            int nFileNameSize = gb2312Cmd.length + P_FILEHEAD.SIZE - 1;
            //文件长度为0时 nPackCount 设置为0，是否也要用
            P_FILEHEAD p_filehead = new P_FILEHEAD(0, 0, null, 1,
                    1, nFileNameSize, P_PACK_FILE_NAME, gb2312Cmd.length, gb2312Cmd);

            ToastUtil.log("upFile submitFilePath");
            byte[] zipData = getZipData(p_filehead.getBytes());
            //m_PackOp.SendZipDataToServ(outputStream, GlobalPara.PACK_CMD_SEND_FILE, zipData,nFileNameSize);
            bOK = m_PackOp.SendDataToServ(outputStream, new P_PACKHEAD(GlobalPara.PACK_CMD_SEND_FILE,zipData,1,nFileNameSize));
        } catch (Exception e) {
            ToastUtil.errlog("submitFilePath error:%s" + e.toString());
        }

        return bOK;
    }


    public static byte[] getZipData(byte[] uncompressedData)
    {
        byte[] compressedData = new byte[uncompressedData.length + 500];
        Deflater compresser = new Deflater();
        compresser.setInput(uncompressedData);
        compresser.finish();

        int compressedDataLength = compresser.deflate(compressedData);
       // ToastUtil.errlog("compressedDataLength:" + compressedDataLength+ "|uncompressedData.length:"+ uncompressedData.length);

        ByteBuffer buffer = ByteBuffer.wrap(compressedData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        byte[] dirBytes = new byte[compressedDataLength];
        buffer.get(dirBytes, 0, dirBytes.length);

       // ToastUtil.log(" dirBytes.length :" + dirBytes.length + "|:" + compressedDataLength);
        return dirBytes;
    }
}
