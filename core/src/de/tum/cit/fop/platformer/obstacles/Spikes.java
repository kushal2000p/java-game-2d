package de.tum.cit.fop.platformer.obstacles;

import de.tum.cit.fop.platformer.entities.PlayerMech;

public class Spikes extends Obstacle{

    public static final float WIDTH = 32f;
    public static final float HEIGHT = 32f;

    public Spikes(float x, float y) {
        super(x, y);
    }

    public void update(float delta, PlayerMech player) {
        collision(player);
    }

    public void mechanism(PlayerMech player) {
        player.takeDamage();
    }

    /*
    public void check()
     */
}
