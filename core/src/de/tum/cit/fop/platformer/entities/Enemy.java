package de.tum.cit.fop.platformer.entities;

import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.platformer.properties.Collision;

public abstract class Enemy implements Collision {
    protected float leftLimit;
    protected float rightLimit;
    protected float x;
    protected float y;

    protected boolean feared = false;
    protected float fearDuration = 3f;

    public Enemy(float leftLimit, float rightLimit) {
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
        x = leftLimit;
    }

    protected Enemy() {
    }

    public abstract Rectangle bounds();

    @Override
    public void collision(PlayerMech player) {

        if (bounds().overlaps(player.bounds()) || !feared) {
            player.takeDamage();
        }
    }

    public void removeFear(float delta) {
        fearDuration -= delta;
        if (fearDuration <= 0) {
            feared = false;
        }
    }

    public abstract void update(float delta, PlayerMech player);

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setX(float x) {
        this.x = x;
    }//check

    public void setY(float y) {
        this.y = y;
    }

    public void fearEnemy() {
        feared = true;
    }
}