package com.exploradores.juego.data;

import com.exploradores.juego.model.SentenceItem;
import java.util.ArrayList;
import java.util.List;

public class SentenceRepository {

    public static List<SentenceItem> getSentences() {
        List<SentenceItem> list = new ArrayList<>();

        list.add(new SentenceItem(
            "THE ___ IS RED",
            "THE APPLE IS RED",
            "La manzana es roja",
            "APPLE",
            new String[]{"APPLE", "DOG", "WATER"}
        ));

        list.add(new SentenceItem(
            "I DRINK ___ EVERY DAY",
            "I DRINK WATER EVERY DAY",
            "Yo tomo agua todos los días",
            "WATER",
            new String[]{"BOOK", "WATER", "CAT"}
        ));

        list.add(new SentenceItem(
            "MY ___ HAS A BIG TREE",
            "MY HOUSE HAS A BIG TREE",
            "Mi casa tiene un árbol grande",
            "HOUSE",
            new String[]{"SUN", "HOUSE", "PENCIL"}
        ));

        list.add(new SentenceItem(
            "THE ___ CAN FLY HIGH",
            "THE BIRD CAN FLY HIGH",
            "El pájaro puede volar alto",
            "BIRD",
            new String[]{"BIRD", "BREAD", "BLUE"}
        ));

        list.add(new SentenceItem(
            "I WRITE WITH MY ___",
            "I WRITE WITH MY PENCIL",
            "Yo escribo con mi lápiz",
            "PENCIL",
            new String[]{"FATHER", "BANANA", "PENCIL"}
        ));

        return list;
    }
}
