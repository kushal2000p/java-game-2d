package de.tum.cit.fop.platformer.properties;

import com.badlogic.gdx.math.Rectangle;

/** Geometry shared by rendering and character collision. */
public final class SolidRoom {
    public static final float ROOM_HEIGHT = 450f;
    public static final float WIDTH = 800f;
    public static final float FLOOR = 64f;

    private static final Rectangle[] SOLIDS = {
            new Rectangle(0f, 0f, 244f, FLOOR),
            new Rectangle(340f, 0f, 460f, FLOOR),
            new Rectangle(565f, FLOOR, 32f, 48f)
    };

    public static Rectangle[] solids() {
        return SOLIDS;
    }

    /** Stops horizontal motion at the first face reached by the hitbox. */
    public static float horizontal(Rectangle body, float motion, Rectangle obstacle) {
        if (body.y >= obstacle.y + obstacle.height
                || body.y + body.height <= obstacle.y) {
            return motion;
        }

        if (motion > 0f && body.x + body.width <= obstacle.x) {
            return Math.min(motion, obstacle.x - body.x - body.width);
        }

        if (motion < 0f && body.x >= obstacle.x + obstacle.width) {
            return Math.max(motion, obstacle.x + obstacle.width - body.x);
        }

        return motion;
    }

    /** Stops feet at floors and wall tops, and heads at ceilings. */
    public static float vertical(Rectangle body, float motion, Rectangle obstacle) {
        if (body.x >= obstacle.x + obstacle.width
                || body.x + body.width <= obstacle.x) {
            return motion;
        }

        if (motion < 0f && body.y >= obstacle.y + obstacle.height) {
            return Math.max(motion, obstacle.y + obstacle.height - body.y);
        }

        if (motion > 0f && body.y + body.height <= obstacle.y) {
            return Math.min(motion, obstacle.y - body.y - body.height);
        }

        return motion;
    }

    public static float clipX(Rectangle bounds, float motion, float left, float right) {
        motion = Math.max(left - bounds.x, Math.min(right - bounds.x, motion));

        for (Rectangle solid : SOLIDS) {
            motion = horizontal(bounds, motion, solid);
        }

        return motion;
    }

    public static float clipY(Rectangle bounds, float motion) {
        for (Rectangle solid : SOLIDS) {
            motion = vertical(bounds, motion, solid);
        }

        return motion;
    }
}