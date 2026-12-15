package de.tum.cit.fop.platformer.entities;

import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.platformer.properties.SolidRoom;

public class PlayerMech {
    public static final float WIDTH = 32f;
    public static final float HEIGHT = 48f;

    private static final float WALK_SPEED = 260f;
    private static final float SPRINT_SPEED = 370f;
    private static final float JUMP_SPEED = 500f;
    private static final float GRAVITY = 1400f;

    private float x;
    private float y;
    private float verticalSpeed;
    private boolean crouching;
    private int health = 2;
    private float spawnX;
    private float spawnY;

    public boolean invincible;
    public float invincibilityFrames;

    // libGDX Json uses this constructor when the Time Watch restores the player.
    private PlayerMech() {
        this(0f, 0f);
    }

    public PlayerMech(float x, float floorY) {
        this.x = x;
        y = floorY;
        spawnX = x;
        spawnY = floorY;
    }

    public boolean update(float delta, int direction, boolean jump, boolean sprint,
                          boolean crouch, Rectangle enemy) {
        invincibilityFrames = Math.max(0f, invincibilityFrames - delta);
        invincible = invincibilityFrames > 0f;

        boolean onGround = grounded();
        crouching = crouch && onGround;

        float speed = sprint ? SPRINT_SPEED : WALK_SPEED;
        if (crouching) {
            speed = WALK_SPEED * 0.55f;
        }

        Rectangle body = bounds();
        float worldX = SolidRoom.clipX(
                body, direction * speed * delta, 0f, SolidRoom.WIDTH - WIDTH);
        float actualX = SolidRoom.horizontal(body, worldX, enemy);
        x += actualX;
        body.x = x;

        if (jump && onGround && !crouching) {
            verticalSpeed = JUMP_SPEED;
        }

        verticalSpeed -= GRAVITY * delta;
        float desiredY = verticalSpeed * delta;
        float worldY = SolidRoom.clipY(body, desiredY);
        float actualY = SolidRoom.vertical(body, worldY, enemy);

        y += actualY;
        if (actualY != desiredY) {
            verticalSpeed = 0f;
        }

        return worldX != actualX || worldY != actualY;
    }

    public boolean grounded() {
        return SolidRoom.clipY(bounds(), -0.5f) == 0f;
    }

    public boolean takeDamage() {
        return !invincible && removeHalfHealth();
    }

    public boolean takeFallDamage() {
        if (!removeHalfHealth()) {
            return false;
        }

        if (health > 0) {
            x = spawnX;
            y = spawnY;
            verticalSpeed = 0f;
            crouching = false;
        }

        return true;
    }

    private boolean removeHalfHealth() {
        if (health == 0) {
            return false;
        }

        health--;
        invincible = true;
        invincibilityFrames = 1.5f;
        return true;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public Rectangle bounds() {
        float height = crouching ? HEIGHT * 0.6f : HEIGHT;
        return new Rectangle(x, y, WIDTH, height);
    }

    public boolean fell() {
        return y < -HEIGHT;
    }

    public int health() {
        return health;
    }
}