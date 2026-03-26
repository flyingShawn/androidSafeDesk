package com.grampus.hualauncherkai.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * @author fsy
 * @date 2023/11/16 15:14
 * @description  这个就是原 作为线程传递过程中的参数类型罢了，我根本不用改这个好吧
 * 实际弃用
 */
public class FILE_UPDOWN {
   /*
    typedef struct tagFile_UPDOWN
    {
        char	ManageIP[100];
        char	fileName1[300];
        char	fileName2[300];
        int		bIsDir;
        int		ManageID;	//add by fsy 2021.11.15
        CBaseSock* nSock;
    }FILE_UPDOWN;
   */
    public String  ManageIP;
    public String  fileName1;
    public String  fileName2;
    public int  bIsDir;
    public int  ManageID;
    public int  nSock;

    public final int SIZE = 100 + 300 + 300 + 4 + 4 + 4; // 字节数组大小  712?


    public byte[] getBytes()  {

        ByteBuffer buffer = ByteBuffer.allocate(SIZE);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        buffer.put(ManageIP.getBytes(Charset.forName("GB2312")));
        buffer.put(fileName1.getBytes(Charset.forName("GB2312")));
        buffer.put(fileName2.getBytes(Charset.forName("GB2312")));
        buffer.putInt(bIsDir);
        buffer.putInt(ManageID);
        buffer.putInt(nSock);
        return buffer.array();
    }

    public FILE_UPDOWN() {
    }

    public FILE_UPDOWN(String manageIP, String fileName1, String fileName2, int bIsDir, int manageID, int nSock) {
        ManageIP = manageIP;
        this.fileName1 = fileName1;
        this.fileName2 = fileName2;
        this.bIsDir = bIsDir;
        ManageID = manageID;
        this.nSock = nSock;
    }

    public static FILE_UPDOWN fromBytes(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        byte[] ManageIP = new byte[100];
        buffer.get(ManageIP, 0, ManageIP.length);
        String sManageIP = new String(ManageIP, Charset.forName("GB2312")).trim();

        byte[] fileName1 = new byte[300];
        buffer.get(fileName1, 0, fileName1.length);
        String sfileName1 = new String(fileName1, Charset.forName("GB2312")).trim();

        byte[] fileName2 = new byte[300];
        buffer.get(fileName2, 0, fileName2.length);
        String sfileName2 = new String(fileName2, Charset.forName("GB2312")).trim();

        int bIsDir = buffer.getInt();
        int ManageID = buffer.getInt();
        int nSock = buffer.getInt();
        int nError = buffer.getInt();

        return new FILE_UPDOWN(sManageIP, sfileName1, sfileName2, ManageID, nSock, nError);
    }

}
