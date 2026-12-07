package com.exploradores.juego.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.exploradores.juego.MainGame;

public abstract class BaseScreen extends ScreenAdapter {
    protected final MainGame game;
    protected final Stage stage;
    protected float bgR = 0.85f, bgG = 0.95f, bgB = 1f;
    protected Texture bgTexture;

    public BaseScreen(MainGame game) {
        this.game = game;
        // Resolución virtual horizontal estándar 1280x720
        this.stage = new Stage(new StretchViewport(1280, 820));
    }

    protected void setBackgroundImage(String fileName) {
        if (Gdx.files.internal("backgrounds/" + fileName).exists()) {
            if (bgTexture != null) {
                bgTexture.dispose();
            }
            bgTexture = new Texture(Gdx.files.internal("backgrounds/" + fileName));
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(bgR, bgG, bgB, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (bgTexture != null) {
            stage.getViewport().apply();
            stage.getBatch().setProjectionMatrix(stage.getCamera().combined);
            stage.getBatch().begin();
            stage.getBatch().draw(bgTexture, 0, 0, stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
            stage.getBatch().end();
        }

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        if (bgTexture != null) {
            bgTexture.dispose();
        }
        stage.dispose();
    }
}
