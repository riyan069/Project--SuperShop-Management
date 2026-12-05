package com.proyojon.shop.ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.function.Function;

/** Shared table styling and cell renderers. */
public final class Tables {
    private Tables() {}

    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return getRowCount() > 0 && getValueAt(0, c) != null ? getValueAt(0, c).getClass() : Object.class;
            }
        };
    }

    public static JTable create(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(52);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setGridColor(Ui.alpha(Theme.border, 150));
        t.setSelectionBackground(Ui.alpha(Theme.ACCENT, Theme.dark ? 50 : 38));
        t.setSelectionForeground(Theme.text);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        t.setFont(Theme.body());
        t.setFocusable(false);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setFont(Theme.font(Font.BOLD, 11.5f));
        h.setPreferredSize(new Dimension(10, 42));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
                l.setFont(Theme.font(Font.BOLD, 11f));
                l.setForeground(Theme.muted);
                l.setBackground(Theme.surface2);
                l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                l.setHorizontalAlignment(v instanceof Number || tb.getColumnClass(c) == Double.class ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new Text(false));
        t.setDefaultRenderer(String.class, new Text(false));
        t.setDefaultRenderer(Double.class, new Money());
        t.setDefaultRenderer(Integer.class, new Text(true));
        return t;
    }

    public static JScrollPane wrap(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Theme.border));
        sp.getViewport().setBackground(Theme.surface);
        sp.setOpaque(false);
        return sp;
    }

    public static class Text extends DefaultTableCellRenderer {
        private final boolean right;
        public Text(boolean right) { this.right = right; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
            l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            l.setHorizontalAlignment(right ? SwingConstants.RIGHT : SwingConstants.LEFT);
            l.setBackground(s ? t.getSelectionBackground() : Theme.surface);
            l.setForeground(Theme.text);
            return l;
        }
    }

    public static class Money extends Text {
        public Money() { super(true); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v instanceof Double d ? Ui.money(d) : v, s, f, r, c);
            l.setFont(Theme.font(Font.BOLD, 13f));
            return l;
        }
    }

    /** Column rendered as a coloured pill; the colour comes from the cell text. */
    public static class PillCol extends DefaultTableCellRenderer {
        private final Function<String, Color> color;
        public PillCol(Function<String, Color> color) { this.color = color; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
            p.setOpaque(true);
            p.setBackground(s ? t.getSelectionBackground() : Theme.surface);
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setOpaque(false);
            wrap.add(new Pill(String.valueOf(v), color.apply(String.valueOf(v))));
            p.setLayout(new GridBagLayout());
            GridBagConstraints gc = new GridBagConstraints(); gc.anchor = GridBagConstraints.WEST; gc.weightx = 1; gc.insets = new Insets(0, 16, 0, 0);
            p.add(new Pill(String.valueOf(v), color.apply(String.valueOf(v))), gc);
            return p;
        }
    }
}
