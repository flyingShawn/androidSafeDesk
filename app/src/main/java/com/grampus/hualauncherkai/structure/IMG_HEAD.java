package com.grampus.hualauncherkai.structure;

import com.grampus.hualauncherkai.EMMApp;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * @author fsy
 * @date 2024/8/29 15:57
 * @description
 */
public class IMG_HEAD {


    /*

    typedef enum ImgType
    {
        TYPE_BMP,			//位图
        TYPE_JPG,			//JPG
        TYPE_SMALL_BMP,		//位图缩略图
        TYPE_ZIP_JPG,		//压缩的JPG
        TYPE_H264			//
    }IMGTYPE;

    typedef struct tag_ImgHeader
    {
        BYTE	bImgType;//0:位图 1：JPG
        RECT	rcChange;
        UINT	ImgSize;	//没有压缩的大小
        UINT	ImgZipSize; //压缩后的大小
        UINT	nClientID;
    }IMG_HEAD;

    typedef struct tagRECT
    {
        LONG    left;
        LONG    top;
        LONG    right;
        LONG    bottom;
    } RECT
   */
    /*
    public class RECT {
        int  left;
        int  top;
        int  right;
        int  bottom;

        public RECT() {
            left = 0;
            top = 0;
            right = EMMApp.mApp.screenWidth;
            bottom = EMMApp.mApp.screenHeight;
        }
    }
*/
    private byte bImgType;
//    private RECT rcChange;
    private int left = 0;
    private int top = 0;
    private int right = (int)(EMMApp.mApp.viewWidth * 1.01);//最右侧经常有花边，延伸一下4~10个像素
    private int bottom = EMMApp.mApp.viewHeight;


    private int ImgSize = 0;
    private int ImgZipSize = 0;
    private int nClientID;
    private byte[] pData;

    public static int SIZE = 1+7*4; //29

    //主要使用的构造体
    public IMG_HEAD(byte bImgType,int ImgSize, int ImgZipSize, int nClientID, byte[] pData) {
        this.bImgType = bImgType;
        this.ImgSize = ImgSize;
        this.ImgZipSize = ImgZipSize;
        this.nClientID = nClientID;
        this.pData = pData;
    }//主要使用的构造体

    //默认未压缩，就是传进来的pData长度nBodySize,就是 nUnZipBodySize = 0
//    public IMG_HEAD(int nHeadCmd, byte[] pData) {
//        this(nHeadCmd,pData,0,0);
//    }


    public byte[] getBytes() {
        if(pData == null)
            pData = new byte[0];
        ByteBuffer buffer = ByteBuffer.allocate(SIZE + pData.length);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(bImgType);
        buffer.putInt(left);
        buffer.putInt(top);
        buffer.putInt(right);
        buffer.putInt(bottom);
        buffer.putInt(ImgSize);
        buffer.putInt(ImgZipSize);
        buffer.putInt(nClientID);
        buffer.put(pData);
        return buffer.array();
    }


}
