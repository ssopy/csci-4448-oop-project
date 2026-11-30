package oop.pokemon.battle;

import oop.pokemon.model.Pokemon; 

import java.util.List; 

//Strategy pattern, who moves first
@FunctionalInterface 
public interface TurnOrder {
    //needs to return the order they act for the turn
    List<Pokemon> order(Pokemon player, Pokemon cpu);
}