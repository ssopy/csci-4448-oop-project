package oop.pokemon.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

final class PageHeader {
    private PageHeader() {
    }

    static HBox create(String screenTitle, Button... actions) {
        Label app = new Label("POKÉMON FIGHT SIMULATOR");
        app.getStyleClass().add("eyebrow");
        Label title = new Label(screenTitle);
        title.getStyleClass().add("page-title");
        title.setWrapText(true);
        VBox heading = new VBox(6, app, title);
        heading.setMinWidth(0);
        HBox.setHgrow(heading, Priority.ALWAYS);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(16, heading, spacer);
        header.getChildren().addAll(actions);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("page-header");
        return header;
    }
}
