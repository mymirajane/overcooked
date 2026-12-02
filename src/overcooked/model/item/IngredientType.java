package overcooked.model.item;

public enum IngredientType {
    LETTUCE("Lettuce", true, false),
    TOMATO("Tomato", true, false),
    BREAD("Bread", false, false),
    MEAT("Meat", true, true),
    CHEESE("Cheese", true, false);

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

    /** Whether this ingredient needs to be chopped before use. */
    public boolean isChoppable() {
        return choppable;
    }

    /** Whether this ingredient needs to be cooked after chopping. */
    public boolean isCookable() {
        return cookable;
    }
}