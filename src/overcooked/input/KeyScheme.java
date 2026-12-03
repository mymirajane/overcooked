package overcooked.input;

import java.awt.event.KeyEvent;

/**
 * Key bindings for each chef on a shared keyboard.
 * Allows multiple keys to be mapped to the same action.
 */
public record KeyScheme(
        int[] up,
        int[] down,
        int[] left,
        int[] right,
        int[] interact,
        int[] work
) {
    /** Player 1 (prep area): WASD to move, E to pick up/drop, F to chop or extinguish fire. */
    public static final KeyScheme PLAYER_ONE = new KeyScheme(
            new int[]{KeyEvent.VK_W},
            new int[]{KeyEvent.VK_S},
            new int[]{KeyEvent.VK_A},
            new int[]{KeyEvent.VK_D},
            new int[]{KeyEvent.VK_E},
            new int[]{KeyEvent.VK_F}
    );

    /** Player 2 (cooking & delivery area): Arrow keys to move, Enter/Period to pick up/drop, Shift/Slash to act. */
    public static final KeyScheme PLAYER_TWO = new KeyScheme(
            new int[]{KeyEvent.VK_UP},
            new int[]{KeyEvent.VK_DOWN},
            new int[]{KeyEvent.VK_LEFT},
            new int[]{KeyEvent.VK_RIGHT},
            new int[]{KeyEvent.VK_ENTER, KeyEvent.VK_PERIOD},
            new int[]{KeyEvent.VK_SHIFT, KeyEvent.VK_SLASH}
    );
}