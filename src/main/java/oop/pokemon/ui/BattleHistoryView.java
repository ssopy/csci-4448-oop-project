package oop.pokemon.ui;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import oop.pokemon.persistence.BattleHistoryRepository;
import oop.pokemon.persistence.BattleRecord;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;

public final class BattleHistoryView extends BorderPane {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault());

    private final BattleHistoryRepository repository;
    private final TableView<BattleRecord> battles = new TableView<>();
    private final ListView<String> wins = new ListView<>();
    private final Label summary = label("", "muted");
    private final Label error = label("", "validation-error");
    private final HBox errorRow;

    public BattleHistoryView(BattleHistoryRepository repository, Runnable onBack) {
        this.repository = Objects.requireNonNull(repository);
        Objects.requireNonNull(onBack);
        getStyleClass().add("history-view");
        setPadding(new Insets(28, 32, 28, 32));

        Button back = new Button("Back");
        back.setId("history-back");
        back.setCancelButton(true);
        back.getStyleClass().add("secondary-button");
        back.setOnAction(event -> onBack.run());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox heading = new HBox(16, label("Battle history", "page-title"), spacer, back);
        heading.setAlignment(Pos.CENTER_LEFT);
        Label introduction = label("Completed battles, newest first. Select a column heading to sort.", "muted");
        VBox header = new VBox(10, heading, introduction);
        header.getStyleClass().add("page-header");
        setTop(header);

        configureBattles();
        wins.setId("history-wins");
        wins.setAccessibleText("Wins by trainer. Draws do not count as wins.");
        wins.setPlaceholder(label("No wins recorded.", "muted"));
        wins.setPrefHeight(120);
        wins.setMaxHeight(140);
        wins.setCellFactory(list -> new ListCell<>() {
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

        Button retry = new Button("Retry");
        retry.setId("history-retry");
        retry.getStyleClass().add("secondary-button");
        retry.setOnAction(event -> reload());
        HBox.setHgrow(error, Priority.ALWAYS);
        errorRow = new HBox(16, error, retry);
        errorRow.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(14, summary, errorRow, battles,
                label("Wins by trainer", "section-title"), wins);
        VBox.setVgrow(battles, Priority.ALWAYS);
        setCenter(content);
        reload();
    }

    private void configureBattles() {
        battles.setId("history-table");
        battles.setAccessibleText("Saved battles: date and time, player, CPU, winner, turns, and difficulty.");
        battles.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        battles.setMinHeight(180);

        TableColumn<BattleRecord, Long> date = new TableColumn<>("Date and time");
        date.setMinWidth(130);
        date.setPrefWidth(170);
        date.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().epochMillis()));
        date.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long epochMillis, boolean empty) {
                super.updateItem(epochMillis, empty);
                setText(empty || epochMillis == null ? null : DATE_TIME.format(Instant.ofEpochMilli(epochMillis)));
            }
        });
        date.setSortType(TableColumn.SortType.DESCENDING);
        battles.getColumns().add(date);
        battles.getColumns().add(textColumn("Player", BattleRecord::playerTrainer, 100));
        battles.getColumns().add(textColumn("CPU", BattleRecord::cpuTrainer, 80));
        battles.getColumns().add(textColumn("Winner", record ->
                "DRAW".equals(record.winner()) ? "Draw" : record.winner(), 100));

        TableColumn<BattleRecord, Integer> turns = new TableColumn<>("Turns");
        turns.setMinWidth(60);
        turns.setPrefWidth(70);
        turns.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().turns()));
        battles.getColumns().add(turns);
        battles.getColumns().add(textColumn("Difficulty", record -> displayDifficulty(record.difficulty()), 90));
        battles.getSortOrder().add(date);
    }

    private void reload() {
        try {
            List<BattleRecord> records = List.copyOf(repository.findAll());
            Map<String, Long> winCounts = new TreeMap<>();
            for (BattleRecord record : records) {
                winCounts.putIfAbsent(record.playerTrainer(), 0L);
                winCounts.putIfAbsent(record.cpuTrainer(), 0L);
                if (!"DRAW".equals(record.winner())) {
                    winCounts.merge(record.winner(), 1L, Long::sum);
                }
            }
            battles.getItems().setAll(records);
            battles.sort();
            wins.getItems().setAll(winCounts.entrySet().stream()
                    .map(entry -> entry.getKey() + " · " + entry.getValue()
                            + (entry.getValue() == 1 ? " win" : " wins"))
                    .toList());
            summary.setText(records.size() + (records.size() == 1 ? " saved battle" : " saved battles"));
            battles.setPlaceholder(label("No battles saved yet. Finish a battle to see it here.", "muted"));
            showError(false);
        } catch (IllegalStateException failure) {
            battles.getItems().clear();
            wins.getItems().clear();
            summary.setText("Saved results are unavailable.");
            error.setText("Could not load battle history. Check that the history file is readable, then retry.");
            battles.setPlaceholder(label("Use Retry to load your saved battles.", "muted"));
            showError(true);
        }
    }

    private void showError(boolean visible) {
        errorRow.setVisible(visible);
        errorRow.setManaged(visible);
    }

    private static TableColumn<BattleRecord, String> textColumn(String heading,
            Function<BattleRecord, String> value, double width) {
        TableColumn<BattleRecord, String> column = new TableColumn<>(heading);
        column.setMinWidth(70);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private static String displayDifficulty(String value) {
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1).toLowerCase(Locale.ROOT);
    }

    private static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add(styleClass);
        return label;
    }
}
