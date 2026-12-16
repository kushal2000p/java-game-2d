package de.tum.cit.fop.platformer;

import com.badlogic.gdx.scenes.scene2d.ui.Button;//picture add
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** Shared animated reactor panels and key capture for all menus. */
final class MenuUi implements Disposable {
    private final Stage stage;
    private final Skin skin;
    private final Controls controls;
    private Table panel;
    private Controls.Action awaitingKey;
    private Label status;
    private Runnable back;

    MenuUi(PlatformerGame game) {
        skin = game.getSkin();
        controls = game.controls();
        stage = new Stage(new FitViewport(800f, 450f), game.getSpriteBatch());
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int key) {
                if (key == Input.Keys.ESCAPE && back != null) {
                    if (awaitingKey != null) {
                        awaitingKey = null;
                        status.setText("Binding cancelled.");
                    } else {
                        back.run();
                    }
                    return true;
                }
                if (awaitingKey == null) return false;
                if (controls.bind(awaitingKey, key)) {
                    settings(back);
                    status.setText("Binding saved.");
                } else {
                    status.setText("That key is reserved or already in use.");
                }
                return true;
            }
        });
    }
    void pictureMenu() {
        awaitingKey = null;
        back = null;
        stage.getRoot().clearChildren();
    }

    void hotspot(String name, float x, float y, float width, float height,
                 boolean enabled, Runnable action) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.over = skin.newDrawable("white", new Color(0.35f, 0.93f, 1f, 0.25f));
        style.down = skin.newDrawable("white", new Color(0.35f, 0.93f, 1f, 0.42f));
        style.disabled = skin.newDrawable("white", new Color(0.02f, 0.05f, 0.12f, 0.55f));

        Button button = new Button(style);
        button.setName(name);
        button.setDisabled(!enabled);

        // Convert coordinates from the 1280 × 720 PNG to the 800 × 450 viewport.
        float scale = 800f / 1280f;
        button.setBounds(
                x * scale,
                (720f - y - height) * scale,
                width * scale,
                height * scale
        );

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (enabled) {
                    action.run();
                }
            }
        });
        stage.addActor(button);
    }

    void pictureMessage(String text) {
        Label label = new Label(text, skin);
        label.setPosition(125f, 95f);
        stage.addActor(label);
    }

    void message(String text) {
        panel.add(new Label(text, skin)).colspan(2).padTop(5f).row();
    }

    void panel(String title, String subtitle, Runnable onBack) {
        awaitingKey = null;
        back = onBack;
        stage.getRoot().clearChildren();
        Table cover = new Table();
        cover.setFillParent(true);
        cover.setBackground(skin.newDrawable("white", new Color(0.01f, 0.04f, 0.07f, 0.70f)));
        stage.addActor(cover);

        panel = new Table();
        panel.pad(14f, 26f, 18f, 26f);
        panel.setBackground(skin.newDrawable("white", new Color(0.03f, 0.10f, 0.15f, 0.97f)));
        cover.add(panel);
        Label heading = new Label(title, skin, "title");
        heading.setColor(0.52f, 1f, 0.88f, 1f);
        panel.add(heading).colspan(2).padBottom(4f).row();
        if (!subtitle.isEmpty()) {
            panel.add(new Label(subtitle, skin)).colspan(2).padBottom(12f).row();
        }
        panel.getColor().a = 0f;
        panel.addAction(Actions.fadeIn(0.23f));
    }

    void button(String text, Runnable action) {
        panel.add(newButton(text, action)).colspan(2).width(300f).height(38f).pad(3f).row();
    }

    private TextButton newButton(String text, Runnable action) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle(
                skin.get(TextButton.TextButtonStyle.class));
        style.up = skin.newDrawable("white", new Color(0.07f, 0.25f, 0.29f, 1f));
        style.over = skin.newDrawable("white", new Color(0.12f, 0.42f, 0.47f, 1f));
        style.down = skin.newDrawable("white", new Color(0.06f, 0.33f, 0.37f, 1f));
        TextButton button = new TextButton(text, style);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        return button;
    }

    void settings(Runnable onBack) {
        panel("Controls", "", onBack);
        for (Controls.Action action : Controls.Action.values()) {
            panel.add(new Label(action.label, skin)).left().width(165).pad(2);
            panel.add(newButton(controls.keyName(action), () -> {
                awaitingKey = action;
                status.setText("Press a key for " + action.label + ". Esc cancels.");
                stage.setKeyboardFocus(null);
            })).width(190).height(33).pad(2).row();
        }
        status = new Label("Esc is always Pause or Back.", skin);
        panel.add(status).colspan(2).padTop(5).padBottom(5).row();
        panel.add(newButton("Reset defaults", () -> {
            controls.reset();
            settings(onBack);
            status.setText("Default controls restored.");
        })).width(210).height(36).pad(3);
        panel.add(newButton("Back", onBack)).width(190).height(36).pad(3).row();
    }

    void enableInput() {
        Gdx.input.setInputProcessor(stage);
    }

    void disableInput() {
        if (Gdx.input.getInputProcessor() == stage) Gdx.input.setInputProcessor(null);
    }

    void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    void draw(float delta) {
        stage.getViewport().apply();
        stage.act(Math.min(delta, 0.1f));
        stage.draw();
    }

    @Override
    public void dispose() {
        disableInput();
        stage.dispose();
    }
}
