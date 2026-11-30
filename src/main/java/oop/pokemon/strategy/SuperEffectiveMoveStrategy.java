package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon; 

import java.util.Comparator;

//pick move with best multiplier if tie, selects higher power
public class SuperEffectiveMoveStrategy extends AbstractMoveStrategy {
    @Override 
    protected Move pick(Pokemon self, Pokemon opponent){
        //sort through moves listed by effectiveness, if tied, compares the power
        Comparator<Move> byEffectiveness = Comparator.comparingDouble((Move move) -> move.type().multiplierAgainst(opponent.getType()
                    )).thenComparingInt(Move::power);
        return self.getMoves().stream().max(byEffectiveness).orElseThrow(); 
    }
}