package com.grampus.hualauncherkai.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * @author fsy
 * @date 2023/11/15 16:47
 * @description
 */
public class FILE_EXECMD {
    /*
    typedef struct tagFile_EXECMD
    {
        int		nCmd;
        int		nFlag;
        char	cCmdStr[20];
        char	fileName1[300];
        char	fileName2[300];
        char	cRefreshPath[300];
        int		nError;//0:正常，非0值为错误代码
    }FILE_EXECMD;
     */
    public int nCmd;
    public int nFlag;
    public String cCmdStr;
    public String fileName1;
    public String fileName2;
    public String cRefreshPath;
    public int nError;//0:正常，非0值为错误代码

    public final int SIZE = 4 + 4 + 20 + 300 + 300 + 300 + 4; // 字节数组大小  932

    public FILE_EXECMD(int nCmd, int nFlag, String cCmdStr, String fileName1, String fileName2, String cRefreshPath, int nError) {
        this.nCmd = nCmd;
        this.nFlag = nFlag;
        this.cCmdStr = cCmdStr;
        this.fileName1 = fileName1;
        this.fileName2 = fileName2;
        this.cRefreshPath = cRefreshPath;
        this.nError = nError;
    }

    @Override
    public String toString() {
        return "FILE_EXECMD{" +
                "nCmd=" + nCmd +
                ", nFlag=" + nFlag +
                ", cCmdStr='" + cCmdStr + '\'' +
                ", fileName1='" + fileName1 + '\'' +
                ", fileName2='" + fileName2 + '\'' +
                ", cRefreshPath='" + cRefreshPath + '\'' +
                ", nError=" + nError +
                ", SIZE=" + SIZE +
                '}';
    }

    public FILE_EXECMD() {
    }

    /**
     * @author  fsy
     * @date 2023/11/15 16:53
     * @description 输出结构体字节数组，直接安gbk输出
     */
    public byte[] getBytes()  {

        ByteBuffer buffer = ByteBuffer.allocate(SIZE);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(nCmd);
        buffer.putInt(nFlag);

        buffer.position(8);
        buffer.put(cCmdStr.getBytes(Charset.forName("GB2312")));//Charset.forName(
        buffer.position(28);
        buffer.put(fileName1.getBytes(Charset.forName("GB2312")));
        buffer.position(328);
        buffer.put(fileName2.getBytes(Charset.forName("GB2312")));//UTF8
        buffer.position(628);
        buffer.put(cRefreshPath.getBytes(Charset.forName("GB2312")));
        buffer.position(928);
        buffer.putInt(nError);
        return buffer.array();
    }


    // 从字节数组读取结构体
    public static FILE_EXECMD fromBytes(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int nCmd = buffer.getInt();
        int nFlag = buffer.getInt();

        byte[] cCmdStr = new byte[20];
        buffer.get(cCmdStr, 0, cCmdStr.length);
        String sCmdStr = new String(cCmdStr, Charset.forName("GB2312")).trim();

        byte[] fileName1 = new byte[300];
        buffer.get(fileName1, 0, fileName1.length);
        String sfileName1 = new String(fileName1, Charset.forName("GB2312")).trim();

        byte[] fileName2 = new byte[300];
        buffer.get(fileName2, 0, fileName2.length);
        String sfileName2 = new String(fileName2, Charset.forName("GB2312")).trim();

        byte[] cRefreshPath = new byte[300];
        buffer.get(cRefreshPath, 0, cRefreshPath.length);
        String sRefreshPath = new String(cRefreshPath, Charset.forName("GB2312")).trim();
        int nError = buffer.getInt();


        return new FILE_EXECMD(nCmd, nFlag, sCmdStr, sfileName1, sfileName2,sRefreshPath,nError);
    }

}
