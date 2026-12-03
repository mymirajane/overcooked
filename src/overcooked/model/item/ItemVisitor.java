package overcooked.model.item;

/** Visitor Pattern: tầng view vẽ từng loại vật phẩm mà model không cần biết về đồ họa. */
public interface ItemVisitor {

    void visit(Ingredient ingredient);

    void visit(Plate plate);
}
