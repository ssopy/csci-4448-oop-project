package oop.pokemon.team;

import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.model.Pokemon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class RandomTeamFactory implements TeamFactory {
    private final PokemonFactory pokemonFactory;
    private final Random random;
    private final int size;

    public RandomTeamFactory(PokemonFactory pokemonFactory, Random random, int size) {
        this.pokemonFactory = Objects.requireNonNull(pokemonFactory);
        this.random = Objects.requireNonNull(random);
        if (size < 1 || size > Team.MAX_SIZE) {
            throw new IllegalArgumentException("A random team must contain 1 to 6 Pokemon.");
        }
        if (size > pokemonFactory.availableSpecies().size()) {
            throw new IllegalArgumentException("The roster has too few species for this team size.");
        }
        this.size = size;
    }

    @Override
    public Team create(String trainerName) {
        List<String> names = new ArrayList<>(pokemonFactory.availableSpecies());
        Collections.shuffle(names, random);
        List<Pokemon> members = names.subList(0, size).stream()
                .map(pokemonFactory::createPokemon)
                .toList();
        return new Team(trainerName, members);
    }
}
