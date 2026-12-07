package com.exploradores.juego.android;
import com.exploradores.juego.MainGame;


import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;

        MLKitBridge mlKitBridge = new MLKitBridge();
        AndroidSpeechService speechService = new AndroidSpeechService(this);

        initialize(new MainGame(mlKitBridge, speechService), config);
    }
}
