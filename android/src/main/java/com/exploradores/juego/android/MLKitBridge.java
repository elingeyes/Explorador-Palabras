package com.exploradores.juego.android;

import com.exploradores.juego.interfaces.HandwritingRecognizer;
import com.exploradores.juego.model.StrokePoint;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.Ink;
import com.google.mlkit.vision.digitalink.RecognitionCandidate;

import java.util.ArrayList;
import java.util.List;

public class MLKitBridge implements HandwritingRecognizer {
    private DigitalInkRecognizer recognizer;
    private DigitalInkRecognitionModel model;

    public MLKitBridge() {
        try {
            DigitalInkRecognitionModelIdentifier modelIdentifier =
                DigitalInkRecognitionModelIdentifier.fromLanguageTag("en-US");
            model = DigitalInkRecognitionModel.builder(modelIdentifier).build();
            recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void checkAndDownloadModel(Runnable onReady, RecognitionCallback onError) {
        if (model == null) {
            onError.onFailure("Modelo no inicializado");
            return;
        }
        RemoteModelManager remoteModelManager = RemoteModelManager.getInstance();
        remoteModelManager.isModelDownloaded(model)
            .addOnSuccessListener(isDownloaded -> {
                if (isDownloaded) {
                    onReady.run();
                } else {
                    DownloadConditions conditions = new DownloadConditions.Builder().build();
                    remoteModelManager.download(model, conditions)
                        .addOnSuccessListener(unused -> onReady.run())
                        .addOnFailureListener(e -> onError.onFailure(e.getMessage()));
                }
            })
            .addOnFailureListener(e -> onError.onFailure(e.getMessage()));
    }

    @Override
    public void recognizeStrokes(List<List<StrokePoint>> strokes, float canvasHeight, RecognitionCallback callback) {
        if (recognizer == null) {
            callback.onFailure("Reconocedor no disponible");
            return;
        }

        Ink.Builder inkBuilder = Ink.builder();
        for (List<StrokePoint> stroke : strokes) {
            Ink.Stroke.Builder strokeBuilder = Ink.Stroke.builder();
            for (StrokePoint point : stroke) {
                // Las coordenadas ya vienen invertidas correctamente desde DrawingPadActor
                strokeBuilder.addPoint(Ink.Point.create(point.x, point.y, point.timestamp));
            }
            inkBuilder.addStroke(strokeBuilder.build());
        }

        recognizer.recognize(inkBuilder.build())
            .addOnSuccessListener(result -> {
                List<String> candidates = new ArrayList<>();
                for (RecognitionCandidate candidate : result.getCandidates()) {
                    candidates.add(candidate.getText().trim().toUpperCase());
                }
                callback.onSuccess(candidates);
            })
            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
}
