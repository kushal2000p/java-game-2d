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

    /*
    What this does: 1. Checks if you are not below the enemy, 2. Check if you are not above the enemy, 3. Check if you are not  behind the enemy
    and 4. Check if you are not behind the enemy. This is only true if the enemy and the enemy touch each other.
     */
    public void collision(float delta ,PlayerMech player) {
        if(player.getY() <= y && y <= player.getY() + PlayerMech.HEIGHT)
            if (player.getX() <= x && x <= player.getX() + PlayerMech.WIDTH) {
                //Add a Timer of sorts, otherwise any damage is an instant kill;
                //That is why it needs delta.
            player.takeDamage();
        }
    }


    public void update(float delta, PlayerMech player) {
        x += direction * SPEED * delta;//positin

        // Stop at the patrol boundary and turn around.
        if (x >= rightLimit) {
            x = rightLimit;
            direction = -1;//turn back if we reach the boundy opposite of  1 is -1
        } else if (x <= leftLimit) {
            x = leftLimit;
            direction = 1;
        }
        collision(delta, player);

    }



    //cordianate

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}





