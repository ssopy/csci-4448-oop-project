package oop.pokemon.ui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import oop.pokemon.battle.Battle;
import oop.pokemon.battle.DamageCalculator;
import oop.pokemon.factory.JsonPokemonFactory;
import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.persistence.BattleHistoryRepository;
import oop.pokemon.persistence.HistoryRecordingObserver;
import oop.pokemon.persistence.JsonFileBattleHistoryRepository;
import oop.pokemon.strategy.MoveStrategy;
import oop.pokemon.team.BattleMatchup;
import oop.pokemon.team.MatchupFactory;
import oop.pokemon.team.RandomTeamFactory;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

public class PokemonApp extends Application {
    private final Random random = new Random();
    private final BattleHistoryRepository history =
            new JsonFileBattleHistoryRepository(Path.of("data", "battle-history.json"));
    private PokemonFactory pokemonFactory;
    private Scene scene;

    public static void launchApp(String[] args) {
        Application.launch(PokemonApp.class, args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(
                getClass().getResourceAsStream("/pokemon.json")), StandardCharsets.UTF_8)) {
            pokemonFactory = new JsonPokemonFactory(reader);
        }
        scene = new Scene(new TeamSelectionView(pokemonFactory, random,
                this::startBattle, this::showHistory), 980, 740);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/oop/pokemon/ui/pokemon.css")).toExternalForm());
        stage.setTitle("Pokémon Fight Simulator");
        stage.setMinWidth(760);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    private void showTeamSelection() {
        scene.setRoot(new TeamSelectionView(pokemonFactory, random, this::startBattle, this::showHistory));
    }

    private void showHistory() {
        Parent previous = scene.getRoot();
        scene.setRoot(new BattleHistoryView(history, () -> scene.setRoot(previous)));
    }

    private void startBattle(BattleSetup setup) {
        Team player = setup.playerFactory().create(setup.trainerName());
        Team cpu = new RandomTeamFactory(pokemonFactory, random, Team.MAX_SIZE).create("CPU");
        MoveStrategy strategy = setup.difficulty().create(random);
        DamageCalculator calculator = new DamageCalculator(random);
        MatchupFactory matchups = (p, c) -> new BattleMatchup(new Battle(p, c, strategy, calculator));
        TeamBattle battle = new TeamBattle(player, cpu, matchups);
        JavaFxBattleView view = new JavaFxBattleView(setup.trainerName(),
                cpu.getTrainerName() + " · " + setup.difficulty().displayName(),
                this::showTeamSelection, this::showHistory);
        BattlePresenter presenter = new BattlePresenter(battle, view, new AttackResultFormatter());
        battle.addObserver(new HistoryRecordingObserver(battle, setup.difficulty(), history,
                failure -> view.showHistorySaveError("Battle finished, but its result could not be saved. "
                        + failure.getMessage())));
        view.setOnMoveSelected(presenter::onMoveSelected);
        scene.setRoot(view);
        presenter.start();
    }
}
