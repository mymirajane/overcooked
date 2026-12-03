package overcooked.view;

import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.item.Extinguisher;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.ItemVisitor;
import overcooked.model.item.Plate;
import overcooked.model.item.Stage;
import overcooked.view.pixel.Sprite;

/** Visitor implementation that renders items (ingredients, assembled plates, and extinguishers). */
final class ItemPainter implements ItemVisitor {
    private Graphics2D g;
    private int cx;
    private int cy;

    void draw(Graphics2D g, Item item, int centerX, int centerY) {
        if (item == null) {
            return;
        }
        this.g = g;
        this.cx = centerX;
        this.cy = centerY;
        item.accept(this);
    }

    @Override
    public void visit(Ingredient ingredient) {
        Sprite sprite = spriteFor(ingredient.getType(), ingredient.getStage());
        sprite.drawCentered(g, cx, cy);
    }

    @Override
    public void visit(Plate plate) {
        Sprites.PLATE.drawCentered(g, cx, cy + 2);
        List<IngredientKey> contents = plate.contents();
        if (contents.isEmpty()) {
            return;
        }

        boolean hasBread = containsType(contents, IngredientType.BREAD);
        if (hasBread) {
            int y = cy + 1;
            Sprites.BUN_BOTTOM.drawCentered(g, cx, y);
            y -= 2;
            for (IngredientKey key : contents) {
                if (key.type() == IngredientType.BREAD) {
                    continue;
                }
                Sprite layer = burgerLayerFor(key.type());
                if (layer != null) {
                    layer.drawCentered(g, cx, y);
                    y -= 2;
                }
            }
            Sprites.BUN_TOP.drawCentered(g, cx, y - 1);
        } else {
            int offsetX = -(contents.size() - 1) * 2;
            for (IngredientKey key : contents) {
                Sprite mini = miniSpriteFor(key.type());
                mini.drawCentered(g, cx + offsetX, cy - 1);
                offsetX += 4;
            }
        }
    }

    @Override
    public void visit(Extinguisher extinguisher) {
        Sprites.EXTINGUISHER.drawCentered(g, cx, cy);
    }

    static Sprite spriteFor(IngredientType type, Stage stage) {
        return switch (type) {
            case LETTUCE -> stage == Stage.RAW ? Sprites.LETTUCE : Sprites.LETTUCE_CHOPPED;
            case TOMATO -> stage == Stage.RAW ? Sprites.TOMATO : Sprites.TOMATO_CHOPPED;
            case BREAD -> Sprites.BREAD;
            case MEAT -> switch (stage) {
                case RAW -> Sprites.MEAT;
                case CHOPPED -> Sprites.MEAT_CHOPPED;
                case COOKED -> Sprites.MEAT_COOKED;
                case BURNT -> Sprites.MEAT_BURNT;
            };
            case CHEESE -> Sprites.CHEESE;
        };
    }

    static Sprite miniSpriteFor(IngredientType type) {
        return switch (type) {
            case LETTUCE -> Sprites.MINI_LETTUCE;
            case TOMATO -> Sprites.MINI_TOMATO;
            case BREAD -> Sprites.MINI_BREAD;
            case MEAT -> Sprites.MINI_MEAT;
            case CHEESE -> Sprites.MINI_CHEESE;
        };
    }

    private static Sprite burgerLayerFor(IngredientType type) {
        return switch (type) {
            case LETTUCE -> Sprites.LAYER_LETTUCE;
            case TOMATO -> Sprites.LAYER_TOMATO;
            case MEAT -> Sprites.LAYER_PATTY;
            case CHEESE -> Sprites.LAYER_CHEESE;
            case BREAD -> null;
        };
    }

    private static boolean containsType(List<IngredientKey> contents, IngredientType target) {
        for (IngredientKey key : contents) {
            if (key.type() == target) {
                return true;
            }
        }
        return false;
    }
}