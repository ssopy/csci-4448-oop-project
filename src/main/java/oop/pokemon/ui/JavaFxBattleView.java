package oop.pokemon.ui;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Ellipse;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

public class JavaFxBattleView extends BorderPane implements BattleView {
    private final CombatantCard player;
    private final CombatantCard cpu;
    private final GridPane moves = new GridPane();
    private final ListView<String> log = new ListView<>();
    private final Button newBattle = new Button("New battle");
    private final Label result = new Label("Choose a move for your active Pokémon.");
    private final Label historyError = new Label();
    private Consumer<Move> moveSelected;

    public JavaFxBattleView(String playerTrainer, String cpuTrainer, Runnable onNewBattle, Runnable onShowHistory) {
        getStyleClass().add("battle-view");
        player = new CombatantCard(playerTrainer, "player");
        cpu = new CombatantCard(cpuTrainer, "cpu");
        newBattle.setId("new-battle");
        newBattle.getStyleClass().add("secondary-button");
        newBattle.setOnAction(event -> onNewBattle.run());
        Button history = new Button("Battle history");
        history.setId("battle-history");
        history.getStyleClass().add("secondary-button");
        history.setOnAction(event -> onShowHistory.run());
        setTop(PageHeader.create("Battle", newBattle, history));

        GridPane combatants = new GridPane();
        combatants.setId("battle-field");
        combatants.getStyleClass().add("battle-field");
        ColumnConstraints fieldLeft = new ColumnConstraints();
        fieldLeft.setPercentWidth(50);
        ColumnConstraints fieldRight = new ColumnConstraints();
        fieldRight.setPercentWidth(50);
        combatants.getColumnConstraints().addAll(fieldLeft, fieldRight);
        GridPane.setValignment(cpu, VPos.TOP);
        GridPane.setValignment(player, VPos.BOTTOM);
        GridPane.setHalignment(player, HPos.RIGHT);
        combatants.add(cpu, 0, 0);
        combatants.add(cpu.stage, 1, 0);
        combatants.add(player.stage, 0, 1);
        combatants.add(player, 1, 1);
        result.setId("battle-result");
        result.setWrapText(true);
        result.getStyleClass().add("battle-result");
        historyError.setId("history-save-error");
        historyError.setWrapText(true);
        historyError.getStyleClass().add("validation-error");
        historyError.setVisible(false);
        historyError.setManaged(false);
        moves.setHgap(12);
        moves.setVgap(12);
        moves.setId("move-choices");
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        moves.getColumnConstraints().addAll(left, right);

        log.setId("battle-log");
        log.setPlaceholder(label("Attacks and status changes will appear here.", "muted"));
        log.setCellFactory(list -> new ListCell<>() {
            private final Label text = new Label();
            {
                text.setWrapText(true);
                text.maxWidthProperty().bind(list.widthProperty().subtract(40));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                text.setText(empty ? null : item);
                setGraphic(empty ? null : text);
                setText(null);
            }
        });
        VBox content = new VBox(16, combatants, result, historyError,
                moves, label("Battle log", "section-title"), log);
        content.getStyleClass().add("battle-content");
        VBox.setVgrow(log, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        setCenter(scroll);
    }

    public void setOnMoveSelected(Consumer<Move> handler) {
        moveSelected = Objects.requireNonNull(handler);
    }

    public void showHistorySaveError(String message) {
        historyError.setText(message);
        historyError.setVisible(true);
        historyError.setManaged(true);
    }

    @Override
    public void showPlayerActive(Pokemon pokemon) {
        player.show(pokemon);
    }

    @Override
    public void showCpuActive(Pokemon pokemon) {
        cpu.show(pokemon);
    }

    @Override
    public void updateHp(String name, int current, int max) {
        boolean playerMatches = player.hasName(name);
        boolean cpuMatches = cpu.hasName(name);
        if (playerMatches && cpuMatches) {
            throw new IllegalArgumentException("Use the Pokemon overload when both active names match.");
        }
        if (playerMatches) {
            player.updateHp(current, max);
        } else if (cpuMatches) {
            cpu.updateHp(current, max);
        }
    }

    @Override
    public void updateHp(Pokemon pokemon, int current, int max) {
        if (player.pokemon == pokemon) {
            player.updateHp(current, max);
        } else if (cpu.pokemon == pokemon) {
            cpu.updateHp(current, max);
        }
    }

    @Override
    public void updateStatus(Pokemon pokemon, String status) {
        if (player.pokemon == pokemon) {
            player.status.setText(status);
        } else if (cpu.pokemon == pokemon) {
            cpu.status.setText(status);
        }
    }

    @Override
    public void showMoves(List<Move> choices) {
        boolean restoreFocus = moves.getChildren().stream().anyMatch(node -> node.isFocused());
        moves.getChildren().clear();
        moves.setDisable(choices.isEmpty());
        for (int index = 0; index < choices.size(); index++) {
            Move move = choices.get(index);
            Label name = label(move.name(), "move-name");
            String typeName = displayType(move.type().name());
            String detail = String.format(Locale.ROOT, "%s · %d power", typeName, move.power());
            Label badge = label(typeName.toUpperCase(Locale.ROOT), "type-badge");
            badge.getStyleClass().add(typeClass(move.type().name()));
            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            HBox meta = new HBox(10, badge, gap, label("PWR " + move.power(), "move-power"));
            meta.setAlignment(Pos.CENTER_LEFT);
            VBox graphic = new VBox(8, name, meta);
            graphic.setMaxWidth(Double.MAX_VALUE);
            Button button = new Button();
            button.setGraphic(graphic);
            button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            graphic.prefWidthProperty().bind(button.widthProperty().subtract(36));
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setId("move-" + move.name().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-"));
            button.setAccessibleText("Use " + move.name() + ", " + detail);
            button.getStyleClass().addAll("move-button", typeClass(move.type().name()));
            button.setOnAction(event -> moveSelected.accept(move));
            if (move.effectChance() > 0) {
                button.setTooltip(new Tooltip(String.format(Locale.ROOT, "%.0f%% chance of %s",
                        move.effectChance() * 100, move.effect().name().toLowerCase(Locale.ROOT))));
            }
            moves.add(button, index % 2, index / 2);
        }
        if (restoreFocus) {
            if (choices.isEmpty()) {
                newBattle.requestFocus();
            } else {
                moves.getChildren().getFirst().requestFocus();
            }
        }
    }

    @Override
    public void appendLog(String message) {
        log.getItems().add(message);
        log.scrollTo(log.getItems().size() - 1);
    }

    @Override
    public void showWinner(String trainer) {
        result.setText(trainer + " wins!");
        moves.setDisable(true);
    }

    @Override
    public void showDraw() {
        result.setText("Draw — both teams are out of Pokémon.");
        moves.setDisable(true);
    }

    private static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static String typeClass(String type) {
        return "type-" + type.toLowerCase(Locale.ROOT);
    }

    private static String displayType(String type) {
        return type.charAt(0) + type.substring(1).toLowerCase(Locale.ROOT);
    }

    private static final class CombatantCard extends VBox {
        private final Label name = label("Preparing team…", "pokemon-name");
        private final Label type = label("", "type-badge");
        private final Label status = label("Healthy", "status-label");
        private final Label hp = label("", "hp-value");
        private final ProgressBar hpBar = new ProgressBar(1);
        private final ImageView sprite = new ImageView();
        private final StackPane stage;
        private final boolean back;
        private Pokemon pokemon;

        private CombatantCard(String trainer, String side) {
            super(8);
            back = side.equals("player");
            Ellipse platform = new Ellipse(back ? 120 : 100, back ? 26 : 22);
            platform.getStyleClass().add("platform");
            StackPane.setAlignment(platform, Pos.BOTTOM_CENTER);
            StackPane.setAlignment(sprite, Pos.BOTTOM_CENTER);
            StackPane.setMargin(sprite, new Insets(0, 0, back ? 4 : 14, 0));
            sprite.setId(side + "-sprite");
            stage = new StackPane(platform, sprite);
            stage.getStyleClass().add("sprite-stage");
            stage.setMinHeight(back ? 170 : 150);
            stage.setMouseTransparent(true);
            getStyleClass().add(side + "-card");
            getStyleClass().add("combatant-card");
            setMinWidth(0);
            setMaxWidth(Double.MAX_VALUE);
            setMaxHeight(USE_PREF_SIZE);
            name.setId(side + "-name");
            name.setWrapText(true);
            hp.setId(side + "-hp");
            status.setId(side + "-status");
            hpBar.setId(side + "-hp-bar");
            hpBar.setMaxWidth(Double.MAX_VALUE);
            hpBar.setMinHeight(12);
            hpBar.setPrefHeight(12);
            hpBar.setMaxHeight(12);
            hpBar.getStyleClass().add("hp-bar");
            HBox nameRow = new HBox(10, name, type);
            nameRow.setAlignment(Pos.CENTER_LEFT);
            Label hpTag = label("HP", "hp-tag");
            HBox hpRow = new HBox(8, hpTag, hpBar);
            hpRow.setAlignment(Pos.CENTER);
            HBox.setHgrow(hpBar, Priority.ALWAYS);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox footer = new HBox(8, status, spacer, hp);
            footer.setAlignment(Pos.CENTER_LEFT);
            getChildren().addAll(label(trainer, "trainer-label"), nameRow, hpRow, footer);
        }

        private void show(Pokemon active) {
            pokemon = Objects.requireNonNull(active);
            name.setText(active.getName());
            type.setText(displayType(active.getType().name()).toUpperCase(Locale.ROOT));
            type.getStyleClass().removeIf(style -> style.startsWith("type-") && !style.equals("type-badge"));
            type.getStyleClass().add(typeClass(active.getType().name()));
            Sprites.show(sprite, back ? Sprites.back(active.getName()) : Sprites.front(active.getName()),
                    back ? 3.0 : 2.4);
            status.setText(active.getStatus().name());
            updateHp(active.getCurrentHp(), active.getStats().maxHp());
        }

        private boolean hasName(String candidate) {
            return pokemon != null && pokemon.getName().equals(candidate);
        }

        private void updateHp(int current, int max) {
            hp.setText(String.format(Locale.ROOT, "%d / %d HP", current, max));
            double ratio = (double) current / max;
            hpBar.setProgress(ratio);
            hpBar.getStyleClass().removeAll("hp-mid", "hp-low");
            if (ratio <= 0.2) {
                hpBar.getStyleClass().add("hp-low");
            } else if (ratio <= 0.5) {
                hpBar.getStyleClass().add("hp-mid");
            }
            hpBar.setAccessibleText(pokemon.getName() + ": " + hp.getText());
        }
    }
}
