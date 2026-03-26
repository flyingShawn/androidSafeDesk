package com.grampus.hualauncherkai.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.grampus.hualauncherkai.Data.AppDataHub;
import com.grampus.hualauncherkai.Data.AppInfo;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;
import com.grampus.hualauncherkai.Tools.Tell;
import com.grampus.hualauncherkai.UI.AppSetting;
import com.grampus.hualauncherkai.util.ToastUtil;

import java.util.List;

/**
 * Created by Grampus on 2017/4/18.
 */

public class GridViewAdpter extends BaseAdapter
{
    private MyViewHolder myViewHolder;

    List<AppInfo> appInfoList;
    Context context;
    int shorcutIndex = 0;

    public GridViewAdpter(Context context, List<AppInfo> appInfoList)
    {
        try {
            this.context = context;
            this.appInfoList = appInfoList;
        }
        catch(Exception e){
            ToastUtil.errlog("GridViewAdpter init error："+ e);
        }
    }

    public GridViewAdpter()
    {
    }

    @Override
    public int getCount()
    {
        if(appInfoList == null)
            return 0;

        return appInfoList.size();
    }

    @Override
    public Object getItem(int i)
    {
        return appInfoList.get(i);
    }

    @Override
    public long getItemId(int i)
    {
        return i;
    }

    @Override
    public View getView(final int i, View convertView, ViewGroup viewGroup) {
        final AppInfo appInfo= appInfoList.get(i);

        //Log.e("EMMMain","getView----i:"+i+"  convertView:" + convertView + "  viewGroup: "+viewGroup);//这是好像是每一个显示的APP都会走到这个，只是显示一页的数据。
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.text_img_view, null);
            if(EMMApp.androidTvFocus)
            {
                convertView.setFocusable(true);  //7.5   10：49    待测
                convertView.setFocusableInTouchMode(true);
            }

            myViewHolder = new MyViewHolder(convertView);
            if (EMMApp.mApp.textColor != -1) {
                myViewHolder.text.setTextColor(EMMApp.mApp.textColor);
            }
            convertView.setTag(myViewHolder);
        } else {
            myViewHolder = (MyViewHolder) convertView.getTag();
        }
 /*
        myViewHolder.layout.setFocusable(true);
        myViewHolder.layout.setClickable(true);
        myViewHolder.layout.setFocusableInTouchMode(true);
//*/
        myViewHolder.text.setText(appInfo.getShowName());
        //myViewHolder.icon.setImageResource(appInfo.getResId());
        myViewHolder.icon.setImageDrawable(appInfo.getDrawable());
        myViewHolder.layout.setOnClickListener(appInfo.getClickListener());

        //这个会在手指点上去时触发两次
        myViewHolder.layout.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
 //               ToastUtil.shortShow("setOnTouchListener" );
                return false;
            }
        });

        //*

        myViewHolder.layout.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
        //        ToastUtil.shortShow("Focus change!|" + hasFocus+"|"+v.getAccessibilityClassName());
           //     MyViewHolder nowView =  new MyViewHolder(v);
                if (hasFocus) {
                    v.setBackgroundColor(Color.argb(75, 75, 75, 75));//透明度75%
         //           nowView.text.setTextColor(Color.rgb(255, 0, 0));
         //           nowView.text.setTextSize(16);
                }else {
                    v.setBackgroundColor(Color.TRANSPARENT);
         //           nowView.text.setTextColor(EMMApp.mApp.textColor);
         //           nowView.text.setTextSize(14);
                }
            }
        });
        //*/

        if (appInfo.isBaseApp()) {

            final ResolveInfo info = appInfo.getResolveInfo();
            try{
                if(info == null)
                    return convertView;
                //String text = info.loadLabel(context.getPackageManager()).toString();
               // ToastUtil.log("EMMAPP|text:" + text +"|i="+i);
                myViewHolder.layout.setOnLongClickListener(setLongClickListener(info));
            } catch (Exception e)
            {
                ToastUtil.errlog("GridViewAdpter getView error:" + e);
                // Log.e("EMMMain","getview -- icon:"+info.icon+"|error:"+e.getMessage());
                myViewHolder.text.setText("");
                myViewHolder.icon.setImageDrawable(null);
            }

        }
        else
        {
        }
        return convertView;
    }


    View.OnLongClickListener setLongClickListener(ResolveInfo resolveInfo){

        View.OnLongClickListener longClickListener = new View.OnLongClickListener()
        {
            @Override
            public boolean onLongClick(View v)
            {
                Tell.log("长按了");
                AppDataHub.getInstance().addSettingApp(resolveInfo);
                Intent intent = new Intent(context, AppSetting.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return true;
            }
        };
        return longClickListener;
    }


    private class MyViewHolder
    {
        private ImageView icon;
        private TextView text;
        private LinearLayout layout;

        MyViewHolder(View view)
        {
            icon = view.findViewById(R.id.image);
            text = view.findViewById(R.id.text);
            layout = view.findViewById(R.id.ll_text_img_view);
        }
    }
}
