package com.proyojon.shop.view;

import com.proyojon.shop.data.Models.Product;
import com.proyojon.shop.data.Repo;
import com.proyojon.shop.ui.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/** One tile of the storefront grid. */
public class ProductCard extends Card {
    public ProductCard(Product p, Consumer<Product> onAdd) {
        super(new BorderLayout(0, 0), 0, 18);
        JComponent art = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight() + 30, 18, 18));
                ProductArt.paint(g2, p.categoryIcon(), 0, 0, getWidth(), getHeight(), p.id(), 1 + lift * .12);
                g2.dispose();
            }
        };
        art.setPreferredSize(new Dimension(10, 130));
        add(art, BorderLayout.NORTH);

        JPanel body = Ui.transparent(new BorderLayout(0, 6));
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JPanel top = Ui.transparent(new BorderLayout(0, 4));
        Color tint = ProductArt.tint(p.categoryIcon());
        JPanel tags = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tags.add(new Pill(p.categoryName(), tint));
        if (p.stock() == 0) { tags.add(Box.createHorizontalStrut(6)); tags.add(new Pill("Sold out", Theme.DANGER)); }
        else if (p.stock() <= Repo.LOW_STOCK) { tags.add(Box.createHorizontalStrut(6)); tags.add(new Pill("Only " + p.stock() + " left", Theme.WARN)); }
        top.add(tags, BorderLayout.NORTH);
        JLabel name = Ui.label(p.name(), Theme.font(Font.BOLD, 14f), Theme.text);
        name.setToolTipText(p.name());
        top.add(name, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        JPanel bottom = Ui.transparent(new BorderLayout());
        bottom.add(Ui.label(Ui.money(p.price()), Theme.font(Font.BOLD, 18f), Theme.text), BorderLayout.WEST);
        Btn add = new Btn(null, "plus", Btn.Kind.PRIMARY);
        add.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add.setToolTipText("Add to cart");
        add.setEnabled(p.stock() > 0);
        add.addActionListener(e -> onAdd.accept(p));
        bottom.add(add, BorderLayout.EAST);
        body.add(bottom, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
        hoverable();
    }

    @Override public Dimension getMinimumSize() { return new Dimension(160, 100); }
}
