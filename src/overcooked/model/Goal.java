package overcooked.model;

/** Polymorphic level objective updated every frame by GameWorld. */
public interface Goal {

    String describe();

    boolean isMet();

    void update(GameWorld world);
}