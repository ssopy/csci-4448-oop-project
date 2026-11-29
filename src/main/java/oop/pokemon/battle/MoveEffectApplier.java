package oop.pokemon.battle;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.Objects; //source: https://docs.oracle.com/javase/8/docs/api/java/util/Objects.html, needed to require an object is not null
import java.util.Random;

public class MoveEffectApplier{
    //random chance for a move to inflict its status
    private final Random random;

    public MoveEffectApplier(Random random){
        this.random = Objects.requireNonNull(random);
    }

    public void apply(Move move, Pokemon target){
        if(target.isFainted()){
            return;
        }
        if(random.nextDouble() < move.effectChance()){
            target.inflict(move.effect().create(random));
        }
    }
}