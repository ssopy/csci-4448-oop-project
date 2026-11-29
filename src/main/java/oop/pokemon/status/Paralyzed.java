package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 

import java.util.Objects; 
import java.util.Random; 

//25% chance to lose the turn, speed is halved
public final class Paralyzed extends Ailment{
    static final double FULL_PARALYSIS_CHANCE = 0.25;

    private final Random random;

    public Paralyzed(Random random){
        this.random = Objects.requireNonNull(random);
    }

    @Override 
    public String name(){
        return "Paralyzed";
    }

    //if rolls below 0.25, lose turn
    @Override 
    public boolean tryToAct(Pokemon myself){
        boolean canAct = random.nextDouble() >= FULL_PARALYSIS_CHANCE;
        if(!canAct){
            myself.announce(myself.getName() + " is fully paralyzed!");
        }
        return canAct;
    }

    @Override 
    public int modifySpeed(int speed){
        return Math.max(1, speed/2);//halved speed
    }

    @Override 
    public String onsetMessage(String pokemonName){
        return pokemonName + " is paralyzed! It may be unable to move!";
    }
}