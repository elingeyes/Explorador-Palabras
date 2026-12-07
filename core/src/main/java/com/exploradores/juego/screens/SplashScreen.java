package com.exploradores.juego.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.interfaces.HandwritingRecognizer;

import java.util.List;

public class SplashScreen extends BaseScreen {
    private Label statusLabel;
    private Texture logoTexture;

    public SplashScreen(MainGame game) {
        super(game);
        // Fondo completamente blanco
        bgR = 1f; bgG = 1f; bgB = 1f;

        Table table = new Table();
        table.setFillParent(true);

        // Cargar la imagen del escudo desde assets/escudo.png
        logoTexture = new Texture(Gdx.files.internal("escudo.png"));
        logoTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        Image logoImage = new Image(logoTexture);
        logoImage.setScaling(Scaling.fit); // Mantiene la proporción original sin deformarla

        statusLabel = new Label("Preparando aventura y descargando modelo de escritura...", game.skin);
        // Color verde oscuro institucional (o gris oscuro) para que resalte sobre el fondo blanco
        statusLabel.setColor(0.05f, 0.35f, 0.20f, 1f);

        // Centrado en pantalla: primero la imagen y debajo el texto
        table.add(logoImage).size(360, 360).padBottom(30).row();
        table.add(statusLabel);

        stage.addActor(table);
    }

    @Override
    public void show() {
        super.show();
        game.recognizer.checkAndDownloadModel(
            () -> Gdx.app.postRunnable(this::goNext),
            new HandwritingRecognizer.RecognitionCallback() {
                @Override
                public void onSuccess(List<String> candidates) {}

                @Override
                public void onFailure(String error) {
                    Gdx.app.postRunnable(() -> {
                        statusLabel.setText("Modo sin conexión: iniciando aventura...");
                        goNext();
                    });
                }
            }
        );
    }

    private void goNext() {
        if (!game.prefs.isTutorialCompleted()) {
            game.setScreen(new TutorialScreen(game));
        } else {
            game.setScreen(new MenuScreen(game));
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
    }
}
