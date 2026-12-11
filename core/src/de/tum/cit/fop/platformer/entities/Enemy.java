package de.tum.cit.fop.platformer.entities;

import de.tum.cit.fop.platformer.properties.Collision;

public abstract class Enemy implements Collision {

    protected final float leftLimit;
    protected final float rightLimit;

    protected float y;
    protected float x;
    protected int direction;//just a direction

    public Enemy(float leftLimit, float rightLimit) {
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
    }

       /*
    Following is a method for collision, here is an explanation since we will need this again:
    First if: player.getY() <= y <= player.getY() + PlayerMech.HEIGHT. This checks if the enemy is on the same vertical level.
    Second if: player.getX() <= x <= player.getX() + PlayerMech.WIDTH. This checks if the enemy is on the same horizontal plane.
    Basically it tracks the shape of the player and then checks if the enemy is inside of that shape (or not).
     */

    public void collision(PlayerMech player) {
        if(player.getY() <= y && y <= player.getY() + PlayerMech.HEIGHT)
            if (player.getX() <= x && x <= player.getX() + PlayerMech.WIDTH) {
                player.takeDamage();
            }
    }

    public abstract void update(float delta, PlayerMech player);

    public float getY() {
        return y;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }
    public void setY(float y) {
        this.y = y;
    }
}
