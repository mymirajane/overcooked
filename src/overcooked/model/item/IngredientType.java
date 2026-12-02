package overcooked.model.item;

public enum IngredientType {
    LETTUCE("Xà lách", true, false),
    TOMATO("Cà chua", true, false),
    BREAD("Bánh mì", false, false),
    MEAT("Thịt", true, true);

    private final String label;
    private final boolean choppable;
    private final boolean cookable;

    IngredientType(String label, boolean choppable, boolean cookable) {
        this.label = label;
        this.choppable = choppable;
        this.cookable = cookable;
    }

    public String label() {
        return label;
    }

    /** Có cần thái trước khi dùng không. */
    public boolean isChoppable() {
        return choppable;
    }

    /** Có cần nấu sau khi thái không. */
    public boolean isCookable() {
        return cookable;
    }
}
