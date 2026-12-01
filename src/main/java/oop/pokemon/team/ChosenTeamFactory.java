package oop.pokemon.team;

import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.model.Pokemon;

import java.util.List;
import java.util.Objects;

public class ChosenTeamFactory implements TeamFactory {
    private final PokemonFactory pokemonFactory;
    private final List<String> speciesNames;

    public ChosenTeamFactory(PokemonFactory pokemonFactory, List<String> speciesNames) {
        this.pokemonFactory = Objects.requireNonNull(pokemonFactory);
        this.speciesNames = List.copyOf(speciesNames);
        if (this.speciesNames.isEmpty() || this.speciesNames.size() > Team.MAX_SIZE) {
            throw new IllegalArgumentException("Choose 1 to 6 Pokemon for a team.");
        }
    }

    @Override
    public Team create(String trainerName) {
        List<Pokemon> members = speciesNames.stream()
                .map(pokemonFactory::createPokemon)
                .toList();
        return new Team(trainerName, members);
    }
}
