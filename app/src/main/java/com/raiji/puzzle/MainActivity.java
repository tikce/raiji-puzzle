package com.raiji.puzzle;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public class MainActivity extends Activity {
    SharedPreferences sp;
    Bitmap image;
    String sel = "scene:0";
    int n = 4, ecran = 0;
    boolean retourJeu = false, nuit = true, musiqueOn = true, chrono = false;
    long debut;
    ScrollView accueil, jeu, bib;
    PuzzleView vue;
    TextView tvCoups, tvTemps, tvRecord, tvMessage, tvNiveau, tvScore, tvImage;
    TextView[] puces = new TextView[3];
    Button bMusique;
    ValueAnimator flot;
    Musique musique = new Musique();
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
            boolean s = (i + 3 == n);
            puces[i].setBackground(s ? Ui.fondOr(14) : Ui.contour(14));
            puces[i].setTextColor(s ? Ui.TXTBTN : Ui.TXTOR);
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

    void arrondir(View v, final int rayon) {
        v.setOutlineProvider(new ViewOutlineProvider() {
            public void getOutline(View view, Outline o) {
                o.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rayon);
            }
        });
        v.setClipToOutline(true);
    }

    ScrollView construireAccueil() {
        ScrollView sv = fondEcran();
        sv.setClipChildren(false);
        sv.setClipToPadding(false);
        LinearLayout r = colonne();
        r.setGravity(Gravity.CENTER_HORIZONTAL);
        r.setClipChildren(false);
        sv.addView(r);

        FrameLayout cadre = new FrameLayout(this);
        cadre.setClipChildren(false);
        cadre.setPadding(Ui.dp(20), Ui.dp(20), Ui.dp(20), Ui.dp(20));
        final ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        arrondir(logo, Ui.dp(44));
        cadre.addView(logo, new FrameLayout.LayoutParams(Ui.dp(230), Ui.dp(230)));
        r.addView(cadre);
        flot = ValueAnimator.ofFloat(0f, 1f);
        flot.setDuration(1800);
        flot.setRepeatMode(ValueAnimator.REVERSE);
        flot.setRepeatCount(ValueAnimator.INFINITE);
        flot.setInterpolator(new AccelerateDecelerateInterpolator());
        flot.addUpdateListener(va -> {
            float f = (Float) va.getAnimatedValue();
            logo.setTranslationY(-Ui.dp(8) * f);
            logo.setScaleX(1f + 0.04f * f);
            logo.setScaleY(1f + 0.04f * f);
        });
        flot.start();

        TextView tag = Ui.texte("Reconstitue l'image, bats ton record", 15, Ui.GRIS, false);
        tag.setGravity(Gravity.CENTER);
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
            puces[i].setOnClickListener(v -> {
                n = k;
                sp.edit().putInt("n", n).apply();
                majPuces();
                majScore();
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
        tvImage = Ui.texte("", 14, Ui.TXTOR, true);
        tvImage.setGravity(Gravity.CENTER);
        tvImage.setPadding(0, Ui.dp(6), 0, 0);
        c.addView(tvImage);
        r.addView(c);

        Button bJouer = Ui.bouton("Jouer", true);
        Button bBib = Ui.bouton("Bibliothèque d'images", false);
        LinearLayout.LayoutParams lj = new LinearLayout.LayoutParams(-1, Ui.dp(58));
        lj.topMargin = Ui.dp(20);
        r.addView(bJouer, lj);
        LinearLayout.LayoutParams lb = new LinearLayout.LayoutParams(-1, Ui.dp(52));
        lb.topMargin = Ui.dp(12);
        r.addView(bBib, lb);

        LinearLayout c2 = carteVue();
        c2.addView(Ui.texte("RÉGLAGES", 12, Ui.GRIS, true));
        bMusique = Ui.bouton(musiqueOn ? "♪ Musique : ON" : "♪ Musique : OFF", false);
        bMusique.setTextSize(14);
        Button bTheme = Ui.bouton(nuit ? "☀ Mode jour" : "☾ Mode nuit", false);
        bTheme.setTextSize(14);
        c2.addView(Ui.ligne(bMusique, bTheme));
        r.addView(c2);

        TextView pied = Ui.texte("Raiji Puzzle · v3.0 · par Raiji", 12, Ui.GRIS, false);
        pied.setGravity(Gravity.CENTER);
        pied.setPadding(0, Ui.dp(24), 0, 0);
        r.addView(pied);

        bJouer.setOnClickListener(v -> montrerJeu());
        bBib.setOnClickListener(v -> montrerBibliotheque(false));
        bMusique.setOnClickListener(v -> {
            musiqueOn = !musiqueOn;
            sp.edit().putBoolean("musique", musiqueOn).apply();
            bMusique.setText(musiqueOn ? "♪ Musique : ON" : "♪ Musique : OFF");
            if (musiqueOn) musique.demarrer();
            else musique.arreter();
        });
        bTheme.setOnClickListener(v -> {
            sp.edit().putBoolean("nuit", !nuit).apply();
            recreate();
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
        arrondir(logo, Ui.dp(12));
        haut.addView(logo, new LinearLayout.LayoutParams(Ui.dp(52), Ui.dp(52)));
        LinearLayout titres = new LinearLayout(this);
        titres.setOrientation(LinearLayout.VERTICAL);
        titres.setPadding(Ui.dp(14), 0, 0, 0);
        TextView nomApp = Ui.texte("RAIJI PUZZLE", 20, Ui.BLANC, true);
        nomApp.setLetterSpacing(0.08f);
        titres.addView(nomApp);
        tvNiveau = Ui.texte("", 14, Ui.TXTOR, true);
        titres.addView(tvNiveau);
        haut.addView(titres);
        r.addView(haut);

        tvCoups = Ui.texte("0", 20, Ui.BLANC, true);
        tvTemps = Ui.texte("00:00", 20, Ui.BLANC, true);
        tvRecord = Ui.texte("—", 20, Ui.TXTOR, true);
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
        int taille = getResources().getDisplayMetrics().widthPixels - Ui.dp(40) - Ui.dp(24);
        carte.addView(vue, new LinearLayout.LayoutParams(taille, taille));
        r.addView(carte);

        tvMessage = Ui.texte("", 15, Ui.BLANC, true);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, Ui.dp(14), 0, 0);
        r.addView(tvMessage);

        Button bRejouer = Ui.bouton("Rejouer", true);
        Button bApercu = Ui.bouton("Aperçu", false);
        r.addView(Ui.ligne(bRejouer, bApercu));
        Button bBib = Ui.bouton("Bibliothèque", false);
        Button bMenu = Ui.bouton("Menu", false);
        r.addView(Ui.ligne(bBib, bMenu));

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

        bRejouer.setOnClickListener(v -> nouvellePartie());
        bBib.setOnClickListener(v -> montrerBibliotheque(true));
        bMenu.setOnClickListener(v -> montrerAccueil());
        bApercu.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View view, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    vue.apercu(true);
                    view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    vue.apercu(false);
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return true;
            }
        });
        return sv;
    }

    ScrollView construireBibliotheque() {
        ScrollView sv = fondEcran();
        LinearLayout r = colonne();
        sv.addView(r);

        LinearLayout haut = new LinearLayout(this);
        haut.setOrientation(LinearLayout.HORIZONTAL);
        haut.setGravity(Gravity.CENTER_VERTICAL);
        TextView retour = Ui.texte("←", 30, Ui.BLANC, true);
        retour.setPadding(0, 0, Ui.dp(16), 0);
        retour.setOnClickListener(v -> onBackPressed());
        haut.addView(retour);
        haut.addView(Ui.texte("Bibliothèque", 22, Ui.BLANC, true));
        r.addView(haut);

        TextView info = Ui.texte("Touche une image pour jouer avec. Appui long sur « Mon image » pour la supprimer.", 13, Ui.GRIS, false);
        info.setPadding(0, Ui.dp(10), 0, 0);
        r.addView(info);

        Button bAjout = Ui.bouton("+ Ajouter depuis ma galerie", true);
        LinearLayout.LayoutParams la = new LinearLayout.LayoutParams(-1, Ui.dp(52));
        la.topMargin = Ui.dp(14);
        r.addView(bAjout, la);
        bAjout.setOnClickListener(v -> {
            Intent it = new Intent(Intent.ACTION_GET_CONTENT);
            it.setType("image/*");
            startActivityForResult(Intent.createChooser(it, "Choisir une image"), 1);
        });

        LinearLayout grille = new LinearLayout(this);
        grille.setOrientation(LinearLayout.VERTICAL);
        r.addView(grille);
        remplirBibliotheque(grille);
        return sv;
    }

    void remplirBibliotheque(LinearLayout grille) {
        final List<Bibliotheque.Element> liste = Bibliotheque.lister(this);
        final ImageView[] vues = new ImageView[liste.size()];
        int largeur = (getResources().getDisplayMetrics().widthPixels - Ui.dp(40) - Ui.dp(12)) / 2;
        LinearLayout ligne = null;
        for (int i = 0; i < liste.size(); i++) {
            final Bibliotheque.Element e = liste.get(i);
            if (i % 2 == 0) {
                ligne = new LinearLayout(this);
                ligne.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-1, -2);
                ll.topMargin = Ui.dp(12);
                grille.addView(ligne, ll);
            }
            LinearLayout carte = new LinearLayout(this);
            carte.setOrientation(LinearLayout.VERTICAL);
            carte.setPadding(Ui.dp(6), Ui.dp(6), Ui.dp(6), Ui.dp(8));
            GradientDrawable fond = Ui.carte(Ui.CARTE1, Ui.CARTE2, 16);
            if (e.id.equals(sel)) fond.setStroke(Ui.dp(3), Ui.OR);
            carte.setBackground(fond);
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundColor(Ui.CARTE2);
            arrondir(iv, Ui.dp(12));
            int cote = largeur - Ui.dp(12);
            carte.addView(iv, new LinearLayout.LayoutParams(cote, cote));
            TextView t = Ui.texte(e.titre, 13, Ui.BLANC, true);
            t.setGravity(Gravity.CENTER);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(0, Ui.dp(6), 0, 0);
            carte.addView(t);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(largeur, -2);
            if (i % 2 == 0) lp.rightMargin = Ui.dp(12);
            ligne.addView(carte, lp);
            vues[i] = iv;
            Ui.effet(carte);
            carte.setOnClickListener(v -> choisirEtRetour(e.id));
            if (e.id.startsWith("perso:")) {
                carte.setOnLongClickListener(v -> {
                    Bibliotheque.supprimerPerso(this, e.id);
                    if (e.id.equals(sel)) choisir("scene:0");
                    Toast.makeText(this, "Image supprimée", Toast.LENGTH_SHORT).show();
                    bib = construireBibliotheque();
                    setContentView(bib);
                    return true;
                });
            }
        }
        new Thread(() -> {
            for (int i = 0; i < liste.size(); i++) {
                final Bitmap m = Bibliotheque.charger(MainActivity.this, liste.get(i).id, 256);
                final int k = i;
                if (m != null) runOnUiThread(() -> vues[k].setImageBitmap(m));
            }
        }).start();
    }

    void choisir(String id) {
        Bitmap b = Bibliotheque.charger(this, id, 1024);
        if (b == null) {
            id = "scene:0";
            b = Bibliotheque.charger(this, id, 1024);
        }
        image = b;
        sel = id;
        sp.edit().putString("sel", id).apply();
    }

    void choisirEtRetour(String id) {
        choisir(id);
        if (retourJeu) montrerJeu();
        else montrerAccueil();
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
        ecran = 1;
        setContentView(jeu);
        nouvellePartie();
    }

    void reprendreJeu() {
        ecran = 1;
        setContentView(jeu);
    }

    void montrerAccueil() {
        ecran = 0;
        chrono = false;
        h.removeCallbacks(tick);
        setContentView(accueil);
        majPuces();
        majScore();
        tvImage.setText("Image : " + Bibliotheque.titre(this, sel));
    }

    void montrerBibliotheque(boolean depuisJeu) {
        retourJeu = depuisJeu;
        ecran = 2;
        bib = construireBibliotheque();
        setContentView(bib);
    }

    @Override
    public void onBackPressed() {
        if (ecran == 2) {
            if (retourJeu) reprendreJeu();
            else montrerAccueil();
        } else if (ecran == 1) {
            montrerAccueil();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1 && res == RESULT_OK && data != null && data.getData() != null) {
            String id = Bibliotheque.ajouterPerso(this, data.getData());
            if (id == null) {
                Toast.makeText(this, "Impossible de charger cette image", Toast.LENGTH_LONG).show();
                return;
            }
            choisir(id);
            Toast.makeText(this, "Image ajoutée", Toast.LENGTH_SHORT).show();
            bib = construireBibliotheque();
            setContentView(bib);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (musiqueOn) musique.demarrer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        musique.arreter();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        musique.arreter();
        if (flot != null) flot.cancel();
    }

    @Override
    protected            sp.edit().putInt("best" + n, total).apply();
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
