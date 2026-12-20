package de.tum.cit.fop.platformer.entities;

import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.platformer.properties.SolidRoom;

public class EnemyPatrol extends Enemy {
    private static final float WIDTH = 36f;
    private static final float HEIGHT = 28f;
    private static final float PATROL_SPEED = 100f;
    private static final float ATTACK_SPEED = 165f;
    private static final float DETECTION_RANGE = 125f;
    private static final float JUMP_INTERVAL = 1.4f;

    private float verticalSpeed;
    private float jumpTimer;
    private int patrolDirection = 1;
    private boolean attacking;

    // Used by libGDX Json when restoring the Time Watch checkpoint.
    private EnemyPatrol() {
    }

    public EnemyPatrol(float leftLimit, float rightLimit, float floorY) {
        super(leftLimit, rightLimit);
        y = floorY;
    }

    @Override
    public void update(float delta, PlayerMech player) {
        if (update(delta, player.bounds())) {
            player.takeDamage();
        }
    }

    /**
     * Moves the bot and reports whether the player blocked its movement.
     */
    public boolean update(float delta, Rectangle player) {
        Rectangle body = bounds();
        attacking = distance(body, player) <= DETECTION_RANGE;

        int direction = attacking
                ? Float.compare(centerX(player), centerX(body))
                : patrolDirection;

        float speed = attacking ? ATTACK_SPEED : PATROL_SPEED;
        if (feared) {
            speed = speed * 1.2f;
        }

        float desiredX;
        //This will cause the enemy to move in the opposite direction that they wanted to go, this means they will run away from the player.
        if (feared) {
            desiredX = -direction * speed * delta;
        } else {
            desiredX = direction * speed * delta;
        }
        float worldX = SolidRoom.clipX(body, desiredX, leftLimit, rightLimit);

        if (!attacking && worldX != desiredX) {
            patrolDirection = -patrolDirection;
        }

        float actualX = SolidRoom.horizontal(body, worldX, player);
        x += actualX;
        body.x = x;

        jumpTimer += delta;
        if (jumpTimer >= JUMP_INTERVAL && SolidRoom.clipY(body, -0.5f) == 0f) {
            verticalSpeed = 330f;
            jumpTimer = 0f;
        }

        verticalSpeed -= 1000f * delta;
        float desiredY = verticalSpeed * delta;
        float worldY = SolidRoom.clipY(body, desiredY);
        float actualY = SolidRoom.vertical(body, worldY, player);
        y += actualY;

        if (desiredY != actualY) {
            verticalSpeed = 0f;
        }
        if (feared) {
            removeFear(delta);
        }

        return actualX != worldX || actualY != worldY;
    }

    private float distance(Rectangle first, Rectangle second) {
        float dx = centerX(first) - centerX(second);
        float dy = first.y + first.height / 2f - second.y - second.height / 2f;
        return (float) Math.hypot(dx, dy);
    }

    private float centerX(Rectangle body) {
        return body.x + body.width / 2f;
    }

    @Override
    public Rectangle bounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public boolean attacking() {
        return attacking;
    }
}