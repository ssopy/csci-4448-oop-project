package oop.pokemon.persistence;

import oop.pokemon.strategy.Difficulty;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;
import oop.pokemon.team.TeamObserver;

import java.time.Clock;
import java.util.Objects;
import java.util.function.Consumer;

public final class HistoryRecordingObserver implements TeamObserver {
    private final String playerTrainer;
    private final String cpuTrainer;
    private final Difficulty difficulty;
    private final BattleHistoryRepository repository;
    private final Clock clock;
    private final Consumer<IllegalStateException> onSaveError;
    private boolean recorded;

    public HistoryRecordingObserver(TeamBattle battle, Difficulty difficulty,
                                    BattleHistoryRepository repository,
                                    Consumer<IllegalStateException> onSaveError) {
        this(battle, difficulty, repository, Clock.systemUTC(), onSaveError);
    }

    public HistoryRecordingObserver(TeamBattle battle, Difficulty difficulty,
                                    BattleHistoryRepository repository, Clock clock,
                                    Consumer<IllegalStateException> onSaveError) {
        Objects.requireNonNull(battle);
        playerTrainer = battle.getPlayerTeam().getTrainerName();
        cpuTrainer = battle.getCpuTeam().getTrainerName();
        this.difficulty = Objects.requireNonNull(difficulty);
        this.repository = Objects.requireNonNull(repository);
        this.clock = Objects.requireNonNull(clock);
        this.onSaveError = Objects.requireNonNull(onSaveError);
    }

    @Override
    public void onBattleEnded(Team winner, Team loser, int turns) {
        record(winner.getTrainerName(), turns);
    }

    @Override
    public void onBattleDraw(Team player, Team cpu, int turns) {
        record("DRAW", turns);
    }

    private void record(String winner, int turns) {
        if (recorded) {
            return;
        }
        recorded = true;
        BattleRecord record = new BattleRecord(playerTrainer, cpuTrainer, winner,
                turns, difficulty.name(), clock.millis());
        try {
            repository.save(record);
        } catch (IllegalStateException exception) {
            onSaveError.accept(exception);
        }
    }
}
