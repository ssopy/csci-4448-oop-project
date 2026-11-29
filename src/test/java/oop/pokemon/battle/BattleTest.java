package oop.pokemon.battle;

import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type; 
import oop.pokemon.strategy.MoveStrategy;
import oop.pokemon.testutil.FixedRandom;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test; 

import java.util.List; 

import static oop.pokemon.testutil.PokemonTestFactory.*; //allows import of the static moves
import static org.junit.jupiter.api.Assertions.*;