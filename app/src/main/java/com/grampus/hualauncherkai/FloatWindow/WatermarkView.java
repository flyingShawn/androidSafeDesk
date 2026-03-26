package com.grampus.hualauncherkai.FloatWindow;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;

import com.grampus.hualauncherkai.Data.WaterMarkData;
import com.grampus.hualauncherkai.EMMApp;
import com.grampus.hualauncherkai.util.ToastUtil;

/**
 * @author fsy
 * @date 2026/3/2 13:36
 * @description
 */
public class WatermarkView extends View {

    private Paint paint;
    private float rotate = -45f;
    private float blockWidth;
    private float blockHeight;

    WaterMarkData data = WaterMarkData.instance();

    public WatermarkView(Context context) {
        super(context);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        canvas.rotate(rotate, width / 2f, height / 2f);




    //    float blockHeight = textHeight * lines.length;

/*
        paint.setFakeBoldText(true);
//        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSkewX(-0.25f);
//        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        paint.setUnderlineText(true);
*/

        paint.setColor(data.finalColor);
        paint.setTextSize(sp2px(data.textSize));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, data.typeStyle));
        paint.setUnderlineText(data.underline);

        calculateTextBlock();
        float textHeight = paint.getFontSpacing();
        float diagonal = (float) Math.sqrt(width * width + height * height);
        float stepX = blockWidth * 1.2f + 300;// 横向间隔  600   900
        float stepY = blockHeight * 1.2f + 180;// 纵向间隔  400   700
        ToastUtil.showLog("stepX:"+stepX+"  stepY:"+stepY);

        String[] lines = data.getWatermarkText().split("\n");
        for (float x = -diagonal; x < diagonal; x += stepX) {
            for (float y = -diagonal; y < diagonal; y += stepY) {

                float startY = y;
                for (int i = 0; i < lines.length; i++) {
                    canvas.drawText(lines[i], x, startY + i * textHeight, paint);
                }
            }
        }
    }


    private void calculateTextBlock() {

        String[] lines = data.getWatermarkText().split("\n");

        float maxWidth = 0f;
        float totalHeight = 0f;

        Paint.FontMetrics fm = paint.getFontMetrics();
        float lineHeight = fm.bottom - fm.top;

        for (String line : lines) {
            float w = paint.measureText(line);
            if (w > maxWidth) {
                maxWidth = w;
            }
            totalHeight += lineHeight;
        }

        blockWidth = maxWidth;
        blockHeight = totalHeight;
    }



    private float sp2px(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}