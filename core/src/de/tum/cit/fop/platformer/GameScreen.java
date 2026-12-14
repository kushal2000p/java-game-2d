/*package de.tum.cit.fop.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * The GameScreen class is responsible for rendering the 2D platformer gameplay screen.
 */
/*public class GameScreen implements Screen {

    public GameScreen(PlatformerGame game) {}

    @Override
    public void render(float delta) {

    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
    }
}*/



///only testting dont touch
package de.tum.cit.fop.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.platformer.entities.EnemyPatrol;
import de.tum.cit.fop.platformer.entities.PlayerMech;
import de.tum.cit.fop.platformer.obstacles.*;

public class GameScreen extends ScreenAdapter {
    public static final float ROOM_WIDTH = 800f;
    public static final float ROOM_HEIGHT = 450f;
    public static final float FLOOR_Y = 64f;

    private final FitViewport viewport = new FitViewport(ROOM_WIDTH, ROOM_HEIGHT);
    private final ShapeRenderer shapes = new ShapeRenderer(

    );
    private final PlayerMech player = new PlayerMech(96f, FLOOR_Y);
    private final EnemyPatrol bot = new EnemyPatrol(400f, 650f, FLOOR_Y);// bot size
    private final Spikes spike = new Spikes(400f, 70f);

    private float timer = 1f;

    public GameScreen(PlatformerGame game) {
    }

    @Override
    public void render(float delta) {
        // Read the controls and update the mechanic's position.
        boolean left = Gdx.input.isKeyPressed(Input.Keys.A)//input for a
                || Gdx.input.isKeyPressed(Input.Keys.LEFT);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.D)//input for d
                || Gdx.input.isKeyPressed(Input.Keys.RIGHT);
        int direction = (right ? 1 : 0) - (left ? 1 : 0);

        //boolean jump = Gdx.input.isKeyJustPressed(Input.Keys.SPACE);// space key at all
        // I have to understand this I didn't did that
        boolean crouchHeld = Gdx.input.isKeyPressed(Input.Keys.S)
                || Gdx.input.isKeyPressed(Input.Keys.DOWN);
        boolean crouching = crouchHeld && player.getY() == FLOOR_Y;
        boolean jump = !crouching && Gdx.input.isKeyJustPressed(Input.Keys.SPACE);


        player.update(Math.min(delta, 1f / 30f), direction, jump, ROOM_WIDTH, FLOOR_Y);
        bot.update(Math.min(delta, 1f / 30f), player);
        spike.update(Math.min(delta, 1f/30f), player);
        //How much time to move for this frame
        // delta atands for time
        // 1/30 of a second is one frame.

        //A hidden timer, used for Animations and in the future could be used for things such as moving platforms
        //The timer will always track exactly one second, because render is based on delta time.
        timer -= delta;
        if(timer <= 0) {
            timer = 1f;
        }

        // Clear the previous frame, then draw the floor and player.
        ScreenUtils.clear(0.10f, 0.13f, 0.18f, 1f);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(0.24f, 0.29f, 0.35f, 1f);

       shapes.rect(0f, 0f, ROOM_WIDTH, FLOOR_Y);

        // The bright top edge marks the surface the mechanic lands on.
        shapes.setColor(0.60f, 0.70f, 0.75f, 1f);
        shapes.rect(0f, FLOOR_Y - 4f, ROOM_WIDTH, 4f);


        //Indicator for invincibility.
        if (player.invincible) {
            //There is a timer constantly going on, it is going for 30 Frames so 1 second.
            //Since you are invincible for 1 and a half seconds, this will cause you to blink 3 times
            if (timer > 0.5f){
                shapes.setColor(1f, 1f, 0.20f, 1f);}
            else {
                //for dramatic effect, your color will change to red for a moment.
                shapes.setColor(1f, 0.4f, 0.20f, 1f);
                }
            }

        else {shapes.setColor(1f, 0.66f, 0.20f, 1f);}
        float playerHeight = crouching ? PlayerMech.HEIGHT * 0.6f : PlayerMech.HEIGHT;
        shapes.rect(player.getX(), player.getY(), PlayerMech.WIDTH, playerHeight);


        //shapes.end();

        //specifications about the fucking bot
        // sorry it takes a lot of time, so I'm writing it
        shapes.setColor(0.90f, 0.22f, 0.18f, 1f);
        shapes.rect(bot.getX(), bot.getY(), EnemyPatrol.WIDTH, EnemyPatrol.HEIGHT);

        shapes.setColor(0.1f,0.3f,0.9f,1);
        shapes.rect(spike.getX(), spike.getY(), Spikes.WIDTH, Spikes.HEIGHT);
        shapes.end();

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
