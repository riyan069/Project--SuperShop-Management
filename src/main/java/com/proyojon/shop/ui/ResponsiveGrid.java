package com.proyojon.shop.ui;

import javax.swing.*;
import java.awt.*;

/** Grid whose column count follows the available width (used for the product catalogue). */
public class ResponsiveGrid extends JPanel implements Scrollable {
    private final int minW, itemH, gap;

    public ResponsiveGrid(int minItemWidth, int itemHeight, int gap) {
        this.minW = minItemWidth; this.itemH = itemHeight; this.gap = gap;
        setOpaque(false);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            int lastW;
            @Override public void componentResized(java.awt.event.ComponentEvent e) { if (getWidth() != lastW) { lastW = getWidth(); revalidate(); } }
        });
        setLayout(new LayoutManager() {
            public void addLayoutComponent(String n, Component c) {}
            public void removeLayoutComponent(Component c) {}
            int cols(int width) { return Math.max(1, (width + gap) / (minW + gap)); }
            public Dimension preferredLayoutSize(Container p) {
                int w = p.getWidth() > 0 ? p.getWidth() : 900;
                int rows = (int) Math.ceil(p.getComponentCount() / (double) cols(w));
                return new Dimension(w, Math.max(0, rows * (itemH + gap) - gap));
            }
            public Dimension minimumLayoutSize(Container p) { return new Dimension(minW, itemH); }
            public void layoutContainer(Container p) {
                int cols = cols(p.getWidth());
                int w = (p.getWidth() - gap * (cols - 1)) / cols;
                for (int i = 0; i < p.getComponentCount(); i++)
                    p.getComponent(i).setBounds((i % cols) * (w + gap), (i / cols) * (itemH + gap), w, itemH);
            }
        });
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 240; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
