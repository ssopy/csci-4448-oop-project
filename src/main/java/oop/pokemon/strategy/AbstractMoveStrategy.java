package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon; 

//templating for chooseMove
public abstract class AbstractMoveStrategy implements MoveStrategy {
    @Override 
    public final Move chooseMove(Pokemon self, Pokemon opponent){
        if(self.isFainted()){
            throw new IllegalStateException("A fainted pokemon cannot choose a move.");
        }
        return pick(self, opponent);
    }

    protected abstract Move pick(Pokemon self, Pokemon opponent);
}