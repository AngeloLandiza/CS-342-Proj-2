package edu.uic.cs342.client;

import javafx.scene.control.Label;

public class CardView extends Label {
    public CardView(String card) {
        super(card);
        getStyleClass().add("card");

        if (card.endsWith("♦") || card.endsWith("♥"))
            getStyleClass().add("card-red");
    }
}
