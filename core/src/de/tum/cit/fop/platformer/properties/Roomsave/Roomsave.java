package de.tum.cit.fop.platformer.properties.Roomsave;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

public final class Roomsave {
    private static final String PREFERENCES = "mecha-men-room";
    private static final String SLOT = "save-slot";

    public int version = 1;
    public String room;
    public String checkpoint;
    public boolean watchUsed;
    public boolean checkpointLocked;
    public int totalDeaths;

    public static boolean exists() {
        return preferences().contains(SLOT);
    }

    public static Roomsave read(Json json) {
        String saved = preferences().getString(SLOT, "");
        return saved.isEmpty() ? null : json.fromJson(Roomsave.class, saved);
    }

    public void write(Json json) {
        preferences().putString(SLOT, json.toJson(this)).flush();
    }

    private static Preferences preferences() {
        return Gdx.app.getPreferences(PREFERENCES);
    }
}