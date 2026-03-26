package com.grampus.hualauncherkai.fragment;


import static com.grampus.hualauncherkai.UI.MainActivity.szVersionNum;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.grampus.hualauncherkai.Data.AppInfo;
import com.grampus.hualauncherkai.Data.NetDataHub;
import com.grampus.hualauncherkai.Data.SystemDataGet;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.adapter.CustomFieldAdapter;
import com.grampus.hualauncherkai.adapter.GridViewAdpter;
import com.grampus.hualauncherkai.util.DeviceInfoUtil;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Created by Grampus on 2017/4/18.
 */

public class AppFragment extends Fragment
{

    private GridView gridView;
    private View view;

    private List<AppInfo> appInfoList;
    private GridViewAdpter gridViewAdpter;
    private Context context;
    private LinearLayout lyInfo;
    private TextView tvDate;
    private TextView tvTime;
    private TextView tvDeviceName;
    private TextView tvIp;
    private TextView tvMAC;
    private TextView tvMAC0;
    private TextView tvSn;
    private TextView tvSn0;
    private TextView tv_custom_info;

    private TextView tv_reflash;
    private ImageView iv_ip0;
    private TextView tv_user;
    private ListView lv_field_list;

    int pageNum;
    Runnable mTicker;

    private final static String mFormat = "yyyy年MM月dd日 EEEE";
    private static String mFormatTime = "HH:mm";

    SimpleDateFormat yyyyMMddHH = new SimpleDateFormat(
            mFormat, Locale.getDefault());
    SimpleDateFormat HHmmss = new SimpleDateFormat(
            mFormatTime, Locale.getDefault());

    public boolean firstInit = false;

    public AppFragment(Context context, List<AppInfo> appInfoList, int pageNum)
    {
        try {
            this.pageNum = pageNum;
            this.context = context;
            this.appInfoList = appInfoList;

            firstInit = true;

            gridViewAdpter = new GridViewAdpter(this.context, this.appInfoList);
        }
        catch(Exception e) {
            Log.w("EMMAPPFra","new AppFragment error:"+e.toString());
        }
    }

    public AppFragment()
    {
    }

    public static int lyMaxHeight ;
    void initView()
    {
        gridView = view.findViewById(R.id.grid_view);
        //digitalClock = (DigitalClock) view.findViewById(R.id.analogClock);
        lyInfo = view.findViewById(R.id.ly_analogClock);
        tvDate = view.findViewById(R.id.tv_date);
        tvTime = view.findViewById(R.id.tv_time);
        tvDeviceName = view.findViewById(R.id.tv_deivename);
        tvIp = view.findViewById(R.id.tv_ip);
        iv_ip0 = view.findViewById(R.id.iv_ip0);
        tvMAC = view.findViewById(R.id.tv_mac);
        tvMAC0 = view.findViewById(R.id.tv_mac0);   //MAC字母所在的VIEW
        tvSn = view.findViewById(R.id.tv_sn);
        tvSn0 = view.findViewById(R.id.tv_sn0);
        tv_custom_info = view.findViewById(R.id.tv_custom_info);
        tv_reflash = view.findViewById(R.id.tv_reflash);
        tv_user = view.findViewById(R.id.tv_user);
        lv_field_list = view.findViewById(R.id.lv_field_list);
     //   tv_reflash.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG );

        Log.w("EMMMain", "NetDataHub.get().getCustomTextSize" + "|" + NetDataHub.get().getCustomTextSize());
        try {
            int size = Integer.parseInt(NetDataHub.get().getCustomTextSize());
            if(size >= 10)
            {
                tv_custom_info.setTextSize(size);
            }
        } catch (NumberFormatException e) {
            ToastUtil.errlog("EMMMain parseInt error|" + e.toString());
        }

        tv_custom_info.setMovementMethod(ScrollingMovementMethod.getInstance());
		//在两个安卓4.1设备上发现24小时制显示时间错误
 //       if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR2){
 //           mFormatTime = "hh:mm";
 //       }

        String customColor = NetDataHub.get().getCustomColor();
        if(!customColor.isEmpty())
        {
            int color = Color.parseColor(customColor);//#ff00ff"
            EMMApp.mApp.textColor = color;
        }
        if(EMMApp.mApp.textColor!=-1) {
            tvDate.setTextColor(EMMApp.mApp.textColor);
            tvTime.setTextColor(EMMApp.mApp.textColor);
            tvDeviceName.setTextColor(EMMApp.mApp.textColor);
            tvIp.setTextColor(EMMApp.mApp.textColor);
            tvMAC.setTextColor(EMMApp.mApp.textColor);
            tvMAC0.setTextColor(EMMApp.mApp.textColor);
            tvSn.setTextColor(EMMApp.mApp.textColor);
            tvSn0.setTextColor(EMMApp.mApp.textColor);
            tv_custom_info.setTextColor(EMMApp.mApp.textColor);
            tv_reflash.setTextColor(EMMApp.mApp.textColor);
            tv_user.setTextColor(EMMApp.mApp.textColor);
            Log.w("EMMMain", "textColor2:" + EMMApp.mApp.textColor);
        }

        if (pageNum != 0)
        {
            //digitalClock.setVisibility(View.GONE);
            lyInfo.setVisibility(View.GONE);    //GONE:不会占用空间 INVISIBLE:仍旧会占用空间，只是内容不显示。
        }
        else
        {
            lyInfo.setVisibility(View.VISIBLE);
            setText();
        }

        gridView.setOnLongClickListener(new View.OnLongClickListener()
        {
            @Override
            public boolean onLongClick(View v)
            {
                Log.w("EMMMain", "gridView-------OnLongClickListener");
                final Intent pickWallpaper = new Intent(Intent.ACTION_SET_WALLPAPER);
                Intent chooser = Intent.createChooser(pickWallpaper, "chooser_wallpaper");
                //发送设置壁纸的请求
                startActivity(chooser);
                return true;
            }
        });
    }

    @Override
    public void onStart()
    {
        if(gridViewAdpter != null)
            gridView.setAdapter(gridViewAdpter);

        //add by fsy 2024.7.5 必须要加，许多电视机的焦点都在GridView上，而不是里面的控件
        gridView.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);//FOCUS_AFTER_DESCENDANTS  FOCUS_BEFORE_DESCENDANTS

        gridView.setFocusable(true);  //7.5   10：49    待测
        gridView.setClickable(true);
        gridView.setFocusableInTouchMode(true);
/*
        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // view 就是被点击的 LinearLayout
 //               ToastUtil.shortShow("onItemClick enable!" + view.getAccessibilityClassName());
                view.performClick();
            }
        });
*/

        super.onStart();
    }
/*
    public String show()
    {
        String s = "";
        for (ResolveInfo one : appInfoList)
        {
            s += one.loadLabel(getActivity().getPackageManager()).toString() + " ";
        }
        return s;
    }
 */

    @Override
    public void onDestroyView()
    {
        super.onDestroyView();
        //Tell.log("一页View消掉了--------" + pageNum);
        mHandler.removeCallbacks(mTicker);
    }

    @Override
    public void onDestroy()
    {
        super.onDestroy();
        //Tell.log("一页消掉了--------" + pageNum);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        // 说明Fragment是通过PagerAdapter方式控制可见
        if(pageNum != 0)
            return;
        if (isVisibleToUser) {
//            ToastUtil.errlog("EMMMain:loadDesk-----isVisibleToUser:"+pageNum);
            if(!firstInit)
                initFirst();
        }
    }

    int nClickCount = 0;
    long mLastClickTime;
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        view = inflater.inflate(R.layout.gridview, container, false);
        initView();
        mLastClickTime = System.currentTimeMillis();
        tvTime.setOnLongClickListener(v -> {
            MainActivity.getInstance().handler.sendEmptyMessage(1);
            return true;
        });

        //每两次点击间隔小于1秒，计数+1,否则计数清空，点击次数达到5次，开启测试选项
        tvTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long time = System.currentTimeMillis();
                long timeInterval =Math.abs(time - mLastClickTime);
                ToastUtil.showLog("timeInterval:" + timeInterval + "|" + nClickCount);
                if(timeInterval < 2000) {
                    if(nClickCount++ > 4) {
                        EMMApp.mApp.debugMode = !EMMApp.mApp.debugMode;
                        nClickCount = 1;
                        if(EMMApp.mApp.debugMode)
                            ToastUtil.shortShow("测试选项已开启");
                        else
                            ToastUtil.shortShow("测试选项已关闭");
                    }
                }
                else
                    nClickCount =1;
                mLastClickTime = time;
            }
        });

        tv_reflash.setOnClickListener(v -> MainActivity.getInstance().handler.sendEmptyMessage(1));
        tvSn.setOnClickListener(v -> MainActivity.getInstance().goSettingOption(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS));
        tvSn0.setOnClickListener(v -> MainActivity.getInstance().goSettingOption(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS));
        startTimeLock();
        return view;
    }

    //2022.12.29 add Looper.getMainLooper()
    private Handler mHandler = new Handler(Looper.getMainLooper())
    {
        @Override
        public void handleMessage(Message msg)
        {
            super.handleMessage(msg);
            setText();
            //System.out.println("AppFragment-----handleMessage-----定时时处理");
        }
    };

    private void startTimeLock()
    {
    //    ToastUtil.errlog("EMMMain:loadDesk---startTimeLock---pageNum:"+pageNum);
        if (pageNum != 0)
        {
            return;
        }
   //     ToastUtil.errlog("EMMMain:loadDesk---startTimeLock22---pageNum:"+pageNum);
        mTicker = new Runnable()
        {
            @Override
            public void run()
            {
                long now = SystemClock.uptimeMillis();
                long next = now + (1000 - now % 1000);
                mHandler.sendEmptyMessage(1);
                mHandler.postAtTime(mTicker, next);//将mTicker任务添加到消息队列中，指定下一次执行的时间点为next，定时自增
            }
        };
        mTicker.run();
    }


    private void setText()
    {
/*
        mCalendar.setTimeInMillis(System.currentTimeMillis());
        String date = DateFormat.format(mFormat, mCalendar).toString();
        String time = DateFormat.format(mFormatTime, mCalendar).toString();
        ToastUtil.log("date1:"+date);
        ToastUtil.log("time1:"+time);
*/
        Date date1 = new Date();
        String date = yyyyMMddHH.format(date1);

        String time = HHmmss.format(date1);

        tvDate.setText(date + " " +szVersionNum + "\n");
        tvTime.setText(time);
        tvDeviceName.setText(EMMApp.mApp.deviceName);//add by fsy 2021.2.15 避免每秒重复查询，在定时器中更新这个
        //tvIp.setText(DeviceInfoUtil.getPhoneIp());
        tvIp.setText(SystemDataGet.getIp(context));//这个会更准确一些。add by gwb;2021.7.15
    //    tvMAC.setText(EMMApp.mApp.macAddr);	//add by fsy 2021.2.15 避免每秒重复查询，在定时器中更新这个

        tvMAC.setText(EMMApp.mApp.macAddr);     //直接显示disknum   macAddr
        //tvMAC.setText(getWifiMacAddress());

        //第一次设置一下，其实刷新桌面也会走这里,这里是获取不到控件高度的，还没初始化完成
        if( firstInit )
        {
            firstInit = false;
            initFirst();
        }
        else//只能在这里面获取控件高度
        {
            //add by fsy 2023.10.26 大更新，这样判断在不可见状态下就不更新下面的ui了
            if(!getUserVisibleHint())
            {
                return;
            }
            //这个保存要即使，不能和其他策略一下定时30秒
            //EMMApp.mApp.lyACHeightDP  = (int) (lyInfo.getHeight() / EMMApp.mApp.density);
            int lyACHeightDP= (int) (lyInfo.getHeight() / EMMApp.mApp.density);

            int tvCusHeightPixel= tv_custom_info.getHeight() ;
            int leftHeightPixel = (int) (lyACHeightDP * EMMApp.mApp.density - tvCusHeightPixel);//剩余控件的大小保持不变
            int tvMaxCusHeightPixel = (int) (lyMaxHeight * EMMApp.mApp.density  - leftHeightPixel);//把这个保存起来

            EMMApp.mApp.tvMaxCusHeightPixel = tvMaxCusHeightPixel;
//
//            ToastUtil.log("EMMMain:loadDesk----tvMaxCusHeightPixel"+tvMaxCusHeightPixel +
//                    "|lyACHeightDP:" + lyACHeightDP+ "|lyInfo.getHeight:" + lyInfo.getHeight()
//                    + "|tvCusHeightPixel:" + tvCusHeightPixel + "|leftHeightPixel:" + tvCusHeightPixel
//                    + "|pageNum:" + pageNum + "|isVisible:" + getUserVisibleHint()
//            );

            //不相等的话还要让桌面再次刷新一次
            if( lyACHeightDP != EMMApp.mApp.lyACHeightDP && lyACHeightDP > 200) {
        //    if( lyACHeightDP != 641 && lyACHeightDP > 200) {
                Save.fileSave(lyACHeightDP, context, "lyACHeightDP");//add by fsy;2023.7.12
                ToastUtil.errlog("EMMMain:loadDesk--AppFragment---lyACHeightDP="+lyACHeightDP + "|pageNum:" + pageNum + "|EMMApp.lyACHeightDP:" + EMMApp.mApp.lyACHeightDP);
                EMMApp.mApp.lyACHeightDP = lyACHeightDP;
                //直接发送要求刷新桌面，不用再设置 canRefreshDesk值了
                MainActivity.getInstance().handler.sendEmptyMessage(1);
            }

        }
   //     Log.e("EMMMain","getHeight tv_custom_info:"+tv_custom_info.getHeight()+"|"+"getHeight lyInfo:"+lyInfo.getHeight());
    }


    private void initFirst() {
        if(NetDataHub.get().getCustomInfo() != "") {
            if(EMMApp.mApp.tvMaxCusHeightPixel!=0)
            {
                tv_custom_info.setMaxHeight(EMMApp.mApp.tvMaxCusHeightPixel);
            }
            //tv_custom_info.setMaxHeight((int) (380*2.75));
            tv_custom_info.setVisibility(View.VISIBLE);
            tv_custom_info.setText(NetDataHub.get().getCustomInfo());
        }
        else
            tv_custom_info.setVisibility(View.GONE);

        //final String[] wifi_list = new String[wifiList.length()];
        //    lv_field_list = new ListView(EMMApp.mApp);
        //    lyInfo.addView(lv_field_list);
        String customFieldInfo = NetDataHub.get().getCustomFieldInfo();
        if(customFieldInfo != "0"){
            ToastUtil.log("EMMMain customFieldInfo:"+customFieldInfo);

            String[] field_list = customFieldInfo.split("\\|\\$\\|");

         //   final ArrayAdapter<String> fieldAdapter = new ArrayAdapter<>(getActivity(), R.layout.item_select, field_list);
            final ArrayAdapter<String> fieldAdapter = new CustomFieldAdapter(getActivity(), field_list);
            lv_field_list.setAdapter(fieldAdapter);
           // lv_field_list.setPadding(0,0,0,0);
            lv_field_list.setDivider(null);
            lv_field_list.setDividerHeight(0);
        }

        if(NetDataHub.get().isShowSN()) {
            tvSn.setVisibility(View.VISIBLE);
            tvSn0.setVisibility(View.VISIBLE);

            String serialNum = DeviceInfoUtil.getSerialNumber();
            if("unknown".equalsIgnoreCase(serialNum)||"".equalsIgnoreCase(serialNum))
            {
                serialNum = "点击查看";
                tvSn.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG );
            }
            ToastUtil.showLog("getSerialNumber----序列号serial：["+serialNum+"]");
            if(!"".equals(serialNum))
                tvSn.setText(serialNum);
        }else{
            tvSn.setVisibility(View.GONE);
            tvSn0.setVisibility(View.GONE);
        }

        ToastUtil.log("EMMMain|showIP:" + NetDataHub.get().isShowIP());
        if(NetDataHub.get().isShowIP()) {
            tvIp.setVisibility(View.VISIBLE);
            iv_ip0.setVisibility(View.VISIBLE);

        }else{
            tvIp.setVisibility(View.GONE);
            iv_ip0.setVisibility(View.GONE);
        }

        if(NetDataHub.get().isShowMAC()) {
            tvMAC.setVisibility(View.VISIBLE);
            tvMAC0.setVisibility(View.VISIBLE);
        }else{
            tvMAC.setVisibility(View.GONE);
            tvMAC0.setVisibility(View.GONE);
        }

        if(NetDataHub.get().isShowUser() && !NetDataHub.get().getUserInfo().isEmpty()) {
            ToastUtil.log("EMMMain|isShowUser  VISIBLE:"+NetDataHub.get().getUserInfo() );

            tv_user.setVisibility(View.VISIBLE);
            tv_user.setText(NetDataHub.get().getUserInfo());
        }else{
            ToastUtil.log("EMMMain|isShowUser  View.GONE" );
            tv_user.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume()
    {
        super.onResume();
    }


}
