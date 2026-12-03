package overcooked.model.order;

/** Observer tính điểm. */
public class ScoreBoard implements OrderListener {
    private int score;
    private int completed;
    private int missed;

    @Override
    public void onOrderCompleted(Order order, int points) {
        score += points;
        completed++;
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        score = Math.max(0, score - penalty);
        missed++;
    }

    @Override
    public void onWrongDish(int penalty) {
        score = Math.max(0, score - penalty);
    }

    public int getScore() {
        return score;
    }

    public int getCompleted() {
        return completed;
    }

    public int getMissed() {
        return missed;
    }

    public int stars() {
        if (score >= 300) {
            return 3;
        }
        if (score >= 180) {
            return 2;
        }
        return score >= 80 ? 1 : 0;
    }

    public int stars(int[] thresholds) {
        if (score >= thresholds[2]) {
            return 3;
        }
        if (score >= thresholds[1]) {
            return 2;
        }
        return score >= thresholds[0] ? 1 : 0;
    }
}
