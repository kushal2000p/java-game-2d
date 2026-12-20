package de.tum.cit.fop.platformer.obstacles;

import de.tum.cit.fop.platformer.entities.PlayerMech;

public class Snow extends Obstacle{
    public static float HEIGHT = 12f;
    public static float WIDTH = 28f;

    public Snow(float x, float y) {
        super(x,y);
    }

    @Override
    public void mechanism(PlayerMech player) {
        player.launchVertical(0.185f);
    }
}
