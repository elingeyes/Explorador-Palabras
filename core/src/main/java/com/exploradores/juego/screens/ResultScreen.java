package com.exploradores.juego.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.model.WordItem;
import com.exploradores.juego.ui.UIHelper;

import java.util.List;

public class ResultScreen extends BaseScreen {

    public ResultScreen(MainGame game, String placeName, List<WordItem> learnedWords, int starsEarned) {
        super(game);
        setBackgroundImage("result_bg.png");
        bgR = 0.98f; bgG = 0.88f; bgB = 0.45f; // Dorado celebración

        Table root = new Table();
        root.setFillParent(true);
        root.pad(30);

        Table charactersRow = new Table();
        Image dora = new Image(UIHelper.loadCharacterTexture("dora", new Color(0.9f, 0.3f, 0.6f, 1f)));
        Image boots = new Image(UIHelper.loadCharacterTexture("boots", new Color(0.3f, 0.6f, 0.95f, 1f)));
        charactersRow.add(dora).size(120, 120).padRight(30);
        charactersRow.add(boots).size(120, 120);

        Label congrats = new Label("¡LO HICIMOS!", game.skin, "title");
        Label placeLbl = new Label("Completaste: " + placeName, game.skin);
        Label starsLbl = new Label("Estrellas ganadas: " + starsEarned , game.skin);

        StringBuilder wordsSummary = new StringBuilder("Palabras recuperadas: ");
        for (WordItem w : learnedWords) {
            wordsSummary.append(w.english).append(" (").append(w.spanish).append(")   ");
        }
        Label wordsLbl = new Label(wordsSummary.toString(), game.skin);

        TextButton mapBtn = new TextButton("Volver al Mapa", game.skin);
        mapBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapScreen(game));
            }
        });

        root.add(charactersRow).padBottom(20).row();
        root.add(congrats).padBottom(15).row();
        root.add(placeLbl).padBottom(10).row();
        root.add(starsLbl).padBottom(15).row();
        root.add(wordsLbl).padBottom(35).row();
        root.add(mapBtn).size(340, 85);

        stage.addActor(root);
        game.speechService.speakSpanish("¡Lo hicimos! Completaste " + placeName + " y ganaste " + starsEarned + " estrellas.");
    }
}
