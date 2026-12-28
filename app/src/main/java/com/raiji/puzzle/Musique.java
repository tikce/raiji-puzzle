package com.raiji.puzzle;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

public class Musique {
    static final int SR = 22050;
    AudioTrack track;
    short[] donnees;
    volatile boolean voulu = false;
    volatile boolean chargement = false;

    static short[] fabriquer() {
        double[] gamme = {261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33, 659.25};
        int[] melodie = {
                2, 4, 5, 4, 3, 2, 0, 2,
                0, 2, 3, 4, 3, 2, 1, 2,
                4, 5, 6, 5, 4, 3, 2, 3,
                2, 3, 4, -1, 3, 2, 0, -1};
        double[] basses = {130.81, 110.00, 87.31, 98.00};
        int noteLen = SR / 2;
        int total = melodie.length * noteLen;
        int barLen = noteLen * 8;
        short[] out = new short[total];
        for (int i = 0; i < total; i++) {
            int note = i / noteLen;
            double t = (i % noteLen) / (double) SR;
            double v = 0;
            int m = melodie[note];
            if (m >= 0) {
                double f = gamme[m];
                double env = Math.min(1.0, t / 0.02) * Math.exp(-3.0 * t) * Math.min(1.0, (0.5 - t) / 0.03);
                v += env * (0.5 * Math.sin(2 * Math.PI * f * t) + 0.15 * Math.sin(4 * Math.PI * f * t));
            }
            int bar = i / barLen;
            double tb = (i % barLen) / (double) SR;
            double envB = Math.min(1.0, Math.min(tb / 0.05, (4.0 - tb) / 0.05));
            v += 0.35 * envB * Math.sin(2 * Math.PI * basses[bar] * (i / (double) SR));
            out[i] = (short) (v * 14000);
        }
        return out;
    }

    public synchronized void demarrer() {
        voulu = true;
        if (track != null || chargement) return;
        chargement = true;
        new Thread(new Runnable() {
            public void run() {
                try {
                    short[] d = donnees;
                    if (d == null) {
                        d = fabriquer();
                        donnees = d;
                    }
                    lancer(d);
                } catch (Exception e) {
                } finally {
                    chargement = false;
                }
            }
        }).start();
    }

    synchronized void lancer(short[] d) {
        if (!voulu || track != null) return;
        track = new AudioTrack(AudioManager.STREAM_MUSIC, SR, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT, d.length * 2, AudioTrack.MODE_STATIC);
        track.write(d, 0, d.length);
        track.setLoopPoints(0, d.length, -1);
        track.setVolume(0.5f);
        track.play();
    }

    public synchronized void arreter() {
        voulu = false;
        if (track != null) {
            try {
                track.stop();
                track.release();
            } catch (Exception e) {
            }
            track = null;
        }
    }
}
