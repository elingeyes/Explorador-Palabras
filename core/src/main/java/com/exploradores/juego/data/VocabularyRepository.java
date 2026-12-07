package com.exploradores.juego.data;

import com.exploradores.juego.model.WordItem;
import java.util.ArrayList;
import java.util.List;

public class VocabularyRepository {

    public static List<WordItem> getMissionWords(int missionIndex) {
        List<WordItem> list = new ArrayList<>();
        switch (missionIndex) {
            case 0: // Nivel 1: Río de las Palabras (Animales)
                list.add(new WordItem("DOG", "PERRO", "Animales", "Hace 'guau' y mueve la cola.", 160, 110, 60));
                list.add(new WordItem("CAT", "GATO", "Animales", "Dice 'miau' y le gusta dormir.", 220, 150, 50));
                list.add(new WordItem("BIRD", "PÁJARO", "Animales", "Tiene plumas y vuela por el cielo.", 70, 170, 230));
                break;
            case 1: // Nivel 2: Montaña de Letras (Frutas y Colores)
                list.add(new WordItem("APPLE", "MANZANA", "Frutas", "Fruta roja y crujiente.", 220, 40, 40));
                list.add(new WordItem("BANANA", "BANANA", "Frutas", "Fruta amarilla alargada.", 245, 215, 40));
                list.add(new WordItem("BLUE", "AZUL", "Colores", "El color del cielo despejado.", 40, 100, 230));
                break;
            case 2: // Nivel 3: Puente de Sonidos (Naturaleza y Escuela)
                list.add(new WordItem("SUN", "SOL", "Naturaleza", "Brilla en el cielo durante el día.", 250, 210, 30));
                list.add(new WordItem("TREE", "ÁRBOL", "Naturaleza", "Tiene tronco y hojas verdes.", 50, 160, 60));
                list.add(new WordItem("BOOK", "LIBRO", "Objetos escolares", "Tiene páginas para leer.", 130, 80, 200));
                break;
            case 3: // Nivel 4: Valle de la Familia (Familia y Cuerpo)
                list.add(new WordItem("MOTHER", "MADRE", "Familia", "Mamá en inglés.", 235, 110, 160));
                list.add(new WordItem("FATHER", "PADRE", "Familia", "Papá en inglés.", 60, 130, 200));
                list.add(new WordItem("HAND", "MANO", "Partes del cuerpo", "Tiene cinco dedos.", 240, 180, 140));
                break;
            case 4: // Nivel 5: Castillo del Gran Explorador (Alimentos y Escuela)
                list.add(new WordItem("WATER", "AGUA", "Alimentos", "Líquido transparente para beber.", 80, 190, 245));
                list.add(new WordItem("BREAD", "PAN", "Alimentos", "Se hornea con harina.", 200, 145, 75));
                list.add(new WordItem("PENCIL", "LÁPIZ", "Objetos escolares", "Sirve para escribir y dibujar.", 240, 190, 30));
                break;
        }
        return list;
    }

    public static List<WordItem> getAllWords() {
        List<WordItem> all = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            all.addAll(getMissionWords(i));
        }
        return all;
    }
}
