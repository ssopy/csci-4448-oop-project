package oop.pokemon.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.model.Pokemon;
import oop.pokemon.strategy.Difficulty;
import oop.pokemon.team.ChosenTeamFactory;
import oop.pokemon.team.RandomTeamFactory;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamFactory;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

public final class TeamSelectionView extends BorderPane {
    private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

    private final PokemonFactory pokemonFactory;
    private final Random random;
    private final Consumer<BattleSetup> onStart;
    private final TextField trainerName = new TextField("Red");
    private final ChoiceBox<Difficulty> difficulty = new ChoiceBox<>();
    private final Label trainerError = new Label();
    private final Label selectionError = new Label();
    private final Label selectionCount = new Label();
    private final Map<String, CheckBox> choices = new LinkedHashMap<>();
    private final Set<String> selectedNames = new LinkedHashSet<>();

    public TeamSelectionView(PokemonFactory pokemonFactory, Random random, Consumer<BattleSetup> onStart, Runnable onShowHistory) {
        this.pokemonFactory = Objects.requireNonNull(pokemonFactory);
        this.random = Objects.requireNonNull(random);
        this.onStart = Objects.requireNonNull(onStart);
        getStyleClass().add("team-selection");
        setPadding(new Insets(32));

        Label introduction = label("Pick one to six Pokémon. Your first pick leads the battle.", "muted");
        Button history = new Button("Battle history");
        history.setId("team-history");
        history.getStyleClass().add("secondary-button");
        history.setOnAction(event -> onShowHistory.run());
        HBox header = PageHeader.create("Pick your team", history);

        trainerName.setId("trainer-name");
        trainerName.setPromptText("Trainer name");
        trainerName.setMaxWidth(360);
        Label trainerLabel = label("Trainer name", "field-label");
        trainerLabel.setLabelFor(trainerName);
        configureError(trainerError);
        trainerName.textProperty().addListener((observable, previous, current) -> {
            if (!current.isBlank() && trainerError.isVisible()) {
                showTrainerError("");
            }
        });
        VBox trainerSection = new VBox(6, trainerLabel, trainerName, trainerError);
        trainerSection.getStyleClass().add("trainer-section");

        difficulty.getItems().addAll(Difficulty.values());
        difficulty.setValue(Difficulty.EASY);
        difficulty.setId("cpu-difficulty");
        difficulty.getStyleClass().add("difficulty-select");
        difficulty.setConverter(new StringConverter<>() {
            @Override
            public String toString(Difficulty value) {
                return value == null ? "" : value.displayName();
            }

            @Override
            public Difficulty fromString(String value) {
                return Difficulty.valueOf(value.toUpperCase(Locale.ROOT));
            }
        });
        String difficultyHelp = "Easy: random moves. Medium: mixed strategy. "
                + "Hard: type effectiveness, then move power.";
        difficulty.setTooltip(new Tooltip(difficultyHelp));
        difficulty.setAccessibleHelp(difficultyHelp);
        Label difficultyLabel = label("CPU difficulty", "field-label");
        difficultyLabel.setLabelFor(difficulty);
        VBox difficultySection = new VBox(6, difficultyLabel, difficulty);
        HBox setupFields = new HBox(24, trainerSection, difficultySection);

        Label rosterLabel = label("Available Pokémon", "section-title");
        selectionCount.getStyleClass().add("selection-count");
        Region countSpacer = new Region();
        HBox.setHgrow(countSpacer, Priority.ALWAYS);
        HBox selectionHeading = new HBox(12, rosterLabel, countSpacer, selectionCount);
        selectionHeading.setAlignment(Pos.CENTER_LEFT);
        selectionHeading.getStyleClass().add("selection-heading");
        setTop(new VBox(24, new VBox(header, introduction), setupFields, selectionHeading));

        TilePane speciesGrid = new TilePane(12, 12);
        speciesGrid.setPrefColumns(3);
        speciesGrid.setPrefTileWidth(240);
        speciesGrid.setTileAlignment(Pos.CENTER_LEFT);
        speciesGrid.setPadding(new Insets(4));
        speciesGrid.getStyleClass().add("species-grid");
        for (String name : pokemonFactory.availableSpecies()) {
            Pokemon pokemon = pokemonFactory.createPokemon(name);
            String type = pokemon.getType().name().toLowerCase(Locale.ROOT);
            String displayType = Character.toUpperCase(type.charAt(0)) + type.substring(1);
            CheckBox choice = new CheckBox(name + "\n" + displayType);
            choice.setId("species-" + name.toLowerCase(Locale.ROOT));
            choice.setAccessibleText(name + ", " + displayType + " type");
            choice.setMnemonicParsing(false);
            choice.setWrapText(true);
            choice.setMinWidth(0);
            choice.setPrefWidth(240);
            choice.setMinHeight(76);
            choice.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            choice.setTooltip(new Tooltip(pokemon.getStats().maxHp() + " HP · "
                    + pokemon.getMoves().size() + " moves"));
            choice.getStyleClass().add("species-choice");
            Sprites.front(name).ifPresent(sprite -> {
                ImageView icon = new ImageView(sprite);
                icon.setSmooth(false);
                icon.setPreserveRatio(true);
                icon.setFitHeight(Math.min(56, sprite.getHeight() * 1.5));
                StackPane iconBox = new StackPane(icon);
                iconBox.setMinSize(64, 56);
                iconBox.setPrefSize(64, 56);
                choice.setGraphic(iconBox);
            });
            choice.selectedProperty().addListener((observable, previous, selected) -> {
                if (selected) {
                    selectedNames.add(name);
                } else {
                    selectedNames.remove(name);
                }
                updateSelectionState();
            });
            choices.put(name, choice);
            speciesGrid.getChildren().add(choice);
        }

        ScrollPane rosterScroll = new ScrollPane(speciesGrid);
        rosterScroll.setFitToWidth(true);
        rosterScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rosterScroll.getStyleClass().add("roster-scroll");
        BorderPane.setMargin(rosterScroll, new Insets(16, 0, 16, 0));
        setCenter(rosterScroll);

        Button randomTeam = new Button("Random team");
        randomTeam.setId("random-team");
        randomTeam.getStyleClass().add("secondary-button");
        randomTeam.setDisable(choices.size() < Team.MAX_SIZE);
        randomTeam.setOnAction(event -> startRandomTeam());
        Button startBattle = new Button("Start battle");
        startBattle.setId("start-battle");
        startBattle.setDefaultButton(true);
        startBattle.getStyleClass().add("primary-button");
        startBattle.setOnAction(event -> startChosenTeam());
        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);
        HBox actions = new HBox(12, randomTeam, buttonSpacer, startBattle);
        actions.setAlignment(Pos.CENTER_LEFT);
        configureError(selectionError);
        Label randomHint = label(choices.size() >= Team.MAX_SIZE
                ? "Random team starts a battle with six randomly selected Pokémon."
                : "Random team needs at least six available Pokémon.", "muted");
        VBox footer = new VBox(10, selectionError, actions, randomHint);
        footer.getStyleClass().add("selection-footer");
        setBottom(footer);
        updateSelectionState();
    }

    private void startChosenTeam() {
        if (!validateTrainerName()) {
            return;
        }
        if (selectedNames.isEmpty()) {
            showError(selectionError, "Choose at least one Pokémon, or use Random team.");
            choices.values().stream().findFirst().ifPresent(CheckBox::requestFocus);
            return;
        }
        startTeam(new ChosenTeamFactory(pokemonFactory, List.copyOf(selectedNames)));
    }

    private void startRandomTeam() {
        if (validateTrainerName()) {
            startTeam(new RandomTeamFactory(pokemonFactory, random, Team.MAX_SIZE));
        }
    }

    private void startTeam(TeamFactory playerFactory) {
        onStart.accept(new BattleSetup(trainerName.getText().strip(), playerFactory, difficulty.getValue()));
    }

    private boolean validateTrainerName() {
        String name = trainerName.getText().strip();
        if (name.isBlank()) {
            showTrainerError("Enter your trainer name to start a battle.");
            trainerName.requestFocus();
            return false;
        }
        if (name.equalsIgnoreCase("CPU") || name.equalsIgnoreCase("DRAW")) {
            showTrainerError("Choose a trainer name other than CPU or DRAW.");
            trainerName.requestFocus();
            return false;
        }
        return true;
    }

    private void updateSelectionState() {
        selectionCount.setText(selectedNames.size() + " / " + Team.MAX_SIZE + " selected");
        boolean full = selectedNames.size() >= Team.MAX_SIZE;
        choices.values().forEach(choice -> choice.setDisable(full && !choice.isSelected()));
        if (!selectedNames.isEmpty()) {
            showError(selectionError, "");
        }
    }

    private void showTrainerError(String message) {
        showError(trainerError, message);
        trainerName.pseudoClassStateChanged(INVALID, !message.isEmpty());
        trainerName.setAccessibleHelp(message);
    }

    private static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static void configureError(Label error) {
        error.setWrapText(true);
        error.getStyleClass().add("validation-error");
        showError(error, "");
    }

    private static void showError(Label error, String message) {
        error.setText(message);
        error.setVisible(!message.isEmpty());
        error.setManaged(!message.isEmpty());
    }
}
