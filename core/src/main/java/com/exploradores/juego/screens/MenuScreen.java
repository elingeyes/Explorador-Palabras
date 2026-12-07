package com.exploradores.juego.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.data.VocabularyRepository;
import com.exploradores.juego.model.WordItem;

public class MenuScreen extends BaseScreen {
    private Table infoOverlay;
    private Texture infoFrameTexture;

    public MenuScreen(MainGame game) {
        super(game);
        setBackgroundImage("menu_bg.png");
        bgR = 0.6f; bgG = 0.88f; bgB = 0.55f;

        Table root = new Table();
        root.setFillParent(true);
        root.pad(20);

        Label title = new Label("EXPLORADORES DE PALABRAS", game.skin, "title");

        // Marco de color café claro crema con borde café
        Table infoFrame = new Table();
        infoFrame.setBackground(createCreamBrownFrameDrawable());
        infoFrame.pad(10, 35, 10, 35);

        Label gradeLbl = new Label("GRADO: PRIMARIA", game.skin);
        gradeLbl.setColor(Color.BLACK);

        Label subjectLbl = new Label("ASIGNATURA: INGLES", game.skin);
        subjectLbl.setColor(Color.BLACK);

        infoFrame.add(gradeLbl).padBottom(4).row();
        infoFrame.add(subjectLbl);

        Label starsLbl = new Label("Estrellas obtenidas: " + game.prefs.getStars() , game.skin);
        starsLbl.setColor(new Color(0.85f, 0.55f, 0.05f, 1f));

        // 6 botones definidos en la sección 12.3 del GDD
        TextButton playBtn = new TextButton("Jugar", game.skin);
        TextButton continueBtn = new TextButton("Continuar aventura", game.skin);
        TextButton progressBtn = new TextButton("Mi progreso", game.skin);
        TextButton rewardsBtn = new TextButton("Colección de recompensas", game.skin);
        TextButton helpBtn = new TextButton("Ayuda", game.skin);
        TextButton exitBtn = new TextButton("Salir", game.skin);

        playBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MapScreen(game));
            }
        });

        continueBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Busca el primer lugar pendiente y abre directamente su misión
                int nextLoc = 0;
                for (int i = 0; i < 5; i++) {
                    if (!game.prefs.isLocationCompleted(i)) {
                        nextLoc = i;
                        break;
                    }
                }
                String[] names = {"1. Río Palabras", "2. Montaña Letras", "3. Puente Sonidos", "4. Valle Familia", "5. Gran Castillo"};
                game.setScreen(new MissionScreen(game, nextLoc, names[nextLoc]));
            }
        });

        progressBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showProgressOverlay();
            }
        });

        rewardsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showRewardsOverlay();
            }
        });

        helpBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new TutorialScreen(game));
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Table grid = new Table();
        grid.add(playBtn).size(420, 72).pad(8);
        grid.add(continueBtn).size(420, 72).pad(8).row();
        grid.add(progressBtn).size(420, 72).pad(8);
        grid.add(rewardsBtn).size(420, 72).pad(8).row();
        grid.add(helpBtn).size(420, 72).pad(8);
        grid.add(exitBtn).size(420, 72).pad(8);

        root.add(title).padBottom(8).row();
        root.add(infoFrame).padBottom(8).row();
        root.add(starsLbl).padBottom(14).row();
        root.add(grid);

        stage.addActor(root);
    }

    private TextureRegionDrawable createCreamBrownFrameDrawable() {
        int w = 480;
        int h = 95;
        int border = 4;

        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        // Borde café medio
        pixmap.setColor(new Color(0.62f, 0.44f, 0.26f, 1f));
        pixmap.fill();

        // Interior café claro crema
        pixmap.setColor(new Color(0.84f, 0.67f, 0.45f, 1.0f));
        pixmap.fillRectangle(border, border, w - border * 2, h - border * 2);

        infoFrameTexture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(infoFrameTexture));
    }

    private void showProgressOverlay() {
        int learned = 0, learning = 0, total = VocabularyRepository.getAllWords().size();
        for (WordItem w : VocabularyRepository.getAllWords()) {
            int st = game.prefs.getWordStatus(w.english);
            if (st == 2) learned++;
            else if (st == 1) learning++;
        }
        String text = "MI PROGRESO DE APRENDIZAJE\n\n"
            + "• Palabras aprendidas: " + learned + " de " + total + "\n"
            + "• Palabras en aprendizaje: " + learning + "\n"
            + "• Estrellas acumuladas: " + game.prefs.getStars() + " ★";
        openModal(text);
        game.speechService.speakSpanish("Tienes " + learned + " palabras aprendidas y " + game.prefs.getStars() + " estrellas.");
    }

    private void showRewardsOverlay() {
        String badge1 = game.prefs.isLocationCompleted(0) ? "[DESBLOQUEADA] Explorador de Animales" : "[Bloqueada] Explorador de Animales";
        String badge2 = game.prefs.isLocationCompleted(1) ? "[DESBLOQUEADA] Maestro de Colores y Frutas" : "[Bloqueada] Maestro de Colores y Frutas";
        String badge3 = game.prefs.getStars() >= 10 ? "[DESBLOQUEADA] Aventurero de las Palabras" : "[Bloqueada] Consigue 10 estrellas";

        String text = "COLECCIÓN DE INSIGNIAS\n\n"
            + "• " + badge1 + "\n"
            + "• " + badge2 + "\n"
            + "• " + badge3;
        openModal(text);
        game.speechService.speakSpanish("Aquí puedes ver tus insignias desbloqueadas.");
    }

    private void openModal(String content) {
        if (infoOverlay != null) infoOverlay.remove();

        infoOverlay = new Table();
        infoOverlay.setFillParent(true);

        Table box = new Table();
        box.setBackground(game.skin.getDrawable("panel"));
        box.pad(35);

        Label lbl = new Label(content, game.skin);
        lbl.setAlignment(Align.center);
        lbl.setWrap(true);

        TextButton closeBtn = new TextButton("Cerrar", game.skin);
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                infoOverlay.remove();
            }
        });

        box.add(lbl).width(780).padBottom(25).row();
        box.add(closeBtn).size(260, 70);

        infoOverlay.add(box);
        stage.addActor(infoOverlay);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (infoFrameTexture != null) {
            infoFrameTexture.dispose();
        }
    }
}
