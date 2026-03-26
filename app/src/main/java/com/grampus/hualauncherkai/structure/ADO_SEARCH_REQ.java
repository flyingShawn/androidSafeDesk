package com.grampus.hualauncherkai.structure;

import com.grampus.hualauncherkai.util.ToastUtil;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * @author fsy
 * @date 2023/11/16 16:14
 * @description
 */
public class ADO_SEARCH_REQ {
    public static final int SIZE = ADO_SEARCH_HEAD.SIZE + 5;

    /*
        typedef struct
        {
            int				nSize;
            ADO_SEARCH_HEAD	head;
            char			cSql[1];//不用WCHAR，因为SQL语句可能是UTF8或是其他的，一转成unicode会自动变成了gb2312的格式。
        }ADO_SEARCH_REQ;
    */

    public int nSize;
    public ADO_SEARCH_HEAD head = null;
    public byte[] cSql;

    public void getSearchHead(){
        if(head == null)
            head = new ADO_SEARCH_HEAD();
    }


    public byte[] getBytes()  {

        ToastUtil.log("getBytes()0 "+SIZE  );
        ByteBuffer buffer = ByteBuffer.allocate(nSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(nSize);
        buffer.put(head.getBytes());

        buffer.position(48);
        buffer.put(cSql);
        ToastUtil.log("getBytes()0000 "+nSize );
        return buffer.array();
    }
/*
    typedef struct
    {
        int		nSize;
        ADO_SEARCH_HEAD	head;
        unsigned short		nSearchRet;//1：成功，0：失败
        unsigned short		nRow;
        unsigned short		nCol;
        unsigned short		nPageCount;
        int			nBodySize;//查询的结果是WCHAR的字符串。
    }ADO_SEARCH_RETURN;
*/

    public static class ADO_SEARCH_HEAD {
    /*
        typedef struct
        {
            int		nIdentify;//ADOPACK_IDENTIFY
            int		nSearchIndex;
            unsigned short	nExeCmd;//1:执行SQL，0：查询SQL  2:查询二进制。
            unsigned short  nPageSize;
            unsigned short  nPageIndex;
            unsigned short	nNotChangeCase;//不改变SQL大小写.
            DWORD	dwTickCount;//计算查询时间用。
            HANDLE	nSearchWaitEvent;
            WCHAR	cRowSplit[5];
            WCHAR	cColSplit[5];
        }ADO_SEARCH_HEAD;
    */
        public int nIdentify = 0x26ab35f8;//ADOPACK_IDENTIFY
        public int nSearchIndex = 0;
        public short nExeCmd = 3;
        public short nPageSize = 0;
        public short nPageIndex = 0;
        public short nNotChangeCase = 0;
        public int dwTickCount = 0;
        public int nSearchWaitEvent = 0;
        public String cRowSplit = "";
        public String cColSplit = "";

        public static final int SIZE = 4*4 + 2*4 + 10 + 10; // 字节数组大小  44

        public byte[] getBytes()  {

            ToastUtil.log("getBytes() 1"+SIZE );
            ByteBuffer buffer = ByteBuffer.allocate(SIZE);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            buffer.putInt(nIdentify);
            buffer.putInt(nSearchIndex);
            buffer.putShort(nExeCmd);
            buffer.putShort(nPageSize);
            buffer.putShort(nPageIndex);
            buffer.putShort(nNotChangeCase);
            buffer.putInt(dwTickCount);
            buffer.putInt(nSearchWaitEvent);
            buffer.position(24);
            buffer.put(cRowSplit.getBytes(Charset.forName("UTF_16LE")));//Charset.forName(
            buffer.position(34);
            buffer.put(cColSplit.getBytes(Charset.forName("UTF_16LE")));
            return buffer.array();
        }
    }


}
