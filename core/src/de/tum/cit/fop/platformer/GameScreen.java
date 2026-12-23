package de.tum.cit.fop.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import de.tum.cit.fop.platformer.Controls.Action;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.platformer.entities.EnemyPatrol;
import de.tum.cit.fop.platformer.entities.PlayerMech;
import de.tum.cit.fop.platformer.properties.SolidRoom;
import de.tum.cit.fop.platformer.properties.Roomsave.Roomsave;

public class GameScreen extends ScreenAdapter {
    //ROOM_HEIGHT moved to SolidRoom since that's where WIDTH lives
    private static final float STEP = 1f / 120f;

    //viewport adjusted to be smaller 20.12
    private final FitViewport viewport = new FitViewport(SolidRoom.WIDTH/2,SolidRoom.ROOM_HEIGHT/2);

    //new "camera" for HUD-works different than viewport and can be seen in
    //resize() and drawRoom()
    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private float visibleWorldWidth = SolidRoom.WIDTH /2;
    private float visibleWorldHeight = SolidRoom.ROOM_HEIGHT /2;

    private final SpriteBatch batch;
    private final BitmapFont hudFont;
    private final Sound hurt;
    private final Json json = new Json();
    private final ReactorArt art;
    private final PlatformerGame game;
    private final MenuUi ui;
    private final Controls controls;
    private boolean paused;
    private boolean skipInput;
    private float artTime;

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
        this.game = game;
        controls = game.controls();
        ui = new MenuUi(game);
        batch = game.getSpriteBatch();
        hudFont = createHudFont();

        hurt = Gdx.audio.newSound(PlatformerGame.resolveAsset("sounds/hurt.ogg"));

        art = new ReactorArt();

        json.setUsePrototypes(false);
        checkpoint = json.toJson(state);
    }

    @Override
    public void render(float delta) {
        if (skipInput) {
            skipInput = false;
        } else if (!paused && !gameOver()
                && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pauseMenu();
        } else if (!paused && !watchUsed && controls.pressed(Action.REWIND)) {
            rewind();
        } else if (!paused && gameOver() && controls.pressed(Action.RETRY)) {
            restartRoom();
        }

        if (!paused && !gameOver()) {
            damageFlash = Math.max(0f, damageFlash - delta);
            updateRoom(delta);
            if (gameOver()) gameOverMenu();
        }

        artTime += delta;
        drawRoom();
        if (paused || gameOver()) ui.draw(delta);
    }

    private void pauseMenu() {
        paused = true;
        jumpQueued = false;
        ui.enableInput();
        ui.panel("Paused", "Transit Station", this::resumeRoom);
        ui.button("Resume", this::resumeRoom);
        ui.button("Resume", this::resumeRoom);
        ui.button("Save Game", this::saveRoom);
        ui.button("Settings", () -> ui.settings(this::pauseMenu));
        ui.button("Main Menu", () -> mainMenu(true));
    }
    private void saveRoom() {
        Roomsave save = new Roomsave();
        save.room = json.toJson(state);
        save.checkpoint = checkpoint;
        save.watchUsed = watchUsed;
        save.checkpointLocked = checkpointLocked;
        save.totalDeaths = totalDeaths;

        try {
            save.write(json);
            pauseMenu();
            ui.message("Game saved.");
        } catch (RuntimeException error) {
            Gdx.app.error("GameScreen", "Could not save room", error);
            pauseMenu();
            ui.message("Could not save the game.");
        }
    }

    boolean loadSavedRoom() {
        try {
            Roomsave save = Roomsave.read(json);
            if (save == null || save.version != 1 || save.room == null
                    || save.checkpoint == null || save.totalDeaths < 0) {
                return false;
            }

            State room = json.fromJson(State.class, save.room);
            State safeRoom = json.fromJson(State.class, save.checkpoint);
            if (!validState(room) || !validState(safeRoom)) {
                return false;
            }

            state = room;
            checkpoint = save.checkpoint;
            watchUsed = save.watchUsed;
            checkpointLocked = save.checkpointLocked;
            totalDeaths = save.totalDeaths;
            resetFrameState();
            return true;
        } catch (RuntimeException error) {
            Gdx.app.error("GameScreen", "Could not load room", error);
            return false;
        }
    }

    private boolean validState(State candidate) {
        return candidate != null && candidate.player != null && candidate.enemy != null
                && candidate.player.health() > 0 && candidate.player.health() <= 2;
    }
    private void resumeRoom() {
        paused = false;
        skipInput = true;
        jumpQueued = false;
        ui.disableInput();

    }

    private void gameOverMenu() {
        ui.enableInput();
        ui.panel("Game Over", "The temporal anchor has lost its mechanic.", null);
        if (!watchUsed) ui.button("Rewind", this::rewind);
        ui.button("Retry", this::restartRoom);
        ui.button("Main Menu", () -> mainMenu(false));
    }

    private void rewind() {
        state = json.fromJson(State.class, checkpoint);
        watchUsed = true;
        resetFrameState();
        resumeRoom();
    }

    void restartRoom() {
        state = new State();
        checkpoint = json.toJson(state);
        checkpointLocked = false;
        resetFrameState();
        resumeRoom();
    }

    private void mainMenu(boolean keepRoom) {
        Gdx.app.postRunnable(() -> {
            if (game.getScreen() != this) return;
            game.setScreen(new MenuScreen(game, keepRoom ? this : null));
            if (!keepRoom) dispose();
        });
    }

    @Override
    public void show() {
        if (paused) resumeRoom();
    }

    @Override
    public void hide() {
        ui.disableInput();
    }

    private BitmapFont createHudFont() {
            FreeTypeFontGenerator fontMaker =
                    new FreeTypeFontGenerator(PlatformerGame.resolveAsset("fonts/DejaVuSans-Bold.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter look = new FreeTypeFontGenerator.FreeTypeFontParameter();
            look.size = 28;
            look.color = Color.WHITE;
            look.minFilter = Texture.TextureFilter.Linear;
            look.magFilter = Texture.TextureFilter.Linear;
            BitmapFont hud = fontMaker.generateFont(look);
            fontMaker.dispose();
        return hud;
    }

    private void resetFrameState() {
        accumulator = 0f;
        checkpointInterval = 0f;
        damageFlash = 0f;
        jumpQueued = false;
    }

    private void updateRoom(float delta) {
        jumpQueued |= controls.pressed(Action.JUMP);
        int direction = (controls.held(Action.RIGHT) ? 1 : 0)
                - (controls.held(Action.LEFT) ? 1 : 0);
        boolean sprint = controls.held(Action.SPRINT);
        boolean crouch = controls.held(Action.CROUCH);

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

    private void drawRoom() {
        ScreenUtils.clear(0.10f, 0.13f, 0.18f, 1f);
        float xMargin = visibleWorldWidth/2;
        float yMargin = visibleWorldHeight/2;
        viewport.getCamera().position.x = Math.max(xMargin, Math.min((SolidRoom.WIDTH - xMargin), state.player.bounds().x + state.player.bounds().width/ 2));
        viewport.getCamera().position.y = Math.max(yMargin, Math.min((SolidRoom.ROOM_HEIGHT - yMargin), state.player.bounds().y + state.player.bounds().height/ 2));
        viewport.apply();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        boolean flash = damageFlash > 0f && ((int) (damageFlash * 20f)) % 2 == 0;
        art.drawRoom(batch, state.player.bounds(), state.enemy.bounds(), flash,
                state.enemy.attacking(), artTime, SolidRoom.ROOM_HEIGHT);
        batch.end();

        //HUD removed from World batch anc assigned its own batch.begin()/batch.end()
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        hudFont.draw(batch, "Health: " + (state.player.health() * 50) + "%", 20f, hudCamera.viewportHeight - 20f);
        hudFont.draw(batch, "Total deaths: " + totalDeaths, 20f, hudCamera.viewportHeight - 60f);
        hudFont.draw(batch, watchUsed ? "Time Watch spent" : controls.keyName(Action.REWIND) + ": Time Watch",
                20f, hudCamera.viewportHeight - 100f);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        ui.resize(width, height);


        float aspect = width / (float) height;
        visibleWorldWidth = Math.max(viewport.getWorldWidth(), viewport.getWorldHeight() * aspect);
        visibleWorldHeight = Math.max(viewport.getWorldHeight(), viewport.getWorldWidth() / aspect);

        hudCamera.viewportWidth = width;
        hudCamera.viewportHeight =  height;
        hudCamera.position.set(width / 2f, height / 2f, 0);
        hudCamera.update();
    }

    @Override
    public void dispose() {
        ui.dispose();
        art.dispose();
        hurt.dispose();
        hudFont.dispose();
    }

    /** Room data restored by the Time Watch. */
    private static final class State {
        PlayerMech player = new PlayerMech(96f, SolidRoom.FLOOR);
        EnemyPatrol enemy = new EnemyPatrol(380f, 680f, SolidRoom.FLOOR);
    }
}
