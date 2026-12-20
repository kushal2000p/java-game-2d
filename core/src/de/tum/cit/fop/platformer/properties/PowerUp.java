package de.tum.cit.fop.platformer.properties;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import de.tum.cit.fop.platformer.entities.Enemy;
import de.tum.cit.fop.platformer.entities.PlayerMech;

import java.util.ArrayList;

public enum PowerUp {
    POWERLESS, SHOCK_WAVE, REGENERATE;
    public float Cooldown = 0f;

    public void activate(PlayerMech player, float delta, boolean usePowerUp, ArrayList<Enemy> allEnemies) {
        switch (this) {
            case SHOCK_WAVE -> shock(player,delta, usePowerUp, allEnemies);
            case REGENERATE -> regenerate(player, delta);
            case POWERLESS -> {
                //does nothing, I mean you have no powers, what did you expect?
            }
        }
    }

    public void shock(PlayerMech player,float delta, boolean usePowerUp, ArrayList<Enemy> allEnemies) {
        if (Cooldown > 0f) {
            Cooldown -= delta;
            return;
        }

        if (!usePowerUp) {
            return;
        }
        //Seems complicated, but basically finds your middle point, and then creates an area around that.
        Circle ShockArea = new Circle(player.getX()+(PlayerMech.WIDTH/2), player.getY()+(PlayerMech.HEIGHT/2), 48f);
        for (Enemy enemy : allEnemies) {
            if (Intersector.overlaps(ShockArea,enemy.bounds())) {
                enemy.fearEnemy();
            }
        }
        Cooldown = 15f;
    };

    public void regenerate(PlayerMech player, float delta) {
        Cooldown -= delta;
        if (Cooldown <= 0) {
            player.healHealth();
            Cooldown = 15f;
        }
    }
}
