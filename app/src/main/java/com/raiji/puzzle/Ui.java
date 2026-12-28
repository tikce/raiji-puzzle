package com.raiji.puzzle;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Ui {
    static Context ctx;
    static int FOND1, FOND2, CARTE1, CARTE2, BORD, OR, OR2, VIOLET, GRIS, BLANC, TXTOR, TXTBTN;
    static boolean nuit = true;

    static int col(String s) { return Color.parseColor(s); }

    static void init(Context c, boolean n) {
        ctx = c;
        nuit = n;
        OR = col("#FFC83D");
        OR2 = col("#FF9F1C");
        VIOLET = col("#9B6CFF");
        TXTBTN = col("#1A0B4B");
        if (n) {
            FOND1 = col("#0E0630");
            FOND2 = col("#26116B");
            CARTE1 = col("#2E1A7A");
            CARTE2 = col("#1A0B4B");
            BORD = col("#5A3FC4");
            GRIS = col("#B9AEE6");
            BLANC = Color.WHITE;
            TXTOR = OR;
        } else {
            FOND1 = col("#F6F2FF");
            FOND2 = col("#DCD2FF");
            CARTE1 = col("#FFFFFF");
            CARTE2 = col("#EFE9FF");
            BORD = col("#C4B5F5");
            GRIS = col("#5E4F99");
            BLANC = col("#1A0B4B");
            TXTOR = col("#B35F00");
        }
    }

    static int dp(int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable carte(int c1, int c2, int rayon) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(dp(rayon));
        g.setStroke(dp(1), BORD);
        return g;
    }

    static GradientDrawable fondOr(int rayon) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{OR, OR2});
        g.setCornerRadius(dp(rayon));
        return g;
    }

    static GradientDrawable contour(int rayon) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.TRANSPARENT);
        g.setStroke(dp(2), VIOLET);
        g.setCornerRadius(dp(rayon));
        return g;
    }

    static TextView texte(String s, int taille, int couleur, boolean gras) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(taille);
        t.setTextColor(couleur);
        if (gras) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    static void effet(View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View view, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            }
        });
    }

    static Button bouton(String s, boolean plein) {
        Button b = new Button(ctx);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(null, Typeface.BOLD);
        if (plein) {
            b.setBackground(fondOr(16));
            b.setTextColor(TXTBTN);
        } else {
            b.setBackground(contour(16));
            b.setTextColor(TXTOR);
        }
        effet(b);
        return b;
    }

    static LinearLayout ligne(View a, View b) {
        LinearLayout l = new LinearLayout(ctx);
        l.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        l.setLayoutParams(lp);
        LinearLayout.LayoutParams x = new LinearLayout.LayoutParams(0, dp(52), 1f);
        x.rightMargin = dp(6);
        LinearLayout.LayoutParams y = new LinearLayout.LayoutParams(0, dp(52), 1f);
        y.leftMargin = dp(6);
        l.addView(a, x);
        l.addView(b, y);
        return l;
    }
}
