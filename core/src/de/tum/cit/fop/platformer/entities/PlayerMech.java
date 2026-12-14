package de.tum.cit.fop.platformer.entities;

import com.badlogic.gdx.math.MathUtils;//libgdx

public class PlayerMech {
    private static final float MOVE_SPEED = 260f;//260 world units per second
    private static final float JUMP_SPEED = 500f;//ward speed of 500 units per second
    private static final float GRAVITY = 1400f;
//reference from Mario we can change it later

    public static final float WIDTH = 32f;// till main char I supposed polygon width and height
    public static final float HEIGHT = 48f;

    private float x;//player position private because no class can access it
    private float y;
    private float verticalSpeed;
    private int lives = 3; //Experiment with lives.

    public boolean invincible = false;
    public float invincibilityFrames;


    public PlayerMech(float x, float floorY) {
        this.x = x;
        this.y = floorY;
    }

    public void update(float delta, int direction, boolean jumpPressed,
                       float roomWidth, float floorY) {
        x = MathUtils.clamp(x + direction * MOVE_SPEED * delta, 0f, roomWidth - WIDTH);
// reference Calculates the next horizontal position and keeps it within the room
        if (jumpPressed && y == floorY) {
            verticalSpeed = JUMP_SPEED;
        }

        verticalSpeed -= GRAVITY * delta;// basic math to calculate new positions
        y += verticalSpeed * delta;//the speed decreases, the ply rises more slowly, then starts falling once the speed becomes negative

        if (y <= floorY) {// gdx.input
            y = floorY;
            verticalSpeed = 0f;//done nothing u can do
        }


        //This is a placeholder and needs to be replaced with a proper game-over.
        if (lives <= 0) {
            x = 0;
        }

        //Checks if you are currently invincible
        if(invincible) {
                invincibilityFrames -= delta;
                //reduces by 1 every frame; 30 frames are one second. Reminder: Updates runs every frame.
                    if (invincibilityFrames<= 0) {
                        //Once your frames run out, you loose invincibility again.
                        invincible = false;
                    }
        }
        }



    public void takeDamage() {
        if (!invincible) {
            lives -= 1;
            invincible = true;
            invincibilityFrames = 1.5f;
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
}