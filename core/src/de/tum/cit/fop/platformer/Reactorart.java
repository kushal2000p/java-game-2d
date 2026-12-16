package de.tum.cit.fop.platformer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import de.tum.cit.fop.platformer.properties.SolidRoom;

/** Side-view render layers for the reactor room. */
final class ReactorArt implements Disposable {
    private static final String ASSETS = "platformer/reactor/";
    private static final int PANEL_SIZE = 16;
    private static final float PANEL_WORLD_SIZE = 32f;

    private final Texture background = load("background.png");
    private final Texture actors = load("actors.png");
    private final Texture steel = steelPanel();
    private final Texture portalFrame = portalFrame();
    private final Texture portalCore = portalCore();
    private final Texture glow = glow();
    private final TextureRegion mechanic;
    private final TextureRegion patrol;

    ReactorArt() {
        Pixmap sheet = new Pixmap(PlatformerGame.resolveAsset(ASSETS + "actors.png"));
        try {
            int middle = sheet.getWidth() / 2;
            mechanic = trim(sheet, 0, middle);
            patrol = trim(sheet, middle, sheet.getWidth());
        } finally {
            sheet.dispose();
        }
    }

    private TextureRegion trim(Pixmap sheet, int startX, int endX) {
        int left = endX;
        int right = startX - 1;
        int top = sheet.getHeight();
        int bottom = -1;
        for (int y = 0; y < sheet.getHeight(); y++) {
            for (int x = startX; x < endX; x++) {
                if ((sheet.getPixel(x, y) & 255) > 40) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (right < left) {
            return new TextureRegion(actors, startX, 0, endX - startX, sheet.getHeight());
        }
        return new TextureRegion(actors, left, top, right - left + 1, bottom - top + 1);
    }

    void drawRoom(SpriteBatch batch, Rectangle player, Rectangle enemy, boolean hitFlash,
                  boolean attacking, float age, float height) {
        float shift = MathUtils.clamp((player.x / SolidRoom.WIDTH - 0.5f) * 32f, -16f, 16f);
        batch.draw(background, -32f - shift, -18f, SolidRoom.WIDTH + 64f, height + 36f);

        float pulse = 0.74f + 0.26f * MathUtils.sin(age * 2.4f);
        batch.setColor(0.18f, 0.95f, 0.80f, 0.32f * pulse);
        batch.draw(glow, 682f, 30f, 120f, 154f);
        batch.setColor(Color.WHITE);
        batch.draw(portalFrame, 713f, SolidRoom.FLOOR, 65f, 89f);
        batch.setColor(0.46f + 0.38f * pulse, 1f, 0.91f, 1f);
        batch.draw(portalCore, 722f, SolidRoom.FLOOR + 11f, 47f, 67f);
        batch.setColor(Color.WHITE);

        for (Rectangle solid : SolidRoom.solids()) {
            drawSteel(batch, solid);
        }

        if (hitFlash) {
            batch.setColor(1f, 0.55f, 0.55f, 1f);
        }
        drawActor(batch, mechanic, player);
        batch.setColor(Color.WHITE);

        if (attacking) {
            batch.setColor(1f, 0.62f, 0.48f, 1f);
        }
        drawActor(batch, patrol, enemy);
        batch.setColor(Color.WHITE);
    }

    private void drawActor(SpriteBatch batch, TextureRegion sprite, Rectangle bounds) {
        float width = bounds.height * sprite.getRegionWidth() / sprite.getRegionHeight();
        batch.draw(sprite, bounds.x + (bounds.width - width) / 2f, bounds.y, width, bounds.height);
    }

    private void drawSteel(SpriteBatch batch, Rectangle solid) {
        float top = solid.y + solid.height;
        float right = solid.x + solid.width;
        for (float rowTop = top; rowTop > solid.y; rowTop -= PANEL_WORLD_SIZE) {
            float height = Math.min(PANEL_WORLD_SIZE, rowTop - solid.y);
            int srcHeight = Math.max(1, Math.round(height / PANEL_WORLD_SIZE * PANEL_SIZE));
            boolean edge = rowTop == top;
            if (!edge) {
                batch.setColor(0.65f, 0.72f, 0.82f, 1f);
            }

            for (float x = solid.x; x < right; x += PANEL_WORLD_SIZE) {
                float width = Math.min(PANEL_WORLD_SIZE, right - x);
                int srcWidth = Math.max(1, Math.round(width / PANEL_WORLD_SIZE * PANEL_SIZE));
                batch.draw(steel, x, rowTop - height, width, height,
                        0, edge ? 0 : PANEL_SIZE, srcWidth, srcHeight, false, false);
            }
            batch.setColor(Color.WHITE);
        }
    }

    private static Texture load(String name) {
        Texture texture = new Texture(PlatformerGame.resolveAsset(ASSETS + name));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    private static Texture steelPanel() {
        Pixmap map = new Pixmap(PANEL_SIZE, PANEL_SIZE * 2, Pixmap.Format.RGBA8888);
        for (int y = 0; y < map.getHeight(); y += PANEL_SIZE) {
            map.setColor(0x171f2dff);
            map.fillRectangle(0, y, 16, 16);
            map.setColor(0x4b596aff);
            map.fillRectangle(1, y + 1, 14, 12);
            map.setColor(0x354153ff);
            map.fillRectangle(2, y + 4, 12, 8);
            map.setColor(0x8795a3ff);
            map.drawPixel(2, y + 2);
            map.drawPixel(13, y + 2);
            map.drawPixel(2, y + 11);
            map.drawPixel(13, y + 11);
        }
        map.setColor(0xffc267ff);
        map.fillRectangle(0, 0, 16, 1);
        map.setColor(0xad8454ff);
        map.fillRectangle(0, 1, 16, 1);
        return upload(map, Texture.TextureFilter.Nearest);
    }

    private static Texture portalFrame() {
        Pixmap map = new Pixmap(32, 44, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 44; y++) {
            for (int x = 0; x < 32; x++) {
                float dx = (x - 15.5f) / 15f;
                float dy = (y - 21.5f) / 20f;
                float radius = dx * dx + dy * dy;
                if (radius <= 1f && radius >= 0.53f) {
                    int color = radius > 0.91f ? 0x141d2bff
                            : radius < 0.67f ? 0x4de6cfff : 0x647384ff;
                    map.drawPixel(x, y, color);
                }
            }
        }
        map.setColor(0x3e4b5fff);
        map.fillRectangle(2, 39, 28, 5);
        map.setColor(0xffbf63ff);
        map.fillRectangle(12, 3, 8, 2);
        return upload(map, Texture.TextureFilter.Nearest);
    }

    private static Texture portalCore() {
        Pixmap map = new Pixmap(24, 34, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 34; y++) {
            for (int x = 0; x < 24; x++) {
                float dx = (x - 11.5f) / 12f;
                float dy = (y - 16.5f) / 17f;
                float radius = (float) Math.hypot(dx, dy);
                if (radius <= 1f) {
                    float spiral = MathUtils.sin((float) Math.atan2(dy, dx) * 3f + radius * 14f);
                    int color = radius > 0.85f ? 0x56f5daff
                            : spiral > 0.25f ? 0x25c1abff : 0x09656dff;
                    map.drawPixel(x, y, color);
                }
            }
        }
        return upload(map, Texture.TextureFilter.Nearest);
    }

    private static Texture glow() {
        Pixmap map = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                float radius = (float) Math.hypot(x - 15.5f, y - 15.5f) / 16f;
                float intensity = Math.max(0f, 1f - radius);
                map.drawPixel(x, y, 0xffffff00 | Math.round(255f * intensity * intensity));
            }
        }
        return upload(map, Texture.TextureFilter.Linear);
    }

    private static Texture upload(Pixmap map, Texture.TextureFilter filter) {
        try {
            Texture texture = new Texture(map);
            texture.setFilter(filter, filter);
            return texture;
        } finally {
            map.dispose();
        }
    }

    @Override
    public void dispose() {
        background.dispose();
        actors.dispose();
        steel.dispose();
        portalFrame.dispose();
        portalCore.dispose();
        glow.dispose();
    }
}
