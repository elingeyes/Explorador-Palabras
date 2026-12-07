package com.exploradores.juego;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.exploradores.juego.data.GamePreferences;
import com.exploradores.juego.interfaces.HandwritingRecognizer;
import com.exploradores.juego.interfaces.SpeechService;
import com.exploradores.juego.screens.SplashScreen;
import com.exploradores.juego.ui.UIHelper;

public class MainGame extends Game {
    public final HandwritingRecognizer recognizer;
    public final SpeechService speechService;
    public GamePreferences prefs;
    public Skin skin;
    private Music bgMusic;
    private boolean musicMuted = false;

    public MainGame(HandwritingRecognizer recognizer, SpeechService speechService) {
        this.recognizer = recognizer;
        this.speechService = speechService;
    }

    @Override
    public void create() {
        prefs = new GamePreferences();
        skin = UIHelper.createGameSkin();
        initBackgroundMusic();
        setScreen(new SplashScreen(this));
    }

    private void initBackgroundMusic() {
        String[] extensions = {".mp3", ".ogg", ".wav"};
        for (String ext : extensions) {
            String path = "music/aventura_bg" + ext;
            if (Gdx.files.internal(path).exists()) {
                bgMusic = Gdx.audio.newMusic(Gdx.files.internal(path));
                bgMusic.setLooping(true);
                bgMusic.setVolume(0.25f); // Volumen suave para no tapar la voz de Dora/TTS
                bgMusic.play();
                break;
            }
        }
    }

    public void setMusicVolume(float volume) {
        if (bgMusic != null && !musicMuted) {
            bgMusic.setVolume(volume);
        }
    }

    public void toggleMusic() {
        if (bgMusic == null) return;
        musicMuted = !musicMuted;
        if (musicMuted) {
            bgMusic.pause();
        } else {
            bgMusic.play();
        }
    }

    public boolean isMusicMuted() {
        return musicMuted;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (bgMusic != null) bgMusic.dispose();
        if (skin != null) skin.dispose();
        if (speechService != null) speechService.shutdown();
    }
}
