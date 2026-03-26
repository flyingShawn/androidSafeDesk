package com.grampus.hualauncherkai.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class StringUtil {
    public static final String EMPTY = "";
    /**
     *  �?查字符串是否为空，包括NULL、空串和只有空格的字符串
     *
     * @param x
     * @return
     */
    public static boolean isEmpty(String x) {
        return x == null || x.trim().length() == 0;
    }
    
    public static boolean isEmpty(List l) {
        return l == null || l.size() == 0;
    }
    
    public static String getCurTime() {
    	SimpleDateFormat yyyy = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    	return yyyy.format(new Date()) ;
    }

    /**
     * 将int转为低字节在前，高字节在后的byte数组
     */
    //在每一位string末尾加 \0，一个ascii码是一位，但是一个中文是三位
    //直接转就好了    .getBytes(Charset.forName("UTF_16LE")   new String(StandardCharsets._16LE);
    public static String string2Unicode(String string) {
        StringBuffer unicode = new StringBuffer();
        for (int i = 0; i < string.length(); i++) {
            // 取出每一个字符
            char c = string.charAt(i);
            // 转换为unicode
            // char c0 = Integer.toHexString(c).charAt(0);
            unicode.append(c);
            char c1 = '\0';
            unicode.append(c1);
        }

        return unicode.toString();
    }

    /**
     * @author  fsy
     * @date 2023/11/29 14:51
     * @description UTF_16LE对应的就是微软的unicode，同时再加2个0字节在末尾，避免c++那段没有读取到m末尾
     */
    public static byte[] UTF8toUnicode(String msg){
        byte[] utf_16LES = msg.getBytes(Charset.forName("UTF_16LE"));

        //c++那段没有清空。后面就有乱码，真的是真的是真的是真的
        ByteBuffer buffer = ByteBuffer.allocate(utf_16LES.length+2);
        System.arraycopy(utf_16LES,0,buffer.array(),0,utf_16LES.length);
        return buffer.array();
    }

    public static String utf8ToGb2312(String utf8Input) throws CharacterCodingException {
        Charset utf8Charset = Charset.forName("UTF-8");
        Charset gb2312Charset = Charset.forName("GB2312");

        byte[] inputBytes = utf8Input.getBytes(utf8Charset);
        ByteBuffer inputByteBuffer = ByteBuffer.wrap(inputBytes);
        CharBuffer inputCharBuffer = utf8Charset.decode(inputByteBuffer);

        CharsetEncoder gbkEncoder = gb2312Charset.newEncoder();
        ByteBuffer gbkByteBuffer = gbkEncoder.encode(inputCharBuffer);
        byte[] gb2312Bytes = new byte[gbkByteBuffer.limit()];
        gbkByteBuffer.get(gb2312Bytes);

        return new String(gb2312Bytes, gb2312Charset);
    }


    public static String getString(ByteBuffer buffer)
    {
        Charset charset = null;
        CharsetDecoder decoder = null;
        CharBuffer charBuffer = null;
        try
        {
            charset = Charset.forName("UTF-8");// StandardCharsets.UTF_8;
            decoder = charset.newDecoder();
            // charBuffer = decoder.decode(buffer);//用这个的话，只能输出来一次结果，第二次显示为空
            charBuffer = decoder.decode(buffer.asReadOnlyBuffer());
            return charBuffer.toString();
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
            return "";
        }
    }
}

