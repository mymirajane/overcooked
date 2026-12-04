package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;
import overcooked.view.pixel.PixelFont;

/** Floating score/feedback popups triggered by order events or player actions. */
final class PopupFeed implements OrderListener {

    private static final class Popup {
        final String text;
        final Color color;
        double x;
        double y;
        double life;
        final double maxLife;

        Popup(String text, Color color, double x, double y, double maxLife) {
            this.text = text;
            this.color = color;
            this.x = x;
            this.y = y;
            this.life = maxLife;
            this.maxLife = maxLife;
        }
    }

    private final List<Popup> popups = new ArrayList<>();

    void add(String text, Color color, double x, double y) {
        popups.add(new Popup(text, color, x, y, 1.3));
    }

    void update(double dt) {
        for (Iterator<Popup> it = popups.iterator(); it.hasNext();) {
            Popup p = it.next();
            p.life -= dt;
            p.y -= 14.0 * dt;
            if (p.life <= 0) {
                it.remove();
            }
        }
    }

    void draw(Graphics2D g) {
        for (Popup p : popups) {
            float alpha = (float) Math.max(0.0, Math.min(1.0, p.life / (p.maxLife * 0.4)));
            Color c = new Color(
                    p.color.getRed(),
                    p.color.getGreen(),
                    p.color.getBlue(),
                    Math.round(alpha * 255));
            PixelFont.centered(g, p.text, (int) Math.round(p.x), (int) Math.round(p.y), c, 1);
        }
    }

    @Override
    public void onOrderCompleted(Order order, int points) {
        add("+" + points, Theme.GOOD, Theme.WIDTH / 2.0, Theme.KITCHEN_Y + 28);
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        add("-" + penalty + " MISSED", Theme.BAD, Theme.WIDTH / 2.0, Theme.KITCHEN_Y + 38);
    }

    @Override
    public void onWrongDish(int penalty) {
        add("-" + penalty + " WRONG", Theme.WARN, Theme.WIDTH / 2.0, Theme.KITCHEN_Y + 38);
    }
}