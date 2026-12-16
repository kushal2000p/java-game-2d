package de.tum.cit.fop.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.platformer.properties.Roomsave.Roomsave;

/** Main menu drawn over the transit-station artwork. */
public class MenuScreen extends ScreenAdapter {
    private final PlatformerGame game;
    private final MenuUi ui;
    private final Texture backdrop;
    private final FitViewport viewport = new FitViewport(800f, 450f);

    private GameScreen suspended;

    public MenuScreen(PlatformerGame game) {
        this(game, null);
    }

    MenuScreen(PlatformerGame game, GameScreen suspended) {
        this.game = game;
        this.suspended = suspended;
        backdrop = new Texture(
                PlatformerGame.resolveAsset("platformer/reactor/main-menu.png"));
        ui = new MenuUi(game);
        main();
    }

    private void main() {
        main("");
    }

    private void main(String message) {
        ui.pictureMenu();

        ui.hotspot("Continue", 222, 449, 142, 35,
                suspended != null, () -> start(true));
        ui.hotspot("New Game", 371, 449, 135, 35,
                true, () -> start(false));
        ui.hotspot("Load Save", 514, 449, 145, 35,
                Roomsave.exists(), this::loadGame);

        ui.hotspot("Restart Level", 199, 492, 149, 37,
                suspended != null, this::restartLevel);
        ui.hotspot("Settings", 355, 492, 111, 37,
                true, this::settings);
        ui.hotspot("Controls", 474, 492, 115, 37,
                true, () -> ui.settings(this::main));
        ui.hotspot("Exit", 597, 492, 85, 37,
                true, () -> Gdx.app.exit());

        ui.hotspot("Journey Map", 188, 296, 193, 113,
                true, this::levels);
        ui.hotspot("Story", 416, 320, 104, 111,
                true, this::story);
        ui.hotspot("Collection", 553, 317, 138, 114,
                true, this::collection);
        ui.hotspot("Enter Transit Station", 871, 215, 187, 356,
                true, () -> start(suspended != null));

        if (!message.isEmpty()) {
            ui.pictureMessage(message);
        }
    }

    private void settings() {
        ui.panel("Settings", "Adjust your keyboard controls.", this::main);
        ui.button("Controls", () -> ui.settings(this::settings));
        ui.button("Back", this::main);
    }

    private void story() {
        ui.panel("Story", "The missing years", this::main);
        ui.message("An experiment severed 1816 through 1818 from history.");
        ui.message("Repair the temporal anchors and reopen the path to 1819.");
        ui.button("Back", this::main);
    }

    private void collection() {
        ui.panel("Collection", "No recovered anchor fragments.", this::main);
        ui.button("Back", this::main);
    }

    private void levels() {
        ui.panel("Level Select", "Choose a destination", this::main);
        ui.button("Transit Station", () -> start(false));
        ui.button("Back", this::main);
    }

    private void restartLevel() {
        if (suspended != null) {
            suspended.restartRoom();
            start(true);
        }
    }

    private void start(boolean resume) {
        Gdx.app.postRunnable(() -> {
            if (game.getScreen() != this) {
                return;
            }

            GameScreen next = resume ? suspended : new GameScreen(game);
            if (resume) {
                suspended = null;
            }

            game.setScreen(next);
            dispose();
        });
    }

    private void loadGame() {
        Gdx.app.postRunnable(() -> {
            if (game.getScreen() != this) {
                return;
            }

            GameScreen loaded = new GameScreen(game);
            if (!loaded.loadSavedRoom()) {
                loaded.dispose();
                main("Could not read the saved game.");
                return;
            }

            game.setScreen(loaded);
            dispose();
        });
    }

    @Override
    public void show() {
        ui.enableInput();
    }

    @Override
    public void hide() {
        ui.disableInput();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.02f, 0.06f, 0.09f, 1f);
        viewport.apply();

        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(backdrop, 0f, 0f, 800f, 450f);
        batch.end();

        ui.draw(delta);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        ui.resize(width, height);
    }

    @Override
    public void dispose() {
        if (suspended != null) {
            suspended.dispose();
        }
        backdrop.dispose();
        ui.dispose();
    }
}