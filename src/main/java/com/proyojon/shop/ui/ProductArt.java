package com.proyojon.shop.ui;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Procedural product thumbnails: category-tinted gradient + the category icon. */
public final class ProductArt {
    private ProductArt() {}

    private static final Map<String, BufferedImage> ICONS = new HashMap<>();
    private static final Map<String, Color> TINTS = Map.of(
            "food_icon", new Color(0xF97316), "baby_icon", new Color(0xEC4899), "grocery_icon", new Color(0x10B981),
            "sports_icon", new Color(0x3B82F6), "beauty_care_icon", new Color(0x8B5CF6),
            "stationary_icon", new Color(0x06B6D4), "toy_icon", new Color(0xF59E0B));

    public static Color tint(String icon) { return TINTS.getOrDefault(icon, Theme.ACCENT); }

    public static BufferedImage icon(String name) {
        return ICONS.computeIfAbsent(name, n -> {
            try (var in = ProductArt.class.getResourceAsStream("/images/cat/" + n + ".png")) {
                return in == null ? null : ImageIO.read(in);
            } catch (IOException e) { return null; }
        });
    }

    public static BufferedImage load(String resource) {
        try (var in = ProductArt.class.getResourceAsStream(resource)) { return ImageIO.read(in); }
        catch (Exception e) { return null; }
    }

    /** Paints art into the given rectangle; {@code seed} varies the decoration per product. */
    public static void paint(Graphics2D g, String icon, int x, int y, int w, int h, int seed, double zoom) {
        float[] hsb = Color.RGBtoHSB(tint(icon).getRed(), tint(icon).getGreen(), tint(icon).getBlue(), null);
        Color c = Color.getHSBColor((hsb[0] + ((seed * 7) % 9 - 4) * .018f + 1f) % 1f, hsb[1], hsb[2]);
        Shape oldClip = g.getClip();
        g.clipRect(x, y, w, h);
        g.setPaint(new GradientPaint(x, y, Ui.alpha(c, Theme.dark ? 120 : 70), x + w, y + h, Ui.alpha(c, Theme.dark ? 30 : 18)));
        g.fillRect(x, y, w, h);
        g.setColor(Ui.alpha(c, Theme.dark ? 45 : 35));
        g.fillOval(x + (int) (w * (.55 + (seed % 5) * .05)), y - h / 5, (int) (h * .9), (int) (h * .9));
        g.fillOval(x - h / 4, y + (int) (h * (.45 + (seed % 3) * .08)), (int) (h * .7), (int) (h * .7));
        BufferedImage img = icon(icon);
        if (img != null) {
            double box = Math.min(w, h) * .62 * zoom;
            double s = Math.min(box / img.getWidth(), box / img.getHeight());
            int iw = (int) (img.getWidth() * s), ih = (int) (img.getHeight() * s);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            var at = g.getTransform();
            g.rotate(Math.toRadians(((seed * 5) % 9 - 4) * 3.0), x + w / 2.0, y + h / 2.0);
            g.drawImage(img, x + (w - iw) / 2 + ((seed * 3) % 7 - 3) * 3, y + (h - ih) / 2, iw, ih, null);
            g.setTransform(at);
        }
        g.setClip(oldClip);
    }
}
