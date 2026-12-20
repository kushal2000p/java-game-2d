package de.tum.cit.fop.platformer.obstacles;

import de.tum.cit.fop.platformer.entities.PlayerMech;

public class Upstream extends Obstacle{
    public static final float HEIGHT = 48f;
    public static final float WIDTH = 32f;
    private float multiplier;

    public Upstream(float x, float y, float multiplier) {
        super(x,y);
        if (multiplier <0)  {
            //The upstream shouldn't push you down.
            this.multiplier = multiplier * (-1);
        }
        else if (multiplier == 0)  {
            //We have snow for that
            this.multiplier = 1.2f;
        }
        else {
            this.multiplier = multiplier;
        }
    }


    @Override
    public void mechanism(PlayerMech player) {
        player.launchVertical(multiplier);
    }
}
