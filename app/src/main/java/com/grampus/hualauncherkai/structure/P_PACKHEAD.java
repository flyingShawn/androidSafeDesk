package com.grampus.hualauncherkai.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * @author fsy
 * @date 2023/11/30 9:37
 * @description 跟P_PACKHEAD有一点不同的地方是，这里把末尾的byte也放进这个结构中，成为了一部分
 */
public class P_PACKHEAD {
  /*
    typedef struct  tag_PPackHead
    {
        int		nPackFlag;			//标识
        int		nHeadCmd;			//包头命令
        int		bIsZipPack;			//是否为压缩包   在Windows下BOOL是被定义成int的
        int		nUnZipBodySize;		//未压缩包身大小
        int		nBodySize;
    }P_PACKHEAD;
     */
    private int nPackFlag = 0x9a3c75b2;		//标识
    private int nHeadCmd;			        //包头命令
    private int bIsZipPack = 0;			        //是否为压缩包   在Windows下BOOL是被定义成int的
    private int nUnZipBodySize = 0;		        //未压缩包身大小
    private int nBodySize;
    private byte[] pData;

    public static int SIZE = 20;

    //主要使用的构造体
    public P_PACKHEAD(int nHeadCmd, byte[] pData, int bIsZipPack, int nUnZipBodySize) {
        this.nHeadCmd = nHeadCmd;
        this.bIsZipPack = bIsZipPack;
        this.nUnZipBodySize = nUnZipBodySize;
        this.pData = pData;
    }//主要使用的构造体

    //默认未压缩，就是传进来的pData长度nBodySize,就是 nUnZipBodySize = 0
    public P_PACKHEAD(int nHeadCmd, byte[] pData) {
        this(nHeadCmd,pData,0,0);
    }


    public byte[] getBytes() {
        if(pData == null)
           pData = new byte[0];

        ByteBuffer buffer = ByteBuffer.allocate(SIZE + pData.length);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(nPackFlag);
        buffer.putInt(nHeadCmd);
        buffer.putInt(bIsZipPack);
        buffer.putInt(nUnZipBodySize);
        buffer.putInt(pData.length);//nBodySize
        buffer.put(pData);
        return buffer.array();
    }

}
