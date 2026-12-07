package com.exploradores.juego.model;

public class WordItem {
    public String english;
    public String spanish;
    public String category;
    public String hint;
    public int r, g, b; // Color representativo para el gráfico visual

    public WordItem(String english, String spanish, String category, String hint, int r, int g, int b) {
        this.english = english.toUpperCase();
        this.spanish = spanish;
        this.category = category;
        this.hint = hint;
        this.r = r;
        this.g = g;
        this.b = b;
    }
}
