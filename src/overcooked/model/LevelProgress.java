package overcooked.model;

/** Tracks unlocked stages and best star ratings; earning at least 1 star unlocks the next level. */
public class LevelProgress {
    private final boolean[] unlocked;
    private final int[] bestStars;

    public LevelProgress() {
        this(Level.ALL.size());
    }

    public LevelProgress(int levelCount) {
        this.unlocked = new boolean[levelCount];
        this.bestStars = new int[levelCount];
        if (levelCount > 0) {
            this.unlocked[0] = true;
        }
    }

    public void recordCompletion(int levelIndex, int stars) {
        if (levelIndex < 0 || levelIndex >= unlocked.length) {
            return;
        }
        bestStars[levelIndex] = Math.max(bestStars[levelIndex], stars);
        if (stars >= 1 && levelIndex + 1 < unlocked.length) {
            unlocked[levelIndex + 1] = true;
        }
    }

    public boolean isUnlocked(int levelIndex) {
        return levelIndex >= 0 && levelIndex < unlocked.length && unlocked[levelIndex];
    }

    public int bestStars(int levelIndex) {
        if (levelIndex < 0 || levelIndex >= bestStars.length) {
            return 0;
        }
        return bestStars[levelIndex];
    }

    public int levelCount() {
        return unlocked.length;
    }
}