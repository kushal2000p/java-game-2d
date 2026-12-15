package de.tum.cit.fop.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.platformer.entities.EnemyPatrol;
import de.tum.cit.fop.platformer.entities.PlayerMech;
import de.tum.cit.fop.platformer.properties.SolidRoom;

public class GameScreen extends ScreenAdapter {
    private static final float ROOM_HEIGHT = 450f;
    private static final float STEP = 1f / 120f;

    private final FitViewport viewport = new FitViewport(SolidRoom.WIDTH, ROOM_HEIGHT);
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch;
    private final BitmapFont hudFont;
    private final Sound hurt;
    private final Json json = new Json();

    private State state = new State();
    private String checkpoint;
    private float checkpointInterval;
    private float accumulator;
    private float damageFlash;
    private boolean jumpQueued;
    private boolean watchUsed;
    private boolean checkpointLocked;
    private int totalDeaths;

    public GameScreen(PlatformerGame game) {
        batch = game.getSpriteBatch();
        hudFont = game.getSkin().get("font", BitmapFont.class);
        hurt = Gdx.audio.newSound(PlatformerGame.resolveAsset("sounds/hurt.ogg"));

        json.setUsePrototypes(false);
        checkpoint = json.toJson(state);
    }

    @Override
    public void render(float delta) {
        // Check the watch before deciding whether the room is frozen.
        if (!watchUsed && Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            state = json.fromJson(State.class, checkpoint);
            watchUsed = true;
            resetFrameState();
        } else if (gameOver() && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            state = new State();
            checkpoint = json.toJson(state);
            checkpointLocked = false;
            resetFrameState();
        }

        damageFlash = Math.max(0f, damageFlash - delta);

        if (!gameOver()) {
            updateRoom(delta);
        }
        drawRoom();
    }

    private void resetFrameState() {
        accumulator = 0f;
        checkpointInterval = 0f;
        damageFlash = 0f;
        jumpQueued = false;
    }

    private void updateRoom(float delta) {
        jumpQueued |= Gdx.input.isKeyJustPressed(Input.Keys.W)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.UP);

        boolean left = held(Input.Keys.A, Input.Keys.LEFT);
        boolean right = held(Input.Keys.D, Input.Keys.RIGHT);
        int direction = (right ? 1 : 0) - (left ? 1 : 0);
        boolean sprint = held(Input.Keys.SHIFT_LEFT, Input.Keys.SHIFT_RIGHT);
        boolean crouch = held(Input.Keys.S, Input.Keys.DOWN);

        accumulator += Math.min(delta, 0.1f);

        while (accumulator >= STEP && !gameOver()) {
            boolean enemyContact = state.enemy.update(STEP, state.player.bounds());
            Rectangle enemy = state.enemy.bounds();
            boolean playerContact = state.player.update(
                    STEP, direction, jumpQueued, sprint, crouch, enemy);

            boolean damaged = state.player.fell()
                    ? state.player.takeFallDamage()
                    : (enemyContact || playerContact) && state.player.takeDamage();

            if (damaged) {
                damageFlash = 0.35f;
                checkpointLocked = true;
                hurt.play(0.7f);

                if (gameOver()) {
                    totalDeaths++;
                }
            }

            jumpQueued = false;
            accumulator -= STEP;
            checkpointInterval += STEP;

            // Preserve a safe checkpoint from before the first hit or fall.
            if (!watchUsed && !checkpointLocked && checkpointInterval >= 0.5f
                    && state.player.grounded() && awayFromEnemy(state.player, enemy)) {
                checkpoint = json.toJson(state);
                checkpointInterval = 0f;
            }
        }
    }

    private boolean awayFromEnemy(PlayerMech player, Rectangle enemy) {
        Rectangle body = player.bounds();
        return body.x + body.width + 90f < enemy.x
                || body.x > enemy.x + enemy.width + 90f;
    }

    private boolean gameOver() {
        return state.player.health() == 0;
    }

    private boolean held(int firstKey, int secondKey) {
        return Gdx.input.isKeyPressed(firstKey) || Gdx.input.isKeyPressed(secondKey);
    }

    private void drawRoom() {
        ScreenUtils.clear(0.10f, 0.13f, 0.18f, 1f);
        viewport.apply();

        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(0.32f, 0.39f, 0.48f, 1f);
        for (Rectangle solid : SolidRoom.solids()) {
            draw(solid);
        }

        shapes.setColor(1f, 0.66f, 0.20f, 1f);
        drawPlayer(state.player, damageFlash);

        shapes.setColor(0.90f, 0.22f, 0.18f, 1f);
        if (state.enemy.attacking()) {
            shapes.setColor(1f, 0.42f, 0.12f, 1f);
        }
        draw(state.enemy.bounds());
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        hudFont.draw(batch, "Health: " + (state.player.health() * 50) + "%"
                + "   Total deaths: " + totalDeaths, 20f, 425f);
        hudFont.draw(batch, watchUsed ? "Time Watch spent" : "T: Time Watch",
                20f, 394f);

        if (gameOver()) {
            hudFont.draw(batch, watchUsed ? "Game Over  |  R: Retry"
                    : "Game Over  |  T: Rewind  |  R: Retry", 225f, 250f);
        }

        batch.end();
    }

    private void drawPlayer(PlayerMech player, float flash) {
        if (flash > 0f && ((int) (flash * 20f)) % 2 == 0) {
            shapes.setColor(1f, 1f, 1f, 1f);
        }
        draw(player.bounds());
    }

    private void draw(Rectangle rectangle) {
        shapes.rect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        hurt.dispose();
        shapes.dispose();
    }

    /** Room data restored by the Time Watch. */
    private static final class State {
        PlayerMech player = new PlayerMech(96f, SolidRoom.FLOOR);
        EnemyPatrol enemy = new EnemyPatrol(380f, 680f, SolidRoom.FLOOR);
    }
}