package oop.pokemon.status;

import oop.pokemon.model.Pokemon;

public final class Healthy implements StatusCondition{
    public static final Healthy INSTANCE = new Healthy();

    private Healthy(){}

    @Override 
    public String name(){
        return "Healthy";
    }

    @Override 
    public boolean tryToAct(Pokemon myself){
        return true;// if healthy can always act
    }

    @Override 
    public StatusCondition apply(StatusCondition incoming){
        return incoming; //gets replaced
    }

    @Override 
    public String onsetMessage(String pokemonName){
        return pokemonName + " is healthy.";
    }
}
