package overcooked.model.item;

import java.util.List;

/**
 * Composite Pattern: nguyên liệu đơn lẻ (lá) và đĩa thức ăn (nhánh) đều
 * trả lời được câu hỏi "bên trong có những gì".
 */
public interface FoodComponent {

    void collectKeys(List<IngredientKey> out);
}
