package com.grampus.hualauncherkai.structure;

import com.grampus.hualauncherkai.util.ToastUtil;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * @author fsy
 * @date 2023/11/17 14:57
 * @description
 */
public class P_FILEHEAD {
/*
    typedef struct  tag_P_FileHead
    {
        int nCommand;
        int nFlag;
        FILETIME ftFile;//文件时间

        UINT nPackCount;
        UINT nPackIndex;
        UINT nPackSize;
        UINT nPackMask;
        UINT nFileSize;

        BYTE pData[1];
    }P_FILEHEAD;
 */
   //文件时间
    public int nCommand;
    public int nFlag;
    public FILETIME ftFile;
    public int nPackCount;
    public int nPackIndex;
    public int nPackSize;
    public int nPackMask;
    public int nFileSize;   //移动端，完全不用考虑一个文件4G+

    public byte[] pData;

    public String getpData() {
        String strData = new String(pData, Charset.forName("UTF-16LE")).trim();
        return strData;
    }
    public static final int SIZE = 4*7 + 8 + 1;     //37

    //这个时间的结构目前先不处理了，不读取写入这个，用Long代替一下
    public class FILETIME {
        /*
        typedef struct _FILETIME
        {
            DWORD dwLowDateTime;
            DWORD dwHighDateTime;
        }FILETIME;
        */
        public int dwLowDateTime;
        public int dwHighDateTime;
    }

    public P_FILEHEAD(int nCommand, int nFlag, FILETIME ftFile, int nPackCount, int nPackIndex, int nPackSize, int nPackMask, int nFileSize, byte[] pData) {
        this.nCommand = nCommand;
        this.nFlag = nFlag;
        this.ftFile = ftFile;
        this.nPackCount = nPackCount;
        this.nPackIndex = nPackIndex;
        this.nPackSize = nPackSize;
        this.nPackMask = nPackMask;
        this.nFileSize = nFileSize;
        this.pData = pData;
    }

    public static P_FILEHEAD fromBytes(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        int nCommand = buffer.getInt();
        int nFlag = buffer.getInt();
        Long s = buffer.getLong();   //FILETIME的长度，先哦、用这个顶一下
        int nPackCount = buffer.getInt();
        int nPackIndex = buffer.getInt();
        int nPackSize = buffer.getInt();
        int nPackMask = buffer.getInt();
        int nFileSize = buffer.getInt();

        //这里应该是36，2024.9.13之前的版本减少的值是38，多了两个字节造成传输的文件不对
        int len1 = SIZE -1;
        int nDataLen = nPackSize > len1 ? nPackSize-len1 : 0 ;
        byte[] pData = new byte[nDataLen];
        buffer.get(pData, 0, pData.length);
 //       String sRefreshPath = new String(cRefreshPath, Charset.forName("GB2312")).trim();
        return new P_FILEHEAD(nCommand, nFlag, null, nPackCount, nPackIndex,nPackSize, nPackMask, nFileSize, pData);
    }

    public byte[] getBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(nPackSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        //buffer.put(fileName.getBytes(Charset.forName("UTF-8")));
        buffer.putInt(nCommand);
        buffer.putInt(nFlag);
        buffer.putLong(0);
        buffer.putInt(nPackCount);
        buffer.putInt(nPackIndex);
        buffer.putInt(nPackSize);
        buffer.putInt(nPackMask);
        buffer.putInt(nFileSize);
        if(pData !=null)
            buffer.put(pData);
        ToastUtil.log("getBytes----getBytes" );
        return buffer.array();
    }

    @Override
    public String toString() {
        return "P_FILEHEAD{" +
                "nCommand=" + nCommand +
                ", nFlag=" + nFlag +
                ", ftFile=" + ftFile +
                ", nPackCount=" + nPackCount +
                ", nPackIndex=" + nPackIndex +
                ", nPackSize=" + nPackSize +
                ", nPackMask=" + nPackMask +
                ", nFileSize=" + nFileSize +
             //   ", pData=" + Arrays.toString(pData) +
                '}';
    }
}