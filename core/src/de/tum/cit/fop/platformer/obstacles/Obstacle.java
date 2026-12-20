package de.tum.cit.fop.platformer.obstacles;
import de.tum.cit.fop.platformer.entities.*;

import de.tum.cit.fop.platformer.properties.Collision;

public abstract class Obstacle implements Collision{
    protected float x;
    protected float y;

    public Obstacle() {};

    public Obstacle(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void collision(PlayerMech player) {
        if(player.getY() <= y && y <= player.getY() + PlayerMech.HEIGHT)
            if (player.getX() <= x && x <= player.getX() + PlayerMech.WIDTH) {
                mechanism(player);
            }
    }

    //The function of the obstacle / trap, this could just be take damage, but maybe other things like pushing the player.
    public abstract void mechanism(PlayerMech player);

    public void update(float delta, PlayerMech player){
        collision(player);
    }


    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
