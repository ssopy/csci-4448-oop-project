package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 

public final class Poisoned extends Ailment{
    @Override 
    public String name(){
        return "Poisoned";
    }

    @Override 
    public boolean tryToAct(Pokemon myself){
        return true;
    }

    @Override 
    public void onTurnEnd(Pokemon myself){
        //will lose 1/8 of max hp per turn
        myself.announce(myself.getName() + " is hurt by poison!");
        myself.takeDamage(Math.max(1,myself.getStats().maxHp() / 8));
    }

    @Override 
    public String onsetMessage(String pokemonName){
        return pokemonName + " was poisoned!";
    }
}