package com.grampus.hualauncherkai.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.R;

/**
 * @author fsy
 * @date 2024/3/26 15:46
 * @description
 */
public class CustomFieldAdapter extends ArrayAdapter<String> {
    /*
    public CustomFieldAdapter(@NonNull Context context, int resource) {
        super(context, resource);
    }
    */

    private final Context context;
    private final String[] values;

    public CustomFieldAdapter(Context context, String[] values) {
        super(context, R.layout.item_select, values);
        this.context = context;
        this.values = values;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.item_select, parent, false);

        TextView textView = (TextView) rowView.findViewById(R.id.textCustomView);
        textView.setText(values[position]);
        if (EMMApp.mApp.textColor != -1) {
            textView.setTextColor(EMMApp.mApp.textColor);
        }
        return rowView;
    }
}
