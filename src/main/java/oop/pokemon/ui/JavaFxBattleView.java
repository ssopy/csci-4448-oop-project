package oop.pokemon.ui;

import javafx.geometry.Pos;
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
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        newBattle.setId("new-battle");
        newBattle.getStyleClass().add("secondary-button");
        newBattle.setOnAction(event -> onNewBattle.run());
        Button history = new Button("Battle history");
        history.setId("battle-history");
        history.getStyleClass().add("secondary-button");
        history.setOnAction(event -> onShowHistory.run());
        Label title = label("Pokémon Fight Simulator", "page-title");
        title.setWrapText(true);
        VBox heading = new VBox(6, label("BATTLE", "eyebrow"), title);
        heading.setMinWidth(0);
        HBox.setHgrow(heading, Priority.ALWAYS);
        HBox header = new HBox(16, heading, spacer, history, newBattle);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("page-header");
        setTop(header);

        HBox combatants = new HBox(20, player, cpu);
        HBox.setHgrow(player, Priority.ALWAYS);
        HBox.setHgrow(cpu, Priority.ALWAYS);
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
        VBox content = new VBox(16, combatants, result, historyError, label("Choose your move", "section-title"),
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
            Label detail = label(String.format(Locale.ROOT, "%s · %d power", displayType(move.type().name()),
                    move.power()), "muted");
            Button button = new Button();
            button.setGraphic(new VBox(5, name, detail));
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setId("move-" + move.name().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-"));
            button.setAccessibleText("Use " + move.name() + ", " + detail.getText());
            button.getStyleClass().add("move-button");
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

    private static String displayType(String type) {
        return type.charAt(0) + type.substring(1).toLowerCase(Locale.ROOT);
    }

    private static final class CombatantCard extends VBox {
        private final Label name = label("Preparing team…", "pokemon-name");
        private final Label type = label("", "type-label");
        private final Label status = label("Healthy", "status-label");
        private final Label hp = label("", "hp-value");
        private final ProgressBar hpBar = new ProgressBar(1);
        private Pokemon pokemon;

        private CombatantCard(String trainer, String side) {
            super(12);
            getStyleClass().add("combatant-card");
            setMinWidth(0);
            setMaxWidth(Double.MAX_VALUE);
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
            getChildren().addAll(label(trainer, "trainer-label"), name,
                    new HBox(12, type, status), hpBar, hp);
        }

        private void show(Pokemon active) {
            pokemon = Objects.requireNonNull(active);
            name.setText(active.getName());
            type.setText(displayType(active.getType().name()));
            status.setText(active.getStatus().name());
            updateHp(active.getCurrentHp(), active.getStats().maxHp());
        }

        private boolean hasName(String candidate) {
            return pokemon != null && pokemon.getName().equals(candidate);
        }

        private void updateHp(int current, int max) {
            hp.setText(String.format(Locale.ROOT, "%d / %d HP", current, max));
            hpBar.setProgress((double) current / max);
            hpBar.setAccessibleText(pokemon.getName() + ": " + hp.getText());
        }
    }
}
