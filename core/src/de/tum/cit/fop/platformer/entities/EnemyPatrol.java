package de.tum.cit.fop.platformer.entities;

public class EnemyPatrol extends Enemy{

    public static final float WIDTH = 36f;
    public static final float HEIGHT = 28f;
    private static final float SPEED = 100f;


    private int direction = 1;//just a direction

    public EnemyPatrol(float leftLimit, float rightLimit, float floorY) {
      super(leftLimit,rightLimit);
      this.y = floorY;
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



}





