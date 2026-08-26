package coffeepos.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/**
 * Icon garis sederhana digambar langsung lewat Graphics2D (bukan file PNG).
 * Dipakai di seluruh aplikasi supaya bentuknya konsisten, tajam di ukuran
 * berapa pun, dan tidak tergantung kualitas aset gambar dari luar.
 *
 * Pemakaian: IconPainter.icon("coffee", 18, Color.WHITE)
 */
public final class IconPainter {

    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private IconPainter() {
    }

    public static ImageIcon icon(String name, int size, Color color) {
        String key = name + "_" + size + "_" + color.getRGB();
        return CACHE.computeIfAbsent(key, k -> render(name, size, color));
    }

    private static ImageIcon render(String name, int size, Color color) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(color);
        float sw = Math.max(1.6f, size / 11f);
        g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float s = size;
        switch (name) {
            case "dashboard": dashboard(g, s); break;
            case "category": category(g, s); break;
            case "cart": cart(g, s); break;
            case "chart": chart(g, s); break;
            case "settings": settings(g, s); break;
            case "logout": logout(g, s); break;
            case "coffee": coffee(g, s); break;
            case "users": users(g, s); break;
            case "user": user(g, s); break;
            case "table": table(g, s); break;
            case "receipt": receipt(g, s); break;
            case "wallet": wallet(g, s); break;
            case "calendar": calendar(g, s); break;
            case "lock": lock(g, s); break;
            case "phone": phone(g, s); break;
            case "search": search(g, s); break;
            case "plus": plus(g, s); break;
            case "trash": trash(g, s); break;
            case "back": back(g, s); break;
            case "check": check(g, s); break;
            case "printer": printer(g, s); break;
            case "download": download(g, s); break;
            default: unknown(g, s); break;
        }
        g.dispose();
        return new ImageIcon(img);
    }

    private static void dashboard(Graphics2D g, float s) {
        float pad = s * 0.16f, gap = s * 0.14f;
        float cell = (s - 2 * pad - gap) / 2;
        g.draw(round(pad, pad, cell, cell, cell * 0.3f));
        g.draw(round(pad + cell + gap, pad, cell, cell, cell * 0.3f));
        g.draw(round(pad, pad + cell + gap, cell, cell, cell * 0.3f));
        g.draw(round(pad + cell + gap, pad + cell + gap, cell, cell, cell * 0.3f));
    }

    private static void category(Graphics2D g, float s) {
        float x = s * 0.2f, w = s * 0.6f;
        g.draw(line(x, s * 0.28f, x + w, s * 0.28f));
        g.draw(line(x, s * 0.5f, x + w, s * 0.5f));
        g.draw(line(x, s * 0.72f, x + w * 0.6f, s * 0.72f));
    }

    private static void cart(Graphics2D g, float s) {
        Path2D p = new Path2D.Float();
        p.moveTo(s * 0.15f, s * 0.2f);
        p.lineTo(s * 0.28f, s * 0.2f);
        p.lineTo(s * 0.4f, s * 0.62f);
        p.lineTo(s * 0.82f, s * 0.62f);
        p.lineTo(s * 0.92f, s * 0.32f);
        p.lineTo(s * 0.34f, s * 0.32f);
        g.draw(p);
        g.draw(new Ellipse2D.Float(s * 0.42f, s * 0.74f, s * 0.1f, s * 0.1f));
        g.draw(new Ellipse2D.Float(s * 0.72f, s * 0.74f, s * 0.1f, s * 0.1f));
    }

    private static void chart(Graphics2D g, float s) {
        g.draw(line(s * 0.22f, s * 0.78f, s * 0.22f, s * 0.5f));
        g.draw(line(s * 0.5f, s * 0.78f, s * 0.5f, s * 0.28f));
        g.draw(line(s * 0.78f, s * 0.78f, s * 0.78f, s * 0.4f));
        g.draw(line(s * 0.14f, s * 0.82f, s * 0.86f, s * 0.82f));
    }

    private static void settings(Graphics2D g, float s) {
        float cx = s / 2, cy = s / 2, r = s * 0.2f;
        g.draw(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        int teeth = 8;
        for (int i = 0; i < teeth; i++) {
            double a = i * (2 * Math.PI / teeth);
            float x1 = (float) (cx + Math.cos(a) * r * 1.35);
            float y1 = (float) (cy + Math.sin(a) * r * 1.35);
            float x2 = (float) (cx + Math.cos(a) * r * 1.7);
            float y2 = (float) (cy + Math.sin(a) * r * 1.7);
            g.draw(line(x1, y1, x2, y2));
        }
    }

    private static void logout(Graphics2D g, float s) {
        g.draw(round(s * 0.18f, s * 0.16f, s * 0.32f, s * 0.68f, s * 0.06f));
        g.draw(line(s * 0.4f, s * 0.5f, s * 0.86f, s * 0.5f));
        g.draw(line(s * 0.68f, s * 0.34f, s * 0.86f, s * 0.5f));
        g.draw(line(s * 0.68f, s * 0.66f, s * 0.86f, s * 0.5f));
    }

    private static void coffee(Graphics2D g, float s) {
        g.draw(round(s * 0.16f, s * 0.3f, s * 0.56f, s * 0.46f, s * 0.08f));
        Path2D handle = new Path2D.Float();
        handle.moveTo(s * 0.72f, s * 0.38f);
        handle.curveTo(s * 0.95f, s * 0.38f, s * 0.95f, s * 0.68f, s * 0.72f, s * 0.68f);
        g.draw(handle);
        g.draw(new java.awt.geom.QuadCurve2D.Float(s * 0.28f, s * 0.22f, s * 0.34f, s * 0.1f, s * 0.3f, s * 0.02f));
        g.draw(new java.awt.geom.QuadCurve2D.Float(s * 0.46f, s * 0.22f, s * 0.52f, s * 0.1f, s * 0.48f, s * 0.02f));
    }

    private static void users(Graphics2D g, float s) {
        g.draw(new Ellipse2D.Float(s * 0.16f, s * 0.18f, s * 0.32f, s * 0.32f));
        Path2D body1 = new Path2D.Float();
        body1.moveTo(s * 0.06f, s * 0.86f);
        body1.curveTo(s * 0.06f, s * 0.6f, s * 0.5f, s * 0.6f, s * 0.5f, s * 0.86f);
        g.draw(body1);
        g.draw(new Ellipse2D.Float(s * 0.52f, s * 0.14f, s * 0.28f, s * 0.28f));
        Path2D body2 = new Path2D.Float();
        body2.moveTo(s * 0.42f, s * 0.86f);
        body2.curveTo(s * 0.42f, s * 0.62f, s * 0.96f, s * 0.62f, s * 0.96f, s * 0.86f);
        g.draw(body2);
    }

    private static void user(Graphics2D g, float s) {
        g.draw(new Ellipse2D.Float(s * 0.3f, s * 0.14f, s * 0.4f, s * 0.4f));
        Path2D body = new Path2D.Float();
        body.moveTo(s * 0.12f, s * 0.9f);
        body.curveTo(s * 0.12f, s * 0.58f, s * 0.88f, s * 0.58f, s * 0.88f, s * 0.9f);
        g.draw(body);
    }

    private static void table(Graphics2D g, float s) {
        g.draw(line(s * 0.1f, s * 0.32f, s * 0.9f, s * 0.32f));
        g.draw(round(s * 0.1f, s * 0.2f, s * 0.8f, s * 0.14f, s * 0.04f));
        g.draw(line(s * 0.24f, s * 0.34f, s * 0.2f, s * 0.86f));
        g.draw(line(s * 0.76f, s * 0.34f, s * 0.8f, s * 0.86f));
    }

    private static void receipt(Graphics2D g, float s) {
        Path2D p = new Path2D.Float();
        p.moveTo(s * 0.22f, s * 0.08f);
        p.lineTo(s * 0.78f, s * 0.08f);
        p.lineTo(s * 0.78f, s * 0.92f);
        int teeth = 5;
        float w = 0.56f * s / teeth;
        for (int i = 0; i < teeth; i++) {
            float x0 = s * 0.78f - i * w;
            float x1 = x0 - w / 2;
            float x2 = x0 - w;
            p.lineTo(x1, s * 0.86f);
            p.lineTo(x2, s * 0.92f);
        }
        p.lineTo(s * 0.22f, s * 0.08f);
        g.draw(p);
        g.draw(line(s * 0.34f, s * 0.3f, s * 0.66f, s * 0.3f));
        g.draw(line(s * 0.34f, s * 0.46f, s * 0.66f, s * 0.46f));
        g.draw(line(s * 0.34f, s * 0.62f, s * 0.56f, s * 0.62f));
    }

    private static void wallet(Graphics2D g, float s) {
        g.draw(round(s * 0.08f, s * 0.22f, s * 0.84f, s * 0.58f, s * 0.1f));
        g.draw(round(s * 0.62f, s * 0.44f, s * 0.28f, s * 0.22f, s * 0.05f));
        g.draw(new Ellipse2D.Float(s * 0.7f, s * 0.52f, s * 0.06f, s * 0.06f));
    }

    private static void calendar(Graphics2D g, float s) {
        g.draw(round(s * 0.12f, s * 0.2f, s * 0.76f, s * 0.68f, s * 0.08f));
        g.draw(line(s * 0.12f, s * 0.4f, s * 0.88f, s * 0.4f));
        g.draw(line(s * 0.3f, s * 0.1f, s * 0.3f, s * 0.28f));
        g.draw(line(s * 0.7f, s * 0.1f, s * 0.7f, s * 0.28f));
    }

    private static void lock(Graphics2D g, float s) {
        g.draw(round(s * 0.2f, s * 0.44f, s * 0.6f, s * 0.44f, s * 0.08f));
        Path2D shackle = new Path2D.Float();
        shackle.moveTo(s * 0.32f, s * 0.44f);
        shackle.lineTo(s * 0.32f, s * 0.3f);
        shackle.curveTo(s * 0.32f, s * 0.06f, s * 0.68f, s * 0.06f, s * 0.68f, s * 0.3f);
        shackle.lineTo(s * 0.68f, s * 0.44f);
        g.draw(shackle);
        g.draw(new Ellipse2D.Float(s * 0.46f, s * 0.6f, s * 0.08f, s * 0.08f));
    }

    private static void phone(Graphics2D g, float s) {
        g.draw(round(s * 0.28f, s * 0.06f, s * 0.44f, s * 0.88f, s * 0.1f));
        g.draw(line(s * 0.44f, s * 0.86f, s * 0.56f, s * 0.86f));
    }

    private static void search(Graphics2D g, float s) {
        g.draw(new Ellipse2D.Float(s * 0.12f, s * 0.12f, s * 0.52f, s * 0.52f));
        g.draw(line(s * 0.6f, s * 0.6f, s * 0.9f, s * 0.9f));
    }

    private static void plus(Graphics2D g, float s) {
        g.draw(line(s * 0.5f, s * 0.15f, s * 0.5f, s * 0.85f));
        g.draw(line(s * 0.15f, s * 0.5f, s * 0.85f, s * 0.5f));
    }

    private static void trash(Graphics2D g, float s) {
        g.draw(line(s * 0.18f, s * 0.28f, s * 0.82f, s * 0.28f));
        g.draw(round(s * 0.26f, s * 0.28f, s * 0.48f, s * 0.6f, s * 0.04f));
        g.draw(line(s * 0.38f, s * 0.14f, s * 0.62f, s * 0.14f));
        g.draw(line(s * 0.38f, s * 0.14f, s * 0.34f, s * 0.28f));
        g.draw(line(s * 0.62f, s * 0.14f, s * 0.66f, s * 0.28f));
        g.draw(line(s * 0.4f, s * 0.42f, s * 0.4f, s * 0.76f));
        g.draw(line(s * 0.6f, s * 0.42f, s * 0.6f, s * 0.76f));
    }

    private static void back(Graphics2D g, float s) {
        g.draw(line(s * 0.7f, s * 0.15f, s * 0.32f, s * 0.5f));
        g.draw(line(s * 0.32f, s * 0.5f, s * 0.7f, s * 0.85f));
    }

    private static void check(Graphics2D g, float s) {
        Path2D p = new Path2D.Float();
        p.moveTo(s * 0.16f, s * 0.52f);
        p.lineTo(s * 0.4f, s * 0.78f);
        p.lineTo(s * 0.86f, s * 0.24f);
        g.draw(p);
    }

    private static void printer(Graphics2D g, float s) {
        g.draw(round(s * 0.14f, s * 0.36f, s * 0.72f, s * 0.32f, s * 0.06f));
        g.draw(round(s * 0.26f, s * 0.1f, s * 0.48f, s * 0.28f, s * 0.03f));
        g.draw(round(s * 0.26f, s * 0.62f, s * 0.48f, s * 0.3f, s * 0.03f));
    }

    private static void download(Graphics2D g, float s) {
        g.draw(line(s * 0.5f, s * 0.12f, s * 0.5f, s * 0.6f));
        g.draw(line(s * 0.3f, s * 0.42f, s * 0.5f, s * 0.62f));
        g.draw(line(s * 0.7f, s * 0.42f, s * 0.5f, s * 0.62f));
        g.draw(line(s * 0.18f, s * 0.82f, s * 0.82f, s * 0.82f));
    }

    private static void unknown(Graphics2D g, float s) {
        g.draw(new Ellipse2D.Float(s * 0.15f, s * 0.15f, s * 0.7f, s * 0.7f));
    }

    private static RoundRectangle2D.Float round(float x, float y, float w, float h, float arc) {
        return new RoundRectangle2D.Float(x, y, w, h, arc, arc);
    }

    private static java.awt.geom.Line2D.Float line(float x1, float y1, float x2, float y2) {
        return new java.awt.geom.Line2D.Float(x1, y1, x2, y2);
    }
}
