package overcooked.model.item;

/** Một dòng trong công thức: loại nguyên liệu + trạng thái yêu cầu. */
public record IngredientKey(IngredientType type, Stage stage) {
}
