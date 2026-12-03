package overcooked.input;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

import overcooked.model.PlayerInput;

/**
 * Translates AWT keyboard events into immutable {@link PlayerInput} snapshots.
 * Movement keys are held-state; interact is edge-triggered once per key press.
 */
public final class KeyboardInput extends KeyAdapter {
    private final Set<Integer> heldKeys = new HashSet<>();
    private final Set<Integer> pendingInteract = new HashSet<>();

    @Override
    public synchronized void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (heldKeys.add(code)) {
            pendingInteract.add(code);
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        heldKeys.remove(code);
        pendingInteract.remove(code);
    }

    public synchronized PlayerInput poll(KeyScheme scheme) {
        boolean up = anyHeld(scheme.up());
        boolean down = anyHeld(scheme.down());
        boolean left = anyHeld(scheme.left());
        boolean right = anyHeld(scheme.right());
        boolean interact = consumeAny(scheme.interact());
        boolean work = anyHeld(scheme.work());
        return new PlayerInput(up, down, left, right, interact, work);
    }

    public synchronized void clear() {
        heldKeys.clear();
        pendingInteract.clear();
    }

    private boolean anyHeld(int[] codes) {
        for (int code : codes) {
            if (heldKeys.contains(code)) {
                return true;
            }
        }
        return false;
    }

    private boolean consumeAny(int[] codes) {
        boolean triggered = false;
        for (int code : codes) {
            if (pendingInteract.remove(code)) {
                triggered = true;
            }
        }
        return triggered;
    }
}