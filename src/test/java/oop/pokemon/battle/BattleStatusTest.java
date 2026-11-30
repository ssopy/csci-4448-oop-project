package oop.pokemon.battle;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type; 
import oop.pokemon.observer.StatusEvent;
import oop.pokemon.status.*;
import oop.pokemon.strategy.MoveStrategy;
import oop.pokemon.testutil.FixedRandom;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.util.List; 

import static oop.pokemon.testutil.PokemonTestFactory.*; 
import static org.junit.jupiter.api.Assertions.*;

class BattleStatusTest {
    private final PokemonTestFactory factory = new PokemonTestFactory();
    private final MoveStrategy firstMove = (self, opponent) -> self.getMoves().get(0);
    private final DamageCalculator noCrit = new DamageCalculator(new FixedRandom(0.5));

    private Battle battle(Pokemon player, Pokemon cpu){
        return new Battle(player, cpu, firstMove, noCrit, new SpeedTurnOrder(), new MoveEffectApplier(new FixedRandom(0.5)));
    }

    @Test 
    void testParalyzedLosesTurn() {
        Pokemon player = StatusFixtures.pokemon("Player", 60);
        Pokemon cpu = StatusFixtures.pokemon("CPU", 40);
        player.inflict(new Paralyzed(new FixedRandom(0.1)));

        List<StatusEvent> events = StatusFixtures.recordStatusEvents(player);
        List<AttackResult> results = battle(player, cpu).playTurn(TACKLE);

        assertEquals(1, results.size());
        assertEquals("CPU", results.get(0).attacker());
        assertEquals("Player is fully paralyzed!", events.get(0).message());
    }

    @Test 
    void testBurnDamage() {
        Pokemon player = StatusFixtures.pokemon("Player", 60);
        Pokemon cpu = StatusFixtures.pokemon("CPU", 40);
        player.inflict(new Burned());

        battle(player, cpu).playTurn(TACKLE);

        assertEquals(80, cpu.getCurrentHp());
        assertEquals(54, player.getCurrentHp());
    }

    @Test 
    void testPoisonFainting() {
        Pokemon player = StatusFixtures.pokemon("Player", 60);
        Pokemon cpu = StatusFixtures.pokemon("CPU", 40);
        player.takeDamage(95);
        player.inflict(new Poisoned());
        //sleeping cpu so they can't attack
        cpu.inflict(new Asleep(3));
        Battle battle = battle(player, cpu);

        battle.playTurn(TACKLE);
        assertTrue(player.isFainted());
        assertTrue(battle.isOver());
    }

    @Test 
    void testBothAsleep() {
        Pokemon player = StatusFixtures.pokemon("Player", 60);
        Pokemon cpu = StatusFixtures.pokemon("CPU", 40);
        player.inflict(new Asleep(2));
        cpu.inflict(new Asleep(2));

        assertTrue(battle(player, cpu).playTurn(TACKLE).isEmpty());
        assertEquals(100, player.getCurrentHp());
        assertEquals(100, cpu.getCurrentHp());
    }

    @Test 
    void testMoveEffectInflicts() {
        Move ember = new Move("Ember", Type.FIRE, 40, StatusEffect.BURN, 1.0);
        Pokemon player = factory.createPokemon("Player", Type.FIRE, 100,  60, ember);
        Pokemon cpu = StatusFixtures.pokemon("CPU", 40);
        battle(player, cpu).playTurn(ember);

        assertInstanceOf(Burned.class, cpu.getStatus());
    }

    @Test 
    void testBurnedWinnerCanFaint() {
        Pokemon player = StatusFixtures.pokemon("Player", 60);
        Pokemon cpu = factory.createPokemon("CPU", Type.NORMAL, 20, 40, TACKLE);
        player.takeDamage(95);
        player.inflict(new Burned());

        battle(player, cpu).playTurn(TACKLE); //ko but takes burn dmg

        assertTrue(cpu.isFainted());
        assertTrue(player.isFainted());
    }
}
