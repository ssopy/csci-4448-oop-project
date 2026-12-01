package oop.pokemon.ui;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.status.Burned;
import oop.pokemon.team.Matchup;
import oop.pokemon.team.MatchupFactory;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static oop.pokemon.testutil.PokemonTestFactory.EMBER;
import static oop.pokemon.testutil.PokemonTestFactory.TACKLE;
import static org.junit.jupiter.api.Assertions.*;

class BattlePresenterTest {
    private final PokemonTestFactory pokemonFactory = new PokemonTestFactory();
    private final FakeBattleView view = new FakeBattleView();
    private final AttackResultFormatter formatter = new AttackResultFormatter();

    @Test
    void testStartIsIdempotentAndRegistersOneHealthObserver() {
        Pokemon player = pokemon("P1", TACKLE);
        Pokemon cpu = pokemon("C1", TACKLE);
        TeamBattle battle = battle(List.of(player), List.of(cpu), new ScriptedFactory(List.of()));
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);

        presenter.start();
        presenter.start();

        assertSame(player, view.playerActive);
        assertSame(cpu, view.cpuActive);
        assertEquals(player.getMoves(), view.moves);
        assertEquals(1, view.playerShows);
        assertEquals(1, view.cpuShows);
        assertEquals(2, view.statuses.size());
        player.takeDamage(10);
        assertEquals(3, view.hpUpdates.size());
        assertEquals(new FakeBattleView.HpUpdate(player, 90, 100), view.hpUpdates.get(2));
    }

    @Test
    void testAttackLogsPrecedeStatusSwitchAndWinner() {
        Pokemon player = pokemon("P1", TACKLE);
        Pokemon firstCpu = pokemon("C1", TACKLE);
        Pokemon secondCpu = pokemon("C2", TACKLE);
        AttackResult firstHit = hit("C1");
        AttackResult finalHit = hit("C2");
        ScriptedFactory factory = new ScriptedFactory(
                List.of(new Turn(0, 100, List.of(firstHit), () -> firstCpu.announce("C1 status message"))),
                List.of(new Turn(0, 100, List.of(finalHit))));
        TeamBattle battle = battle(List.of(player), List.of(firstCpu, secondCpu), factory);
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);
        presenter.start();

        presenter.onMoveSelected(TACKLE);

        assertSame(secondCpu, view.cpuActive);
        assertEquals(List.of(formatter.format(firstHit), "C1 status message", "CPU sent out C2."), view.logs);
        assertTrue(view.actions.indexOf("log:" + formatter.format(firstHit))
                < view.actions.indexOf("cpu:C2"));
        presenter.onMoveSelected(TACKLE);
        assertEquals(List.of("Player"), view.winners);
        assertTrue(view.moves.isEmpty());
        assertTrue(view.actions.indexOf("log:" + formatter.format(finalHit))
                < view.actions.indexOf("winner:Player"));

        presenter.onBattleEnded(battle.getPlayerTeam(), battle.getCpuTeam(), 2);
        presenter.start();
        presenter.onMoveSelected(TACKLE);
        assertEquals(1, view.winners.size());
        assertEquals(2, battle.getTurnCount());
        assertEquals(2, view.logs.stream().filter(line -> line.contains(" used ")).count());
    }

    @Test
    void testPlayerSwitchRefreshesMovesAndBenchedHealthCannotOverwriteActive() {
        Pokemon first = pokemon("P1", TACKLE);
        Pokemon replacement = pokemon("P2", EMBER);
        Pokemon cpu = pokemon("C1", TACKLE);
        TeamBattle battle = battle(List.of(first, replacement), List.of(cpu),
                new ScriptedFactory(List.of(new Turn(100, 0, List.of())), List.of()));
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);
        presenter.start();
        replacement.takeDamage(5);
        assertEquals(2, view.hpUpdates.size());

        presenter.onMoveSelected(TACKLE);

        assertSame(replacement, view.playerActive);
        assertEquals(List.of(EMBER), view.moves);
        assertEquals(new FakeBattleView.HpUpdate(replacement, 95, 100), view.hpUpdates.getLast());
        int updates = view.hpUpdates.size();
        first.heal(10);
        assertEquals(updates, view.hpUpdates.size());
    }

    @Test
    void testIdenticalSpeciesOnOpposingSidesKeepTheirIdentity() {
        Pokemon player = pokemon("Eevee", TACKLE);
        Pokemon cpu = pokemon("Eevee", TACKLE);
        TeamBattle battle = battle(List.of(player), List.of(cpu), new ScriptedFactory(List.of()));
        new BattlePresenter(battle, view, formatter).start();
        view.hpUpdates.clear();

        player.takeDamage(10);
        cpu.takeDamage(20);

        assertEquals(List.of(new FakeBattleView.HpUpdate(player, 90, 100),
                new FakeBattleView.HpUpdate(cpu, 80, 100)), view.hpUpdates);
        assertEquals(0, view.legacyHpCalls);
        cpu.inflict(new Burned());
        assertEquals(new FakeBattleView.StatusUpdate(cpu, "Burned"), view.statuses.getLast());
    }

    @Test
    void testStatusMessagesAreLoggedAndOnlyActiveStatusIsDisplayed() {
        Pokemon player = pokemon("P1", TACKLE);
        Pokemon bench = pokemon("P2", TACKLE);
        Pokemon cpu = pokemon("C1", TACKLE);
        TeamBattle battle = battle(List.of(player, bench), List.of(cpu),
                new ScriptedFactory(List.of(new Turn(0, 0, List.of(hit("C1")),
                        () -> cpu.inflict(new Burned())))));
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);
        presenter.start();

        presenter.onMoveSelected(TACKLE);

        assertEquals(List.of(formatter.format(hit("C1")), "C1 was burned!"), view.logs);
        assertEquals(new FakeBattleView.StatusUpdate(cpu, "Burned"), view.statuses.getLast());
        int updates = view.statuses.size();
        bench.inflict(new Burned());
        assertEquals("P2 was burned!", view.logs.getLast());
        assertEquals(updates, view.statuses.size());
    }

    @Test
    void testDrawIsShownOnceAndLateMovesAreIgnored() {
        TeamBattle battle = battle(List.of(pokemon("P1", TACKLE)), List.of(pokemon("C1", TACKLE)),
                new ScriptedFactory(List.of(new Turn(100, 100, List.of()))));
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);
        presenter.start();

        presenter.onMoveSelected(TACKLE);
        presenter.onBattleDraw(battle.getPlayerTeam(), battle.getCpuTeam(), 1);
        presenter.onMoveSelected(TACKLE);

        assertEquals(1, view.draws);
        assertTrue(view.winners.isEmpty());
        assertTrue(view.moves.isEmpty());
        assertEquals(1, battle.getTurnCount());
    }

    @Test
    void testModelExceptionsPropagate() {
        IllegalArgumentException failure = new IllegalArgumentException("Invalid move");
        TeamBattle battle = battle(List.of(pokemon("P1", TACKLE)), List.of(pokemon("C1", TACKLE)),
                new ScriptedFactory(List.of(new Turn(0, 0, List.of(), () -> { throw failure; }))));
        BattlePresenter presenter = new BattlePresenter(battle, view, formatter);
        presenter.start();

        assertSame(failure, assertThrows(IllegalArgumentException.class, () -> presenter.onMoveSelected(TACKLE)));
        assertEquals(0, battle.getTurnCount());
    }

    private Pokemon pokemon(String name, Move move) {
        return pokemonFactory.createPokemon(name, Type.NORMAL, 100, 50, move);
    }

    private static AttackResult hit(String defender) {
        return new AttackResult("P1", defender, "Tackle", 100, false, 1.0);
    }

    private static TeamBattle battle(List<Pokemon> player, List<Pokemon> cpu, MatchupFactory factory) {
        return new TeamBattle(new Team("Player", player), new Team("CPU", cpu), factory);
    }

    private record Turn(int playerDamage, int cpuDamage, List<AttackResult> results, Runnable extra) {
        private Turn(int playerDamage, int cpuDamage, List<AttackResult> results) {
            this(playerDamage, cpuDamage, results, () -> { });
        }
    }

    private static final class ScriptedFactory implements MatchupFactory {
        private final List<List<Turn>> scripts;
        private int created;

        @SafeVarargs
        private ScriptedFactory(List<Turn>... scripts) {
            this.scripts = List.of(scripts);
        }

        @Override
        public Matchup create(Pokemon player, Pokemon cpu) {
            List<Turn> script = scripts.get(created++);
            return new Matchup() {
                private int turns;

                @Override
                public boolean isOver() {
                    return player.isFainted() || cpu.isFainted();
                }

                @Override
                public List<AttackResult> playTurn(Move playerMove) {
                    Turn turn = script.get(turns++);
                    player.takeDamage(turn.playerDamage());
                    cpu.takeDamage(turn.cpuDamage());
                    turn.extra().run();
                    return turn.results();
                }
            };
        }
    }
}
