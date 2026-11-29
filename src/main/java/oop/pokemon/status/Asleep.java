package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 

//skips # of turns can act in same turn it wakes up

public final class Asleep extends Ailment{
    private int turnsLeft;

    public Asleep(int turns){
        if(turns < 1){
            throw new IllegalArgumentException("Sleep must be at least 1 turn");
        }
        this.turnsLeft = turns;
    }

    @Override 
    public String name(){
        return "Asleep";
    }

    //countdown in tryToAct
    @Override 
    public boolean tryToAct(Pokemon myself){
        if(turnsLeft == 0 ){
            myself.cure();
            return true;
        }
        turnsLeft--;
        myself.announce(myself.getName() + " is fast asleep.");
        return false;
    }

    public int turnsLeft(){
        return turnsLeft;
    }

    @Override 
    public String onsetMessage(String pokemonName){
        return pokemonName + " fell asleep!";
    }

    @Override 
    public String recoveryMessage(String pokemonName){
        return pokemonName + " woke up!";
    }
}