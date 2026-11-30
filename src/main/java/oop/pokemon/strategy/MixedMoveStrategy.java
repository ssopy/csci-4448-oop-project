package oop.pokemon.strategy;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.Objects;
import java.util.Random; 

//composition, builds on two strategies then randomly selects a move
public class MixedMoveStrategy extends AbstractMoveStrategy {
    private final MoveStrategy primary; 
    private final MoveStrategy fallback; 
    private final double primaryChance; 
    private final Random random;

    public MixedMoveStrategy(MoveStrategy primary, MoveStrategy fallback, double primaryChance, Random random){
        //chance needs to be a percent
        if(!(primaryChance >= 0.0 && primaryChance <= 1.0)){
            throw new IllegalArgumentException("primaryChance must be between 0.0 and 1.0.");
        }
        this.primary = Objects.requireNonNull(primary);
        this.fallback = Objects.requireNonNull(fallback);
        this.primaryChance = primaryChance;
        this.random = Objects.requireNonNull(random);
    }

    @Override 
    protected Move pick(Pokemon self, Pokemon opponent){
        MoveStrategy chosen = random.nextDouble() < primaryChance ? primary : fallback;
        return chosen.chooseMove(self, opponent);
    }
}