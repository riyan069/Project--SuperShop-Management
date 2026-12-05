package com.proyojon.shop;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("flatlaf.useWindowDecorations", "false");
        SwingUtilities.invokeLater(App::start);
    }
}
