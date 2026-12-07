package com.exploradores.juego.android;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import com.exploradores.juego.interfaces.SpeechService;

import java.util.Locale;

public class AndroidSpeechService implements SpeechService {
    private TextToSpeech tts;
    private boolean ready = false;

    public AndroidSpeechService(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                ready = true;
            }
        });
    }

    @Override
    public void speakSpanish(String text) {
        if (!ready) return;
        tts.setLanguage(new Locale("es", "ES"));
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ES_UTTERANCE");
    }

    @Override
    public void speakEnglish(String text) {
        if (!ready) return;
        tts.setLanguage(Locale.US);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "EN_UTTERANCE");
    }

    @Override
    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
