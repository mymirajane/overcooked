package overcooked.model;

public class NoMissedOrderGoal implements Goal {
    private boolean failed;

    @Override
    public String describe() {
        return "Do not miss any orders";
    }

    @Override
    public boolean isMet() {
        return !failed;
    }

    @Override
    public void update(GameWorld world) {
        if (world.getScoreBoard().getMissed() > 0) {
            failed = true;
        }
    }
}