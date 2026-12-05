package com.proyojon.shop.ui;

import javax.swing.*;
import java.util.function.DoubleConsumer;

/** Tiny tween engine on the EDT. */
public final class Anim {
    private Anim() {}

    public static double easeOut(double t) { return 1 - Math.pow(1 - t, 3); }
    public static double easeInOut(double t) { return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; }

    /** Runs {@code step} with an eased value 0..1 over {@code ms}; returns the timer so callers can stop it. */
    public static Timer run(int ms, DoubleConsumer step, Runnable done) {
        long start = System.nanoTime();
        Timer t = new Timer(8, null);
        t.addActionListener(e -> {
            double p = Math.min(1, (System.nanoTime() - start) / 1e6 / ms);
            step.accept(easeOut(p));
            if (p >= 1) { t.stop(); if (done != null) done.run(); }
        });
        t.setCoalesce(true);
        t.start();
        return t;
    }

    public static Timer run(int ms, DoubleConsumer step) { return run(ms, step, null); }
}
