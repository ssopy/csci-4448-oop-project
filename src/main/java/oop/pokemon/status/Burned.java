package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 

//burned loses 1/16 HP per turn and the pokemon deals half damage
public final class Burned extends Ailment{
    @Override 
    public String name(){
        return "Burned";
    }

    //pokemon can still act
    @Override 
    public boolean tryToAct(Pokemon myself){
        return true;
    }

    //lose hp
    @Override 
    public void onTurnEnd(Pokemon myself){
        myself.announce(myself.getName() + " is burning!");
        myself.takeDamage(Math.max(1, myself.getStats().maxHp()/16));
    }

    @Override 
    public int modifyAttack(int attack){
        return Math.max(1, attack/2);//halved
    }

    @Override 
    public String onsetMessage(String pokemonName){
        return pokemonName + " was burned!";
    }

    @Override 
    public String recoveryMessage(String pokemonName){
        return pokemonName + "'s burn was healed.";
    }
}