package de.tum.cit.fop.platformer;

public class EnemyBot {

    static final float WIDTH = 36f;
    static final float HEIGHT = 28f;
    private static final float SPEED = 100f;

    private final float leftLimit;
    private final float rightLimit;
    private final float y;

    private float x;
    private int direction = 1;//justa n directiojn

    public EnemyBot(float leftLimit, float rightLimit, float floorY) {
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
        this.x = leftLimit;
        this.y = floorY;
    }

    public void update(float delta) {
        x += direction * SPEED * delta;//positin

        // Stop at the patrol boundary and turn around.
        if (x >= rightLimit) {
            x = rightLimit;
            direction = -1;//turn back if we reach the boundy opposite of  1 is -1
        } else if (x <= leftLimit) {
            x = leftLimit;
            direction = 1;
        }
    }
    //cordianate

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}





