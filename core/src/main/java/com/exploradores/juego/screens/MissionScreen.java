package com.exploradores.juego.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.data.VocabularyRepository;
import com.exploradores.juego.model.WordItem;
import com.exploradores.juego.ui.UIHelper;

import java.util.List;

public class MissionScreen extends BaseScreen {

    public MissionScreen(MainGame game, final int locationIndex, final String placeName) {
        super(game);
        setBackgroundImage("mission_bg.png");
        bgR = 0.52f; bgG = 0.82f; bgB = 0.92f; // Azul cielo aventura

        List<WordItem> words = VocabularyRepository.getMissionWords(locationIndex);

        Table root = new Table();
        root.setFillParent(true);
        root.pad(30);

        // Personajes acompañantes: Dora, Botas y Mochila
        Table charactersRow = new Table();
        Image doraImg = new Image(UIHelper.loadCharacterTexture("dora", new Color(0.9f, 0.3f, 0.6f, 1f)));
        Image bootsImg = new Image(UIHelper.loadCharacterTexture("boots", new Color(0.3f, 0.6f, 0.95f, 1f)));
        Image backpackImg = new Image(UIHelper.loadCharacterTexture("backpack", new Color(0.6f, 0.2f, 0.8f, 1f)));

        charactersRow.add(doraImg).size(110, 110).padRight(25);
        charactersRow.add(bootsImg).size(110, 110).padRight(25);
        charactersRow.add(backpackImg).size(110, 110);

        Label title = new Label("MISIÓN: " + placeName.toUpperCase(), game.skin, "title");

        String storyText = "¡Hola! Soy Dora. Zorro ha escondido las palabras mágicas en " + placeName + ".\n"
            + "Botas te animará y Mochila guardará las pistas que necesites.\n"
            + "¿Nos ayudas a recuperar estas " + words.size() + " palabras en inglés?";

        Label storyLbl = new Label(storyText, game.skin);
        storyLbl.setWrap(true);
        storyLbl.setAlignment(Align.center);

        // Vista previa de las palabras que se aprenderán en esta misión
        Table previewPanel = new Table();
        previewPanel.setBackground(game.skin.getDrawable("panel"));
        previewPanel.pad(15);

        StringBuilder previewWords = new StringBuilder("Vocabulario a descubrir:   ");
        for (WordItem w : words) {
            previewWords.append(w.spanish).append("   •   ");
        }
        Label previewLbl = new Label(previewWords.toString(), game.skin);
        previewPanel.add(previewLbl);

        // Botones de navegación
        Table buttonsRow = new Table();
        TextButton backBtn = new TextButton("Volver al Mapa", game.skin);
        TextButton startBtn = new TextButton("¡Iniciar Misión!", game.skin);

        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapScreen(game));
            }
        });

        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new ChallengeScreen(game, locationIndex, placeName));
            }
        });

        buttonsRow.add(backBtn).size(300, 80).padRight(30);
        buttonsRow.add(startBtn).size(340, 80);

        root.add(charactersRow).padBottom(15).row();
        root.add(title).padBottom(15).row();
        root.add(storyLbl).width(1000).padBottom(20).row();
        root.add(previewPanel).padBottom(30).row();
        root.add(buttonsRow);

        stage.addActor(root);
        game.speechService.speakSpanish("Misión en " + placeName + ". ¡Ayúdanos a recuperar las palabras mágicas!");
    }
}
