package com.raiji.puzzle;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    SharedPreferences sp;
    Bitmap image;
    int n = 4;
    boolean enJeu = false, chrono = false;
    long debut;
    ScrollView accueil, jeu;
    PuzzleView vue;
    TextView tvCoups, tvTemps, tvRecord, tvMessage, tvNiveau, tvScore;
    TextView[] puces = new TextView[3];
    Handler h = new Handler(Looper.getMainLooper());

    Runnable tick = new Runnable() {
        public void run() {
            if (chrono) {
                tvTemps.setText(fmt((SystemClock.elapsedRealtime() - debut) / 1000));
                h.postDelayed(this, 500);
            }
        }
    };

    String fmt(long s) { return String.format("%02d:%02d", s / 60, s % 60); }

    ScrollView fondEcran() {
        ScrollView sv = new ScrollView(this);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{Ui.FOND1, Ui.FOND2}));
        sv.setFillViewport(true);
        return sv;
    }

    LinearLayout colonne() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(20), Ui.dp(28), Ui.dp(20), Ui.dp(24));
        return l;
    }

    LinearLayout carteVue() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.carte(Ui.CARTE1, Ui.CARTE2, 22));
        c.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(16);
        c.setLayoutParams(lp);
        return c;
    }

    TextView puce(String s) {
        TextView t = Ui.texte(s, 15, Ui.BLANC, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(6), Ui.dp(14), Ui.dp(6), Ui.dp(14));
        Ui.effet(t);
        return t;
    }

    void majPuces() {
        for (int i = 0; i < 3; i++) {
            boolean sel = (i + 3 == n);
            puces[i].setBackground(sel ? Ui.fondOr(14) : Ui.contour(14));
            puces[i].setTextColor(sel ? Ui.FOND1 : Ui.OR);
        }
    }

    void majScore() {
        int b = sp.getInt("best" + n, 0);
        tvScore.setText(b == 0 ? "Pas encore de record en " + n + "×" + n
                : "Ton record en " + n + "×" + n + " : " + b + " coups");
    }

    LinearLayout stat(String label, TextView valeur) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setBackground(Ui.carte(Ui.CARTE1, Ui.CARTE2, 16));
        c.setPadding(Ui.dp(8), Ui.dp(12), Ui.dp(8), Ui.dp(12));
        c.addView(Ui.texte(label, 11, Ui.GRIS, true));
        valeur.setGravity(Gravity.CENTER);
        c.addView(valeur);
        return c;
    }

    ScrollView construireAccueil() {
        ScrollView sv = fondEcran();
        LinearLayout r = colonne();
        r.setGravity(Gravity.CENTER_HORIZONTAL);
        sv.addView(r);

        final ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        r.addView(logo, new LinearLayout.LayoutParams(Ui.dp(240), Ui.dp(240)));
        ValueAnimator pulse = ValueAnimator.ofFloat(1f, 1.05f);
        pulse.setDuration(1400);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.addUpdateListener(va -> {
            float f = (Float) va.getAnimatedValue();
            logo.setScaleX(f);
            logo.setScaleY(f);
        });
        pulse.start();

        TextView tag = Ui.texte("Reconstitue l'image, bats ton record", 15, Ui.GRIS, false);
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(0, Ui.dp(8), 0, 0);
        r.addView(tag);

        LinearLayout c = carteVue();
        c.addView(Ui.texte("DIFFICULTÉ", 12, Ui.GRIS, true));
        LinearLayout rangee = new LinearLayout(this);
        rangee.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lr = new LinearLayout.LayoutParams(-1, -2);
        lr.topMargin = Ui.dp(10);
        rangee.setLayoutParams(lr);
        String[] noms = {"3×3\nFacile", "4×4\nMoyen", "5×5\nExpert"};
        for (int i = 0; i < 3; i++) {
            final int k = i + 3;
            puces[i] = puce(noms[i]);
            puces[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    n = k;
                    sp.edit().putInt("n", n).apply();
                    majPuces();
                    majScore();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = Ui.dp(4);
            lp.rightMargin = Ui.dp(4);
            rangee.addView(puces[i], lp);
        }
        c.addView(rangee);
        tvScore = Ui.texte("", 14, Ui.GRIS, false);
        tvScore.setGravity(Gravity.CENTER);
        tvScore.setPadding(0, Ui.dp(12), 0, 0);
        c.addView(tvScore);
        r.addView(c);

        Button bJouer = Ui.bouton("Jouer", true);
        Button bImage = Ui.bouton("Choisir mon image", false);
        LinearLayout.LayoutParams lj = new LinearLayout.LayoutParams(-1, Ui.dp(58));
        lj.topMargin = Ui.dp(20);
        r.addView(bJouer, lj);
        LinearLayout.LayoutParams li = new LinearLayout.LayoutParams(-1, Ui.dp(52));
        li.topMargin = Ui.dp(12);
        r.addView(bImage, li);

        TextView pied = Ui.texte("Raiji Puzzle · v2.0 · par Raiji", 12, Ui.GRIS, false);
        pied.setGravity(Gravity.CENTER);
        pied.setPadding(0, Ui.dp(24), 0, 0);
        r.addView(pied);

        bJouer.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { montrerJeu(); }
        });
        bImage.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { choisirImage(); }
        });
        return sv;
    }

    ScrollView construireJeu() {
        ScrollView sv = fondEcran();
        LinearLayout r = colonne();
        sv.addView(r);

        LinearLayout haut = new LinearLayout(this);
        haut.setOrientation(LinearLayout.HORIZONTAL);
        haut.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        haut.addView(logo, new LinearLayout.LayoutParams(Ui.dp(52), Ui.dp(52)));
        LinearLayout titres = new LinearLayout(this);
        titres.setOrientation(LinearLayout.VERTICAL);
        titres.setPadding(Ui.dp(14), 0, 0, 0);
        TextView nomApp = Ui.texte("RAIJI PUZZLE", 20, Ui.BLANC, true);
        nomApp.setLetterSpacing(0.08f);
        titres.addView(nomApp);
        tvNiveau = Ui.texte("", 14, Ui.OR, true);
        titres.addView(tvNiveau);
        haut.addView(titres);
        r.addView(haut);

        tvCoups = Ui.texte("0", 20, Ui.BLANC, true);
        tvTemps = Ui.texte("00:00", 20, Ui.BLANC, true);
        tvRecord = Ui.texte("—", 20, Ui.OR, true);
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ls = new LinearLayout.LayoutParams(-1, -2);
        ls.topMargin = Ui.dp(18);
        stats.setLayoutParams(ls);
        String[] noms = {"COUPS", "TEMPS", "RECORD"};
        TextView[] vals = {tvCoups, tvTemps, tvRecord};
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = Ui.dp(4);
            lp.rightMargin = Ui.dp(4);
            stats.addView(stat(noms[i], vals[i]), lp);
        }
        r.addView(stats);

        LinearLayout carte = carteVue();
        carte.setPadding(Ui.dp(12), Ui.dp(12), Ui.dp(12), Ui.dp(12));
        vue = new PuzzleView(this);
        int s = getResources().getDisplayMetrics().widthPixels - Ui.dp(40) - Ui.dp(24);
        carte.addView(vue, new LinearLayout.LayoutParams(s, s));
        r.addView(carte);

        tvMessage = Ui.texte("", 15, Ui.BLANC, true);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, Ui.dp(14), 0, 0);
        r.addView(tvMessage);

        Button bRejouer = Ui.bouton("Rejouer", true);
        final Button bApercu = Ui.bouton("Aperçu", false);
        r.addView(Ui.ligne(bRejouer, bApercu));
        Button bImage = Ui.bouton("Mon image", false);
        Button bMenu = Ui.bouton("Menu", false);
        r.addView(Ui.ligne(bImage, bMenu));

        vue.setEcouteur(new PuzzleView.Ecouteur() {
            public void coup(int total) {
                tvCoups.setText(String.valueOf(total));
                if (!chrono) {
                    chrono = true;
                    debut = SystemClock.elapsedRealtime();
                    h.post(tick);
                }
            }

            public void victoire(int total) {
                chrono = false;
                h.removeCallbacks(tick);
                long sec = (SystemClock.elapsedRealtime() - debut) / 1000;
                tvTemps.setText(fmt(sec));
                String msg = "Bravo ! " + total + " coups en " + fmt(sec) + ".";
                int best = sp.getInt("best" + n, 0);
                if (best == 0 || total < best) {
                    sp.edit().putInt("best" + n, total).apply();
                    tvRecord.setText(String.valueOf(total));
                    msg += "\nNouveau record !";
                }
                tvMessage.setText(msg);
            }
        });

        bRejouer.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { nouvellePartie(); }
        });
        bImage.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { choisirImage(); }
        });
        bMenu.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { montrerAccueil(); }
        });
        bApercu.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    vue.apercu(true);
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    vue.apercu(false);
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return true;
            }
        });
        return sv;
    }

    void nouvellePartie() {
        chrono = false;
        h.removeCallbacks(tick);
        tvCoups.setText("0");
        tvTemps.setText("00:00");
        tvNiveau.setText("Grille " + n + "×" + n);
        tvMessage.setText("Fais glisser les pièces pour reconstituer l'image.");
        int b = sp.getInt("best" + n, 0);
        tvRecord.setText(b == 0 ? "—" : String.valueOf(b));
        vue.demarrer(image, n);
    }

    void montrerJeu() {
        enJeu = true;
        setContentView(jeu);
        nouvellePartie();
    }

    void montrerAccueil() {
        enJeu = false;
        chrono = false;
        h.removeCallbacks(tick);
        setContentView(accueil);
        majPuces();
        majScore();
    }

    @Override
    public void onBackPressed() {
        if (enJeu) montrerAccueil();
        else super.onBackPressed();
    }

    void choisirImage() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        startActivityForResult(Intent.createChooser(i, "Choisir une image"), 1);
    }

    File fichierImage() { return new File(getFilesDir(), "image.jpg"); }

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
            FileOutputStream f = new FileOutputStream(fichierImage());
            image.compress(Bitmap.CompressFormat.JPEG, 90, f);
            f.close();
            Toast.makeText(this, "Image enregistrée", Toast.LENGTH_SHORT).show();
            if (enJeu) nouvellePartie();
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

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        getWindow().setStatusBarColor(Ui.FOND1);
        getWindow().setNavigationBarColor(Ui.FOND2);
        sp = getSharedPreferences("puzzle", MODE_PRIVATE);
        n = sp.getInt("n", 4);
        image = null;
        if (fichierImage().exists()) {
            image = BitmapFactory.decodeFile(fichierImage().getAbsolutePath());
        }
        if (image == null) image = ImageParDefaut.creer();
        accueil = construireAccueil();
        jeu = construireJeu();
        setContentView(accueil);
        majPuces();
        majScore();
    }
}
