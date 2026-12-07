package com.exploradores.juego.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.data.VocabularyRepository;
import com.exploradores.juego.interfaces.HandwritingRecognizer;
import com.exploradores.juego.model.WordItem;
import com.exploradores.juego.ui.DrawingPadActor;
import com.exploradores.juego.ui.UIHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChallengeScreen extends BaseScreen {
    private final int locationIndex;
    private final String placeName;
    private final List<WordItem> words;

    private int wordIdx = 0;
    private int activityType = 0; // 0: Palabra Misteriosa, 1: Letras Desordenadas, 2: Escritura ML Kit
    private int correctCount = 0;

    private Table activityContainer;
    private Label doraDialog;
    private Label progressLbl;
    private String builtWord = "";
    private DrawingPadActor drawingPad;

    // Variables para la 4ª mecánica: Une las parejas
    private String selectedEnglish = null;
    private TextButton selectedEnglishBtn = null;
    private int pairsMatched = 0;

    public ChallengeScreen(MainGame game, int locationIndex, String placeName) {
        super(game);
        setBackgroundImage("challenge_bg.png");
        this.locationIndex = locationIndex;
        this.placeName = placeName;
        this.words = VocabularyRepository.getMissionWords(locationIndex);

        Table root = new Table();
        root.setFillParent(true);
        root.pad(20);

        Table topBar = new Table();
        Image doraImg = new Image(UIHelper.loadCharacterTexture("dora", new Color(0.9f, 0.3f, 0.6f, 1f)));
        doraDialog = new Label("", game.skin);
        doraDialog.setWrap(true);

        TextButton backpackBtn = new TextButton("Mochila (Pista)", game.skin);
        backpackBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int idx = Math.min(wordIdx, words.size() - 1);
                WordItem current = words.get(idx);
                String tip = "Mochila dice: " + current.hint + " (" + current.english + ")";
                doraDialog.setText(tip);
                game.speechService.speakSpanish("Pista de Mochila: " + current.hint);
            }
        });

        TextButton listenBtn = new TextButton("Escuchar", game.skin);
        listenBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int idx = Math.min(wordIdx, words.size() - 1);
                game.speechService.speakEnglish(words.get(idx).english);
            }
        });

        progressLbl = new Label("", game.skin);

        topBar.add(doraImg).size(90, 90).padRight(15);
        topBar.add(doraDialog).width(580).padRight(15);
        topBar.add(backpackBtn).size(240, 70).padRight(10);
        topBar.add(listenBtn).size(180, 70).padRight(15);
        topBar.add(progressLbl);

        activityContainer = new Table();
        activityContainer.setBackground(game.skin.getDrawable("panel"));

        root.add(topBar).fillX().padBottom(15).row();
        root.add(activityContainer).expand().fill();

        stage.addActor(root);
        loadCurrentChallenge();
    }

    private void loadCurrentChallenge() {
        if (drawingPad != null) {
            drawingPad.dispose();
            drawingPad = null;
        }
        activityContainer.clear();

        // Si ya completó las 3 palabras individuales, pasamos a la 4ª mecánica: Une las parejas
        if (wordIdx >= words.size()) {
            buildMatchPairsActivity();
            return;
        }

        WordItem current = words.get(wordIdx);
        game.prefs.setWordStatus(current.english, 1);
        progressLbl.setText("Reto " + (wordIdx + 1) + "/4");

        // Carga la imagen real desde assets/vocabulary/<palabra>.png (o color de respaldo)
        Table visualCard = new Table();
        Image vocabImg = new Image(UIHelper.loadVocabularyTexture(current.english, current.r, current.g, current.b));
        Label spanishLbl = new Label(current.spanish, game.skin, "title");
        visualCard.add(vocabImg).size(180, 180).padBottom(10).row();
        visualCard.add(spanishLbl);

        activityContainer.add(visualCard).padRight(40);

        Table rightPanel = new Table();
        if (activityType == 0) {
            buildMysteryWordActivity(rightPanel, current);
        } else if (activityType == 1) {
            buildScrambledLettersActivity(rightPanel, current);
        } else {
            buildHandwritingActivity(rightPanel, current);
        }
        activityContainer.add(rightPanel).expand().fill();
    }

    // MECÁNICA 1: Palabras misteriosas
    private void buildMysteryWordActivity(Table panel, final WordItem item) {
        String word = item.english;
        int missingIdx = word.length() / 2;
        final char missingChar = word.charAt(missingIdx);

        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            masked.append(i == missingIdx ? "_ " : word.charAt(i) + " ");
        }

        String msg = "Dora: Zorro escondió una letra de " + item.spanish + ". ¿Cuál falta?";
        doraDialog.setText(msg);
        game.speechService.speakSpanish(msg);

        Label maskedLbl = new Label(masked.toString(), game.skin, "title");
        Table optionsRow = new Table();

        List<Character> options = new ArrayList<>();
        options.add(missingChar);
        options.add(missingChar == 'A' ? 'O' : 'A');
        options.add(missingChar == 'E' ? 'I' : 'E');
        Collections.shuffle(options);

        for (final char opt : options) {
            TextButton btn = new TextButton(String.valueOf(opt), game.skin);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (opt == missingChar) {
                        onWordSolved(item);
                    } else {
                        String retry = "Botas: ¡Buen intento! Esa no es. ¡Inténtalo de nuevo!";
                        doraDialog.setText(retry);
                        game.speechService.speakSpanish(retry);
                    }
                }
            });
            optionsRow.add(btn).size(120, 100).pad(15);
        }

        panel.add(maskedLbl).padBottom(40).row();
        panel.add(optionsRow);
    }

    // MECÁNICA 2: Letras desordenadas
    private void buildScrambledLettersActivity(Table panel, final WordItem item) {
        builtWord = "";
        String msg = "Dora: Ordena las letras para formar " + item.spanish + " en inglés.";
        doraDialog.setText(msg);
        game.speechService.speakSpanish(msg);

        final Label targetLbl = new Label("_ _ _", game.skin, "title");
        Table lettersRow = new Table();

        List<Character> chars = new ArrayList<>();
        for (char c : item.english.toCharArray()) chars.add(c);
        Collections.shuffle(chars);

        for (final char c : chars) {
            final TextButton charBtn = new TextButton(String.valueOf(c), game.skin);
            charBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    builtWord += c;
                    targetLbl.setText(builtWord);
                    charBtn.setVisible(false);
                    if (builtWord.length() == item.english.length()) {
                        if (builtWord.equals(item.english)) {
                            onWordSolved(item);
                        } else {
                            doraDialog.setText("Botas: ¡Casi! Vamos a ordenarlas otra vez.");
                            game.speechService.speakSpanish("¡Casi! Vamos a ordenarlas otra vez.");
                            loadCurrentChallenge();
                        }
                    }
                }
            });
            lettersRow.add(charBtn).size(110, 100).pad(10);
        }

        TextButton resetBtn = new TextButton("Reiniciar letras", game.skin);
        resetBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                loadCurrentChallenge();
            }
        });

        panel.add(targetLbl).padBottom(30).row();
        panel.add(lettersRow).padBottom(25).row();
        panel.add(resetBtn).size(260, 65);
    }

    // MECÁNICA 3: Escritura táctil con Google ML Kit
    private void buildHandwritingActivity(Table panel, final WordItem item) {
        String msg = "Dora: ¡Tu turno! Escribe " + item.spanish + " (" + item.english + ") con tu dedo:";
        doraDialog.setText(msg);
        game.speechService.speakSpanish("Escribe con tu dedo cómo se dice " + item.spanish + " en inglés.");

        drawingPad = new DrawingPadActor();

        Table btns = new Table();
        TextButton clearBtn = new TextButton("Borrar", game.skin);
        TextButton checkBtn = new TextButton("¡Comprobar!", game.skin);

        clearBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                drawingPad.clearCanvas();
            }
        });

        checkBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (drawingPad.getStrokes().isEmpty()) {
                    doraDialog.setText("Dora: Primero escribe la palabra en el recuadro blanco.");
                    return;
                }
                doraDialog.setText("Analizando tu escritura...");
                game.recognizer.recognizeStrokes(drawingPad.getStrokes(), drawingPad.getHeight(),
                    new HandwritingRecognizer.RecognitionCallback() {
                        @Override
                        public void onSuccess(final List<String> candidates) {
                            Gdx.app.postRunnable(() -> {
                                boolean matched = false;
                                for (String cand : candidates) {
                                    if (cand.replace(" ", "").equalsIgnoreCase(item.english)) {
                                        matched = true;
                                        break;
                                    }
                                }
                                if (matched) {
                                    onWordSolved(item);
                                } else {
                                    String seen = candidates.isEmpty() ? "?" : candidates.get(0);
                                    String feedback = "Botas: Leí '" + seen + "'. Borra e intenta escribir " + item.english;
                                    doraDialog.setText(feedback);
                                    game.speechService.speakSpanish("Buen intento. Borra e intenta escribirlo de nuevo.");
                                }
                            });
                        }

                        @Override
                        public void onFailure(final String error) {
                            Gdx.app.postRunnable(() -> doraDialog.setText("Error ML Kit: " + error));
                        }
                    });
            }
        });

        btns.add(clearBtn).size(220, 75).padRight(20);
        btns.add(checkBtn).size(260, 75);

        panel.add(drawingPad).size(680, 290).padBottom(15).row();
        panel.add(btns);
    }

    // MECÁNICA 4: Une las parejas (Inglés <-> Español)
    private void buildMatchPairsActivity() {
        progressLbl.setText("Reto 4/4");
        selectedEnglish = null;
        selectedEnglishBtn = null;
        pairsMatched = 0;

        String msg = "Dora: ¡Último reto! Toca una palabra en inglés y luego su significado en español.";
        doraDialog.setText(msg);
        game.speechService.speakSpanish(msg);

        Table leftCol = new Table();
        Table rightCol = new Table();

        List<WordItem> englishList = new ArrayList<>(words);
        List<WordItem> spanishList = new ArrayList<>(words);
        Collections.shuffle(englishList);
        Collections.shuffle(spanishList);

        for (final WordItem item : englishList) {
            final TextButton enBtn = new TextButton(item.english, game.skin);
            enBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (selectedEnglishBtn != null) {
                        selectedEnglishBtn.setStyle(game.skin.get("default", TextButton.TextButtonStyle.class));
                    }
                    selectedEnglish = item.english;
                    selectedEnglishBtn = enBtn;
                    enBtn.setStyle(game.skin.get("selected", TextButton.TextButtonStyle.class));
                    game.speechService.speakEnglish(item.english);
                }
            });
            leftCol.add(enBtn).size(280, 85).pad(12).row();
        }

        for (final WordItem item : spanishList) {
            final TextButton esBtn = new TextButton(item.spanish, game.skin);
            esBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (selectedEnglish == null) {
                        doraDialog.setText("Dora: Primero toca una palabra en inglés de la izquierda.");
                        return;
                    }
                    if (selectedEnglish.equals(item.english)) {
                        esBtn.setVisible(false);
                        selectedEnglishBtn.setVisible(false);
                        selectedEnglish = null;
                        selectedEnglishBtn = null;
                        pairsMatched++;
                        correctCount++;
                        game.prefs.addStars(1);

                        if (pairsMatched == words.size()) {
                            game.prefs.setLocationCompleted(locationIndex, true);
                            game.setScreen(new ResultScreen(game, placeName, words, correctCount));
                        } else {
                            doraDialog.setText("¡Muy bien! ¡Pareja correcta!");
                        }
                    } else {
                        doraDialog.setText("Botas: ¡Ups! Esa pareja no coincide. Intenta otra vez.");
                        game.speechService.speakSpanish("Esa pareja no coincide. Intenta otra vez.");
                    }
                }
            });
            rightCol.add(esBtn).size(280, 85).pad(12).row();
        }

        activityContainer.add(leftCol).padRight(80);
        activityContainer.add(rightCol);
    }

    private void onWordSolved(WordItem item) {
        correctCount++;
        game.prefs.setWordStatus(item.english, 2);
        game.prefs.addStars(1);
        game.speechService.speakEnglish(item.english);

        wordIdx++;
        activityType = (activityType + 1) % 3;
        loadCurrentChallenge();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (drawingPad != null) drawingPad.dispose();
    }
}
