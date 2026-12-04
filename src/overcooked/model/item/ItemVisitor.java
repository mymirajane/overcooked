package overcooked.model.item;

public interface ItemVisitor {

    void visit(Ingredient ingredient);
    void visit(Plate plate);
    void visit(Extinguisher extinguisher);
}
