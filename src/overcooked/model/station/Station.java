package overcooked.model.station;

import overcooked.model.Player;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;

/**
 * Parent class for all kitchen stations. Default {@link #interact} handles pick up / place / merge;
 * specialized stations override only what differs.
 */
public abstract class Station implements Interactable {
    private final int col;
    private final int row;
    private Item item;

    protected Station(int col, int row) {
        this.col = col;
        this.row = row;
    }

    @Override
    public void interact(Player player) {
        Item held = player.getHeld();
        if (held == null) {
            player.setHeld(item);
            item = null;
        } else if (item == null) {
            if (accepts(held)) {
                item = held;
                player.setHeld(null);
            }
        } else if (item.absorb(held)) {
            player.setHeld(null);
        } else if (held.absorb(item)) {
            item = null;
        }
    }

    protected boolean accepts(Item candidate) {
        return true;
    }

    /** Player holds the work key (empty-handed by default). @return true if work was performed. */
    public boolean work(double dt) {
        return false;
    }

    public boolean work(Player player, double dt) {
        return player.getHeld() == null && work(dt);
    }

    public void update(double dt) {
    }

    public abstract StationKind kind();

    public IngredientType supplies() {
        return null;
    }

    public Item getItem() {
        return item;
    }

    protected void setItem(Item item) {
        this.item = item;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }
}