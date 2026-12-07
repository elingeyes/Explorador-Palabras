package com.exploradores.juego.model;

public class SentenceItem {
    public String sentenceWithBlank; // Ej: "THE ___ IS RED"
    public String fullSentence;      // Ej: "THE APPLE IS RED"
    public String spanishMeaning;    // Ej: "La manzana es roja"
    public String missingWord;       // Ej: "APPLE"
    public String[] options;         // Ej: {"APPLE", "DOG", "BLUE"}

    public SentenceItem(String sentenceWithBlank, String fullSentence, String spanishMeaning, String missingWord, String[] options) {
        this.sentenceWithBlank = sentenceWithBlank;
        this.fullSentence = fullSentence;
        this.spanishMeaning = spanishMeaning;
        this.missingWord = missingWord.toUpperCase();
        this.options = options;
    }
}
