package com.exploradores.juego.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.exploradores.juego.MainGame;
import com.exploradores.juego.ui.UIHelper;

public class MapScreen extends BaseScreen {

    public MapScreen(MainGame game) {
        super(game);
        bgR = 0.96f; bgG = 0.90f; bgB = 0.72f;

        Table root = new Table();
        root.setFillParent(true);
        root.pad(20);

        Image mapAvatar = new Image(UIHelper.loadCharacterTexture("map", new Color(0.95f, 0.75f, 0.2f, 1f)));
        Label header = new Label("EL MAPA DE AVENTURAS", game.skin, "title");
        Label sub = new Label("¡Soy el Mapa! Elige un lugar para explorar:", game.skin);

        Table row1 = new Table();
        row1.add(createPlaceCard(0, "1. Río Palabras", "Animales")).pad(10);
        row1.add(createPlaceCard(1, "2. Montaña Letras", "Frutas/Colores")).pad(10);
        row1.add(createPlaceCard(2, "3. Puente Sonidos", "Naturaleza")).pad(10);

        Table row2 = new Table();
        row2.add(createPlaceCard(3, "4. Valle Familia", "Familia/Cuerpo")).pad(10);
        row2.add(createPlaceCard(4, "5. Gran Castillo", "Alimentos/Útiles")).pad(10);

        TextButton backBtn = new TextButton("Volver al Menú", game.skin);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        TextButton sentencesBtn = new TextButton("Nivel Experto: Frases", game.skin);
        sentencesBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SentenceChallengeScreen(game));
            }
        });

        // Fila inferior con ambos botones bien ordenados lado a lado
        Table navRow = new Table();
        navRow.add(backBtn).size(300, 68).padRight(35);
        navRow.add(sentencesBtn).size(360, 68);

        // Orden de arriba hacia abajo en pantalla
        root.add(mapAvatar).size(80, 80).padBottom(5).row();
        root.add(header).padBottom(5).row();
        root.add(sub).padBottom(15).row();
        root.add(row1).padBottom(10).row();
        root.add(row2).padBottom(15).row();
        root.add(navRow);

        stage.addActor(root);
        game.speechService.speakSpanish("¡Soy el Mapa! Selecciona un lugar para comenzar la aventura.");
    }

    private Table createPlaceCard(final int index, final String placeName, String topic) {
        Table card = new Table();
        card.setBackground(game.skin.getDrawable("panel"));
        card.pad(12);

        boolean done = game.prefs.isLocationCompleted(index);
        Label nameLbl = new Label(placeName, game.skin);
        Label topicLbl = new Label(topic, game.skin);
        Label statusLbl = new Label(done ? "¡COMPLETADO! " : "Disponible", game.skin);
        statusLbl.setColor(done ? new Color(0.1f, 0.6f, 0.2f, 1f) : Color.ORANGE);

        TextButton goBtn = new TextButton(done ? "Repetir" : "¡Ir!", game.skin);
        goBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Ahora pasa primero por la pantalla de Presentación de Misión (RF05 / 12.5)
                game.setScreen(new MissionScreen(game, index, placeName));
            }
        });

        card.add(nameLbl).padBottom(5).row();
        card.add(topicLbl).padBottom(5).row();
        card.add(statusLbl).padBottom(10).row();
        card.add(goBtn).size(220, 58);
        return card;
    }
}
