package oop.pokemon.persistence;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.strategy.Difficulty;
import oop.pokemon.team.Matchup;
import oop.pokemon.team.MatchupFactory;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;
import oop.pokemon.team.TeamObserver;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static oop.pokemon.testutil.PokemonTestFactory.TACKLE;
import static org.junit.jupiter.api.Assertions.*;

class HistoryRecordingObserverTest {
    private static final long TIMESTAMP = 1_796_100_000_000L;
    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochMilli(TIMESTAMP), ZoneOffset.UTC);

    private final PokemonTestFactory pokemonFactory = new PokemonTestFactory();
    private final InMemoryBattleHistoryRepository repository = new InMemoryBattleHistoryRepository();
    private final List<IllegalStateException> errors = new ArrayList<>();

    @Test
    void testRecordsPlayerWinOnlyWhenTheEntireTeamBattleEnds() {
        TeamBattle battle = battle(0, 100, "C1", "C2");
        observe(battle, Difficulty.HARD, repository);
        assertTrue(repository.findAll().isEmpty());

        battle.playTurn(TACKLE);

        assertFalse(battle.isOver());
        assertEquals("C2", battle.getCpuActive().getName());
        assertTrue(repository.findAll().isEmpty());

        battle.playTurn(TACKLE);

        assertTrue(battle.isOver());
        assertEquals(List.of(new BattleRecord("Red", "CPU", "Red", 2, "HARD", TIMESTAMP)),
                repository.findAll());
        assertTrue(errors.isEmpty());
    }

    @Test
    void testCpuWinPreservesPlayerAndCpuTrainerFields() {
        TeamBattle battle = battle(100, 0, "C1");
        observe(battle, Difficulty.MEDIUM, repository);

        battle.playTurn(TACKLE);

        assertEquals(List.of(new BattleRecord("Red", "CPU", "CPU", 1, "MEDIUM", TIMESTAMP)),
                repository.findAll());
        assertEquals(1, repository.winsFor("CPU"));
        assertEquals(0, repository.winsFor("Red"));
    }

    @Test
    void testRecordsSimultaneousFinalKnockoutAsDraw() {
        TeamBattle battle = battle(100, 100, "C1");
        observe(battle, Difficulty.EASY, repository);

        battle.playTurn(TACKLE);

        assertEquals(List.of(new BattleRecord("Red", "CPU", "DRAW", 1, "EASY", TIMESTAMP)),
                repository.findAll());
        assertEquals(0, repository.winsFor("Red"));
        assertEquals(0, repository.winsFor("CPU"));
    }

    @Test
    void testDuplicateTerminalNotificationsDoNotSaveAgain() {
        TeamBattle battle = battle(0, 100, "C1");
        HistoryRecordingObserver observer = observe(battle, Difficulty.EASY, repository);

        battle.playTurn(TACKLE);
        observer.onBattleEnded(battle.getPlayerTeam(), battle.getCpuTeam(), 1);
        observer.onBattleDraw(battle.getPlayerTeam(), battle.getCpuTeam(), 1);

        assertEquals(1, repository.findAll().size());
        assertEquals("Red", repository.findAll().get(0).winner());
    }

    @Test
    void testSaveFailureDoesNotInterruptBattleCompletionOrOtherObservers() {
        TeamBattle battle = battle(0, 100, "C1");
        IllegalStateException failure = new IllegalStateException("History file is read-only.");
        int[] attempts = {0};
        BattleHistoryRepository failingRepository = new BattleHistoryRepository() {
            @Override
            public void save(BattleRecord record) {
                attempts[0]++;
                throw failure;
            }

            @Override
            public List<BattleRecord> findAll() {
                return List.of();
            }
        };
        HistoryRecordingObserver observer = observe(battle, Difficulty.EASY, failingRepository);
        List<String> winners = new ArrayList<>();
        battle.addObserver(new TeamObserver() {
            @Override
            public void onBattleEnded(Team winner, Team loser, int turns) {
                winners.add(winner.getTrainerName());
            }
        });

        assertDoesNotThrow(() -> battle.playTurn(TACKLE));
        observer.onBattleEnded(battle.getPlayerTeam(), battle.getCpuTeam(), 1);

        assertTrue(battle.isOver());
        assertEquals(List.of("Red"), winners);
        assertEquals(List.of(failure), errors);
        assertEquals(1, attempts[0]);
    }

    private HistoryRecordingObserver observe(TeamBattle battle, Difficulty difficulty,
                                              BattleHistoryRepository historyRepository) {
        HistoryRecordingObserver observer = new HistoryRecordingObserver(
                battle, difficulty, historyRepository, CLOCK, errors::add);
        battle.addObserver(observer);
        return observer;
    }

    private TeamBattle battle(int damageToPlayer, int damageToCpu, String... cpuNames) {
        Team player = new Team("Red", List.of(pokemon("Pikachu")));
        Team cpu = new Team("CPU", Arrays.stream(cpuNames).map(this::pokemon).toList());
        MatchupFactory matchups = (playerPokemon, cpuPokemon) -> new Matchup() {
            @Override
            public boolean isOver() {
                return playerPokemon.isFainted() || cpuPokemon.isFainted();
            }

            @Override
            public List<AttackResult> playTurn(Move playerMove) {
                playerPokemon.takeDamage(damageToPlayer);
                cpuPokemon.takeDamage(damageToCpu);
                return List.of();
            }
        };
        return new TeamBattle(player, cpu, matchups);
    }

    private Pokemon pokemon(String name) {
        return pokemonFactory.createPokemon(name, Type.NORMAL, 100, 50, TACKLE);
    }
}
