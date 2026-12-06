package com.proyojon.shop.ui;

import javax.swing.*;
import java.util.function.DoubleConsumer;

/** Tiny tween engine on the EDT. */
public final class Anim {
    private Anim() {}

    public static double easeOut(double t) { return 1 - Math.pow(1 - t, 3); }
    public static double easeInOut(double t) { return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2; }

    /** Runs {@code step} with an eased value 0..1 over {@code ms}; returns the timer so callers can stop it. */
    /** While true, animations jump straight to their end state (used when rebuilding a view for a theme switch). */
    public static boolean quiet;

    public static Timer run(int ms, DoubleConsumer step, Runnable done) {
        if (quiet) {
            step.accept(1);
            if (done != null) done.run();
            return new Timer(1, null);
        }
        long start = System.nanoTime();
        Timer t = new Timer(10, null);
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
