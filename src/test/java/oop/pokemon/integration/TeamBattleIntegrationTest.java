package oop.pokemon.integration;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.battle.Battle;
import oop.pokemon.battle.DamageCalculator;
import oop.pokemon.battle.MoveEffectApplier;
import oop.pokemon.battle.SpeedTurnOrder;
import oop.pokemon.factory.JsonPokemonFactory;
import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.model.Pokemon;
import oop.pokemon.persistence.BattleRecord;
import oop.pokemon.persistence.HistoryRecordingObserver;
import oop.pokemon.persistence.JsonFileBattleHistoryRepository;
import oop.pokemon.strategy.Difficulty;
import oop.pokemon.strategy.MoveStrategy;
import oop.pokemon.team.BattleMatchup;
import oop.pokemon.team.ChosenTeamFactory;
import oop.pokemon.team.RandomTeamFactory;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;
import oop.pokemon.team.TeamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TeamBattleIntegrationTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);
    private static final List<String> PLAYER_SPECIES =
            List.of("Charmander", "Squirtle", "Bulbasaur", "Pikachu", "Glaceon", "Eevee");

    @TempDir
    Path folder;

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void testSeededTeamBattlesRepeatAndAppendPersistentResults(Difficulty difficulty) throws IOException {
        Path file = folder.resolve(difficulty.name() + ".json");

        BattleTrace first = playBattle(file, difficulty, 42);
        BattleTrace second = playBattle(file, difficulty, 42);

        assertEquals(first, second);
        JsonFileBattleHistoryRepository reopened = new JsonFileBattleHistoryRepository(file);
        assertEquals(List.of(first.record(), second.record()), reopened.findAll());
        assertEquals("Red".equals(first.record().winner()) ? 2 : 0, reopened.winsFor("Red"));
        assertEquals("CPU".equals(first.record().winner()) ? 2 : 0, reopened.winsFor("CPU"));
    }

    @Test
    void testHardDifficultyPrefersSuperEffectiveMoveOverHigherPowerInRealBattle() throws IOException {
        assertEquals("Tackle", firstCpuMove(Difficulty.EASY, 4096));
        assertEquals("Water Pulse", firstCpuMove(Difficulty.HARD, 4096));
    }

    @Test
    void testMediumDifficultyUsesBothStrategyBranchesInRealBattles() throws IOException {
        assertEquals("Tackle", firstCpuMove(Difficulty.MEDIUM, 0));
        assertEquals("Water Pulse", firstCpuMove(Difficulty.MEDIUM, 4096));
    }

    private BattleTrace playBattle(Path file, Difficulty difficulty, long seed) throws IOException {
        PokemonFactory factory = pokemonFactory();
        Random random = new Random(seed);
        Team player = new ChosenTeamFactory(factory, PLAYER_SPECIES).create("Red");
        Team cpu = new RandomTeamFactory(factory, random, Team.MAX_SIZE).create("CPU");
        MoveStrategy cpuStrategy = difficulty.create(random);
        DamageCalculator damage = new DamageCalculator(random);
        MoveEffectApplier effects = new MoveEffectApplier(random);
        TeamBattle battle = new TeamBattle(player, cpu, (p, c) -> new BattleMatchup(
                new Battle(p, c, cpuStrategy, damage, new SpeedTurnOrder(), effects)));
        JsonFileBattleHistoryRepository repository = new JsonFileBattleHistoryRepository(file);
        int previousRecords = repository.findAll().size();
        List<IllegalStateException> saveErrors = new ArrayList<>();
        battle.addObserver(new HistoryRecordingObserver(battle, difficulty, repository, CLOCK, saveErrors::add));
        List<String> switches = new ArrayList<>();
        Map<Team, Pokemon> previousActive = new IdentityHashMap<>();
        previousActive.put(player, player.getActive());
        previousActive.put(cpu, cpu.getActive());
        battle.addObserver(new TeamObserver() {
            @Override
            public void onSwitchIn(Team team, Pokemon pokemon) {
                assertTrue(previousActive.get(team).isFainted());
                assertSame(pokemon, team.getActive());
                assertFalse(pokemon.isFainted());
                previousActive.put(team, pokemon);
                switches.add(team.getTrainerName() + ":" + pokemon.getName());
            }
        });
        List<List<AttackResult>> turns = new ArrayList<>();

        while (!battle.isOver() && battle.getTurnCount() < 500) {
            Pokemon active = battle.getPlayerActive();
            turns.add(battle.playTurn(active.getMoves().get(battle.getTurnCount() % active.getMoves().size())));
            if (!battle.isOver()) {
                assertFalse(battle.getPlayerActive().isFainted());
                assertFalse(battle.getCpuActive().isFainted());
                assertEquals(previousRecords, repository.findAll().size());
            }
        }

        assertTrue(battle.isOver(), "Seeded battle must finish within 500 turns.");
        assertEquals(Team.MAX_SIZE, player.getMembers().size());
        assertEquals(Team.MAX_SIZE, cpu.getMembers().size());
        assertTrue(switches.size() >= Team.MAX_SIZE - 1, "Eliminating a full team requires replacements.");
        assertEquals(turns.size(), battle.getTurnCount());
        assertTrue(saveErrors.isEmpty(), () -> "Could not save battle: " + saveErrors);
        String winner = battle.getWinner().map(Team::getTrainerName).orElse("DRAW");
        battle.getWinner().ifPresentOrElse(winningTeam -> {
            assertTrue(winningTeam.hasUsablePokemon());
            assertFalse((winningTeam == player ? cpu : player).hasUsablePokemon());
        }, () -> {
            assertFalse(player.hasUsablePokemon());
            assertFalse(cpu.hasUsablePokemon());
        });
        List<BattleRecord> saved = new JsonFileBattleHistoryRepository(file).findAll();
        assertEquals(previousRecords + 1, saved.size());
        BattleRecord record = saved.getLast();
        assertEquals(new BattleRecord("Red", "CPU", winner, turns.size(), difficulty.name(), CLOCK.millis()), record);
        assertThrows(IllegalStateException.class,
                () -> battle.playTurn(player.getActive().getMoves().getFirst()));
        assertEquals(saved, repository.findAll());
        return new BattleTrace(cpu.getMembers().stream().map(Pokemon::getName).toList(),
                turns, switches, player.getMembers().stream().map(Pokemon::getCurrentHp).toList(),
                cpu.getMembers().stream().map(Pokemon::getCurrentHp).toList(), record);
    }

    private String firstCpuMove(Difficulty difficulty, long seed) throws IOException {
        PokemonFactory factory = pokemonFactory();
        Pokemon player = factory.createPokemon("Vulpix");
        Pokemon cpu = factory.createPokemon("Squirtle");
        Random random = new Random(seed);
        Battle battle = new Battle(player, cpu, difficulty.create(random),
                new DamageCalculator(random), new SpeedTurnOrder(), new MoveEffectApplier(random));

        return battle.playTurn(player.getMoves().getFirst()).stream()
                .filter(result -> result.attacker().equals("Squirtle"))
                .findFirst().orElseThrow().move();
    }

    private PokemonFactory pokemonFactory() throws IOException {
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(
                getClass().getResourceAsStream("/pokemon.json")), StandardCharsets.UTF_8)) {
            return new JsonPokemonFactory(reader);
        }
    }

    private record BattleTrace(List<String> cpuRoster, List<List<AttackResult>> turns,
                               List<String> switches, List<Integer> playerHp, List<Integer> cpuHp,
                               BattleRecord record) { }
}
