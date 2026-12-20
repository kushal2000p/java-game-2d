package de.tum.cit.fop.platformer.obstacles;

import de.tum.cit.fop.platformer.entities.PlayerMech;

public class Water extends Obstacle{

    //Hey, this isn't right yet, it should span the entire map. Problem is we don't know the exact proportions of that level yet so these are placeholders.
    public static final float HEIGHT = 300f;
    public static final float WIDHT = 100f;

    public Water () {
        this.x = 0;
        this.y = 0;
    }


    @Override
    public void mechanism(PlayerMech player) {
        player.launchVertical(-0.375f);
    }
}
