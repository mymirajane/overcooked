package overcooked.model;

public class DeliverCountGoal implements Goal {
    private final int target;
    private boolean met;

    public DeliverCountGoal(int target) {
        this.target = target;
    }

    @Override
    public String describe() {
        return "Deliver at least " + target + " dishes";
    }

    @Override
    public boolean isMet() {
        return met;
    }

    @Override
    public void update(GameWorld world) {
        met = world.getScoreBoard().getCompleted() >= target;
    }
}