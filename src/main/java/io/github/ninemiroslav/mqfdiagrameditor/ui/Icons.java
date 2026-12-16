package io.github.ninemiroslav.mqfdiagrameditor.ui;

import javax.swing.Icon;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Icone vettoriali disegnate con Java2D: nessuna dipendenza da immagini esterne
 * e colori adattati automaticamente al tema chiaro/scuro.
 */
public final class Icons {

    private Icons() {
    }

    public static Icon of(String name) {
        return new VectorIcon(name, 16, null);
    }

    public static Icon of(String name, int size) {
        return new VectorIcon(name, size, null);
    }

    public static Icon of(String name, int size, Color fixedColor) {
        return new VectorIcon(name, size, fixedColor);
    }

    /**
     * Icona "Esporta" con un piccolo chevron: indica che il pulsante apre un menu
     * con i formati disponibili (PNG / SVG).
     */
    public static Icon exportMenu(int height) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return Math.max(1, Math.round(height * 19.0f / 16.0f));
            }

            @Override
            public int getIconHeight() {
                return height;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                    double scale = height / 16.0;
                    g2.translate(x, y);
                    g2.scale(scale, scale);
                    g2.setColor(resolveIconColor(c, null));
                    g2.setStroke(new BasicStroke(height >= 32 ? 1.2f : 1.55f,
                            BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    VectorIcon.paintArrowTray(g2, true);
                    g2.draw(new Line2D.Double(15.4, 6.3, 17.0, 8.1));
                    g2.draw(new Line2D.Double(17.0, 8.1, 18.6, 6.3));
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    static Color resolveIconColor(Component c, Color fixedColor) {
        if (fixedColor != null) {
            return fixedColor;
        }
        if (c != null && !c.isEnabled()) {
            Color disabled = UIManager.getColor("Label.disabledForeground");
            if (disabled != null) {
                return disabled;
            }
        }
        if (c != null && c.getForeground() != null) {
            return c.getForeground();
        }
        Color fallback = UIManager.getColor("Label.foreground");
        return fallback != null ? fallback : Color.DARK_GRAY;
    }

    public static Image appIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        float pad = size * 0.05f;
        float arc = size * 0.24f;
        g.setPaint(new GradientPaint(0, 0, new Color(0x7C6CF2), size, size, new Color(0x4834D4)));
        g.fill(new RoundRectangle2D.Float(pad, pad, size - 2 * pad, size - 2 * pad, arc, arc));

        g.setColor(Color.WHITE);
        float stroke = Math.max(2f, size * 0.065f);
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float w = size;
        // Nodo superiore
        g.draw(new RoundRectangle2D.Float(w * 0.34f, w * 0.20f, w * 0.32f, w * 0.18f, w * 0.07f, w * 0.07f));
        // Connettori
        g.draw(new Line2D.Float(w * 0.50f, w * 0.38f, w * 0.50f, w * 0.50f));
        g.draw(new Line2D.Float(w * 0.27f, w * 0.50f, w * 0.73f, w * 0.50f));
        g.draw(new Line2D.Float(w * 0.27f, w * 0.50f, w * 0.27f, w * 0.61f));
        g.draw(new Line2D.Float(w * 0.73f, w * 0.50f, w * 0.73f, w * 0.61f));
        // Nodi inferiori
        g.draw(new RoundRectangle2D.Float(w * 0.12f, w * 0.61f, w * 0.30f, w * 0.19f, w * 0.07f, w * 0.07f));
        g.draw(new RoundRectangle2D.Float(w * 0.58f, w * 0.61f, w * 0.30f, w * 0.19f, w * 0.07f, w * 0.07f));
        g.dispose();
        return image;
    }

    private static final class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color fixedColor;

        private VectorIcon(String name, int size, Color fixedColor) {
            this.name = name;
            this.size = size;
            this.fixedColor = fixedColor;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                double scale = size / 16.0;
                g2.translate(x, y);
                g2.scale(scale, scale);
                g2.setColor(resolveIconColor(c, fixedColor));
                float strokeWidth = size >= 32 ? 1.2f : 1.55f;
                g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                paintShape(g2);
            } finally {
                g2.dispose();
            }
        }

        private void paintShape(Graphics2D g) {
            switch (name) {
                case "new" -> paintNew(g);
                case "open" -> paintOpen(g);
                case "save" -> paintArrowTray(g, false);
                case "export" -> paintArrowTray(g, true);
                case "sun" -> paintSun(g);
                case "moon" -> paintMoon(g);
                case "alert" -> paintAlert(g);
                case "diagram" -> paintDiagram(g);
                default -> {
                    // Icona sconosciuta: quadrato vuoto.
                }
            }
        }

        private static void paintNew(Graphics2D g) {
            Path2D page = new Path2D.Double();
            page.moveTo(4.5, 2.5);
            page.lineTo(9.3, 2.5);
            page.lineTo(12.5, 5.7);
            page.lineTo(12.5, 12.5);
            page.quadTo(12.5, 13.5, 11.5, 13.5);
            page.lineTo(4.5, 13.5);
            page.quadTo(3.5, 13.5, 3.5, 12.5);
            page.lineTo(3.5, 3.5);
            page.quadTo(3.5, 2.5, 4.5, 2.5);
            page.closePath();
            g.draw(page);
            g.draw(new Line2D.Double(9.3, 2.5, 9.3, 5.7));
            g.draw(new Line2D.Double(9.3, 5.7, 12.5, 5.7));
            g.draw(new Line2D.Double(8.0, 8.2, 8.0, 11.4));
            g.draw(new Line2D.Double(6.4, 9.8, 9.6, 9.8));
        }

        private static void paintOpen(Graphics2D g) {
            Path2D folder = new Path2D.Double();
            folder.moveTo(2.5, 12.5);
            folder.lineTo(2.5, 4.0);
            folder.quadTo(2.5, 3.0, 3.5, 3.0);
            folder.lineTo(6.1, 3.0);
            folder.lineTo(7.7, 4.8);
            folder.lineTo(12.5, 4.8);
            folder.quadTo(13.5, 4.8, 13.5, 5.8);
            folder.lineTo(13.5, 12.5);
            folder.closePath();
            g.draw(folder);
            g.draw(new Line2D.Double(2.5, 7.0, 13.5, 7.0));
        }

        private static void paintArrowTray(Graphics2D g, boolean up) {
            Path2D tray = new Path2D.Double();
            tray.moveTo(2.8, 10.8);
            tray.lineTo(2.8, 12.4);
            tray.quadTo(2.8, 13.3, 3.7, 13.3);
            tray.lineTo(12.3, 13.3);
            tray.quadTo(13.2, 13.3, 13.2, 12.4);
            tray.lineTo(13.2, 10.8);
            g.draw(tray);
            if (up) {
                g.draw(new Line2D.Double(8.0, 10.0, 8.0, 3.0));
                g.draw(new Line2D.Double(5.3, 5.7, 8.0, 3.0));
                g.draw(new Line2D.Double(10.7, 5.7, 8.0, 3.0));
            } else {
                g.draw(new Line2D.Double(8.0, 2.8, 8.0, 9.8));
                g.draw(new Line2D.Double(5.3, 7.1, 8.0, 9.8));
                g.draw(new Line2D.Double(10.7, 7.1, 8.0, 9.8));
            }
        }

        private static void paintSun(Graphics2D g) {
            g.draw(new Ellipse2D.Double(5.1, 5.1, 5.8, 5.8));
            for (int k = 0; k < 8; k++) {
                double angle = Math.toRadians(k * 45.0);
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                g.draw(new Line2D.Double(8 + cos * 5.1, 8 + sin * 5.1, 8 + cos * 6.7, 8 + sin * 6.7));
            }
        }

        private static void paintMoon(Graphics2D g) {
            Area crescent = new Area(new Ellipse2D.Double(2.2, 2.2, 11.6, 11.6));
            crescent.subtract(new Area(new Ellipse2D.Double(5.6, 0.9, 10.8, 10.8)));
            g.fill(crescent);
        }

        private static void paintAlert(Graphics2D g) {
            g.draw(new Ellipse2D.Double(1.8, 1.8, 12.4, 12.4));
            g.draw(new Line2D.Double(8.0, 4.6, 8.0, 8.9));
            g.fill(new Ellipse2D.Double(7.1, 10.6, 1.8, 1.8));
        }

        private static void paintDiagram(Graphics2D g) {
            g.draw(new RoundRectangle2D.Double(5.0, 1.8, 6.0, 3.2, 1.2, 1.2));
            g.draw(new Line2D.Double(8.0, 5.0, 8.0, 7.2));
            g.draw(new Line2D.Double(4.0, 7.2, 12.0, 7.2));
            g.draw(new Line2D.Double(4.0, 7.2, 4.0, 9.4));
            g.draw(new Line2D.Double(12.0, 7.2, 12.0, 9.4));
            g.draw(new RoundRectangle2D.Double(1.6, 9.4, 4.8, 4.0, 1.2, 1.2));
            g.draw(new RoundRectangle2D.Double(9.6, 9.4, 4.8, 4.0, 1.2, 1.2));
        }
    }
}
