package oop.pokemon.battle;

import oop.pokemon.model.Pokemon; 

import java.util.ArrayList; 
import java.util.Comparator;
import java.util.List; 

//concrete order based on pokemon speed, the player will win ties
public class SpeedTurnOrder implements TurnOrder{
    //highest speed first
    private static final Comparator<Pokemon> FASTEST_FIRST = Comparator.comparingInt(SpeedTurnOrder::effectiveSpeed).reversed();

    static int effectiveSpeed(Pokemon pokemon) {
        return pokemon.getStatus().modifySpeed(pokemon.getStats().speed());
    }

    @Override
    public List<Pokemon> order(Pokemon player, Pokemon cpu){
        List<Pokemon> order = new ArrayList<>(List.of(player, cpu));
        order.sort(FASTEST_FIRST);
        return List.copyOf(order);
    }
}