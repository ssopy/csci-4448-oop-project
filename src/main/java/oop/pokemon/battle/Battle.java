package oop.pokemon.battle;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.strategy.MoveStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Random;

public class Battle {
    private final Pokemon player;
    private final Pokemon cpu;
    private final MoveStrategy cpuStrategy;
    private final DamageCalculator damageCalculator;
    private final TurnOrder turnOrder;
    private final MoveEffectApplier effectApplier;

    public Battle(Pokemon player, Pokemon cpu, MoveStrategy cpuStrategy, DamageCalculator damageCalculator) {
        this(player, cpu, cpuStrategy, damageCalculator, new SpeedTurnOrder(), new MoveEffectApplier(new Random()));
    }

    public Battle(Pokemon player, Pokemon cpu, MoveStrategy cpuStrategy, DamageCalculator damageCalculator, TurnOrder turnOrder, MoveEffectApplier effectApplier){
        this.player = Objects.requireNonNull(player);
        this.cpu = Objects.requireNonNull(cpu);
        this.cpuStrategy = Objects.requireNonNull(cpuStrategy);
        this.damageCalculator = Objects.requireNonNull(damageCalculator);
        this.turnOrder = Objects.requireNonNull(turnOrder);
        this.effectApplier = Objects.requireNonNull(effectApplier);
        if(player == cpu){
            throw new IllegalArgumentException("Each side needs its own Pokemon instance.");
        }
    }

    public boolean isOver() {
        return player.isFainted() || cpu.isFainted();
    }

    public List<AttackResult> playTurn(Move playerMove) {
        if (isOver()) {
            throw new IllegalStateException("The battle is already over.");
        }
        requireKnownMove(player, playerMove);
        Move cpuMove = cpuStrategy.chooseMove(cpu, player);
        requireKnownMove(cpu, cpuMove);

        //mapping action to attacker
        Map<Pokemon, Action> actions = Map.of(player, new Action(cpu, playerMove),
                                        cpu, new Action(player, cpuMove));


        List<AttackResult> results = new ArrayList<>();
        //playing the whole turn
        for(Pokemon attacker : turnOrder.order(player, cpu)){
            if(isOver()){
                break; //one of them fainted
            }
            Action action = actions.get(attacker);
            if(attacker.getStatus().tryToAct(attacker)){
                results.add(attack(attacker, action.defender(), action.move()));
                effectApplier.apply(action.move(), action.defender());
            }
        }

        //end of turn status effects
        for(Pokemon pokemon : List.of(player, cpu)){
            if(!pokemon.isFainted()){
                pokemon.getStatus().onTurnEnd(pokemon);
            }
        }
        return List.copyOf(results);
    }

    private AttackResult attack(Pokemon attacker, Pokemon defender, Move move) {
        DamageRoll roll = damageCalculator.calculate(attacker, defender, move);
        int actualDamage = defender.takeDamage(roll.damage());
        return new AttackResult(attacker.getName(), defender.getName(), move.name(), actualDamage,
                roll.critical(), roll.typeMultiplier());
    }

    private static void requireKnownMove(Pokemon pokemon, Move move) {
        if (!pokemon.getMoves().contains(move)) {
            throw new IllegalArgumentException(pokemon.getName() + " does not know that move.");
        }
    }

    private record Action(Pokemon defender, Move move){}
}
