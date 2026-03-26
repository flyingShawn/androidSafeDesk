package com.grampus.hualauncherkai.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * @author fsy
 * @date 2023/11/14 10:02
 * @description
 */
public class ClientLocalDriver {
    public static final int SIZE = 1024 * 4 + 4; // 字节数组大小
    /*
               typedef struct tagFileAttribW	//add by lyf 这个宽字符版的，文件传输加载客户端文件列表用这个结构体来接
               {
                   char filename[520];
                   char attrib[256];
                   char len[64];
                   char time[64];
               }FILEATTRIBW;
     */
    public String sDeskTopDir = "";
    public String sDocumentsDir = "";
    public String sUserDir = "";
    public String sLocalDriver = "";
    public int dwLocalDriver = 0;

    // 从字节数组读取结构体
    public static ClientLocalDriver fromBytes(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        byte[] sDeskTopDirBytes = new byte[1024];
        buffer.get(sDeskTopDirBytes, 0, sDeskTopDirBytes.length);
        String sDeskTopDir = new String(sDeskTopDirBytes, Charset.forName("UTF-8")).trim();
        byte[] sDocumentsDirBytes = new byte[1024];
        buffer.get(sDocumentsDirBytes, 0, sDocumentsDirBytes.length);
        String sDocumentsDir = new String(sDocumentsDirBytes, Charset.forName("UTF-8")).trim();
        byte[] sUserDirBytes = new byte[1024];
        buffer.get(sUserDirBytes, 0, sUserDirBytes.length);
        String sUserDir = new String(sUserDirBytes, Charset.forName("UTF-8")).trim();
        byte[] sLocalDriverBytes = new byte[1024];
        buffer.get(sLocalDriverBytes, 0, sLocalDriverBytes.length);
        String sLocalDriver = new String(sLocalDriverBytes, Charset.forName("UTF-8")).trim();
        int dwLocalDriver = buffer.getInt();
        return new ClientLocalDriver(sDeskTopDir, sDocumentsDir, sUserDir, sLocalDriver, dwLocalDriver);
    }

    // 将结构体写入到字节数组
    public byte[] getBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(SIZE);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(sDeskTopDir.getBytes(Charset.forName("UTF-8")));
        buffer.position(1024);
        buffer.put(sDocumentsDir.getBytes(Charset.forName("UTF-8")));
        buffer.position(1024 * 2);
        buffer.put(sUserDir.getBytes(Charset.forName("UTF-8")));
        buffer.position(1024 * 3);
        buffer.put(sLocalDriver.getBytes(Charset.forName("UTF-8")));
        buffer.position(1024 * 4);
        buffer.putInt(dwLocalDriver);
        return buffer.array();
    }

    public ClientLocalDriver() { }
    // 构造方法
    public ClientLocalDriver(String sDeskTopDir, String sDocumentsDir, String sUserDir, String sLocalDriver, int dwLocalDriver) {
        this.sDeskTopDir = sDeskTopDir;
        this.sDocumentsDir = sDocumentsDir;
        this.sUserDir = sUserDir;
        this.sLocalDriver = sLocalDriver;
        this.dwLocalDriver = dwLocalDriver;
    }


    // 重写toString()方法
    @Override
    public String toString() {
        return "ClientLocalDriver{" +
                "sDeskTopDir='" + sDeskTopDir + '\'' +
                ", sDocumentsDir='" + sDocumentsDir + '\'' +
                ", sUserDir='" + sUserDir + '\'' +
                ", sLocalDriver='" + sLocalDriver + '\'' +
                ", dwLocalDriver=" + dwLocalDriver +
                '}';
    }
}