package com.raiji.puzzle;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import java.util.Random;

public class ImageParDefaut {
    public static Bitmap creer() {
        int S = 1024;
        Bitmap bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random r = new Random(7);

        p.setShader(new LinearGradient(0, 0, 0, S,
                new int[]{0xFF1B1055, 0xFFB8447A, 0xFFFFA866},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, S, S, p);
        p.setShader(null);

        p.setColor(0xFFFFFFFF);
        for (int i = 0; i < 70; i++) {
            p.setAlpha(120 + r.nextInt(135));
            c.drawCircle(r.nextInt(S), r.nextInt(450), 1.5f + r.nextFloat() * 2.5f, p);
        }
        p.setAlpha(255);

        p.setShader(new RadialGradient(512, 600, 340, 0xAAFFE0A0, 0x00FFB36B, Shader.TileMode.CLAMP));
        c.drawCircle(512, 600, 340, p);
        p.setShader(null);
        p.setColor(0xFFFFF1C9);
        c.drawCircle(512, 600, 210, p);

        Path m1 = new Path();
        m1.moveTo(0, 760); m1.lineTo(180, 600); m1.lineTo(330, 720); m1.lineTo(520, 540);
        m1.lineTo(700, 700); m1.lineTo(860, 580); m1.lineTo(1024, 740);
        m1.lineTo(1024, 1024); m1.lineTo(0, 1024); m1.close();
        p.setColor(0xFF5B2A86);
        c.drawPath(m1, p);

        Path m2 = new Path();
        m2.moveTo(0, 860); m2.lineTo(150, 760); m2.lineTo(300, 840); m2.lineTo(450, 730);
        m2.lineTo(620, 850); m2.lineTo(800, 750); m2.lineTo(1024, 860);
        m2.lineTo(1024, 1024); m2.lineTo(0, 1024); m2.close();
        p.setColor(0xFF2E1250);
        c.drawPath(m2, p);

        p.setColor(0xFF12082A);
        c.drawRect(0, 900, S, S, p);

        p.setColor(0xFFC1121F);
        c.drawRect(330, 480, 372, 930, p);
        c.drawRect(652, 480, 694, 930, p);
        c.drawRoundRect(new RectF(270, 440, 754, 492), 14, 14, p);
        c.drawRect(318, 545, 706, 575, p);

        for (int i = 0; i < 60; i++) {
            p.setColor(0xFFFFC2D9);
            p.setAlpha(150 + r.nextInt(105));
            c.drawCircle(r.nextInt(S), r.nextInt(960), 5 + r.nextInt(7), p);
        }
        return bmp;
    }
}
