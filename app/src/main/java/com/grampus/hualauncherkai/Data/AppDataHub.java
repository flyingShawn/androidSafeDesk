package com.grampus.hualauncherkai.Data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.view.View;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.Save;
import com.grampus.hualauncherkai.UI.AppStoreActivity;
import com.grampus.hualauncherkai.UI.LoginSetting;
import com.grampus.hualauncherkai.UI.MainActivity;
import com.grampus.hualauncherkai.UI.MoreSettingActivity;
import com.grampus.hualauncherkai.UI.WifiSettingsActivity;
import com.grampus.hualauncherkai.fragment.AppFragment;
import com.grampus.hualauncherkai.util.FlashlightUtil;
import com.grampus.hualauncherkai.util.ToastUtil;
import com.grampus.hualauncherkai.BuildConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 桌面应用数据各项初始化类
 */
public class AppDataHub
{

    final static private String TAG = "AppDataHub";

    public static int ItemNum = 4;
    public static int appRows1st = 3;//AppDataHub初始化时收到的参数
    public static int appRows = 5;

    private Context context;
    private String[] offenName = new String[]{"电话", "短信", "联系人", "相机"};
    private ResolveInfo settingApp;

    static public boolean isCanSetting = false;

    private List<List<AppInfo>> allInfo = new ArrayList<>();;//所有的app，按照页分隔了
    private List<AppInfo> appList = new ArrayList<>();   //全部app

    private ResolveInfo[] offen = new ResolveInfo[ItemNum];//常用App

    private static AppDataHub instance;
    public static AppDataHub getInstance()
    {
        if (instance == null)
        {
            instance = new AppDataHub();
        }
        return instance;
    }

/*
    public static List<List<ResolveInfo>> getAppPage()
    {
        show();
        return appPage;
    }
*/
    public List<List<AppInfo>> getAppPage() {
        return allInfo;
    }


    public ResolveInfo[] getOffen() {
        for (int i = 0; i < offen.length; i++) {
            if (offen[i] != null) {
                if (!NetDataHub.get().isInWhite(offen[i].loadLabel(context.getPackageManager()).toString()))//判断当前为非白名单，不要i--吗？
                {
                    offen[i] = null;
                    offenName[i] = null;
                }
                else{ }
            }
            else { }
        }

        return offen;
    }


    public void addSettingApp(ResolveInfo resolveInfo)
    {
        settingApp = resolveInfo;
    }

    public ResolveInfo getSettingApp()
    {
        return settingApp;
    }


    public void init(Context _context)
    {
        context = _context;
    //    ItemNum = EMMApp.mApp.screenWidth / (54+32);
    }


    public void setNewOffen(ResolveInfo resolveInfo)
    {
        int i;
        for (i = 0; i < offen.length; i++)
        {
            if (offen[i] == null)
            {
                if (resolveInfo == null)
                {
                    offen[i] = settingApp;
                    offenName[i] = offen[i].loadLabel(context.getPackageManager()).toString();
                    break;
                }
            }
            if (resolveInfo == null)
            {

                if (offen[i] == null)
                {
                    offen[i] = settingApp;
                    offenName[i] = offen[i].loadLabel(context.getPackageManager()).toString();
                    break;
                }
            }
            else
            {
                if (resolveInfo.activityInfo.packageName.equals(offen[i].activityInfo.packageName))
                {
                    offen[i] = settingApp;
                    offenName[i] = offen[i].loadLabel(context.getPackageManager()).toString();

                    break;
                }
            }
        }

        for (int j = 0; j < offenName.length; j++)
        {
            if (offenName[j] == null || offen[j] == null)
            {
                continue;
            }
            String s = offen[j].loadLabel(context.getPackageManager()).toString();
            offenName[j] = s;
            Save.putValue(context, "offen" + j, s);

        }
    }

    /**
     * @return
     * @author fsy
     * @date 2023/7/12 10:32
     * @description AppDataHub.getInstance().appRows1st 等每次刷新桌面都要算下
     */
    void initRows()
    {
        //写定的是下面快捷方式写定的是100dp,每一桌面图标的高度也是写定的ll_text_img_view中的
        //20dp + 54dp + 2dp + 30dp
        int lyACHeightDP = EMMApp.mApp.lyACHeightDP ;
        if(lyACHeightDP == 0)
            lyACHeightDP = 275;         //给定一个初始值275DP

        int gvHeight = EMMApp.mApp.viewHeight - 100 - 25;//额外扣25，总感觉这个screenHeight大了
        int gvHeight1st = (int) (gvHeight - lyACHeightDP);

        Log.d("EMMMain", "gvHeight1st "+ gvHeight1st+"|lyACHeightDP "+ lyACHeightDP);

        int eachAppHeight = 20 + 54 + 2 + 30;
        AppDataHub.getInstance().appRows1st = gvHeight1st / eachAppHeight;
        AppDataHub.getInstance().appRows = gvHeight / eachAppHeight;

        //gvHeight1st最小值为eachAppHeight，即lyACHeightDP最大值是gvHeight - eachAppHeight，lyMaxHeight
        //再算出textview的最大值
        int lyMaxHeight = gvHeight - eachAppHeight;
        AppFragment.lyMaxHeight = lyMaxHeight;

        if(appRows1st == 0)
        {
        // 	lyACHeightDP的最大值应当是此  gvHeight1st 应当 >= eachAppHeight，如果小于，那么令 gvHeight1st = 此值，
        //   int lyMaxHeight = gvHeight - eachAppHeight;
        //    AppFragment.lyMaxHeight = lyMaxHeight;
            appRows1st = 1;
        }
      //  EMMApp.mApp.lyACHeightDP = lyMinHeight;

        Log.d("EMMMain", "gvHeight "+ gvHeight+"|" + AppDataHub.getInstance().appRows1st + "|" + AppDataHub.getInstance().appRows);
    }

    public void loadApps()
    {
        initRows();
        loadOffen();
        loadAppsInfo();
        setEveryPage();
    }


    public boolean isSettingOffen()
    {

        for (ResolveInfo one : offen)
        {
            if (one == null)
            {
                continue;
            }
            String s = one.activityInfo.packageName;
            if (s.equals(settingApp.activityInfo.packageName))
            {
                return true;
            }
        }
        return false;
    }


    public void removeSettingOffen()
    {
        for (int i = 0; i < offen.length; i++)
        {
            if (offen[i] != null)
            {
                String s = offen[i].activityInfo.packageName;
                if (s.equals(settingApp.activityInfo.packageName))
                {
                    offen[i] = null;
                    break;
                }
            }
        }


        for (int j = 0; j < offenName.length; j++)
        {
            if (offenName[j] == null || offen[j] == null)
            {
                Save.putValue(context, "offen" + j, "");
                continue;
            }
            String s = offen[j].loadLabel(context.getPackageManager()).toString();
            offenName[j] = s;
            Save.putValue(context, "offen" + j, s);

        }


    }

    private void loadOffen()
    {
        String isFirstUse = Save.getValue(context, "isFirstUse", "y");
        if (isFirstUse.equals("y"))
        {
            for (int i = 0; i < ItemNum; i++)
            {
                Save.putValue(context, "offen" + i, offenName[i]);
            }
            Save.putValue(context, "isFirstUse", "n");
        }
        else
        {
            String nameTmp;
            for (int i = 0; i < ItemNum; i++)
            {
                nameTmp = Save.getValue(context, "offen" + i, "");
                if (!nameTmp.equals(""))
                {
                    offenName[i] = nameTmp;
                }
                else
                {
                    offenName[i] = null;
                }
            }
        }
    }


    private void setEveryPage()
    {
        //todo
        allInfo.clear();

        int onePageMaxItem = appRows1st;

        List<AppInfo> pageInfo = new ArrayList<>();
        //todo
        for (AppInfo oneInfo : appList)
        {
            int i;
            for (i = 0; i < ItemNum; i++)
            {
                //让我理理，取出当前页的一个app信息，和offenName比较，不是这个4个name中的一个，加入到页onePage中
                if (offenName[i] == null)
                {
                    continue;
                }
                String showName = "";
                if(oneInfo.isBaseApp())
                    showName = (String) (oneInfo.getResolveInfo().loadLabel(context.getPackageManager()));
            //    else
            //        showName = oneInfo.getShowName();   //这里可以先不要的

                if (offenName[i].equals(showName))//getPackageManager获取安装或未安装的包信息
                {
                    offen[i] =  oneInfo.getResolveInfo();
                    break;
                }
            }
            if (i == ItemNum)
            {
                pageInfo.add(oneInfo);
                //    Log.w("EMMMain", "ResolveInfo 1111 appRows1st:"+appRows1st+"| size:"+ onePage.size() + "|aapSize:" + appPage.size());
                if (onePageMaxItem == appRows1st && allInfo.size() != 0)// appPage.size() != 0代表不是第一页  onePageMaxItem == 4 &&  != 0
                {
                    onePageMaxItem = appRows;
                }
                if (pageInfo.size() == ItemNum * onePageMaxItem)//第一页是3行
                {
                    allInfo.add(pageInfo);
                    pageInfo = new ArrayList<>();//.clear();
                }
            }
        }


/*
        if (onePage.size() != 0)
        {
            appPage.add(onePage);
        }
*/
        if (pageInfo.size() != 0)
        {
            allInfo.add(pageInfo);
        }
        NetDataHub.get().addLog("EMMMain----AppDataHub---显示APP数:" + appList.size());
    }


    private void loadAppsInfo()
    {
        try{
            //查找启动方式为LAUNCHER并且是行为ACTION_MAIN的APP
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
 /*
            if (allApps == null)
            {
                allApps = new ArrayList<>();
            }
            else
            {
                allApps.clear();
            }
 */
            appList.clear();
            List<ResolveInfo> tmp = context.getPackageManager().queryIntentActivities(mainIntent, 0);

            AppInfo appInfo;
            for (ResolveInfo one : tmp)
            {
                String appName = one.loadLabel(context.getPackageManager()).toString();
                //Log.w("EMMAPP1", appName);
                if (NetDataHub.get().isInWhite(appName)&&!"阳途终端管理".equals(appName))//emm本身不再显示
                {
//                    allApps.add(one);
                    //todo
                    appInfo = new AppInfo();
                    appInfo.setResolveInfo(one);
                    appInfo.setShowName(appName)
                            .setDrawable(one.activityInfo.loadIcon(context.getPackageManager()))
                            .setBaseApp(true)
                            .setClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v)
                                {
                                    try
                                    {
                                        //该应用的包名
                                        String pkg = one.activityInfo.packageName;
                                        //应用的主activity类
                                        String cls = one.activityInfo.name;
                                    //    ToastUtil.shortShow("app:"+appName+"\npackageName:"+pkg+"\ncls:"+cls);

//                                        "com.minimaxhk.cmis"    "com.minimaxhk.activity.WelcomeActivity"

                                        ComponentName componet = new ComponentName(pkg, cls);
                                        Intent intent = new Intent();

                                        //齐鲁医院一个app,有返回我们桌面再进来就会弹出一个登录界面的问题，实际上不用登录，返回就能正常使用，加上这下面两行好了
                                        intent.setAction(Intent.ACTION_MAIN);
                                        intent.addCategory(Intent.CATEGORY_LAUNCHER);
                                        intent.setComponent(componet);
                                        //FLAG_ACTIVITY_RESET_TASK_IF_NEEDED 使用这个标志位可以确保系统不会为你创建一个新的活动实例，而是复用现有的实例，并且将其带到前台
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);//  FLAG_ACTIVITY_SINGLE_TOP   |Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY  FLAG_FROM_BACKGROUND
                                       // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED|Intent.FLAG_ACTIVITY_SINGLE_TOP);//  FLAG_ACTIVITY_SINGLE_TOP   |Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY  FLAG_FROM_BACKGROUND
                                       // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED|Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY);//  FLAG_ACTIVITY_SINGLE_TOP   |Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY  FLAG_FROM_BACKGROUND
                                       // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);//  FLAG_ACTIVITY_SINGLE_TOP   |Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY  FLAG_FROM_BACKGROUND
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                                |Intent.FLAG_ACTIVITY_SINGLE_TOP
                                                |Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
//                                                |Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
//                                                |Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP
                                        );//  FLAG_ACTIVITY_SINGLE_TOP   |Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY  FLAG_FROM_BACKGROUND
                                        context.startActivity(intent);
                                    }catch (Exception e){
                                        ToastUtil.errlog("onClick error:"+ e.getMessage());
                                        ToastUtil.shortShow("应用不存在！");
                                        MainActivity.getInstance().handler.sendEmptyMessageDelayed(1,1000);
                                    }
                                }
                            });
                    appList.add(appInfo);
                }
            }
            ToastUtil.showLog("2023.11.24 app isInWhite个数:" + appList.size());

            appInfo = new AppInfo();
            appInfo.setBaseApp(false)
                    .setShowName("管理员设置")
//                    .setResId(R.mipmap.ico)
                    .setDrawable(context.getResources().getDrawable(R.drawable.ic_manage_settings))
                    .setClickListener(new View.OnClickListener()
                    {
                        @Override
                        public void onClick(View v)
                        {
                            Intent intent = new Intent(context, LoginSetting.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }
                    });
            appList.add(appInfo);

            appInfo = new AppInfo();
            appInfo.setBaseApp(false)
                    .setShowName("更多设置")
                    .setDrawable(context.getResources().getDrawable(R.drawable.ic_manage_settings))
                    .setClickListener(new View.OnClickListener()
                    {
                        @Override
                        public void onClick(View v)
                        {
                            Intent intent = new Intent(context, MoreSettingActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                        }
                    });
            appList.add(appInfo);

            if(NetDataHub.get().isShowWiFiSet()) {
                appInfo = new AppInfo();
                appInfo.setBaseApp(false)
                        .setShowName("wifi设置")
                        .setDrawable(context.getResources().getDrawable(R.drawable.ic_wifi_settings))
                        .setClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(context, WifiSettingsActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                context.startActivity(intent);
                            }
                        });
                appList.add(appInfo);
            }

            //安卓5.0以上的手电筒
            if(NetDataHub.get().isShowFlash()){
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    appInfo = new AppInfo();
                    appInfo.setBaseApp(false)
                            .setShowName("手电筒")
                            .setDrawable(context.getResources().getDrawable(R.mipmap.ic_flash_light))
//                        .setDrawable(context.getResources().getDrawable(R.drawable.ic_brightness))
                            .setClickListener(new View.OnClickListener()
                            {
                                @Override
                                public void onClick(View v)
                                {
                                    FlashlightUtil flashlight = FlashlightUtil.getInstance(context);
                                    flashlight.toggle();

                                }
                            });
                    appList.add(appInfo);
                }
            }

            if(NetDataHub.isShowAppStore)
            {
                appInfo = new AppInfo();
                appInfo.setBaseApp(false)
                        .setShowName("应用商店")
//                        .setResId(R.drawable.ico_02)
                        .setDrawable(context.getResources().getDrawable(R.drawable.ic_app_store))
                        .setClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String serviceAd = Save.getValue(context, "service_ad", "");
                                if (!serviceAd.equals(""))
                                {
                                    Intent intent = new Intent(context, AppStoreActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent);
                                }
                                else
                                {
                                    ToastUtil.showLog("please login first");
                                }
                            }
                        });
                appList.add(appInfo);
            }

            if(BuildConfig.IS_SANDBOX && NetDataHub.isSandBoxOn)
            {
                appInfo = new AppInfo();
                appInfo.setBaseApp(false)
                        .setShowName("安全域")
                        .setDrawable(context.getResources().getDrawable(R.mipmap.ic_launcher))
                        .setClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                try {
                                    Intent intent = new Intent();
                                    intent.setClass(context, Class.forName("com.grampus.hualauncherkai.island.MainActivity"));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent);

                                } catch (ClassNotFoundException e) {
                                    Log.e("SafeDomain", "找不到MainActivity类", e);
                                } catch (Exception e) {
                                    Log.e("SafeDomain", "启动安全域失败", e);
                                }
                            }
                        });
                appList.add(appInfo);
            }

        //    ToastUtil.log("EMMAPP::::shortcutArray before");
            JSONArray shortcutArray = NetDataHub.get().getShortcutArray();
            ToastUtil.log("EMMAPP::::shortcutArray:"+shortcutArray.length() + "显示APP总数:" + appList.size());
            for(int i = 0; i<shortcutArray.length()  ; i++)
            {

                JSONObject jsonObject = shortcutArray.getJSONObject(i);
                String linkName = jsonObject.getString("Name2");
                String linkAddr = jsonObject.getString("Name3");

                //todo
                appInfo = new AppInfo();
                appInfo.setBaseApp(false)
                        .setShowName(linkName)
//                        .setResId(R.drawable.ico_02)
                        .setDrawable(context.getResources().getDrawable(R.drawable.ic_web))
                        .setClickListener(new View.OnClickListener(){
                            @Override
                            public void onClick(View v){
                                ToastUtil.log("finalLinkAddr:" + linkName );
                                //Uri content_url = Uri.parse(finalLinkAddr);
//                                Intent intent = new Intent(Intent.ACTION_VIEW);
//                                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
//                                intent.setData(Uri.parse(linkAddr));

                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(linkAddr));
                                intent.addFlags(Intent.  FLAG_ACTIVITY_NEW_TASK
                                                |Intent.FLAG_ACTIVITY_SINGLE_TOP
                                                |Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                                        );
                                intent.addCategory(Intent.CATEGORY_BROWSABLE);
                                context.startActivity(intent);


                            }
                        });
                appList.add(appInfo);
            //    allApps.add(null);
            }


            /*
            //todo 再增加一下应用商店和管理员设置
            appInfo = new AppInfo();
            appInfo.setBaseApp(false)
                    .setShowName("应用商店")
                    .setData(Uri.parse());
            appList.add(appInfo);
             */


        }catch (Exception e){
            ToastUtil.errlog("loadAppsInfo error:" + e.toString());
            Log.e(TAG,e.toString());
        }

    }

}

