package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.battle.Battle;
import oop.pokemon.battle.DamageCalculator;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.testutil.FixedRandom;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static oop.pokemon.testutil.PokemonTestFactory.TACKLE;
import static org.junit.jupiter.api.Assertions.*;

class BattleMatchupTest {
    private final PokemonTestFactory pokemonFactory = new PokemonTestFactory();

    @Test
    void testForwardsTurnAndBattleCompletion() {
        Pokemon player = pokemonFactory.createPokemon("Player", Type.NORMAL, 1, 60, TACKLE);
        Pokemon cpu = pokemonFactory.createPokemon("CPU", Type.NORMAL, 1, 50, TACKLE);
        Matchup matchup = matchup(player, cpu);

        assertFalse(matchup.isOver());
        List<AttackResult> results = matchup.playTurn(TACKLE);

        assertEquals(List.of(new AttackResult("Player", "CPU", "Tackle", 1, false, 1.0)), results);
        assertTrue(cpu.isFainted());
        assertFalse(player.isFainted());
        assertTrue(matchup.isOver());
        assertThrows(IllegalStateException.class, () -> matchup.playTurn(TACKLE));
    }

    @Test
    void testForwardsInvalidMoveWithoutDamagingEitherSide() {
        Pokemon player = pokemonFactory.createPokemon("Player", Type.NORMAL, 100, 60, TACKLE);
        Pokemon cpu = pokemonFactory.createPokemon("CPU", Type.NORMAL, 100, 50, TACKLE);
        Matchup matchup = matchup(player, cpu);

        assertThrows(IllegalArgumentException.class,
                () -> matchup.playTurn(new Move("Unknown", Type.NORMAL, 40)));
        assertEquals(100, player.getCurrentHp());
        assertEquals(100, cpu.getCurrentHp());
        assertFalse(matchup.isOver());
    }

    private Matchup matchup(Pokemon player, Pokemon cpu) {
        return new BattleMatchup(new Battle(player, cpu, (self, opponent) -> TACKLE,
                new DamageCalculator(new FixedRandom(0.5))));
    }
}
