package com.exploradores.juego.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class UIHelper {

    public static Skin createGameSkin() {
        Skin skin = new Skin();

        BitmapFont font = new BitmapFont();
        font.getData().setScale(2.1f);
        skin.add("default-font", font);

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(3.0f);
        skin.add("title-font", titleFont);

        skin.add("white", createColorTexture(Color.WHITE));
        skin.add("btn-up", createRoundedRect(300, 80, new Color(0.95f, 0.45f, 0.1f, 1f)));
        skin.add("btn-down", createRoundedRect(300, 80, new Color(0.8f, 0.3f, 0.05f, 1f)));
        skin.add("btn-selected", createRoundedRect(300, 80, new Color(0.2f, 0.7f, 0.3f, 1f)));
        skin.add("panel", createRoundedRect(400, 200, new Color(1f, 1f, 1f, 0.94f)));

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.up = new TextureRegionDrawable(new TextureRegion(skin.get("btn-up", Texture.class)));
        btnStyle.down = new TextureRegionDrawable(new TextureRegion(skin.get("btn-down", Texture.class)));
        btnStyle.font = font;
        btnStyle.fontColor = Color.WHITE;
        skin.add("default", btnStyle);

        TextButton.TextButtonStyle selectedStyle = new TextButton.TextButtonStyle();
        selectedStyle.up = new TextureRegionDrawable(new TextureRegion(skin.get("btn-selected", Texture.class)));
        selectedStyle.down = new TextureRegionDrawable(new TextureRegion(skin.get("btn-down", Texture.class)));
        selectedStyle.font = font;
        selectedStyle.fontColor = Color.WHITE;
        skin.add("selected", selectedStyle);

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.DARK_GRAY);
        skin.add("default", labelStyle);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, new Color(0.4f, 0.1f, 0.6f, 1f));
        skin.add("title", titleStyle);

        return skin;
    }

    // Carga la imagen real de assets/characters/<name>.png o usa un círculo de color como respaldo
    public static Texture loadCharacterTexture(String characterName, Color fallbackColor) {
        String path = "characters/" + characterName.toLowerCase() + ".png";
        FileHandle file = Gdx.files.internal(path);
        if (file.exists()) {
            Texture tex = new Texture(file);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            return tex;
        }
        return createCharacterAvatar(fallbackColor);
    }

    // Carga la imagen real de assets/vocabulary/<word>.png o usa un cuadro de color como respaldo
    public static Texture loadVocabularyTexture(String englishWord, int r, int g, int b) {
        String path = "vocabulary/" + englishWord.toLowerCase() + ".png";
        FileHandle file = Gdx.files.internal(path);
        if (file.exists()) {
            Texture tex = new Texture(file);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            return tex;
        }
        return createRoundedRect(180, 180, new Color(r / 255f, g / 255f, b / 255f, 1f));
    }

    public static Texture createColorTexture(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    public static Texture createRoundedRect(int w, int h, Color color) {
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fillRectangle(0, 0, w, h);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.drawRectangle(0, 0, w, h);
        pixmap.drawRectangle(1, 1, w - 2, h - 2);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    public static Texture createCharacterAvatar(Color bgColor) {
        int size = 120;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(bgColor);
        pixmap.fillCircle(size / 2, size / 2, size / 2 - 4);
        pixmap.setColor(Color.WHITE);
        pixmap.drawCircle(size / 2, size / 2, size / 2 - 4);
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }
}
