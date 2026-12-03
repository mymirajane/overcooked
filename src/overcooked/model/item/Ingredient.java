package overcooked.model.item;

import java.util.List;

import overcooked.model.item.state.IngredientState;
import overcooked.model.item.state.RawState;

/** Context của State Pattern: mọi hành vi phụ thuộc trạng thái đều uỷ quyền cho {@code state}. */
public class Ingredient extends Item {
    private final IngredientType type;
    private IngredientState state = RawState.INSTANCE;
    private double elapsed; // thời gian đã thái / nấu ở trạng thái hiện tại

    public Ingredient(IngredientType type) {
        this.type = type;
    }

    /** Cộng dồn thời gian; đủ {@code duration} giây thì chuyển sang {@code next}. */
    public void advance(double dt, double duration, IngredientState next) {
        elapsed += dt;
        if (elapsed >= duration) {
            state = next;
            elapsed = 0;
        }
    }

    @Override
    boolean addTo(Plate plate) {
        return plate.add(this);
    }

    @Override
    public boolean isChoppable() {
        return state.canChop(type);
    }

    @Override
    public boolean isCookable() {
        return state.canCook(type);
    }

    public boolean isPlateable() {
        return state.canPlate(type);
    }

    @Override
    public void chop(double dt) {
        state.chop(this, dt);
    }

    @Override
    public void cook(double dt) {
        state.cook(this, dt);
    }

    @Override
    public double progress() {
        return state.progress(elapsed);
    }

    @Override
    public void collectKeys(List<IngredientKey> out) {
        out.add(new IngredientKey(type, state.stage()));
    }

    @Override
    public void accept(ItemVisitor visitor) {
        visitor.visit(this);
    }

    public IngredientType getType() {
        return type;
    }

    public Stage getStage() {
        return state.stage();
    }
}
