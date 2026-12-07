package com.exploradores.juego.interfaces;

import com.exploradores.juego.model.StrokePoint;
import java.util.List;

public interface HandwritingRecognizer {
    interface RecognitionCallback {
        void onSuccess(List<String> candidates);
        void onFailure(String error);
    }

    void checkAndDownloadModel(Runnable onReady, RecognitionCallback onError);
    void recognizeStrokes(List<List<StrokePoint>> strokes, float canvasHeight, RecognitionCallback callback);
}
