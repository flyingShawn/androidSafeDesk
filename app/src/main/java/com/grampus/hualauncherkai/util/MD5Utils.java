package com.grampus.hualauncherkai.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author fsy
 * @date 2025/1/26 13:39
 * @description
 */
public class MD5Utils {

    public static String getMd5(String input) {
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(input.getBytes());
            byte[] digest = messageDigest.digest();

            // 将字节数组转换为十六进制表示形式的字符串
//            input = new BigInteger(1,digest).toString(16);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
            }
            ToastUtil.log("input" + input + "|md5:"+ sb.toString());
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }
}

