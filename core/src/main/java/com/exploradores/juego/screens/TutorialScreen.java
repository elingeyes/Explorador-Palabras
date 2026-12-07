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
import com.exploradores.juego.ui.UIHelper;

public class TutorialScreen extends BaseScreen {
    private int step = 0;
    private final String[] titles = {
        "Paso 1: ¡Hola, soy Dora!",
        "Paso 2: Conoce al Mapa",
        "Paso 3: Conoce a Mochila",
        "Paso 4: Resuelve Desafíos",
        "Paso 5: Escribe con tu dedo",
        "Paso 6: Gana Recompensas",
        "Paso 7: ¡Comienza la Aventura!"
    };
    private final String[] descriptions = {
        "¡Bienvenido a Exploradores de Palabras! Juntos aprenderemos inglés mediante divertidas aventuras.",
        "Mapa te mostrará los tres lugares que debemos visitar en cada misión.",
        "Cuando necesites ayuda, toca a Mochila para ver pistas y escuchar cómo suena cada palabra.",
        "Ordenarás letras, completarás palabras misteriosas y unirás parejas.",
        "Podrás escribir palabras en inglés directamente en la pantalla con tu dedo.",
        "Botas celebrará tus logros y ganarás estrellas e insignias. ¡Aquí no pierdes vidas!",
        "¿Estás listo para ayudar a recuperar las palabras mágicas? ¡Vámonos!"
    };

    private Label stepTitle;
    private Label stepDesc;
    private TextButton nextBtn;

    public TutorialScreen(MainGame game) {
        super(game);
        Table root = new Table();
        root.setFillParent(true);
        root.pad(40);

        Image doraAvatar = new Image(UIHelper.loadCharacterTexture("dora", new Color(0.9f, 0.3f, 0.6f, 1f)));
        stepTitle = new Label(titles[0], game.skin, "title");
        stepDesc = new Label(descriptions[0], game.skin);
        stepDesc.setWrap(true);
        stepDesc.setAlignment(Align.center);

        nextBtn = new TextButton("Siguiente", game.skin);
        nextBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                step++;
                if (step < titles.length) {
                    updateStep();
                } else {
                    game.prefs.setTutorialCompleted(true);
                    game.setScreen(new MenuScreen(game));
                }
            }
        });

        root.add(doraAvatar).size(130, 130).padBottom(20).row();
        root.add(stepTitle).padBottom(20).row();
        root.add(stepDesc).width(950).padBottom(40).row();
        root.add(nextBtn).size(320, 85);

        stage.addActor(root);
        game.speechService.speakSpanish(descriptions[0]);
    }

    private void updateStep() {
        stepTitle.setText(titles[step]);
        stepDesc.setText(descriptions[step]);
        game.speechService.speakSpanish(descriptions[step]);
        if (step == titles.length - 1) {
            nextBtn.setText("¡Comenzar!");
        }
    }
}
