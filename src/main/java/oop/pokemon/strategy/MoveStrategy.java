package oop.pokemon.strategy;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

@FunctionalInterface
public interface MoveStrategy {
    //strategy pattern
    Move chooseMove(Pokemon self, Pokemon opponent);
}
