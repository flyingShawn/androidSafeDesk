package com.grampus.hualauncherkai.structure;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * @author fsy
 * @date 2023/11/14 10:41
 * @description
 */
public class FileAttrib {

    public static final int SIZE = 520 + 256 + 64 + 64; // 字节数组大小  904
    /*
               typedef struct tagFileAttribW	//add by lyf 这个宽字符版的，文件传输加载客户端文件列表用这个结构体来接
               {
                   char filename[520];
                   char attrib[256];
                   char len[64];
                   char time[64];
               }FILEATTRIBW;
    */
   // public String fileName = "";
    // public String attrib = "";
    //    public String len = "";
    //    public String time = "";
    private byte[] fileName;
    private byte[] attrib;
    private byte[] len;
    private byte[] time;


    //UTF-16前两个字节是BOM,应当舍去
    //UTF-16BE，其后缀是 BE 即 big-endian，大端的意思。大端就是将高位的字节放在低地址表示。
    //UTF-16LE，其后缀是 LE 即 little-endian，小端的意思。小端就是将高位的字节放在高地址表示。
    //微软的Unicode就是UTF-16LE
    public void setFileName(String filename) {
        //byte[] bytes = manageDownPath.getBytes(Charset.forName("UTF-16"));
        //转换后前两个字节是无效的，直接覆盖
        //this.fileName = filename.getBytes(Charset.forName("UTF-16")) ;//StringUtil.string2Unicode(filename);
        this.fileName = filename.getBytes(Charset.forName("UTF-16LE"));//StringUtil.string2Unicode(filename);

        //System.arraycopy(bytes,3,fileName,0,bytes.length-3);
    }

    public void setAttrib(String attrib) {
        this.attrib = attrib.getBytes(Charset.forName("UTF-16LE"));
    }

    public void setLen(String len) {
        this.len = len.getBytes(Charset.forName("UTF-16LE"));
    }

    public void setTime(String time) {
        this.time = time.getBytes(Charset.forName("UTF-16LE"));
    }

    // 将结构体写入到字节数组
    public byte[] getBytes() throws UnsupportedEncodingException {

        ByteBuffer buffer = ByteBuffer.allocate(SIZE);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        //buffer.put(fileName.getBytes(Charset.forName("UTF-8")));
        buffer.put(fileName);
        buffer.position(520);
        //buffer.put(attrib.getBytes(Charset.forName("GB2312")));//Charset.forName(
        buffer.put(attrib);//Charset.forName(
        //buffer.put(bytes2);//Charset.forName(
        buffer.position(520 + 256);
        //buffer.put(len.getBytes(Charset.forName("UTF-8")));
        buffer.put(len);//Charset.forName(
        buffer.position(520 + 256 + 64);
        //buffer.put(time.getBytes(Charset.forName("UTF-8")));
        buffer.put(time);//Charset.forName(
        buffer.position(520 + 256 + 64 + 64);
        return buffer.array();
    }

    @Override
    public String toString() {
        return "FileAttrib{" +
                "filename='" + Arrays.toString(fileName) + '\'' +
                ", attrib='" + Arrays.toString(attrib) + '\'' +
                ", len='" + Arrays.toString(len) + '\'' +
                ", time='" + Arrays.toString(time) + '\'' +
                '}';
    }

}
