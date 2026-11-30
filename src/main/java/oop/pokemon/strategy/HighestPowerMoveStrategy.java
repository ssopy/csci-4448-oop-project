package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon;

import java.util.Comparator;

public class HighestPowerMoveStrategy extends AbstractMoveStrategy {
    @Override 
    protected Move pick(Pokemon self, Pokemon opponent){
        return self.getMoves().stream().max(Comparator.comparingInt(Move::power)).orElseThrow();
    }
}