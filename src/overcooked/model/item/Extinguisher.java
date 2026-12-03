package overcooked.model.item;

import java.util.List;

public class Extinguisher extends Item {

    @Override
    public void collectKeys(List<IngredientKey> out) {
       
    }

    @Override
    public Item discard() {
        return this; 
    }

    @Override
    public void accept(ItemVisitor visitor) {
        visitor.visit(this);
    }
}