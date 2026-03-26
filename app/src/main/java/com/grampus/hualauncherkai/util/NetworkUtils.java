package com.grampus.hualauncherkai.util;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.UnknownHostException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class NetworkUtils {
    /**
     * Convert a IPv4 address from an integer to an InetAddress.
     *
     * @param hostAddress
     *            an int corresponding to the IPv4 address in network byte order
     */
    public static InetAddress intToInetAddress(int hostAddress) {
        byte[] addressBytes = { (byte) (0xff & hostAddress), (byte) (0xff & (hostAddress >> 8)),
                (byte) (0xff & (hostAddress >> 16)), (byte) (0xff & (hostAddress >> 24)) };

        try {
            return InetAddress.getByAddress(addressBytes);
        } catch (UnknownHostException e) {
            throw new AssertionError();
        }
    }

    /**
     * Convert a IPv4 address from an InetAddress to an integer
     *
     * @param inetAddr
     *            is an InetAddress corresponding to the IPv4 address
     * @return the IP address as an integer in network byte order
     */
    public static int inetAddressToInt(InetAddress inetAddr) throws IllegalArgumentException {
        byte[] addr = inetAddr.getAddress();
        return ((addr[3] & 0xff) << 24) | ((addr[2] & 0xff) << 16) | ((addr[1] & 0xff) << 8) | (addr[0] & 0xff);
    }

	//测试
    public static float getDownloadSpeed() {
        float speed = 0f;

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("123")
                .build();

        try {
            long startTime = System.currentTimeMillis();

            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                long endTime = System.currentTimeMillis();
                long contentLength = response.body().contentLength();
                float duration = (endTime - startTime) / 1000f;
                speed = contentLength / duration;
            }

            response.close();
        } catch (IOException e) {
            ToastUtil.errlog("getDownloadSpeed error:" + e.toString());
        }
        return speed;
    }



    public static float getPingtime(String host) {
        try {
            String cmd="ping -c 4 "+ host;
            Process process =Runtime.getRuntime().exec(cmd);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = null;

            while ((line=reader.readLine())!=null){
                ToastUtil.log("line:"+line);
                if(line.contains("avg")){
                    int startIndex= line.indexOf("/",line.indexOf("avg"))+ 1;
                    int endIndex= line.indexOf("/",startIndex);
                    String avgTime = line.substring(startIndex, endIndex);
                    return Float.parseFloat(avgTime);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}