package com.raiji.puzzle;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.util.Random;

public class MainActivity extends Activity {
    static final int FOND1 = Color.parseColor("#071428");
    static final int FOND2 = Color.parseColor("#0D2A54");
    static final int BORD = Color.parseColor("#1F4580");
    static final int VERT = Color.parseColor("#22D3A6");
    static final int BLEU = Color.parseColor("#18B6E0");
    static final int GRIS = Color.parseColor("#9FB3CC");

    SharedPreferences sp;
    Bitmap image;
    int n = 3;
    int[] tuiles;
    int coupsN = 0;
    boolean enCours = false, gagne = false, apercu = false;
    long debut;
    PuzzleView vue;
    TextView tvCoups, tvTemps, tvRecord, tvMessage;
    Button btnTaille;
    Handler h = new Handler(Looper.getMainLooper());
    Random rnd = new Random();

    Runnable tick = new Runnable() {
        public void run() {
            if (enCours) {
                tvTemps.setText(fmt((SystemClock.elapsedRealtime() - debut) / 1000));
                h.postDelayed(this, 500);
            }
        }
    };

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    String fmt(long s) { return String.format("%02d:%02d", s / 60, s % 60); }

    GradientDrawable fond(int c1, int c2, int rayon) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(dp(rayon));
        g.setStroke(dp(1), BORD);
        return g;
    }

    TextView texte(String s, int taille, int couleur, boolean gras) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(taille);
        t.setTextColor(couleur);
        if (gras) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void effet(View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View view, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            }
        });
    }

    Button bouton(String s, boolean plein) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        GradientDrawable g;
        if (plein) {
            g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{VERT, BLEU});
            b.setTextColor(FOND1);
        } else {
            g = new GradientDrawable();
            g.setColor(Color.TRANSPARENT);
            g.setStroke(dp(2), VERT);
            b.setTextColor(VERT);
        }
        g.setCornerRadius(dp(14));
        b.setBackground(g);
        effet(b);
        return b;
    }

    LinearLayout ligne(View a, View b) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        l.setLayoutParams(lp);
        LinearLayout.LayoutParams x = new LinearLayout.LayoutParams(0, dp(50), 1f);
        x.rightMargin = dp(6);
        LinearLayout.LayoutParams y = new LinearLayout.LayoutParams(0, dp(50), 1f);
        y.leftMargin = dp(6);
        l.addView(a, x);
        l.addView(b, y);
        return l;
    }

    LinearLayout stat(String label, TextView valeur) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setBackground(fond(Color.parseColor("#17407A"), Color.parseColor("#0F2748"), 16));
        c.setPadding(dp(8), dp(12), dp(8), dp(12));
        c.addView(texte(label, 11, GRIS, true));
        valeur.setGravity(Gravity.CENTER);
        c.addView(valeur);
        return c;
    }

    boolean resolu() {
        for (int i = 0; i < n * n - 1; i++) if (tuiles[i] != i + 1) return false;
        return tuiles[n * n - 1] == 0;
    }

    void majRecord() {
        int b = sp.getInt("best" + n, 0);
        tvRecord.setText(b == 0 ? "—" : String.valueOf(b));
    }

    void nouvellePartie() {
        tuiles = new int[n * n];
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
        coupsN = 0;
        enCours = false;
        gagne = false;
        h.removeCallbacks(tick);
        tvCoups.setText("0");
        tvTemps.setText("00:00");
        tvMessage.setText("Fais glisser les pièces pour reconstituer l'image.");
        majRecord();
        vue.invalidate();
    }

    void jouer(int r, int c) {
        if (gagne) return;
        int b = 0;
        for (int i = 0; i < n * n; i++) if (tuiles[i] == 0) b = i;
        int br = b / n, bc = b % n;
        if (r == br && c != bc) {
            int step = c > bc ? 1 : -1;
            for (int col = bc; col != c; col += step) tuiles[r * n + col] = tuiles[r * n + col + step];
            tuiles[r * n + c] = 0;
        } else if (c == bc && r != br) {
            int step = r > br ? 1 : -1;
            for (int row = br; row != r; row += step) tuiles[row * n + c] = tuiles[(row + step) * n + c];
            tuiles[r * n + c] = 0;
        } else {
            return;
        }
        coupsN++;
        tvCoups.setText(String.valueOf(coupsN));
        if (!enCours) {
            enCours = true;
            debut = SystemClock.elapsedRealtime();
            h.post(tick);
        }
        if (resolu()) {
            gagne = true;
            enCours = false;
            h.removeCallbacks(tick);
            long s = (SystemClock.elapsedRealtime() - debut) / 1000;
            tvTemps.setText(fmt(s));
            String msg = "Bravo ! " + coupsN + " coups en " + fmt(s) + ".";
            int best = sp.getInt("best" + n, 0);
            if (best == 0 || coupsN < best) {
                sp.edit().putInt("best" + n, coupsN).apply();
                msg += "\nNouveau record !";
                majRecord();
            }
            tvMessage.setText(msg);
        }
        vue.invalidate();
    }

    void chargerImage(Uri uri) {
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            int s = 1;
            while (o.outWidth / s > 1600 || o.outHeight / s > 1600) s *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = s;
            in = getContentResolver().openInputStream(uri);
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            in.close();
            if (b == null) throw new Exception("image illisible");
            int side = Math.min(b.getWidth(), b.getHeight());
            Bitmap sq = Bitmap.createBitmap(b, (b.getWidth() - side) / 2, (b.getHeight() - side) / 2, side, side);
            image = Bitmap.createScaledBitmap(sq, 1024, 1024, true);
            nouvellePartie();
        } catch (Exception e) {
            Toast.makeText(this, "Impossible de charger cette image", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1 && res == RESULT_OK && data != null && data.getData() != null) {
            chargerImage(data.getData());
        }
    }

    class PuzzleView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Paint pVide = new Paint(Paint.ANTI_ALIAS_FLAG);
        Rect src = new Rect();
        RectF dst = new RectF();
        Path clip = new Path();

        PuzzleView(Context ctx) {
            super(ctx);
            pVide.setColor(Color.parseColor("#0A1A33"));
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float rad = dp(8);
            if (apercu || gagne) {
                src.set(0, 0, image.getWidth(), image.getHeight());
                dst.set(0, 0, w, w);
                clip.reset();
                clip.addRoundRect(dst, rad, rad, Path.Direction.CW);
                c.save();
                c.clipPath(clip);
                c.drawBitmap(image, src, dst, p);
                c.restore();
                return;
            }
            float cell = w / n;
            float g = dp(2);
            int bw = image.getWidth() / n;
            for (int i = 0; i < n * n; i++) {
                int v = tuiles[i];
                int r = i / n, col = i % n;
                dst.set(col * cell + g, r * cell + g, (col + 1) * cell - g, (r + 1) * cell - g);
                if (v == 0) {
                    c.drawRoundRect(dst, rad, rad, pVide);
                } else {
                    int sr = (v - 1) / n, sc = (v - 1) % n;
                    src.set(sc * bw, sr * bw, (sc + 1) * bw, (sr + 1) * bw);
                    clip.reset();
                    clip.addRoundRect(dst, rad, rad, Path.Direction.CW);
                    c.save();
                    c.clipPath(clip);
                    c.drawBitmap(image, src, dst, p);
                    c.restore();
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN && !gagne && !apercu) {
                float cell = getWidth() / (float) n;
                int c = (int) (e.getX() / cell), r = (int) (e.getY() / cell);
                if (r >= 0 && r < n && c >= 0 && c < n) jouer(r, c);
            }
            return true;
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(FOND1);
        getWindow().setNavigationBarColor(FOND2);
        sp = getSharedPreferences("puzzle", MODE_PRIVATE);
        image = ImageParDefaut.creer();

        ScrollView sv = new ScrollView(this);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{FOND1, FOND2}));
        sv.setFillViewport(true);
        LinearLayout racine = new LinearLayout(this);
        racine.setOrientation(LinearLayout.VERTICAL);
        racine.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(racine);

        LinearLayout haut = new LinearLayout(this);
        haut.setOrientation(LinearLayout.HORIZONTAL);
        haut.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        haut.addView(logo, new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout titres = new LinearLayout(this);
        titres.setOrientation(LinearLayout.VERTICAL);
        titres.setPadding(dp(14), 0, 0, 0);
        TextView nomApp = texte("RAIJI PUZZLE", 22, Color.WHITE, true);
        nomApp.setLetterSpacing(0.08f);
        titres.addView(nomApp);
        titres.addView(texte("Reconstitue l'image", 14, GRIS, false));
        haut.addView(titres);
        racine.addView(haut);

        tvCoups = texte("0", 20, Color.WHITE, true);
        tvTemps = texte("00:00", 20, Color.WHITE, true);
        tvRecord = texte("—", 20, VERT, true);
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ls = new LinearLayout.LayoutParams(-1, -2);
        ls.topMargin = dp(20);
        stats.setLayoutParams(ls);
        String[] noms = {"COUPS", "TEMPS", "RECORD"};
        TextView[] vals = {tvCoups, tvTemps, tvRecord};
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = dp(4);
            lp.rightMargin = dp(4);
            stats.addView(stat(noms[i], vals[i]), lp);
        }
        racine.addView(stats);

        LinearLayout carte = new LinearLayout(this);
        carte.setOrientation(LinearLayout.VERTICAL);
        carte.setBackground(fond(Color.parseColor("#102B52"), Color.parseColor("#0C2142"), 22));
        carte.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams lc = new LinearLayout.LayoutParams(-1, -2);
        lc.topMargin = dp(16);
        carte.setLayoutParams(lc);
        vue = new PuzzleView(this);
        int s = getResources().getDisplayMetrics().widthPixels - dp(40) - dp(24);
        carte.addView(vue, new LinearLayout.LayoutParams(s, s));
        racine.addView(carte);

        tvMessage = texte("", 15, Color.WHITE, true);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, dp(14), 0, 0);
        racine.addView(tvMessage);

        Button bNouvelle = bouton("Nouvelle partie", true);
        Button bImage = bouton("Mon image", false);
        racine.addView(ligne(bNouvelle, bImage));
        btnTaille = bouton("Grille 3×3", false);
        Button bApercu = bouton("Aperçu", false);
        racine.addView(ligne(btnTaille, bApercu));

        TextView pied = texte("Raiji Puzzle · v1.0 · par Raiji", 12, Color.parseColor("#5F7A9C"), false);
        pied.setGravity(Gravity.CENTER);
        pied.setPadding(0, dp(22), 0, 0);
        racine.addView(pied);

        setContentView(sv);

        bNouvelle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { nouvellePartie(); }
        });
        bImage.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.setType("image/*");
                startActivityForResult(Intent.createChooser(i, "Choisir une image"), 1);
            }
        });
        btnTaille.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                n = (n == 5) ? 3 : n + 1;
                btnTaille.setText("Grille " + n + "×" + n);
                nouvellePartie();
            }
        });
        bApercu.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    apercu = true;
                    vue.invalidate();
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    apercu = false;
                    vue.invalidate();
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return true;
            }
        });

        nouvellePartie();
    }
}
