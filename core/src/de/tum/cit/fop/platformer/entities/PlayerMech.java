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

    private float slideVelocity;
    private int slideDirection;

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

        float speed = calculateSpeed(sprint);


        if(slideDirection == 2) {
            //SlideDirection will only be 2 if you are launched / forced to slight.
            slideDirection = direction;
        }
        if (slideDirection == -1|| slideDirection == 1) {
            //Only if the slide Direction is -1 or 1, then it actually is a direction.
            direction = slideDirection;
        }

        speed = calculateSpeed(sprint);
        if (slideVelocity != 0) {
            speed = speed * slideVelocity;
            //adjustLaunchVelocity
            adjustLaunchVelocity(delta);
        }

        Rectangle body = bounds();
        float worldX = SolidRoom.clipX(
                body, direction * speed * delta, 0f, SolidRoom.WIDTH - WIDTH);
        float actualX = SolidRoom.horizontal(body, worldX, enemy);
        x += actualX;
        body.x = x;

        if (jump) {
            jump(onGround);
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
    public void healHealth() {
        if (health == 0) {
            return;
        }
        else if(health >= 2){
            return;
        }
        else {
            health++;
        }
    }



    public void jump(boolean canJump) {
        // Just another way to let you jump, this might be useful in case we need to alter jumping in the future.
        if (canJump && !crouching) {
            verticalSpeed = JUMP_SPEED;
        }
    }

    public float calculateSpeed(boolean sprint) {
        //Same as above, simply to keep the update function clean
        float temp = sprint ? SPRINT_SPEED : WALK_SPEED;
        if (crouching) {
            temp = WALK_SPEED * 0.55f;
        }
        return temp;
    }


    public void launchVertical(float launchSpeed) {
        //This is for snow, upstreams and water; it launches you based on a multiplier in the air.
        verticalSpeed = JUMP_SPEED * launchSpeed;
    }

    public void launchHorizontal(float launchSpeed) {
        //This launches you horizontally, this is mainly for Ice mechanics.
        slideVelocity = launchSpeed;
        //Slide Direction will either be 1 or -1. So this is a way to detect that something has happend.
        slideDirection = 2;
    }

    public void adjustLaunchVelocity(float delta) {
        //This is to slowly return you back to your normal speed, when you happen to slide.
        if (slideVelocity > 1) {
            //When you slide to the right, your speed will slowly be adjusted by reducing it back to the left.
            slideVelocity -= delta;
            if (slideVelocity < 1) {
                slideVelocity = 0;
                slideDirection = -2;
            }
        }
        else if (slideVelocity < 1) {
            //When you slide to the left, your speed will slowly be increased to go more to the right.
            slideVelocity += delta;
            if (slideVelocity > -1) {
                slideVelocity = 0;
                slideDirection = -2;
            }
        }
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