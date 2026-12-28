package com.raiji.puzzle;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Bibliotheque {
    public static class Element {
        public String id, titre;
        Element(String i, String t) {
            id = i;
            titre = t;
        }
    }

    interface Source {
        InputStream ouvrir() throws Exception;
    }

    static final String[] SCENES = {"Torii au crépuscule", "Ville néon", "Grande vague", "Montagne et sakura", "Ciel étoilé"};

    static File dossierPerso(Context c) {
        File d = new File(c.getFilesDir(), "mes_images");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    static boolean estImage(String s) {
        String m = s.toLowerCase();
        return m.endsWith(".jpg") || m.endsWith(".jpeg") || m.endsWith(".png") || m.endsWith(".webp");
    }

    static String nettoyer(String s) {
        int p = s.lastIndexOf('.');
        if (p > 0) s = s.substring(0, p);
        return s.replace('_', ' ').replace('-', ' ');
    }

    static List<Element> lister(Context c) {
        List<Element> l = new ArrayList<>();
        for (int i = 0; i < SCENES.length; i++) l.add(new Element("scene:" + i, SCENES[i]));
        try {
            String[] noms = c.getAssets().list("bibliotheque");
            if (noms != null) {
                Arrays.sort(noms);
                for (String s : noms) {
                    if (estImage(s)) l.add(new Element("asset:" + s, nettoyer(s)));
                }
            }
        } catch (Exception e) {
        }
        File[] fs = dossierPerso(c).listFiles();
        if (fs != null) {
            Arrays.sort(fs);
            int k = 1;
            for (File f : fs) {
                l.add(new Element("perso:" + f.getName(), "Mon image " + k));
                k++;
            }
        }
        return l;
    }

    static String titre(Context c, String id) {
        for (Element e : lister(c)) {
            if (e.id.equals(id)) return e.titre;
        }
        return SCENES[0];
    }

    static Bitmap carre(Bitmap b, int taille) {
        int cote = Math.min(b.getWidth(), b.getHeight());
        Bitmap r = Bitmap.createBitmap(b, (b.getWidth() - cote) / 2, (b.getHeight() - cote) / 2, cote, cote);
        return Bitmap.createScaledBitmap(r, taille, taille, true);
    }

    static Bitmap decoder(Source s, int max) throws Exception {
        InputStream in = s.ouvrir();
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(in, null, o);
        in.close();
        int k = 1;
        while (o.outWidth / k > max * 2 || o.outHeight / k > max * 2) k *= 2;
        o = new BitmapFactory.Options();
        o.inSampleSize = k;
        in = s.ouvrir();
        Bitmap b = BitmapFactory.decodeStream(in, null, o);
        in.close();
        if (b == null) throw new Exception("illisible");
        return b;
    }

    static Bitmap charger(final Context c, String id, int taille) {
        try {
            if (id.startsWith("scene:")) {
                Bitmap b = Scenes.creer(Integer.parseInt(id.substring(6)));
                if (taille == b.getWidth()) return b;
                return Bitmap.createScaledBitmap(b, taille, taille, true);
            }
            if (id.startsWith("asset:")) {
                final String nom = id.substring(6);
                return carre(decoder(new Source() {
                    public InputStream ouvrir() throws Exception {
                        return c.getAssets().open("bibliotheque/" + nom);
                    }
                }, taille), taille);
            }
            if (id.startsWith("perso:")) {
                final File f = new File(dossierPerso(c), id.substring(6));
                return carre(decoder(new Source() {
                    public InputStream ouvrir() throws Exception {
                        return new FileInputStream(f);
                    }
                }, taille), taille);
            }
        } catch (Exception e) {
        }
        return null;
    }

    static String ajouterPerso(final Context c, final Uri uri) {
        try {
            Bitmap b = carre(decoder(new Source() {
                public InputStream ouvrir() throws Exception {
                    return c.getContentResolver().openInputStream(uri);
                }
            }, 1024), 1024);
            String nom = "img_" + System.currentTimeMillis() + ".jpg";
            FileOutputStream f = new FileOutputStream(new File(dossierPerso(c), nom));
            b.compress(Bitmap.CompressFormat.JPEG, 90, f);
            f.close();
            return "perso:" + nom;
        } catch (Exception e) {
            return null;
        }
    }

    static void supprimerPerso(Context c, String id) {
        new File(dossierPerso(c), id.substring(6)).delete();
    }
}
