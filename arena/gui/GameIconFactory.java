package arena.gui;

import arena.characters.CharacterType;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Creates small original fantasy icons without external image resources. */
public final class GameIconFactory {

    private static final Map<CharacterType, Map<Integer, Icon>> CHARACTER_CACHE = new HashMap<>();

    private GameIconFactory() {
    }

    public static Icon character(CharacterType type, int size) {
        if (type == null) {
            throw new IllegalArgumentException("Character type is required.");
        }
        int safeSize = Math.max(36, size);
        return CHARACTER_CACHE
                .computeIfAbsent(type, ignored -> new HashMap<>())
                .computeIfAbsent(safeSize, ignored -> new ImageIcon(createCharacter(type, safeSize)));
    }

    private static BufferedImage createCharacter(CharacterType type, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = prepare(image);
        double scale = size / 128.0;
        graphics.scale(scale, scale);

        Color cloak = switch (type) {
            case MAGE -> new Color(113, 79, 164);
            case ARCHER -> new Color(54, 122, 82);
            default -> new Color(63, 86, 116);
        };
        Color trim = switch (type) {
            case MAGE -> new Color(212, 181, 102);
            case ARCHER -> new Color(196, 143, 70);
            default -> new Color(180, 193, 207);
        };

        graphics.setColor(new Color(255, 255, 255, 42));
        graphics.fill(new Ellipse2D.Double(8, 7, 112, 112));
        graphics.setColor(new Color(0, 0, 0, 35));
        graphics.fill(new Ellipse2D.Double(18, 101, 92, 16));

        graphics.setColor(cloak);
        Path2D.Double shoulders = new Path2D.Double();
        shoulders.moveTo(20, 112);
        shoulders.quadTo(25, 72, 64, 68);
        shoulders.quadTo(103, 72, 108, 112);
        shoulders.closePath();
        graphics.fill(shoulders);

        graphics.setColor(new Color(238, 194, 153));
        graphics.fill(new Ellipse2D.Double(42, 34, 44, 47));
        graphics.setColor(new Color(72, 45, 38));
        graphics.fill(new Ellipse2D.Double(43, 31, 42, 20));

        switch (type) {
            case WARRIOR -> drawWarrior(graphics, cloak, trim);
            case MAGE -> drawMage(graphics, cloak, trim);
            case ARCHER -> drawArcher(graphics, cloak, trim);
            default -> drawGeneric(graphics, cloak, trim);
        }

        graphics.setColor(new Color(35, 34, 39));
        graphics.fill(new Ellipse2D.Double(53, 54, 5, 5));
        graphics.fill(new Ellipse2D.Double(70, 54, 5, 5));
        graphics.setColor(new Color(143, 76, 68));
        graphics.drawArc(57, 61, 14, 9, 200, 140);
        graphics.dispose();
        return image;
    }

    private static void drawWarrior(Graphics2D graphics, Color cloak, Color trim) {
        graphics.setColor(new Color(104, 119, 140));
        graphics.fill(new Arc2D.Double(37, 25, 54, 45, 0, 180, Arc2D.PIE));
        graphics.setColor(trim);
        graphics.setStroke(new BasicStroke(4));
        graphics.drawLine(64, 22, 64, 70);
        graphics.drawLine(43, 46, 85, 46);
        graphics.setColor(new Color(198, 208, 221));
        graphics.fill(new Rectangle2D.Double(96, 53, 7, 46));
        graphics.setColor(new Color(230, 237, 245));
        Path2D.Double blade = new Path2D.Double();
        blade.moveTo(99, 36);
        blade.lineTo(105, 55);
        blade.lineTo(99, 80);
        blade.lineTo(93, 55);
        blade.closePath();
        graphics.fill(blade);
        graphics.setColor(cloak.darker());
        graphics.fill(new Rectangle2D.Double(34, 83, 60, 9));
    }

    private static void drawMage(Graphics2D graphics, Color cloak, Color trim) {
        graphics.setColor(cloak);
        Path2D.Double hood = new Path2D.Double();
        hood.moveTo(34, 58);
        hood.quadTo(34, 18, 64, 15);
        hood.quadTo(95, 20, 94, 58);
        hood.lineTo(82, 43);
        hood.quadTo(64, 32, 46, 43);
        hood.closePath();
        graphics.fill(hood);
        graphics.setColor(trim);
        graphics.setStroke(new BasicStroke(3));
        graphics.drawLine(99, 34, 99, 106);
        graphics.setColor(new Color(255, 224, 125));
        graphics.fill(new Ellipse2D.Double(92, 26, 14, 14));
        graphics.setColor(trim);
        graphics.fill(new Ellipse2D.Double(38, 84, 52, 8));
    }

    private static void drawArcher(Graphics2D graphics, Color cloak, Color trim) {
        graphics.setColor(cloak.darker());
        Path2D.Double hood = new Path2D.Double();
        hood.moveTo(34, 56);
        hood.quadTo(36, 18, 64, 17);
        hood.quadTo(92, 20, 94, 56);
        hood.lineTo(80, 42);
        hood.quadTo(64, 33, 47, 43);
        hood.closePath();
        graphics.fill(hood);
        graphics.setColor(trim);
        graphics.setStroke(new BasicStroke(4));
        graphics.draw(new Arc2D.Double(91, 33, 34, 64, 90, 180, Arc2D.OPEN));
        graphics.drawLine(108, 36, 108, 96);
        graphics.setStroke(new BasicStroke(2));
        graphics.drawLine(102, 38, 102, 93);
        graphics.drawLine(102, 61, 91, 50);
        graphics.setColor(new Color(213, 179, 121));
        graphics.fill(new Rectangle2D.Double(34, 84, 60, 8));
    }

    private static void drawGeneric(Graphics2D graphics, Color cloak, Color trim) {
        graphics.setColor(cloak.darker());
        graphics.fill(new Rectangle2D.Double(34, 83, 60, 9));
        graphics.setColor(trim);
        graphics.fill(new Rectangle2D.Double(48, 25, 32, 7));
    }

    private static Graphics2D prepare(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED);
        graphics.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 20),
                image.getWidth(), image.getHeight(), new Color(255, 255, 255, 0)));
        return graphics;
    }
}
