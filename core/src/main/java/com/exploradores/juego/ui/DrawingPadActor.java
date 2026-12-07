package com.exploradores.juego.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.exploradores.juego.model.StrokePoint;

import java.util.ArrayList;
import java.util.List;

public class DrawingPadActor extends Actor {
    private Pixmap pixmap;
    private Texture texture;
    private final List<List<StrokePoint>> strokes = new ArrayList<>();
    private List<StrokePoint> currentStroke;
    private float lastX, lastY;
    private boolean initialized = false;

    public DrawingPadActor() {
        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                currentStroke = new ArrayList<>();
                // AQUÍ SE SOLUCIONA EL CONFLICTO DE COORDENADAS:
                // Scene2D da (x,y) locales donde y=0 es abajo.
                // Para ML Kit, y=0 es arriba, así que guardamos (getHeight() - y).
                currentStroke.add(new StrokePoint(x, getHeight() - y, System.currentTimeMillis()));
                lastX = x;
                lastY = y;
                drawDot(x, y);
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (currentStroke != null) {
                    currentStroke.add(new StrokePoint(x, getHeight() - y, System.currentTimeMillis()));
                    drawLine(lastX, lastY, x, y);
                    lastX = x;
                    lastY = y;
                }
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (currentStroke != null && !currentStroke.isEmpty()) {
                    strokes.add(currentStroke);
                    currentStroke = null;
                }
            }
        });
    }

    private void initPixmap() {
        int w = Math.max(1, (int) getWidth());
        int h = Math.max(1, (int) getHeight());
        pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        clearCanvas();
        texture = new Texture(pixmap);
        initialized = true;
    }

    public void clearCanvas() {
        strokes.clear();
        if (pixmap != null) {
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            pixmap.setColor(new Color(0.2f, 0.6f, 0.9f, 1f));
            pixmap.drawRectangle(0, 0, pixmap.getWidth(), pixmap.getHeight());
            pixmap.drawRectangle(2, 2, pixmap.getWidth() - 4, pixmap.getHeight() - 4);
            // Línea guía punteada para ayudar a los niños a escribir recto
            pixmap.setColor(Color.LIGHT_GRAY);
            int guideY = (int) (pixmap.getHeight() * 0.7f);
            for (int i = 20; i < pixmap.getWidth() - 20; i += 20) {
                pixmap.drawLine(i, guideY, i + 10, guideY);
            }
            if (texture != null) texture.draw(pixmap, 0, 0);
        }
    }

    private void drawDot(float x, float y) {
        if (!initialized) return;
        int py = (int) (getHeight() - y);
        pixmap.setColor(new Color(0.1f, 0.1f, 0.4f, 1f));
        pixmap.fillCircle((int) x, py, 6);
        texture.draw(pixmap, 0, 0);
    }

    private void drawLine(float x1, float y1, float x2, float y2) {
        if (!initialized) return;
        int py1 = (int) (getHeight() - y1);
        int py2 = (int) (getHeight() - y2);
        pixmap.setColor(new Color(0.1f, 0.1f, 0.4f, 1f));
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                pixmap.drawLine((int) x1 + dx, py1 + dy, (int) x2 + dx, py2 + dy);
            }
        }
        texture.draw(pixmap, 0, 0);
    }

    public List<List<StrokePoint>> getStrokes() {
        return strokes;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!initialized && getWidth() > 0 && getHeight() > 0) {
            initPixmap();
        }
        if (texture != null) {
            batch.draw(texture, getX(), getY(), getWidth(), getHeight());
        }
    }

    public void dispose() {
        if (pixmap != null) pixmap.dispose();
        if (texture != null) texture.dispose();
    }
}
