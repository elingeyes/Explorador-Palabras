package com.exploradores.juego.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class GamePreferences {
    private static final String PREFS_NAME = "exploradores_palabras_prefs";
    private final Preferences prefs;

    public GamePreferences() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
    }

    public boolean isTutorialCompleted() {
        return prefs.getBoolean("tutorialCompletado", false);
    }

    public void setTutorialCompleted(boolean completed) {
        prefs.putBoolean("tutorialCompletado", completed);
        prefs.flush();
    }

    public int getStars() {
        return prefs.getInteger("stars", 0);
    }

    public void addStars(int amount) {
        prefs.putInteger("stars", getStars() + amount);
        prefs.flush();
    }

    public boolean isLocationCompleted(int locationIndex) {
        return prefs.getBoolean("loc_" + locationIndex, false);
    }

    public void setLocationCompleted(int locationIndex, boolean completed) {
        prefs.putBoolean("loc_" + locationIndex, completed);
        prefs.flush();
    }

    // Estados: 0 = Nueva, 1 = En aprendizaje, 2 = Aprendida
    public int getWordStatus(String word) {
        return prefs.getInteger("word_status_" + word.toUpperCase(), 0);
    }

    public void setWordStatus(String word, int status) {
        int current = getWordStatus(word);
        if (status > current) {
            prefs.putInteger("word_status_" + word.toUpperCase(), status);
            prefs.flush();
        }
    }
}
