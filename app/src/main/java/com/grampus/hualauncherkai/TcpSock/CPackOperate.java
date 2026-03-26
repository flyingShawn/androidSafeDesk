package com.grampus.hualauncherkai.TcpSock;

import android.accessibilityservice.AccessibilityService;
import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.grampus.hualauncherkai.Data.GlobalPara;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.service.EMMAccessibilityService;
import com.grampus.hualauncherkai.service.ScreenCastService;
import com.grampus.hualauncherkai.util.ScreenUtils;
import com.grampus.hualauncherkai.util.StringUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;


public class CPackOperate {

    public int m_nUniqueID = 0;
    //   CPacket m_Packet;

    private static CPackOperate mCPackOperate;

    // ScreenCastService screenCastService ;
    public static CPackOperate getInstance(){
        if(mCPackOperate == null){
            mCPackOperate = new CPackOperate();
        }
        return mCPackOperate;
    }

    Activity activity;
    Handler handler;

    public static void init(Activity activity, Handler handler)
    {
        mCPackOperate = getInstance();
        mCPackOperate.activity = activity;
        mCPackOperate.handler = handler;
    }


    public void OnReceivePack(ByteBuffer bodyBuf){

    /*typedef struct screen_pack_head
      {
          int		nUniqueID;
          int		nMainCmd;
          int		nDataSize;
      }SCREEN_PACK_HEAD;*/

        bodyBuf.position(4);
        int nMainCmd = bodyBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );//取四个字节，并将其转为int类型的数字
        int nDataSize = bodyBuf.order(ByteOrder.LITTLE_ENDIAN).getInt( );

        if(nMainCmd == GlobalPara.WM_USE_NOTIFY_GET_CHANAGE_BUF){
            Log.i("EMMScreen","WM_USE_NOTIFY_GET_CHANAGE_BUF");
        }
        else if(nMainCmd == GlobalPara.WM_SINGLE_CAPTURE_START){
            ToastUtil.log("WM_SINGLE_CAPTURE_START------EMM1");
            Log.i("EMMScreen","WM_SINGLE_CAPTURE_START------开始监视.");

            //特殊处理一下，这个结构体太复杂，而已其中参数于android基本都没有意义
//            CAPTURE_START* m_CaptureStart = (CAPTURE_START*)pBodyData;
//            CAPTURE_CONFIG m_CaptureConfig = m_CaptureStart->config;

            ByteBuffer byteCmdBuffer = ByteBuffer.wrap(bodyBuf.array(), 12, nDataSize - 1);//这边需要减去零结尾。这跟C++不一样。
            String szCmdLine = StringUtil.getString(byteCmdBuffer);
            ToastUtil.log("WM_SINGLE_CAPTURE_START:"+szCmdLine);

            if (szCmdLine.equals("SendScreenQuality:normal")) {
                EMMApp.mApp.ScreenQuality = EMMApp.TYPE_NORMAL;
            }else if(szCmdLine.equals("SendScreenQuality:high")) {
                EMMApp.mApp.ScreenQuality = EMMApp.TYPE_HIGH;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                if(ScreenCastService.mScreenCastService != null)
                {
                    ScreenCastService.mScreenCastService.startOk = true;
                }
            }
            Message message = new Message();
            message.what = 3;
            message.obj = "开始远程协助";
            handler.sendMessage(message);
        }
        else if(nMainCmd == GlobalPara.WM_TO_ANDROID_CMD_STRING) {//所有的命令全在这里加
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {  //4.3 才有辅助功能

                ByteBuffer byteCmdBuffer = ByteBuffer.wrap(bodyBuf.array(), 12, nDataSize - 1);//这边需要减去零结尾。这跟C++不一样。
                String szCmdLine = StringUtil.getString(byteCmdBuffer);

                ToastUtil.log("EMMScreen---WM_SINGLE_CAPTURE_START------szCmdLine:" + szCmdLine);

                if (szCmdLine.equals("SendMouseStateCmd:Click_VolumeUI")) {
                    AudioManager audioManager = (AudioManager) EMMApp.mApp.getSystemService(Context.AUDIO_SERVICE);
                    audioManager.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI);
                    ToastUtil.showLog("EMMScreen-----点击音量设置");
                    if(EMMApp.mApp.isRoot)
                        ToastUtil.showLog("EMMScreen-----isRoot");
                    else
                        ToastUtil.showLog("EMMScreen-----not root");
                    return;
                }
                else if (szCmdLine.equals("SendMouseStateCmd:Click_Rotate")) {
                     if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                         ScreenCastService.mScreenCastService.stopScreenCapture();
                         EMMApp.mApp.increRotateType();
                         handler.sendEmptyMessageDelayed(MainActivity.MSG_RESTART_SCREEN_CAPTURE,200);
                     }
                     ToastUtil.log("EMMScreen-----旋转");
                     return;
                 }
                //这里如果辅助功能未开启，是可以通过adb管控的，如果服务器未开启或者有这个参数，管理机会尝试使用adb连接的，如果adb连接测试成功
                //不会下发指令，只会直接执行指令，所以按理说不会同时执行指令又下发指令

                //一部分命令不需要检测辅助功能，下面的需要
                if (!EMMAccessibilityService.isStart()) {
                    Message message = new Message();
                    message.what = 3;
                    message.obj = "辅助功能尚未开启,无法进行控制!";
                    handler.sendMessage(message);
                    NetDataHub.get().addLog("辅助功能尚未开启,无法进行控制");
                    return;
                }

                ScreenUtils.wakeAndUnlock(EMMApp.mApp.mainContext);
                EMMApp.mApp.startControl = true;
                if (szCmdLine.equals("SendMouseStateCmd:Click_Home")) {
                    if(EMMApp.mApp.homeType == 1)
                        EMMAccessibilityService.getInstance().openMainActivity();
                    else
                        EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);//GLOBAL_ACTION_POWER_DIALOG
                    ToastUtil.log("EMMScreen-----返回主界面");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:Click_Back")) {
                    EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
                    ToastUtil.log("EMMScreen-----退回上一步");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:Click_Recents")) {
                    EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS);
                    ToastUtil.log("EMMScreen-----回到最近任务");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:Click_LockScreen")) {
                    EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
                    ToastUtil.log("EMMScreen-----锁定屏幕");
                    Log.w("EMMScreen", "锁定屏幕");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:Click_LongPower")) {
                    EMMAccessibilityService.getInstance().performGlobalAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG);
               //     EMMAccessibilityService.getInstance().autoShutdown();
                    ToastUtil.log("EMMScreen-----源选项");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:swipe_left")) {
                    EMMAccessibilityService.getInstance().handleSwipe(0);
                    ToastUtil.log("EMMScreen-----左滑");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:swipe_right")) {
                    EMMAccessibilityService.getInstance().handleSwipe(1);
                    ToastUtil.log("EMMScreen-----右滑");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:swipe_up")) {
                    EMMAccessibilityService.getInstance().handleSwipe(2);
                    ToastUtil.log("EMMScreen-----上滑");
                }
                else if (szCmdLine.equals("SendMouseStateCmd:swipe_down")) {
                    EMMAccessibilityService.getInstance().handleSwipe(3);
                    ToastUtil.log("EMMScreen-----下滑");
                }
                else if ("SendMouseState:".equals(szCmdLine.substring(0, 15))) {
                    try {
                        String mousePos = szCmdLine.substring(15);
                        String[] position = mousePos.split("\\|");
                        //    Log.d("OnReceivePack", "mousePos:" + position[0]+","+position[1]+","+yPos);
                        int state = Integer.parseInt(position[0]);
                        int oldX = Integer.parseInt(position[1]);
                        int oldY = Integer.parseInt(position[2]);
                        int xPos = Integer.parseInt(position[3]);
                        int yPos = Integer.parseInt(position[4]);
                        int nTime = 50;
                        if (position.length == 6)     //之前版本的管理机没有发送时间的命令
                        {
                            nTime = Integer.parseInt(position[5]);
                        }
                        float nDensity  = EMMApp.mApp.density;
                        if(EMMApp.mApp.noScale)
                        {
                            nDensity = 1.0f;
                        }
                     //   ToastUtil.showLog("计算倍率前：(" + oldX + "," + oldY + "),(" + xPos + "," + yPos + "),time:" + nTime + "|state:" +state +"|density:"+ EMMApp.mApp.density);
                        oldX = (int) (oldX * nDensity);
                        oldY = (int) (oldY * nDensity);
                        xPos = (int) (xPos * nDensity);
                        yPos = (int) (yPos * nDensity);
                        //位置是传过来的像素，应该做一个转换。

                        switch (state) {
                            case 0:	//取消了这个单独的长按键，都由下面514的点击间隔的时间控制
                                EMMAccessibilityService.getInstance().dispatchGestureLongClick(xPos, yPos);
                                ToastUtil.log("EMMScreen--长按鼠标中：" + xPos + "," + yPos);
                                break;
                            case 514:   //0x0202  鼠标左键弹起事件
                                ToastUtil.log("EMMScreen--左击弹起：(" + oldX + "," + oldY + "),(" + xPos + "," + yPos + "),time:" + nTime);
                                EMMAccessibilityService.getInstance().dispatchGesture(oldX, oldY, xPos, yPos, nTime);
                                break;
                            default:
                                ToastUtil.log("EMMScreen--其他事件" + "：" + position[0] + "," + xPos + "," + yPos);
                                break;
                        }
                    } catch (Exception e) {
                        Log.e("EMMScreen", "Failed to initial encoder, e: " + e);
                    }
                }
            }
        }
    }

}
