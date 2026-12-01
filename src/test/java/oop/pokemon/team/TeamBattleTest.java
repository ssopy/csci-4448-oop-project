package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.team.FakeMatchup.Turn;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static oop.pokemon.testutil.PokemonTestFactory.TACKLE;
import static org.junit.jupiter.api.Assertions.*;

class TeamBattleTest {
    private final PokemonTestFactory pokemonFactory = new PokemonTestFactory();

    @Test
    void testCpuReplacementCreatesMatchupAndNotifiesObserver() {
        Team player = team("Player", "P1");
        Team cpu = team("CPU", "C1", "C2");
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(0, 100)), List.of());
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);

        battle.playTurn(TACKLE);

        assertSame(player, battle.getPlayerTeam());
        assertSame(cpu, battle.getCpuTeam());
        assertFalse(battle.isOver());
        assertEquals(1, battle.getTurnCount());
        assertEquals(List.of(List.of(player.getActive(), cpu.getMembers().get(0)),
                List.of(player.getActive(), cpu.getMembers().get(1))), factory.pairs);
        assertEquals(List.of(new Switch(cpu, cpu.getMembers().get(1))), observer.switches);
        assertSame(cpu.getMembers().get(1), battle.getCpuActive());
        assertTrue(observer.endings.isEmpty());
    }

    @Test
    void testPlayerReplacementCreatesMatchupAndNotifiesObserver() {
        Team player = team("Player", "P1", "P2");
        Team cpu = team("CPU", "C1");
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(100, 0)), List.of());
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);

        battle.playTurn(TACKLE);

        assertFalse(battle.isOver());
        assertSame(player.getMembers().get(1), battle.getPlayerActive());
        assertEquals(List.of(player.getMembers().get(1), cpu.getActive()), factory.pairs.get(1));
        assertEquals(List.of(new Switch(player, player.getMembers().get(1))), observer.switches);
    }

    @Test
    void testBothReplacementsAreReadyBeforeObserversSeeEitherSwitch() {
        Team player = team("Player", "P1", "P2");
        Team cpu = team("CPU", "C1", "C2");
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(100, 100)), List.of());
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);
        battle.addObserver(new TeamObserver() {
            @Override
            public void onSwitchIn(Team team, Pokemon pokemon) {
                assertSame(player.getMembers().get(1), battle.getPlayerActive());
                assertSame(cpu.getMembers().get(1), battle.getCpuActive());
                assertFalse(battle.isOver());
            }
        });

        battle.playTurn(TACKLE);

        assertEquals(2, factory.pairs.size());
        assertEquals(List.of(player.getMembers().get(1), cpu.getMembers().get(1)), factory.pairs.get(1));
        assertEquals(2, observer.switches.size());
        assertTrue(observer.switches.contains(new Switch(player, player.getMembers().get(1))));
        assertTrue(observer.switches.contains(new Switch(cpu, cpu.getMembers().get(1))));
    }

    @Test
    void testCpuWipeEndsBattleExactlyOnceAfterTwoTurns() {
        Team player = team("Player", "P1");
        Team cpu = team("CPU", "C1", "C2");
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(0, 100)), List.of(new Turn(0, 100)));
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);

        battle.playTurn(TACKLE);
        assertFalse(battle.isOver());
        battle.playTurn(TACKLE);

        assertTrue(battle.isOver());
        assertSame(player, battle.getWinner().orElseThrow());
        assertEquals(2, battle.getTurnCount());
        assertEquals(List.of(new Ending(player, cpu, 2)), observer.endings);
        assertEquals(0, observer.draws);
        assertThrows(IllegalStateException.class, () -> battle.playTurn(TACKLE));
        assertEquals(2, battle.getTurnCount());
        assertEquals(1, observer.endings.size());
        assertEquals(2, factory.pairs.size());
    }

    @Test
    void testPlayerWipeDeclaresCpuWinner() {
        Team player = team("Player", "P1");
        Team cpu = team("CPU", "C1");
        TeamBattle battle = new TeamBattle(player, cpu,
                new ScriptedFactory(List.of(new Turn(100, 0))));
        RecordingObserver observer = observe(battle);

        battle.playTurn(TACKLE);

        assertTrue(battle.isOver());
        assertSame(cpu, battle.getWinner().orElseThrow());
        assertEquals(List.of(new Ending(cpu, player, 1)), observer.endings);
        assertTrue(observer.switches.isEmpty());
    }

    @Test
    void testLiveMatchupIsReusedAndEmptyResultsStillCountATurn() {
        Team player = team("Player", "P1");
        Team cpu = team("CPU", "C1");
        List<AttackResult> results = List.of(new AttackResult("P1", "C1", "Tackle", 20, false, 1.0));
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(10, 20, results), new Turn(0, 0)));
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);

        assertEquals(results, battle.playTurn(TACKLE));
        assertTrue(battle.playTurn(TACKLE).isEmpty());

        assertEquals(2, battle.getTurnCount());
        assertEquals(1, factory.created.size());
        assertEquals(List.of(TACKLE, TACKLE), factory.created.get(0).getChosenMoves());
        assertEquals(90, player.getActive().getCurrentHp());
        assertEquals(80, cpu.getActive().getCurrentHp());
        assertFalse(battle.isOver());
        assertTrue(battle.getWinner().isEmpty());
        assertTrue(observer.switches.isEmpty());
        assertTrue(observer.endings.isEmpty());
    }

    @Test
    void testSimultaneousFinalKnockoutProducesOneDraw() {
        Team player = team("Player", "P1");
        Team cpu = team("CPU", "C1");
        ScriptedFactory factory = new ScriptedFactory(List.of(new Turn(100, 100)));
        TeamBattle battle = new TeamBattle(player, cpu, factory);
        RecordingObserver observer = observe(battle);

        battle.playTurn(TACKLE);

        assertTrue(battle.isOver());
        assertTrue(battle.getWinner().isEmpty());
        assertEquals(1, battle.getTurnCount());
        assertEquals(1, observer.draws);
        assertTrue(observer.endings.isEmpty());
        assertTrue(observer.switches.isEmpty());
        assertThrows(IllegalStateException.class, () -> battle.playTurn(TACKLE));
        assertEquals(1, observer.draws);
        assertEquals(1, battle.getTurnCount());
        assertEquals(1, factory.created.size());
    }

    private Team team(String trainerName, String... names) {
        List<Pokemon> members = new ArrayList<>();
        for (String name : names) {
            members.add(pokemonFactory.createPokemon(name, Type.NORMAL, 100, 50, TACKLE));
        }
        return new Team(trainerName, members);
    }

    private static RecordingObserver observe(TeamBattle battle) {
        RecordingObserver observer = new RecordingObserver(battle);
        battle.addObserver(observer);
        return observer;
    }

    private record Switch(Team team, Pokemon pokemon) { }

    private record Ending(Team winner, Team loser, int turns) { }

    private static final class RecordingObserver implements TeamObserver {
        private final TeamBattle battle;
        private final List<Switch> switches = new ArrayList<>();
        private final List<Ending> endings = new ArrayList<>();
        private int draws;

        private RecordingObserver(TeamBattle battle) {
            this.battle = battle;
        }

        @Override
        public void onSwitchIn(Team team, Pokemon pokemon) {
            assertSame(pokemon, team.getActive());
            assertSame(pokemon, team == battle.getPlayerTeam() ? battle.getPlayerActive() : battle.getCpuActive());
            switches.add(new Switch(team, pokemon));
        }

        @Override
        public void onBattleEnded(Team winner, Team loser, int turns) {
            assertTrue(battle.isOver());
            assertSame(winner, battle.getWinner().orElseThrow());
            assertEquals(turns, battle.getTurnCount());
            assertTrue(winner.hasUsablePokemon());
            assertFalse(loser.hasUsablePokemon());
            endings.add(new Ending(winner, loser, turns));
        }

        @Override
        public void onBattleDraw(Team player, Team cpu, int turns) {
            assertTrue(battle.isOver());
            assertTrue(battle.getWinner().isEmpty());
            assertSame(battle.getPlayerTeam(), player);
            assertSame(battle.getCpuTeam(), cpu);
            assertFalse(player.hasUsablePokemon());
            assertFalse(cpu.hasUsablePokemon());
            assertEquals(turns, battle.getTurnCount());
            draws++;
        }
    }

    private static final class ScriptedFactory implements MatchupFactory {
        private final List<List<Turn>> scripts;
        private final List<List<Pokemon>> pairs = new ArrayList<>();
        private final List<FakeMatchup> created = new ArrayList<>();

        @SafeVarargs
        private ScriptedFactory(List<Turn>... scripts) {
            this.scripts = List.of(scripts);
        }

        @Override
        public Matchup create(Pokemon player, Pokemon cpu) {
            List<Turn> script = scripts.get(created.size());
            FakeMatchup matchup = new FakeMatchup(player, cpu, script.toArray(Turn[]::new));
            pairs.add(List.of(player, cpu));
            created.add(matchup);
            return matchup;
        }
    }
}
