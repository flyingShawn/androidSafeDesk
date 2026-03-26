package com.grampus.hualauncherkai.service;

import android.annotation.SuppressLint;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Surface;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.TcpSock.TcpSocketClient;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.fragment.MoreSettingFragment;
import com.grampus.hualauncherkai.util.DateUtil;
import com.grampus.hualauncherkai.util.NotificationUtil;
import com.grampus.hualauncherkai.util.ScreenUtils;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Created by sih on 2017-05-31.
 */
@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
public final class ScreenCastService extends Service {

    private static final int FPS = 1;  //帧率

    private final String TAG = "EMMScreenCastService";

    private MediaProjectionManager mediaProjectionManager;

    private TcpSocketClient tcpSocketClient;

    private MediaProjection mediaProjection;
    private Surface inputSurface;
    private VirtualDisplay virtualDisplay;
    //private MediaCodec.BufferInfo videoBufferInfo;
    private MediaCodec mMediaCodec;
    private InetAddress remoteHost;

    public static ScreenCastService mScreenCastService;

    private boolean m_bPortrait ;
    public boolean startOk;
    private boolean useJPG ;
    private boolean noScale =false;
    private int rotateType=0;
    private float scaleRate=1.0f;
    private int orientation=0;  //录制时会将横纵坐标互换
    public boolean useADB = false;
    public int viewDPI = 160; //远程时想要采用的dpi，比例影响窗口展示大小
    public static boolean isStart()
    {
        return mScreenCastService != null;
    }

/*
    private ScreenCastService (){}
    public static ScreenCastService getInstance() {
        return mScreenCastService;
    }
*/

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * @author  fsy
     * @description  设置应用服务未前台，前台通知展示，保证服务不会被系统回收
     */
    private void setForeground() {
        try{

            Notification notification = NotificationUtil.createServiceNotifiction(this,"终端安全管理","正在运行中","screen_cast_service");
            startForeground(12, notification);
        }catch (Exception e){
            Log.i(TAG, "setForeground--error "+e.toString());
        }
    }

    /**
     * 30秒唤醒一次屏幕
     */
    public void wakeOnTime() {
        try{
            while(true){

                android.app.KeyguardManager mKeyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);

                Log.i("EMMScreen", "wakeAndUnlock----检测是否黑屏-------");
                if(mKeyguardManager.isKeyguardLocked())
                {
                    ToastUtil.debugLog("EMMScreen ---- wakeAndUnlock----黑屏点亮屏幕-------");
                    ScreenUtils.wakeAndUnlock(this);

                    KeyguardManager.KeyguardLock kl = mKeyguardManager.newKeyguardLock("unLock");
                    kl.disableKeyguard();
                }

                Thread.sleep(30000);
                if(mScreenCastService==null)
                {
                    break;
                }

            }
        }catch (Exception e){
            Log.i("EMMScreen", "wakeAndUnlock--error "+e.toString());
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        NetDataHub.get().addLog("ScreenCastService-----Screen Service--onCreate");
        Log.d("EMMScreen", "Screen Service--onCreate");
        mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        System.out.println("onCreate----------begin  threadid:"+android.os.Process.myTid());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        NetDataHub.get().addLog("ScreenCastService---Screen Service---onDestroy");
        Log.d("EMMScreen", "Screen Service--onDestroy");
        stopScreenCapture();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            return START_NOT_STICKY;
        }
        try{

            startOk = false;
            final int resultCode = -1;
            final Intent resultData = intent.getParcelableExtra("RESULT_DATA");
            Log.i("EMMScreen", "resultCode: " + resultCode + " resultData:" + resultData+ " resultData.ts:" +"RESULT_DATA");

            if (resultCode == 0 || resultData == null) {
                return  START_NOT_STICKY;
            }

            NetDataHub.get().addLog("ScreenCastService---onStartCommand---begin|RELEASE:" + Build.VERSION.RELEASE+ "|SDK_INT:" + Build.VERSION.SDK_INT);
            final String remoteHost = EMMApp.mApp.serverIp;
            try {
                this.remoteHost = InetAddress.getByName(remoteHost);
            } catch (UnknownHostException e) {
                e.printStackTrace();
                return START_NOT_STICKY;
            }

            if (!createSocket()) {
                Log.e("EMMScreen", "Failed to connect tcp:" + remoteHost + ":" + EMMApp.REMOTE_PORT);

                return START_NOT_STICKY;
            }
            mScreenCastService = this;
           //等WM_SINGLE_CAPTURE_START  开始的消息发来配置
    
            useJPG = EMMApp.mApp.getYtConfigBool("usejpg");
            if(!useJPG)
                useJPG = EMMApp.mApp.getYtConfigBool("use_jpg");
            noScale = EMMApp.mApp.getYtConfigBool("no_scale");
            rotateType = EMMApp.mApp.getYtConfigInt("rotate_type")  % 4;
            if(rotateType !=0)
                useJPG = true;

            orientation = EMMApp.mApp.getYtConfigInt("orientation");
            useADB = EMMApp.mApp.getYtConfigBool("use_adb");

            scaleRate = EMMApp.mApp.getYtConfigFloat("scale_rate","1.0f");  //没有使用上，现在用的是 view_dpi 
            int view_dpi = EMMApp.mApp.getYtConfigInt("view_dpi");  //我可以手动设置远程时想要的 dpi 比例，以获得更好的视觉比例效果
            if(view_dpi > 72)
                viewDPI = view_dpi;
            ToastUtil.showLog("|useJpg:" + useJPG + "|noScale:" + noScale + "|rotateType:" + rotateType + "|scaleRate:" + scaleRate+ "|viewDPI:" + viewDPI);

            EMMApp.mApp.useJPG = useJPG;
            EMMApp.mApp.noScale = noScale;
            EMMApp.mApp.useADB = useADB;
            EMMApp.mApp.viewDPI = viewDPI;

            new Thread(() -> {
                initMedia();
            }).start();

        }catch(Exception e){
            NetDataHub.get().addLog("ScreenCastService----onStartCommand--Error:"+e.toString());
            return  START_NOT_STICKY;
        }
        return START_REDELIVER_INTENT;
    }

    private void initMedia(){

        int nOrientation = getResources().getConfiguration().orientation;
        if(nOrientation == Configuration.ORIENTATION_PORTRAIT )
        {
            m_bPortrait = true;
        }
        ToastUtil.log("DisplayMetrics Build.BRAND:"+Build.BRAND + "|" + m_bPortrait);
        //2024.7.19 XBH bennnet设备名，竖屏录屏画面是旋转的	MStar-XBH 也是
        /*现在不搞那么复杂了，这边h264的旋转，管理机那边还要再旋转。如果要旋转直接用jpg格式了
        if(m_bPortrait && "XBH".equalsIgnoreCase(Build.BRAND))
        {
            tcpSocketClient.bRotate = true;
        }
         */
        initScreenSize();
        setForeground();

        final  int screenDpi = EMMApp.mApp.screenDpi;//dm.densityDpi;
        HandlerSpecialEquip();
        try {
            int i = 0;

            //note 这样判断的话，确定连接失败的时候，还要浪费时间一直到5秒时间结束
            //这里已经是在线程中的，按理可以sleep
            while(!(tcpSocketClient.isConnectOK) || !startOk)
            {
                ToastUtil.showLog(" width:"+EMMApp.mApp.viewWidth+" height:"+EMMApp.mApp.viewHeight+"screenDpi:"+screenDpi+"-------sleep 25");
                Thread.sleep(25);
                //旧管理机可能不会发过来，导致startok设置不上，这里最多停留100ms
                if(i==4)
                    startOk = true;
                if(i++>200) {
                    stopScreenCapture();
                    return;
                }
            }
        } catch (Exception e) {
            NetDataHub.get().addLog("ScreenCastService---start while() error:"+ e.toString());
            return;
        }

        final int resultCode = EMMApp.mApp.resultCode;
        final Intent resultData = EMMApp.mApp.resultData;
        this.mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, resultData);

        if(useJPG)
        {
            ToastUtil.showLog("useJPG---go to captureScreen");
            captureScreen(recordWidth, recordHeight, screenDpi);
        }else {
            int nScaleBitrate = (EMMApp.mApp.ScreenQuality==EMMApp.TYPE_NORMAL) ? 3 : 8;
            int bitrate = EMMApp.mApp.displayWidth*EMMApp.mApp.displayHeight *nScaleBitrate ;//viewWidth*viewHeight *5; //nScaleBitrate;//6*
            startScreenCapture(recordWidth, recordHeight, screenDpi, bitrate);
        }


        NetDataHub.get().addLog("ScreenCastService---nStartCommand---b");
        if(!EMMApp.XBH_V811.equalsIgnoreCase(EMMApp.mApp.deviceName))
            new Thread(() -> wakeOnTime()).start();

        //todo :暂停一下，这个判断横竖屏还要处理好
        //远程过程中发送了横竖屏切换，这个在播放视频的时候，是获取不到 Configuration 的 orientation
        while(isStart())    //这个方法本就在线程里，可以直接while
        {
            if(checkOrientationChange()) {
                ScreenCastService.mScreenCastService.stopScreenCapture();
                //重新远程时，取的数据
                initScreenSize();
                MainActivity.getInstance().handler.sendEmptyMessageDelayed(MainActivity.MSG_RESTART_SCREEN_CAPTURE, 200);
                return;
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

    }
    private int recordWidth;
    private int recordHeight;
    private void initScreenSize() {
        DisplayMetrics dm = new DisplayMetrics();
        WindowManager manager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        manager.getDefaultDisplay().getRealMetrics(dm);

        float density = dm.density;             //2.75
        float scaledDensity = dm.scaledDensity; //2.75  如果用户调整了系统文字大小，这个值回合上面一样，那么我们还是用上面的值吧
        int nScreenDpi = dm.densityDpi;         //440

        if(viewDPI != 160)
            density = (float)nScreenDpi / viewDPI;

        //这个放这，目的就是均衡模式，也可也原比例像素查看图像，很大的样子，感觉属实没有必要，应该查看 密度无关像素的大小即可，
        // 这个参数保留可以给研发测试用，模拟设备密度无关像素过大，超出屏幕范围
        if(noScale)
        {
            density = 1.0f;
//            nScreenDpi = 160;//这只是要发给管理机用的，可以修改
//            nScreenDpi = viewDPI * density;
        }

        //一个是录制的宽高，一个是发给管理机的窗口宽高
        //jpg格式下录制宽高保持原分辨率，H264格式下宽高使用dp
        //jpg格式下发送给管理端窗口是dp，H264下也是dp
        //noScale下发送jpg窗口是像素,H264下录制使用像素

        //H264默认使用的窗口分辨率和录制分辨率  viewWidth就只是复制给用
        int viewWidth =  (int) (dm.widthPixels / density);    // 432   使用密度无关像素dp代替实际像素
        int viewHeight = (int) (dm.heightPixels / density);   // 872

        NetDataHub.get().addLog("调整倍数前----nWidth " +  viewWidth+ ",nHeight " + viewHeight);
        viewWidth = viewWidth >> 2 << 2;
        viewHeight = viewHeight >> 2 << 2;

        recordWidth = viewWidth;   //432  360  nWidth   nHeight
        recordHeight = viewHeight; // 872
        if(useJPG)
        {
            recordWidth = dm.widthPixels;
            recordHeight = dm.heightPixels;
        }

        if(viewWidth > viewHeight)
        {
            m_bPortrait = false;
        }
        else
            m_bPortrait = true;

        Log.i("EMMScreen",  "widthPixels,heightPixels,density,scaledDensity,densityDpi：" +  dm.widthPixels+ "," + dm.heightPixels+ "," + density + "," + scaledDensity+ "," +nScreenDpi + ",portrait" + m_bPortrait  );

        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        NetDataHub.get().addLog("EMM-main----brand:"+deviceBrand +"|useJPG:"+ EMMApp.mApp.useJPG);
        /*
        if (EMMApp.T982.equalsIgnoreCase(deviceBrand) && m_bPortrait) {
            int nTemp = recordWidth;
            recordWidth = recordHeight;
            recordHeight = nTemp;
            NetDataHub.get().addLog("EMM-main------T982-----横竖切换");
        }
        */
        //需要关注屏幕有多大像素的，应该有发送给管理端的窗口大小，还有下面创建的surface
        EMMApp.mApp.viewWidth = viewWidth;//这个只代表窗口大小
        EMMApp.mApp.viewHeight = viewHeight ;
        EMMApp.mApp.density = density;
        EMMApp.mApp.screenDpi = nScreenDpi;
        EMMApp.mApp.displayWidth = dm.widthPixels;
        EMMApp.mApp.displayHeight = dm.heightPixels;

        NetDataHub.get().addLog("调整整倍数---viewWidth " + viewWidth+ ",viewHeight " +viewHeight+",screenDpi "+nScreenDpi+ ",recordWidth " +recordWidth+",recordHeight "+recordHeight );
        NetDataHub.get().addLog("dm.widthPixels " +  dm.widthPixels + ",dm.heightPixels " + dm.heightPixels+ ",density " + density + ",scaledDensity " + scaledDensity);

    }

    //能获取到 getResources().getConfiguration().orientation; 变化，但是 mainActivity 中没有收到，不知道是不是因为不在我们界面
    public boolean checkOrientationChange()
    {
        int nOrientation = getResources().getConfiguration().orientation;
        boolean isCurrentlyPortrait = (nOrientation == Configuration.ORIENTATION_PORTRAIT);

        ToastUtil.log(" DisplayMetrics 1 isCurrentlyPortrait:" + isCurrentlyPortrait + "|m_bPortrait：" + m_bPortrait );
        return isCurrentlyPortrait != m_bPortrait;
/*
        DisplayMetrics dm = new DisplayMetrics();
        WindowManager manager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        manager.getDefaultDisplay().getRealMetrics(dm);
        if( dm.heightPixels > dm.widthPixels)
        {
            m_bPortrait = true;
        }
        ToastUtil.log(" DisplayMetrics  dm height：" + dm.heightPixels  + "|" + dm.widthPixels );

        ToastUtil.log(" DisplayMetrics 2 m_bPortrait：" + m_bPortrait );
*/
    }
    private void HandlerSpecialEquip() {
        String deviceBrand = Build.BRAND + "-" + Build.MODEL;
        if("ERAZER-ERAZER_M20_5G".equalsIgnoreCase(deviceBrand))
        {
            ToastUtil.showLog("*****单独处理ERAZER_M20_5G！*********");
            MainActivity.startActivity(this);
            if(m_bPortrait) {
                EMMApp.mApp.m_bOriScreenOrientation = 2;
                MainActivity.getInstance().handler.sendEmptyMessage(MainActivity.MSG_CHANAGE_ORIENTATION_LANDSCAPE);
                //    MainActivity.getInstance().handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_LANDSCAPE, 200);
                MainActivity.getInstance().handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_PORTRAIT, 2000);
            }
            else
            {
                EMMApp.mApp.m_bOriScreenOrientation = 1;
                MainActivity.getInstance().handler.sendEmptyMessage(MainActivity.MSG_CHANAGE_ORIENTATION_PORTRAIT);
                //     MainActivity.getInstance().handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_PORTRAIT, 200);
                MainActivity.getInstance().handler.sendEmptyMessageDelayed(MainActivity.MSG_CHANAGE_ORIENTATION_LANDSCAPE, 2000);
            }
        }
    }

    //long curTime;
    private void startScreenCapture( int width,int height, int dpi, int bitrate) {

        //*/
        String format = "video/avc";
        ToastUtil.showLog("EMMScreen---Start casting with format:" + format + ", screen:" + width +"x"+height +" @ " + dpi + " bitrate:" + bitrate);

        NetDataHub.get().addLog("ScreenCastService---2024.8.23---start---开始屏幕监视");
        //this.videoBufferInfo = new MediaCodec.BufferInfo();

        int nMediaX = width;
        int nMediaY = height;

        if( tcpSocketClient.bRotate )
        {
            nMediaY = width;
            nMediaX = height;
        }

        NetDataHub.get().addLog("ScreenCastService-22c--bRotate:"+  tcpSocketClient.bRotate+"|"+nMediaX+"|"+nMediaY+"|rate:"+bitrate);

        MediaFormat mediaFormat = MediaFormat.createVideoFormat(format, nMediaX, nMediaY);
        mediaFormat.setInteger(MediaFormat.KEY_BIT_RATE, bitrate);
        mediaFormat.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
        mediaFormat.setInteger(MediaFormat.KEY_CHANNEL_COUNT, 0);
        mediaFormat.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 30);  // 配置GOP大小

        //mediaFormat.setInteger(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER, 40);画面禁止一段时间后发送FRAME
        //BITRATE_MODE_CQ尽量保持速度，还不考虑图像质量
        mediaFormat.setInteger(MediaFormat.KEY_BITRATE_MODE, MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR);//BITRATE_MODE_CBR 0920

      //  NetDataHub.get().addLog("ScreenCastService-------rotation 270");
     //   int rotation = 180; // 旋转90度 播放视频时用这个参数才有用
     //   mediaFormat.setInteger(MediaFormat.KEY_ROTATION, rotation);
        try {
            // AVC
            NetDataHub.get().addLog("ScreenCastService---start---mediaFormat设置参数");
            mediaFormat.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);

            mMediaCodec = MediaCodec.createEncoderByType(format);
            /*
            MediaCodecInfo codecInfo = getH264CodecInfo();
            if (codecInfo == null) {
                Log.e("EMM", "Failed to find an appropriate codec.");
                return;
            }
            // 创建编码器
            mMediaCodec = MediaCodec.createByCodecName(codecInfo.getName());
            ToastUtil.showLog(codecInfo.getName());
            //*/
            NetDataHub.get().addLog("ScreenCastService---createEncoderByType---1");

         //   curTime = System.currentTimeMillis() - 30;//System.nanoTime();获取纳秒级
            mMediaCodec.setCallback(new MediaCodec.Callback() {
                @Override
                public void onInputBufferAvailable(MediaCodec codec, int inputBufferId) {

                    if( EMMApp.mApp.g_testCount < 6){
                        NetDataHub.get().addLog("ScreenCastService---InputAvailable");
                    }
                }

                //Calendar.getInstance().getTimeInMillis();计算效率不如 System.currentTimeMillis()；
                //long curTime = System.currentTimeMillis() - 300;//System.nanoTime();获取纳秒级
                //这个回调会自动在主线程上执行，因此要避免sleep卡住主线程等效果
                @Override
                public void onOutputBufferAvailable(MediaCodec codec, int outputBufferId, MediaCodec.BufferInfo info) {
                    try {

                        if( EMMApp.mApp.g_testCount < 6) {
                            ToastUtil.showLog("ScreenCastService-2--pre--"+EMMApp.mApp.g_testCount + "|" +  DateUtil.getCurrentMillTime());
                        }
                        ByteBuffer outputBuffer = codec.getOutputBuffer(outputBufferId);

                        if((EMMApp.mApp.g_testCount < 600  && EMMApp.mApp.debugMode) || EMMApp.mApp.g_testCount < 6 ){
                            ToastUtil.log("ScreenCastService-2--OutputAvailable--"+EMMApp.mApp.g_testCount + "|" +  DateUtil.getCurrentMillTime());
                        }
                        EMMApp.mApp.g_testCount++;

                        if (info.size > 0 && outputBuffer != null) {
                            //int nBufSize = outputBuffer.remaining();        //返回剩余的v可用长度，此长度为实际读取的数据长度，最大自然是底层数组的长度
                            outputBuffer.position(info.offset);
                            outputBuffer.limit(info.offset + info.size);
                            byte[] b = new byte[outputBuffer.remaining()];
                            outputBuffer.get(b);        //读取缓冲区当前位置的值,然后递增，返回当前缓冲区位置上的值
                            if( (EMMApp.mApp.g_testCount < 2000  && EMMApp.mApp.debugMode) || EMMApp.mApp.g_testCount < 10 )
                                ToastUtil.log("ScreenCastService---sendData[" + b.length + "]");

                            sendData(b,4);
                        }
                        if (mMediaCodec != null && outputBufferId > 0) {
                            mMediaCodec.releaseOutputBuffer(outputBufferId, false);

                        }
                      /*
                       if(videoBufferInfo!=null)
                        {
                            if ((videoBufferInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                Log.i("OnReceivePack", "End of Stream");
                                stopScreenCapture();
                            }
                        }
                        */
                    }catch(Exception e){
                        Log.e("EMMScreen", "onOutputBufferAvailable--error-"+e.toString());

                        NetDataHub.get().addLog("ScreenCastService---OutputAvailable--error-"+ e.toString() + "|" +  DateUtil.getCurrentMillTime());
                        //mScreenCastService.onDestroy();
                        stopScreenCapture();
                    }
                }

                @Override
                public void onError(MediaCodec codec, MediaCodec.CodecException e) {
                    ToastUtil.errlog( "startScreenCapture000 onError:" + e.toString() + "|"+ codec.getCodecInfo().getName());
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        ToastUtil.errlog( "startScreenCapture getErrorCode:" + e.getErrorCode());
                    }
                    stopScreenCapture();
                }

                @Override
                public void onOutputFormatChanged(MediaCodec codec, MediaFormat format) {
                    ToastUtil.showLog( "onOutputFormatChanged. CodecInfo:" + codec.getCodecInfo().toString() + " MediaFormat:" + format.toString());
                }
            });
            mMediaCodec.configure(mediaFormat
                                    , null // surface
                                    , null // crypto
                                    , MediaCodec.CONFIGURE_FLAG_ENCODE);
            //能否创建一个 inputSurface 是当前获取到的图像但是旋转了90度的 mMediaCodec
            this.inputSurface = mMediaCodec.createInputSurface();
            mMediaCodec.start();

            NetDataHub.get().addLog("ScreenCastService---------mMediaCodec.start()");
        } catch (Exception e) {
            NetDataHub.get().addLog("ScreenCastService---start error:"+e.toString());
            //Log.e(TAG, "Failed to initial mMediaCodec, e: " + e);
            releaseEncoders();
        }

        try{
            ToastUtil.showLog("ScreenCastService---mirror---captureScreen:"+ width +"|" + height + "|" + dpi);
            this.virtualDisplay = this.mediaProjection.createVirtualDisplay("Recording Display", width, height, dpi, 0, this.inputSurface, null, null);
            //DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR
        }catch (Exception e)
        {
            NetDataHub.get().addLog("ScreenCastService---virtualDisplay error:"+e.toString());
        }
   }

    private void sendData( byte[] data ,int bImageType) {

        if(tcpSocketClient != null) {
            tcpSocketClient.send(data,bImageType);
        }
        else{
            NetDataHub.get().addLog("远程传输失败，关闭远程连接");
            stopScreenCapture();
        }
    }

    public void stopScreenCapture() {
        try{
            releaseEncoders();
            NetDataHub.get().addLog("ScreenCastService---退出屏幕录制");
            EMMApp.mApp.startControl = false;
            if(mScreenCastService!=null)
            {
                mScreenCastService = null;
            }
            closeSocket();
            stopForeground(true);
            if (virtualDisplay == null) {
                return;
            }
            virtualDisplay.release();
            virtualDisplay = null;
        }catch (Exception e){
            Log.i("EMMScreen", "stopForeground---error "+e.toString());
            NetDataHub.get().addLog("ScreenCastService---stop error"+e.toString());
        }
    }

    private void releaseEncoders() {    //mod by fsy 2022.4.11分开try catch,前面的报错导致mediaProjection没退出。
    /*    try{
            mIsRecording = false;
            if (mMuxer != null) {
                mMuxer.stop();
                mMuxer.release();
            }
        }catch (Exception e){
            Log.i("EMMScreen", "releaseEncoders--error "+e.toString());
            NetDataHub.get().addLog("ScreenCastService---releaseEncoders mMediaCodec stop error:"+e.toString());
        }
*/
        try{
            if (mMediaCodec != null) {
                mMediaCodec.stop();
                mMediaCodec.release();
                mMediaCodec = null;
            }
        }catch (Exception e){
            Log.i("EMMScreen", "releaseEncoders--error "+e.toString());
            NetDataHub.get().addLog("ScreenCastService---releaseEncoders mMediaCodec stop error:"+e.toString());
        }
        try{
            if (inputSurface != null) {
                inputSurface.release();
                inputSurface = null;
            }
        }catch (Exception e){
            Log.i("EMMScreen", "releaseEncoders--error "+e.toString());
            NetDataHub.get().addLog("ScreenCastService---releaseEncoders inputSurface release error"+e.toString());
        }

        try{
            if (mediaProjection != null) {
                mediaProjection.stop();
                mediaProjection = null;
            }
        }catch (Exception e){
            Log.i("EMMScreen", "releaseEncoders--error "+e.toString());
            NetDataHub.get().addLog("ScreenCastService---releaseEncoders mediaProjection stop error"+e.toString());
        }
        //videoBufferInfo = null;
    }

    private boolean createSocket() {
        try {
            tcpSocketClient = new TcpSocketClient(remoteHost, EMMApp.REMOTE_PORT);
            tcpSocketClient.start();
            NetDataHub.get().addLog("ScreenCastService---createSocket");
            return true;
        } catch (Exception e) {
            NetDataHub.get().addLog("ScreenCastService---createSocket error:"+e.toString());
            return false;
        }
    }

    private void closeSocket() {
        if(tcpSocketClient != null) {
            Log.w("EMMScreen", "关闭远程连接");
            try {
                tcpSocketClient.close();
            } catch(Exception ex) {
                ex.printStackTrace();
            } finally {
                tcpSocketClient = null;
            }
        }
    }


//-------------------------------
    private MediaCodecInfo getH264CodecInfo() {
        int numCodecs = MediaCodecList.getCodecCount();
        for (int i = 0; i < numCodecs; i++) {
            MediaCodecInfo codecInfo = MediaCodecList.getCodecInfoAt(i);
            if (!codecInfo.isEncoder()) {
                continue;
            }
            String[] types = codecInfo.getSupportedTypes();
            for (String type : types) {
                ToastUtil.showLog("type:"+type);
                if (type.equalsIgnoreCase("video/avc")) {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        if (codecInfo.isEncoder() && codecInfo.isHardwareAccelerated()) {
                            ToastUtil.log("ScreenCastService----Codec " + codecInfo.getName() + " is hardware accelerated.");
                        } else {
                            ToastUtil.log("ScreenCastService---Codec " + codecInfo.getName() + " is not hardware accelerated.");
                        }
                    }

                    return codecInfo;
                }
            }
        }
        return null;
    }

    private int mTrackIndex;
    private MediaMuxer mMuxer;
    private boolean mIsRecording;
    private void encodeAndWriteToFile() {
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
        int index = mMediaCodec.dequeueOutputBuffer(bufferInfo, 10000);
        if (index >= 0) {
            byte[] encodedData = new byte[bufferInfo.size];
            ByteBuffer outputBuffer = mMediaCodec.getOutputBuffer(index);
            outputBuffer.get(encodedData, 0, encodedData.length);

            if (mTrackIndex == 0) {
                mTrackIndex = mMuxer.addTrack(mMediaCodec.getOutputFormat());
                mMuxer.start();
            }
            mMuxer.writeSampleData(mTrackIndex, outputBuffer, bufferInfo);


            mMediaCodec.releaseOutputBuffer(index, false);
        }
    }
    private void startRecording(int resultCode, Intent resultData) {

        mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, resultData);

        // 创建虚拟显示
        int width = 1080; // 屏幕宽度
        int height = 1920; // 屏幕高度
        int dpi = 240; // 屏幕 DPI
        //Surface inputSurface = new Surface(mMediaCodec.createInputSurface());//this.mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, resultData);
        Surface inputSurface = mMediaCodec.createInputSurface();
        mediaProjection.createVirtualDisplay("ScreenRecorder", width, height, dpi, 0, inputSurface, null, null);

        ToastUtil.errlog("startRecording :"+width + "|" + height + "|" + dpi);
        // 设置 MediaCodec
        configureMediaCodec(width, height);
        try{
            mMuxer = new MediaMuxer("/screen_recording.h264", MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        } catch (IOException e) {
            ToastUtil.errlog("startRecording e:"+ e.toString());
        }
        // 开始录制
        mIsRecording = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (mIsRecording) {
                    encodeAndWriteToFile();
                }
            }
        }).start();
    }

    private void configureMediaCodec(int width, int height) {
        try {
            // 获取 H.264 编码器
            MediaCodecInfo codecInfo = getH264CodecInfo();
            if (codecInfo == null) {
                Log.e("EMM", "Failed to find an appropriate codec.");
                return;
            }
            // 创建编码器
            mMediaCodec = MediaCodec.createByCodecName(codecInfo.getName());

            // 设置编码器参数
            MediaFormat format = MediaFormat.createVideoFormat("video/avc", width, height);
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            format.setInteger(MediaFormat.KEY_BIT_RATE, 2 * width * height);
            format.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
            format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

            mMediaCodec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
        } catch (IOException e) {
            ToastUtil.errlog("configureMediaCodec e:"+ e.toString());
            //     e.printStackTrace();
        }

    }


    private ImageReader imageReader;
    public void captureScreen(){
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenDensity = metrics.densityDpi;

        WindowManager windowManager = (WindowManager)  getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();

        Point screenSize = new Point();
        display.getRealSize(screenSize);
        int width = screenSize.x;
        int height = screenSize.y;
        captureScreen(width,height,screenDensity);
    }

    @SuppressLint("WrongConstant")
    public void captureScreen(int width, int height, int screenDensity){
        Looper.prepare(); // 准备Looper
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {

                int nQuality= (EMMApp.mApp.ScreenQuality==EMMApp.TYPE_NORMAL) ? 70 : 100;

                AtomicLong lastTime = new AtomicLong(System.currentTimeMillis());
                ToastUtil.showTimeLog("ScreenCastService---captureScreen:"+ width +"|" + height + "|" + screenDensity + "|" + lastTime + "|ori:" + orientation);

                int img_width = width;
                int img_height = height;
                int vir_width = width;
                int vir_height = height;

                if(orientation == 1 )       //等于1时，不改变virtualDisplay中的值
                {
                    img_width = height;
                    img_height = width;
                }
                if(orientation == 2)        //等于2是，image和virtual的都改，广州从化 RockChip
                {
                    img_width = height;
                    img_height = width;

                    vir_width = height;
                    vir_height = width;
                }
                else if(orientation == 3)    //等于3是，virtual的更改，image的不改，备用
                {
                    vir_width = height;
                    vir_height = width;
                }

                //设置一个参数，如果rotateType为1，那么我要把jpg图像顺时针旋转90°，我要怎么做？
                imageReader = ImageReader.newInstance(img_width, img_height, PixelFormat.RGBA_8888, 5);

                virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                        vir_width, vir_height, screenDensity, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader.getSurface(), null, null);


                EMMApp.mApp.g_testCount = 0;
                imageReader.setOnImageAvailableListener(reader -> {
                    try {
                    //    long spanTime = System.currentTimeMillis() - lastTime.get();
                    //    ToastUtil.log("ScreenCastService---spanTime:" + spanTime);
                        Image image = reader.acquireLatestImage();
                        if (image == null) {
                            ToastUtil.errlog("ScreenCastService---Image is null.");
                            return;
                        }

                        Image.Plane[] planes = image.getPlanes();
                        ByteBuffer buffer = planes[0].getBuffer();
                        int pixelStride = planes[0].getPixelStride();
                        int rowStride = planes[0].getRowStride();
                        int rowPadding = rowStride - pixelStride * image.getWidth();

                        Bitmap bitmap = Bitmap.createBitmap(
                                image.getWidth() + rowPadding / pixelStride,
                                image.getHeight(),
                                Bitmap.Config.ARGB_8888
                        );

                        //从开始到现在日志1 耗时 57ms
                        if( EMMApp.mApp.g_testCount < 3){
                            long spanTime00 = System.currentTimeMillis() - lastTime.get();
                            ToastUtil.showTimeLog("ScreenCastService---spanTime00: " + spanTime00 );
                        }

                        bitmap.copyPixelsFromBuffer(buffer);

                        //上一个日志2到这日志3有23ms
                        if( EMMApp.mApp.g_testCount++ < 3){
                            long spanTime0 = System.currentTimeMillis() - lastTime.get();
                            ToastUtil.showTimeLog("ScreenCastService---spanTime0: " + spanTime0 );
                        }

                        if(rotateType > 0) {
                            int degrees = rotateType*90;
                            Matrix matrix = new Matrix();
                            matrix.postRotate(degrees); // 逆时针旋转90°，安卓屏幕视觉效果上是顺时针旋转90度
                            // 创建一个新的Bitmap用于保存旋转后的图像
                            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

                            //日志3这到这日志4有 390ms
                            if( EMMApp.mApp.g_testCount < 3 ) {
                                long spanTime1 = System.currentTimeMillis() - lastTime.get();
                                ToastUtil.showTimeLog("ScreenCastService---spanTime1:" + spanTime1 + "|degrees:"+ degrees +"|" );
                                if( EMMApp.mApp.debugMode)
                                    MoreSettingFragment.saveBitmapToFile(bitmap, EMMApp.mApp.g_testCount + rotateType*10);
                            }
                        }

                        ByteArrayOutputStream stream = new ByteArrayOutputStream();
                        // 将Bitmap压缩为字节流
                        bitmap.compress(Bitmap.CompressFormat.JPEG, nQuality, stream);
                        // 获取压缩后的字节数组
                        byte[] byteArray = stream.toByteArray();

                        //日志3这到这日志5耗时500ms
                        if( EMMApp.mApp.g_testCount < 5){
                            long spanTime = System.currentTimeMillis() - lastTime.get();
                            ToastUtil.showTimeLog(nQuality+"captureScreen length:" + byteArray.length + "|spanTime4:" + spanTime);
                        }

                        sendData( byteArray,1);
                        // 关闭资源
                        image.close();


                        //*管理机有遇到卡不动的情况，这里前二张图额外sleep看下
//                        if( EMMApp.mApp.g_testCount < 3){
//                            Thread.sleep(50);
//                        }
                         //*/
                        lastTime.set(System.currentTimeMillis());
                    } catch (Exception e) {
                        ToastUtil.errlog("ScreenCastService---captureScreen e:" + e);
                    }
                }, null);

                ToastUtil.showTimeLog("ScreenCastService---capture---end ");
            }

        } catch (Exception e) {
            NetDataHub.get().addLog("captureScreen----error2:"+e.toString());
            stopScreenCapture();
        //   virtualDisplay.release();
        }
        Looper.loop();
        NetDataHub.get().addLog("ScreenCastService---captureScreen----end");
    }
}
