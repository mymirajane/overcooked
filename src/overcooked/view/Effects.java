package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import overcooked.model.item.IngredientType;

/** Lightweight pixel particle system for chopping crumbs, steam, and sparkles. */
final class Effects {

    private static final class Particle {
        double x;
        double y;
        double vx;
        double vy;
        double life;
        final double maxLife;
        final int size;
        final Color color;

        Particle(double x, double y, double vx, double vy, double maxLife, int size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = maxLife;
            this.maxLife = maxLife;
            this.size = size;
            this.color = color;
        }
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    void spawnChopCrumbs(double x, double y, IngredientType type) {
        Color color = ingredientColor(type);
        for (int i = 0; i < 4; i++) {
            double vx = (random.nextDouble() - 0.5) * 32;
            double vy = -12 - random.nextDouble() * 18;
            particles.add(new Particle(x, y, vx, vy, 0.35 + random.nextDouble() * 0.2, 2, color));
        }
    }

    void spawnSteam(double x, double y, boolean burning) {
        Color color = burning ? new Color(0x5A5266) : new Color(0xFFFDF5);
        double vx = (random.nextDouble() - 0.5) * 8;
        double vy = -14 - random.nextDouble() * 10;
        particles.add(new Particle(x, y, vx, vy, 0.55, 2, color));
    }

    void spawnSparkle(double x, double y) {
        for (int i = 0; i < 8; i++) {
            double angle = (Math.PI * 2 * i) / 8.0;
            double speed = 18 + random.nextDouble() * 14;
            particles.add(new Particle(
                    x, y,
                    Math.cos(angle) * speed,
                    Math.sin(angle) * speed,
                    0.45, 2, Theme.ACCENT));
        }
    }

    void update(double dt) {
        for (Iterator<Particle> it = particles.iterator(); it.hasNext();) {
            Particle p = it.next();
            p.life -= dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy += 28 * dt;
            if (p.life <= 0) {
                it.remove();
            }
        }
    }

    void draw(Graphics2D g) {
        for (Particle p : particles) {
            float ratio = (float) Math.max(0.0, Math.min(1.0, p.life / p.maxLife));
            g.setColor(new Color(
                    p.color.getRed(),
                    p.color.getGreen(),
                    p.color.getBlue(),
                    Math.round(ratio * 220)));
            g.fillRect((int) Math.round(p.x), (int) Math.round(p.y), p.size, p.size);
        }
    }

    private static Color ingredientColor(IngredientType type) {
        if (type == null) {
            return Theme.CREAM;
        }
        return switch (type) {
            case LETTUCE -> new Color(0x63C74D);
            case TOMATO -> new Color(0xE43B44);
            case BREAD -> new Color(0xE8A95B);
            case MEAT -> new Color(0xC85A53);
            case CHEESE -> new Color(0xFFD447);
        };
    }
}