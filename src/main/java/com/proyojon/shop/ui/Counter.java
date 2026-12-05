package com.proyojon.shop.ui;

import javax.swing.*;
import java.util.function.DoubleFunction;

/** Label that counts up to its value. */
public class Counter extends JLabel {
    private Timer t;

    public Counter() {
        setFont(Theme.font(java.awt.Font.BOLD, 30f));
        setForeground(Theme.text);
    }

    public void countTo(double value, DoubleFunction<String> fmt) {
        if (t != null) t.stop();
        setText(fmt.apply(0));
        t = Anim.run(1000, p -> setText(fmt.apply(value * p)));
    }
}
