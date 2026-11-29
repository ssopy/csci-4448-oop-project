package oop.pokemon.status;

import oop.pokemon.model.Pokemon;


//state pattern, each pokemon has a status condition (i.e. burned, healthy, poisoned, asleep) 
public interface StatusCondition {
    String name();

    //called before pokemon moves
    boolean tryToAct(Pokemon myself);

    //called once at end of turn
    default void onTurnEnd(Pokemon myself){}

    //state change that can change the attack
    default int modifyAttack(int attack){
        return attack;
    }

    //state change that can change the speed 
    default int modifySpeed(int speed){
        return speed;
    }

    //applying status, healthy will get replaced by the incoming status but other statuses cannot stack
    StatusCondition apply(StatusCondition incoming);

    String onsetMessage(String pokemonName);

    default String recoveryMessage(String pokemonName){
        return pokemonName + " recovered from being " + name().toLowerCase() + ".";
    }
}
