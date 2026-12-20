package de.tum.cit.fop.platformer.obstacles;

import de.tum.cit.fop.platformer.entities.PlayerMech;

public class Ice extends Obstacle{
    public static final float HEIGHT = 8f;
    public static final float WIDTH = 24f;

    public Ice(float x,float y) {
        super(x,y);
    }

    @Override
    public void mechanism(PlayerMech player) {
        player.launchHorizontal(1.35f);
    }

}
