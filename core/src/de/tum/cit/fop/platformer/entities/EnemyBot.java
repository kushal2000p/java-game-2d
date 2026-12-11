package de.tum.cit.fop.platformer.entities;

public class EnemyBot {

    public static final float WIDTH = 36f;
    public static final float HEIGHT = 28f;
    private static final float SPEED = 100f;

    private final float leftLimit;
    private final float rightLimit;
    private final float y;

    private float x;
    private int direction = 1;//just a direction

    public EnemyBot(float leftLimit, float rightLimit, float floorY) {
        this.leftLimit = leftLimit;
        this.rightLimit = rightLimit;
        this.x = leftLimit;
        this.y = floorY;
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


    public void update(float delta, PlayerMech player) {
        x += direction * SPEED * delta;//position

        // Stop at the patrol boundary and turn around.
        if (x >= rightLimit) {
            x = rightLimit;
            direction = -1;//turn back if we reach the boundary opposite of  1 is -1
        } else if (x <= leftLimit) {
            x = leftLimit;
            direction = 1;
        }

        collision(player);

    }



    //getters for cords

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}





