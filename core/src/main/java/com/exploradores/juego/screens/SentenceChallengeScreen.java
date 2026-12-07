package com.exploradores.juego.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.data.SentenceRepository;
import com.exploradores.juego.model.SentenceItem;

import java.util.List;

public class SentenceChallengeScreen extends BaseScreen {
    private final List<SentenceItem> sentences;
    private int currentIndex = 0;
    private int score = 0;

    private Label progressLbl;
    private Label spanishLbl;
    private Label sentenceLbl;
    private Label feedbackLbl;
    private Table optionsTable;
    private TextButton nextBtn;

    public SentenceChallengeScreen(MainGame game) {
        super(game);
        setBackgroundImage("challenge_bg.png");
        bgR = 0.88f; bgG = 0.94f; bgB = 1f;

        // Bajamos un poco la música para escuchar bien la pronunciación en inglés
        game.setMusicVolume(0.12f);
        sentences = SentenceRepository.getSentences();

        Table root = new Table();
        root.setFillParent(true);
        root.pad(25);

        Label header = new Label("NIVEL EXPERTO: COMPLETA LA FRASE", game.skin, "title");
        progressLbl = new Label("", game.skin);

        // Panel central con la frase
        Table card = new Table();
        card.setBackground(game.skin.getDrawable("panel"));
        card.pad(30);

        spanishLbl = new Label("", game.skin);
        spanishLbl.setColor(new Color(0.2f, 0.2f, 0.2f, 1f));

        sentenceLbl = new Label("", game.skin, "title");
        sentenceLbl.setColor(new Color(0.05f, 0.35f, 0.75f, 1f));
        sentenceLbl.setAlignment(Align.center);

        TextButton listenBtn = new TextButton("Escuchar Frase", game.skin);
        listenBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SentenceItem current = sentences.get(currentIndex);
                game.speechService.speakEnglish(current.fullSentence);
            }
        });

        card.add(spanishLbl).padBottom(15).row();
        card.add(sentenceLbl).padBottom(20).row();
        card.add(listenBtn).size(280, 65);

        optionsTable = new Table();
        feedbackLbl = new Label("Elige la palabra que completa la oración", game.skin);

        // Barra inferior
        Table bottomBar = new Table();
        TextButton backBtn = new TextButton("Volver al Mapa", game.skin);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setMusicVolume(0.25f);
                game.setScreen(new MapScreen(game));
            }
        });

        nextBtn = new TextButton("Siguiente Frase", game.skin);
        nextBtn.setVisible(false);
        nextBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentIndex++;
                if (currentIndex < sentences.size()) {
                    loadCurrentSentence();
                } else {
                    finishChallenge();
                }
            }
        });

        bottomBar.add(backBtn).size(280, 70).padRight(40);
        bottomBar.add(nextBtn).size(300, 70);

        root.add(header).padBottom(5).row();
        root.add(progressLbl).padBottom(15).row();
        root.add(card).width(850).padBottom(20).row();
        root.add(optionsTable).padBottom(15).row();
        root.add(feedbackLbl).padBottom(15).row();
        root.add(bottomBar);

        stage.addActor(root);
        loadCurrentSentence();
    }

    private void loadCurrentSentence() {
        SentenceItem item = sentences.get(currentIndex);
        progressLbl.setText("Frase " + (currentIndex + 1) + " de " + sentences.size());
        spanishLbl.setText("Significado: \"" + item.spanishMeaning + "\"");
        sentenceLbl.setText(item.sentenceWithBlank);
        feedbackLbl.setText("Selecciona la palabra correcta:");
        feedbackLbl.setColor(Color.BLACK);
        nextBtn.setVisible(false);

        optionsTable.clear();
        for (final String opt : item.options) {
            TextButton optBtn = new TextButton(opt, game.skin);
            optBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    checkAnswer(opt);
                }
            });
            optionsTable.add(optBtn).size(260, 75).pad(12);
        }

        // Pronuncia la pista en español y la frase completa en inglés
        game.speechService.speakEnglish(item.fullSentence);
    }

    private void checkAnswer(String selectedWord) {
        SentenceItem item = sentences.get(currentIndex);
        if (selectedWord.equalsIgnoreCase(item.missingWord)) {
            score++;
            game.prefs.addStars(2);
            sentenceLbl.setText(item.fullSentence);
            feedbackLbl.setText("¡Excelente! +2 Estrellas ★");
            feedbackLbl.setColor(new Color(0.1f, 0.6f, 0.2f, 1f));
            optionsTable.clear();
            nextBtn.setVisible(true);
            game.speechService.speakEnglish("Great job! " + item.fullSentence);
        } else {
            feedbackLbl.setText("Intenta de nuevo. Escucha la frase otra vez.");
            feedbackLbl.setColor(Color.RED);
            game.speechService.speakSpanish("Casi, escucha con atención e intenta otra vez.");
        }
    }

    private void finishChallenge() {
        game.setMusicVolume(0.25f);
        game.speechService.speakSpanish("¡Felicidades! Completaste el nivel de frases en inglés.");
        game.setScreen(new MapScreen(game));
    }
}
