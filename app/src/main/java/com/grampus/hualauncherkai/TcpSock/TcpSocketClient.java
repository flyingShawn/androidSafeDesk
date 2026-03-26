package com.grampus.hualauncherkai.TcpSock;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.grampus.hualauncherkai.Data.GlobalPara;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.Data.SystemDataGet;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.service.ScreenCastService;
import com.grampus.hualauncherkai.structure.IMG_HEAD;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.Inflater;

//@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
public class TcpSocketClient extends Thread {

    private final String TAG = "TcpSocketClient";

    public boolean bRotate;
    private Socket socket;
    private OutputStream outputStream;
    private InputStream inputStream;

    private Handler handler;
    private InetAddress remoteHost;
    private int remotePort;
    private CPackOperate m_PackOp;
    private CPacket m_pack;
    private int m_nFlag = 0;
    public boolean isConnectOK = false;

    public TcpSocketClient(InetAddress remoteHost, int remotePort) {
        super( "TcpSocketClientThread");

        this.remoteHost = remoteHost;
        this.remotePort = remotePort;
       // m_PackOp = new CPackOperate();
        m_PackOp = CPackOperate.getInstance();
    }

    public CPackOperate getPackOp() {
        return m_PackOp;
    }

    public static byte[] decompress(byte[] data) {
        byte[] output;

        Inflater decompresser = new Inflater();
        decompresser.reset();
        decompresser.setInput(data);

        ByteArrayOutputStream o = new ByteArrayOutputStream(data.length);
        try {
            byte[] buf = new byte[1024];
            while (!decompresser.finished()) {
                int i = decompresser.inflate(buf);
                o.write(buf, 0, i);
            }
            output = o.toByteArray();
        } catch (Exception e) {
            output = data;
            ToastUtil.errlog("decompress error1:" + e.toString());

        } finally {
            try {
                o.close();
            } catch (IOException e) {
                ToastUtil.errlog("decompress error2:" + e.toString());
            }
        }

        decompresser.end();
        return output;
    }
    private void WhileRecvDataTh(){
        System.out.println("WhileRecvDataTh----------begin  threadid:"+android.os.Process.myTid());
        NetDataHub.get().addLog("WhileRecvDataTh----------begin");

        int SOCK_MAX_PACKSIZE = 20*1024*1024;
        int nPackBodySize = 1024*100;
        ByteBuffer headBuf = ByteBuffer.allocate(100);
        ByteBuffer bodyBuf = ByteBuffer.allocate(nPackBodySize);

        boolean m_bPackHeadRevEnd = false;
        boolean m_bCurrentPackRevEnd = false;
        int m_nCurrentPackRevSize = 0;
        int m_dwCurrentPackBodySize = 0;
        int m_dwUnZipBodySize = 0;
        int m_bIsZip = 0;

        try {

            //int nRead = inputStream.read(readBuf);
            //System.out.println("ReadBuf----------nRead:"+nRead);
            while (true) {
                int HeadLen = 5 * 4;//sizeof(P_PACKHEAD);
                if (!m_bPackHeadRevEnd) {
                    int nRec = inputStream.read(headBuf.array(), m_nCurrentPackRevSize, HeadLen - m_nCurrentPackRevSize);
                    if (nRec <= 0) {
                        NetDataHub.get().addLog("WhileRecvDataTh---sock read header error.");
                        break;
                    } else {
                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == HeadLen)//包头接全了
                        {
                            m_bPackHeadRevEnd = true;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            int nPackFlag = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );
                            //int nPackFlag = SockTransfer.int32Reverse(headBuf.getInt());

                            if (nPackFlag != GlobalPara.PACK_IDENTIFY) {
                                NetDataHub.get().addLog("WhileRecvDataTh---packHead.nPackFlag != PACK_IDENTIFY error.");
                                break;
                            }
                            headBuf.position(8);
                            m_bIsZip = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();
                            m_dwUnZipBodySize = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt();

                            headBuf.position(16);
                            //m_dwCurrentPackBodySize = SockTransfer.int32Reverse(headBuf.getInt());
                            m_dwCurrentPackBodySize = headBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );

                            if (m_dwCurrentPackBodySize == 0) {
                                m_bPackHeadRevEnd = false;
                                m_bCurrentPackRevEnd = false;
                                m_nCurrentPackRevSize = 0;
                                headBuf.position(0);

                                m_PackOp.OnReceivePack(bodyBuf);
                                continue;
                            }

                            if (m_dwCurrentPackBodySize > nPackBodySize) {
                                bodyBuf = ByteBuffer.allocate(m_dwCurrentPackBodySize);
                                nPackBodySize = m_dwCurrentPackBodySize;
                            } else if (m_dwCurrentPackBodySize > SOCK_MAX_PACKSIZE) {
                                NetDataHub.get().addLog("WhileRecvDataTh---pack too large error.");
                                break;
                            }
                        }
                    }
                } else if (!m_bCurrentPackRevEnd) {
                    int nRec = inputStream.read(bodyBuf.array(), m_nCurrentPackRevSize, m_dwCurrentPackBodySize - m_nCurrentPackRevSize);
                    if (nRec <= 0) {
                        NetDataHub.get().addLog("WhileRecvDataTh---sock read body error.");
                        break;
                    } else {
                        //WriteLogEx(_T("RecvDataTh--Body----m_hsock:%d---接包身 nRec:%d"),nRec,m_hsock);

                        m_nCurrentPackRevSize += nRec;
                        if (m_nCurrentPackRevSize == m_dwCurrentPackBodySize)//接全包身
                        {
                            //WriteLogEx(_T("RecvDataTh--Body----nRec:%d---m_hsock:%d---包身接成功"),nRec,m_hsock);

                            m_bPackHeadRevEnd = false;
                            m_bCurrentPackRevEnd = false;
                            m_nCurrentPackRevSize = 0;

                            if(m_bIsZip==1 && m_dwUnZipBodySize>0){
                                ByteBuffer unzipByteBuf = ByteBuffer.allocate(m_dwUnZipBodySize);
                                unzipByteBuf.put(decompress(bodyBuf.array()));
                                m_PackOp.OnReceivePack(unzipByteBuf);
                            }
                            else {
                                m_PackOp.OnReceivePack(bodyBuf);
                            }
                            bodyBuf.rewind();
                            headBuf.rewind();
                        }
                    }
                }
            }
        }
        catch(IOException e){
          Log.e("EMMScreen","TCPsocket -socket["+socket+"]---error--" + e.toString());
          NetDataHub.get().addLog("TCPsocketClient--socket["+socket+"]------error-" + e.toString() + "|" +  DateUtil.getCurrentMillTime());

          e.printStackTrace();
        }
        finally {

            close();
        }

    }

    void LinkSwitchCenter() throws Exception {

            m_pack.m_nUniqueID = EMMApp.mApp.equipID;
            socket = new Socket();

            //socket = new Socket();
            SocketAddress sAddress = new InetSocketAddress(remoteHost, remotePort);
            socket.connect(sAddress, 2500);
            NetDataHub.get().addLog("LinkSwitchCenter---连接中转服务器:" + remoteHost.toString()+" "+remotePort+"成功");
            isConnectOK = true;

            String szID;
            szID = EMMApp.mApp.equipID + "|" + EMMApp.mApp.manageID;

            ByteBuffer buf = ByteBuffer.allocate(szID.length());
            buf.put(szID.getBytes());

        //    NetDataHub.get().addLog("LinkSwitchCenter---ByteBuffer:" +buf.toString());
            outputStream = socket.getOutputStream();
            inputStream = socket.getInputStream();

            m_pack.SendFirseDataToSwitchServ(outputStream,GlobalPara.WM_SCREEN_SWITCH_CLIENT_LOGON,szID);

            NetDataHub.get().addLog("LinkSwitchCenter---发送首个包给中转服务器---szID:" +szID);
    }

    void BeginConnectAndRecvTh(){

        try {
            NetDataHub.get().addLog("EMMTcpSocketClient---BeginConnectAndRecvTh");
            m_pack = new CPacket();

            try {
                socket = new Socket();
              //  remotePort = 6666;
                SocketAddress socAddress = new InetSocketAddress(remoteHost, remotePort);

                NetDataHub.get().addLog("BeginConnectAndRecvTh---start connect" + remoteHost + "|" + remotePort);
                socket.connect(socAddress, 1000);
                NetDataHub.get().addLog("BeginConnectAndRecvTh---connect ok" + remoteHost + "|" + remotePort);

                isConnectOK = true;
                outputStream = socket.getOutputStream();
                inputStream = socket.getInputStream();
                sleep(5);//服务那边准备一下
            }catch(Exception e) {
                NetDataHub.get().addLog("BeginConnectAndRecvTh---连接管理机" + remoteHost + "|" + remotePort +" 失败error:" + e.toString());

                isConnectOK = false;
                socket = null;
                try {
                    remoteHost = InetAddress.getByName(EMMApp.mApp.centerServerIp);
                    remotePort = 6675;
                    LinkSwitchCenter();
                } catch (Exception ex) {

                    NetDataHub.get().addLog("中转服务器连接" + EMMApp.mApp.centerServerIp + "|" + remotePort +" 失败error:" + ex.toString());
                    CLogonSock.getInstance().sendMsg("连接中转服务器6675失败",GlobalPara.WM_CLIENT_VIEW_ERROR);
                    return;
                }
            }
            int screenWidth =  EMMApp.mApp.viewWidth;  //screenWidth
            int screenHeight = EMMApp.mApp.viewHeight; //screenHeight

        //    String szIP = EMMApp.mApp.serverIp;
            String szIP = SystemDataGet.getIp(EMMApp.mApp);
            String szMac = "48:2c:a0:ce:f2:ea";
            String szHostName = "Android";

            int nUniqueID = NetDataHub.get().g_nEquipID;

            NetDataHub.get().addLog("BeginConnectAndRecvTh---"+"Width:"+screenWidth+",Height:"+screenHeight);
            m_pack.m_nUniqueID = nUniqueID;
            m_pack.SendFirstPack(outputStream);

            int nViewType = 0;
            if(bRotate)
                nViewType = 5;
            if(!m_pack.SendLogonInfo(outputStream, szIP, szMac, szHostName,nViewType, nUniqueID, screenWidth, screenHeight))
            {
                ToastUtil.showLog("tcp----begin  threadid: SendLogonInfo error" );
            }

            new Thread(new Runnable() { // 匿名类的Runnable接口
                @Override
                public void run() {
                    WhileRecvDataTh();
                }
            }).start();

        }catch (Exception e) {
            NetDataHub.get().addLog("BeginConnectAndRecvTh---catch Error:"+e.toString());
            Log.e(TAG, "Socket creation failed - " + e.toString());
            socket = null;
            outputStream = null;
        }
    }

    @SuppressLint("HandlerLeak")
    @Override
    public void run() {
        try {
            BeginConnectAndRecvTh();
            NetDataHub.get().addLog("TcpSocketClient---Looper.prepare()");
            if( !EMMAccessibilityService.isStart() || EMMApp.mApp.useADB)
            {
                //把 debugPort 发过去，如果没有赋值会用默认。5555？
                int nDebugPort = EMMApp.mApp.debugPort > 0 ? EMMApp.mApp.debugPort : 5555;
                //int 变量 nDebugPort 要转成 byte[] 做下面的参数
                ToastUtil.showLog("TcpSocketClient---send msg,WM_CLIENT_OP_ADB port:" + nDebugPort);
//                m_pack.SendScreenCmd(outputStream,GlobalPara.WM_CLIENT_OP_ADB, ByteBuffer.allocate(4).putInt(nDebugPort).array());
                m_pack.SendScreenCmd(outputStream,GlobalPara.WM_CLIENT_OP_ADB, ByteBuffer.allocate(4).put(SockTransfer.toLH(nDebugPort)).array());
            }
            Looper.prepare();
            handler = new Handler() {
                @Override
                public void handleMessage(Message message) {
                    if(message == null || message.obj == null) return;
                    byte bImageType = (byte) message.what;
                    byte[] msg = (byte[])message.obj;
                    try {
                        if(socket != null) {

                            //IMG_HEAD pHead = new IMG_HEAD(bImageType,msg.length,0,m_PackOp.m_nUniqueID,msg);
                            IMG_HEAD pHead = new IMG_HEAD(bImageType,msg.length,msg.length,m_PackOp.m_nUniqueID,msg);
                            m_pack.SendScreenCmd(outputStream,GlobalPara.WM_SEND_IMAGE_DATA,pHead.getBytes());

                            /*
                            int nHeadLen = 1+7*4;
                            ByteBuffer buf = ByteBuffer.allocate(nHeadLen+msg.length);
                            buf.order(ByteOrder.LITTLE_ENDIAN);
                        //    byte bImageType = 4;
                            buf.put(bImageType);
                            buf.putInt(0);
                            buf.putInt(0);
                            buf.putInt(0);
                            buf.putInt(0);
                            //----------------
                           // buf.put(SockTransfer.toLH(msg.length));
                            buf.putInt(msg.length);
                            buf.putInt(0);
                        //    buf.put(SockTransfer.toLH(m_PackOp.m_nUniqueID));
                            buf.putInt(m_PackOp.m_nUniqueID);
                            buf.put(msg);
                            m_pack.SendScreenCmd(outputStream,GlobalPara.WM_SEND_IMAGE_DATA,buf.array());
                            //*/

                            if( EMMApp.mApp.g_testCount < 6){
                                ToastUtil.showLog("sendData------handle--msg.length:"+msg.length);
                            }
                        }
                        //sleep(1
                    } catch (Exception e) {
                        NetDataHub.get().addLog("TcpSocketClient---------handler error:"+e.toString());
                        e.printStackTrace();
                        close();
                    }
                }
            };
            Looper.loop();
            NetDataHub.get().addLog("TcpSocketClient---------Looper.loop()---end");

        } catch (Exception e) {
            Log.e(TAG, "Socket create failed -----" + e.toString());
            NetDataHub.get().addLog("Socket create failed ---" + e.toString());
            socket = null;
            outputStream = null;
        }

    }

    public void close() {
        Log.d("EMMScreen","TCPsocket close");
        NetDataHub.get().addLog("TcpSocketClient---close");
        if (socket != null) {
            try {
                Log.d("EMMScreen","TCPsocket close -----socket.close()");
                socket.close();

            } catch (IOException e) {
                Log.e("EMMScreen","TCPsocket close error-----"+e.toString());
                e.printStackTrace();
            } finally {
                socket = null;
                outputStream = null;
            }
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return;
        }
        if(ScreenCastService.mScreenCastService!=null)
        {
            Log.w("EMMScreen","mScreenCastService-----!=null");
            ScreenCastService.mScreenCastService.onDestroy();
        }

    }

    public void send(final byte[] data,int bImageType) {
        if(handler == null || socket == null || outputStream == null)  {
            NetDataHub.get().addLog("远程传输-----send-return");
            return;
        }
//          outputStream.write(data);
        try {
            if(data.length>0  ) {
                m_nFlag ++;
                Message message = handler.obtainMessage();
                message.what = bImageType;
                message.obj = data;
                handler.sendMessage(message);   //判断发送失败，断开
            }

        } catch (Exception e) {
            NetDataHub.get().addLog("send data error:"+e.toString());
            //e.printStackTrace();
        }
        //----------------end.
    }
}
