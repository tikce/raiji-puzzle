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

public class Scenes {
    static final int S = 1024;

    public static Bitmap creer(int i) {
        Bitmap b = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        switch (i) {
            case 0: torii(c); break;
            case 1: ville(c); break;
            case 2: vague(c); break;
            case 3: montagne(c); break;
            default: espace(c); break;
        }
        return b;
    }

    static Paint paint(int couleur) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(couleur);
        return p;
    }

    static void ciel(Canvas c, int a, int b, int d) {
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, 0, 0, S, new int[]{a, b, d},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, S, S, p);
    }

    static void etoiles(Canvas c, Random r, int nb, int hauteur) {
        Paint p = paint(0xFFFFFFFF);
        for (int i = 0; i < nb; i++) {
            p.setAlpha(110 + r.nextInt(145));
            c.drawCircle(r.nextInt(S), r.nextInt(hauteur), 1.5f + r.nextFloat() * 2.5f, p);
        }
    }

    static void lueur(Canvas c, float x, float y, float rayon, int couleur) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(x, y, rayon, couleur, couleur & 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, rayon, p);
    }

    static void torii(Canvas c) {
        Random r = new Random(7);
        ciel(c, 0xFF1B1055, 0xFFB8447A, 0xFFFFA866);
        etoiles(c, r, 70, 450);
        lueur(c, 512, 600, 340, 0xAAFFE0A0);
        Paint p = paint(0xFFFFF1C9);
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
    }

    static void ville(Canvas c) {
        Random r = new Random(11);
        ciel(c, 0xFF0B0B2B, 0xFF3A0CA3, 0xFFF72585);
        etoiles(c, r, 60, 420);
        lueur(c, 720, 300, 260, 0x88FFD6F0);
        c.drawCircle(720, 300, 120, paint(0xFFFFF0FA));
        immeubles(c, r, 0xFF241059, 380, 640, false);
        immeubles(c, r, 0xFF0A0A1F, 240, 520, true);
    }

    static void immeubles(Canvas c, Random r, int couleur, int hMin, int hMax, boolean fenetres) {
        Paint p = paint(couleur);
        int[] lum = {0xFFFFE066, 0xFF4CC9F0, 0xFFFF70A6};
        int x = -20;
        while (x < S) {
            int w = 70 + r.nextInt(70);
            int h = hMin + r.nextInt(hMax - hMin);
            p.setColor(couleur);
            c.drawRect(x, S - h, x + w, S, p);
            if (fenetres) {
                for (int wy = S - h + 22; wy < S - 30; wy += 34) {
                    for (int wx = x + 12; wx < x + w - 14; wx += 26) {
                        if (r.nextInt(100) < 45) {
                            p.setColor(lum[r.nextInt(lum.length)]);
                            c.drawRect(wx, wy, wx + 12, wy + 18, p);
                        }
                    }
                }
            }
            x += w + 4;
        }
    }

    static void vague(Canvas c) {
        Random r = new Random(5);
        ciel(c, 0xFFFDE2B3, 0xFFF6B98B, 0xFFEF8F6B);
        c.drawCircle(740, 330, 150, paint(0xFFE63946));
        int[] cols = {0xFFA8DADC, 0xFF457B9D, 0xFF1D3557, 0xFF0B1F3A};
        Paint p = paint(0xFFFFFFFF);
        for (int k = 0; k < 4; k++) {
            float base = 520 + k * 120;
            float amp = 36 + k * 16;
            float freq = 0.011f + k * 0.004f;
            Path path = new Path();
            path.moveTo(0, S);
            for (int x = 0; x <= S; x += 8) {
                path.lineTo(x, base + amp * (float) Math.sin(x * freq + k * 1.7f));
            }
            path.lineTo(S, S);
            path.close();
            p.setColor(cols[k]);
            c.drawPath(path, p);
            if (k < 3) {
                p.setColor(0xFFFFFFFF);
                for (int i = 0; i < 26; i++) {
                    int px = r.nextInt(S);
                    float py = base + amp * (float) Math.sin(px * freq + k * 1.7f);
                    c.drawCircle(px, py, 3 + r.nextInt(5), p);
                }
            }
        }
    }

    static void montagne(Canvas c) {
        Random r = new Random(3);
        ciel(c, 0xFFA1C4FD, 0xFFFBD3E9, 0xFFFFF1F0);
        Paint p = paint(0xCCFFFFFF);
        for (int i = 0; i < 5; i++) {
            float x = 100 + r.nextInt(800);
            float y = 120 + r.nextInt(300);
            c.drawOval(new RectF(x - 90, y - 24, x + 90, y + 24), p);
        }
        Path m = new Path();
        m.moveTo(512, 250); m.lineTo(960, 780); m.lineTo(64, 780); m.close();
        p.setColor(0xFF3D5A80);
        c.drawPath(m, p);
        Path neige = new Path();
        neige.moveTo(512, 250); neige.lineTo(612, 372); neige.lineTo(562, 350);
        neige.lineTo(512, 400); neige.lineTo(462, 352); neige.lineTo(414, 374); neige.close();
        p.setColor(0xFFFFFFFF);
        c.drawPath(neige, p);
        p.setColor(0xFF98C1D9);
        c.drawRect(0, 780, S, S, p);

        Paint t = paint(0xFF4A2C2A);
        t.setStyle(Paint.Style.STROKE);
        t.setStrokeWidth(18);
        t.setStrokeCap(Paint.Cap.ROUND);
        Path b1 = new Path();
        b1.moveTo(-20, 110); b1.quadTo(200, 230, 420, 120);
        c.drawPath(b1, t);
        Path b2 = new Path();
        b2.moveTo(1044, 40); b2.quadTo(820, 190, 600, 110);
        c.drawPath(b2, t);

        int[] rose = {0xFFFFB7C5, 0xFFFF9EB5, 0xFFFFD6E0, 0xFFFFC2D4};
        for (int i = 0; i < 160; i++) {
            boolean gauche = r.nextBoolean();
            float x = gauche ? r.nextInt(440) : 580 + r.nextInt(444);
            float y = gauche ? 60 + r.nextInt(220) : 20 + r.nextInt(200);
            p.setColor(rose[r.nextInt(rose.length)]);
            c.drawCircle(x, y, 10 + r.nextInt(14), p);
        }
        p.setColor(0xFFFFC2D4);
        for (int i = 0; i < 50; i++) {
            c.drawCircle(r.nextInt(S), 250 + r.nextInt(700), 4 + r.nextInt(5), p);
        }
    }

    static void espace(Canvas c) {
        Random r = new Random(9);
        ciel(c, 0xFF02010A, 0xFF1B0B3B, 0xFF5C2A9D);
        etoiles(c, r, 220, S);
        for (int i = 0; i < 8; i++) {
            lueur(c, r.nextInt(S), r.nextInt(600), 30 + r.nextInt(25), 0x88FFFFFF);
        }
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(320, 580, 330,
                new int[]{0xFFFFC48A, 0xFFB5179E, 0xFF3A0CA3},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(380, 640, 230, p);

        Paint anneau = paint(0xAAFFE6A7);
        anneau.setStyle(Paint.Style.STROKE);
        anneau.setStrokeWidth(18);
        c.save();
        c.rotate(-20, 380, 640);
        c.drawOval(new RectF(0, 570, 760, 710), anneau);
        c.restore();

        c.drawCircle(800, 240, 80, paint(0xFFE0E1DD));
        c.drawCircle(835, 225, 72, paint(0xFF1B0B3B));

        Paint e = paint(0xFFFFFFFF);
        e.setStrokeWidth(5);
        e.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 3; i++) {
            float x = 200 + i * 260;
            float y = 120 + i * 70;
            c.drawLine(x, y, x - 120, y + 50, e);
        }
    }
}
