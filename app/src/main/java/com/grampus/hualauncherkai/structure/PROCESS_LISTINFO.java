package com.grampus.hualauncherkai.structure;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * @author fsy
 * @date 2023/11/14 15:51
 * @description
 */
public class PROCESS_LISTINFO {

    public int nProcessCount = 0;
    public int nUnzipSize = 0;
    public int nZipSize = 0;

    // 将结构体写入到字节数组
    public byte[] getBytes() {
        ByteBuffer buffer = ByteBuffer.allocate((Integer.BYTES * 3));
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(nProcessCount);
        buffer.putInt(nUnzipSize);
        buffer.putInt(nZipSize);
        return buffer.array();
    }

}
