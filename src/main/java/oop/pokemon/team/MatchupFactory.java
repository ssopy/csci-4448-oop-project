package oop.pokemon.team;

import oop.pokemon.model.Pokemon;

/** Factory pattern: creates a matchup for the active Pokemon. */
@FunctionalInterface
public interface MatchupFactory {
    Matchup create(Pokemon player, Pokemon cpu);
}
