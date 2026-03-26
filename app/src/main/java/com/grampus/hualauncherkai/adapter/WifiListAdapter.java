package com.grampus.hualauncherkai.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.grampus.hualauncherkai.R;

/**
 * @author fsy
 * @date 2024/9/27 16:53
 * @description
 */
public class WifiListAdapter extends ArrayAdapter<String> {

    private final int maxConnections;
    private final Context context;
    private final String[] wifiList;
    private String[] wifiSignal;

    public WifiListAdapter(Context context,int resource, String[] wifiList, int maxConnections)
    {
        super(context, resource, wifiList);
        this.context = context;
        this.wifiList = wifiList;
        this.maxConnections = maxConnections;
    }

    private void getWifiSignal(String[] wifiList) {
    }
    @NonNull
    @Override
    public View getView(int position, @Nullable @org.jetbrains.annotations.Nullable View convertView, @NonNull ViewGroup parent) {

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.item_wifi, parent, false);

        TextView textView = (TextView) rowView.findViewById(R.id.tv_wifi_name);
        textView.setText(wifiList[position]);

//        ImageView wifi_icon = (ImageView)rowView.findViewById(R.id.ic_wifi_icon);
//        wifi_icon.setImageDrawable( context.getResources().getDrawable(R.drawable.ic_wifi_signal_3) );

        if (position < maxConnections) {
  //          ToastUtil.log("position "+position + "|maxConnections=" + maxConnections);
            // 设置可点击的颜色
            textView.setTextColor(context.getResources().getColor(R.color.clickable_color));
            textView.setEnabled(true);
        } else {
            // 设置不可点击的颜色
            textView.setTextColor(context.getResources().getColor(R.color.not_clickable_color));
            textView.setEnabled(false);
        }

        return rowView;

  //      return super.getView(position, convertView, parent);
    }
}
