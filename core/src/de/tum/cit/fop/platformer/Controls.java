package de.tum.cit.fop.platformer;



import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

import java.util.HashSet;
import java.util.Set;

/** Configurable game keys saved as JSON in libGDX preferences. */
final class Controls {
    enum Action {
        LEFT("Move left", Input.Keys.A, Input.Keys.LEFT),
        RIGHT("Move right", Input.Keys.D, Input.Keys.RIGHT),
        JUMP("Jump", Input.Keys.SPACE, Input.Keys.W, Input.Keys.UP),
        CROUCH("Crouch", Input.Keys.S, Input.Keys.DOWN),
        SPRINT("Sprint", Input.Keys.SHIFT_LEFT, Input.Keys.SHIFT_RIGHT),
        REWIND("Time Watch", Input.Keys.T),
        RETRY("Retry", Input.Keys.R);

        final String label;
        final int[] defaults;

        Action(String label, int... defaults) {
            this.label = label;
            this.defaults = defaults;
        }
    }

    private final Preferences preferences = Gdx.app.getPreferences("mecha-men-controls");
    private final Json json = new Json();
    private int[] keys = new int[Action.values().length];

    Controls() {
        String saved = preferences.getString("bindings", "");
        if (!saved.isEmpty()) {
            try {
                int[] loaded = json.fromJson(int[].class, saved);
                if (valid(loaded)) keys = loaded;
            } catch (RuntimeException error) {
                Gdx.app.log("Controls", "Could not read saved controls", error);
            }
        }
    }

    boolean held(Action action) {
        for (int key : activeKeys(action)) {
            if (Gdx.input.isKeyPressed(key)) return true;
        }
        return false;
    }

    boolean pressed(Action action) {
        for (int key : activeKeys(action)) {
            if (Gdx.input.isKeyJustPressed(key)) return true;
        }
        return false;
    }

    String keyName(Action action) {
        return Input.Keys.toString(activeKeys(action)[0]);
    }

    boolean bind(Action action, int key) {
        if (!assign(action, key)) return false;
        save();
        return true;
    }

    private boolean assign(Action action, int key) {
        if (key == 0) return false;
        int[] updated = keys.clone();
        updated[action.ordinal()] = key;
        if (!valid(updated)) return false;
        keys = updated;
        return true;
    }

    private boolean valid(int[] candidate) {
        if (candidate == null || candidate.length != Action.values().length) return false;
        Set<Integer> used = new HashSet<>();
        for (Action action : Action.values()) {
            int binding = candidate[action.ordinal()];
            int[] effective = binding == 0 ? action.defaults : new int[]{binding};
            for (int key : effective) {
                if (key < 1 || key > 255 || key == Input.Keys.ESCAPE || !used.add(key)) return false;
            }
        }
        return true;
    }

    void reset() {
        keys = new int[Action.values().length];
        save();
    }

    private int[] activeKeys(Action action) {
        int custom = keys[action.ordinal()];
        return custom == 0 ? action.defaults : new int[]{custom};
    }

    private void save() {
        preferences.putString("bindings", json.toJson(keys));
        preferences.flush();
    }
}

