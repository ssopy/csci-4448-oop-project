package oop.pokemon.ui;

import oop.pokemon.strategy.Difficulty;
import oop.pokemon.team.TeamFactory;

public record BattleSetup(String trainerName, TeamFactory playerFactory, Difficulty difficulty) { }
