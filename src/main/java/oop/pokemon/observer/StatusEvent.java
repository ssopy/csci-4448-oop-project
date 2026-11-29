package oop.pokemon.observer;

//observer pattern for statuses
public record StatusEvent(String pokemonName, String statusName, String message){}
