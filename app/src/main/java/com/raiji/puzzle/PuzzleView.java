package com.raiji.puzzle;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import java.util.Arrays;
import java.util.Random;

public class PuzzleView extends View {
    public interface Ecouteur {
        void coup(int total);
        void victoire(int total);
    }

    Ecouteur ecouteur;
    Bitmap image;
    int n = 4;
    int[] tuiles;
    float[] dx, dy;
    float anim = 0f;
    boolean apercu = false, gagne = false;
    int coups = 0;
    long t0;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    Paint pVide = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint pBord = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint pc = new Paint(Paint.ANTI_ALIAS_FLAG);
    Rect src = new Rect();
    RectF dst = new RectF();
    Path clip = new Path();
    Random rnd = new Random();
    float[] cx = new float[70], cy = new float[70], cvx = new float[70], cvy = new float[70], cr = new float[70];
    int[] cc = new int[70];
    static final int[] COULEURS = {0xFFFFC83D, 0xFF9B6CFF, 0xFF3DDC97, 0xFFFF5C8A, 0xFF4CC9F0, 0xFFFFFFFF};

    public PuzzleView(Context ctx) {
        super(ctx);
        pVide.setColor(0xFF140A3C);
        pBord.setStyle(Paint.Style.STROKE);
        pBord.setStrokeWidth(Ui.dp(2));
        pBord.setColor(0xCCFFC83D);
    }

    public void setEcouteur(Ecouteur e) { ecouteur = e; }

    public void apercu(boolean b) {
        apercu = b;
        invalidate();
    }

    boolean resolu() {
        for (int i = 0; i < n * n - 1; i++) if (tuiles[i] != i + 1) return false;
        return tuiles[n * n - 1] == 0;
    }

    public void demarrer(Bitmap img, int taille) {
        image = img;
        n = taille;
        tuiles = new int[n * n];
        dx = new float[n * n];
        dy = new float[n * n];
        for (int i = 0; i < n * n - 1; i++) tuiles[i] = i + 1;
        tuiles[n * n - 1] = 0;
        int blanc = n * n - 1, prec = -1;
        do {
            for (int k = 0; k < n * 60; k++) {
                int r = blanc / n, c = blanc % n;
                int[] v = new int[4];
                int nb = 0;
                if (r > 0) v[nb++] = blanc - n;
                if (r < n - 1) v[nb++] = blanc + n;
                if (c > 0) v[nb++] = blanc - 1;
                if (c < n - 1) v[nb++] = blanc + 1;
                int choix;
                do { choix = v[rnd.nextInt(nb)]; } while (choix == prec && nb > 1);
                tuiles[blanc] = tuiles[choix];
                tuiles[choix] = 0;
                prec = blanc;
                blanc = choix;
            }
        } while (resolu());
        coups = 0;
        gagne = false;
        anim = 0f;
        invalidate();
    }

    void lancerFete() {
        float w = getWidth();
        t0 = SystemClock.elapsedRealtime();
        for (int i = 0; i < cx.length; i++) {
            cx[i] = rnd.nextFloat() * w;
            cy[i] = -rnd.nextFloat() * w * 0.4f;
            cvx[i] = (rnd.nextFloat() - 0.5f) * 120f;
            cvy[i] = 40f + rnd.nextFloat() * 100f;
            cr[i] = (rnd.nextFloat() - 0.5f) * 500f;
            cc[i] = COULEURS[rnd.nextInt(COULEURS.length)];
        }
    }

    void jouer(int r, int c) {
        int b = 0;
        for (int i = 0; i < n * n; i++) if (tuiles[i] == 0) b = i;
        int br = b / n, bc = b % n;
        Arrays.fill(dx, 0f);
        Arrays.fill(dy, 0f);
        if (r == br && c != bc) {
            int step = c > bc ? 1 : -1;
            for (int col = bc; col != c; col += step) {
                tuiles[r * n + col] = tuiles[r * n + col + step];
                dx[r * n + col] = step;
            }
            tuiles[r * n + c] = 0;
        } else if (c == bc && r != br) {
            int step = r > br ? 1 : -1;
            for (int row = br; row != r; row += step) {
                tuiles[row * n + c] = tuiles[(row + step) * n + c];
                dy[row * n + c] = step;
            }
            tuiles[r * n + c] = 0;
        } else {
            return;
        }
        coups++;
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        ValueAnimator a = ValueAnimator.ofFloat(1f, 0f);
        a.setDuration(130);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(va -> {
            anim = (Float) va.getAnimatedValue();
            invalidate();
        });
        a.start();
        if (ecouteur != null) ecouteur.coup(coups);
        if (resolu()) {
            gagne = true;
            lancerFete();
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            if (ecouteur != null) ecouteur.victoire(coups);
        }
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN && !gagne && !apercu && tuiles != null) {
            float cell = getWidth() / (float) n;
            int c = (int) (e.getX() / cell), r = (int) (e.getY() / cell);
            if (r >= 0 && r < n && c >= 0 && c < n) jouer(r, c);
        }
        return true;
    }

    void confetti(Canvas c) {
        float tt = (SystemClock.elapsedRealtime() - t0) / 1000f;
        if (tt > 3.2f) return;
        float d = Ui.dp(1);
        for (int i = 0; i < cx.length; i++) {
            float x = cx[i] + cvx[i] * tt * d;
            float y = cy[i] + (cvy[i] * tt + 60f * tt * tt) * d;
            pc.setColor(cc[i]);
            c.save();
            c.rotate(tt * cr[i], x, y);
            c.drawRect(x, y, x + Ui.dp(7), y + Ui.dp(11), pc);
            c.restore();
        }
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (image == null || tuiles == null) return;
        float w = getWidth();
        float rad = Ui.dp(10);
        if (apercu || gagne) {
            src.set(0, 0, image.getWidth(), image.getHeight());
            dst.set(0, 0, w, w);
            clip.reset();
            clip.addRoundRect(dst, rad, rad, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            c.drawBitmap(image, src, dst, p);
            c.restore();
            if (gagne) confetti(c);
            return;
        }
        float cell = w / n;
        float g = Ui.dp(2);
        int bw = image.getWidth() / n;
        for (int i = 0; i < n * n; i++) {
            if (tuiles[i] == 0) {
                int r = i / n, col = i % n;
                dst.set(col * cell + g, r * cell + g, (col + 1) * cell - g, (r + 1) * cell - g);
                c.drawRoundRect(dst, rad, rad, pVide);
            }
        }
        for (int i = 0; i < n * n; i++) {
            int v = tuiles[i];
            if (v == 0) continue;
            int r = i / n, col = i % n;
            float x = (col + dx[i] * anim) * cell;
            float y = (r + dy[i] * anim) * cell;
            dst.set(x + g, y + g, x + cell - g, y + cell - g);
            int sr = (v - 1) / n, sc = (v - 1) % n;
            src.set(sc * bw, sr * bw, (sc + 1) * bw, (sr + 1) * bw);
            clip.reset();
            clip.addRoundRect(dst, rad, rad, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            c.drawBitmap(image, src, dst, p);
            c.restore();
            if (v == i + 1) c.drawRoundRect(dst, rad, rad, pBord);
        }
    }
}
