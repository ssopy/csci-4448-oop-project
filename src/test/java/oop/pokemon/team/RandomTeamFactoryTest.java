package oop.pokemon.team;

import oop.pokemon.model.Pokemon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RandomTeamFactoryTest {
    private final StubPokemonFactory pokemonFactory = new StubPokemonFactory();

    @Test
    void testSeededFactoriesReproduceSixDistinctSelections() {
        TeamFactory first = new RandomTeamFactory(pokemonFactory, new Random(42), 6);
        TeamFactory second = new RandomTeamFactory(pokemonFactory, new Random(42), 6);

        Team firstTeam = first.create("CPU");
        List<String> names = names(firstTeam);

        assertEquals("CPU", firstTeam.getTrainerName());
        assertEquals(names, names(second.create("CPU")));
        assertEquals(6, names.size());
        assertEquals(6, new HashSet<>(names).size());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 6})
    void testValidTeamSizeBoundaries(int size) {
        TeamFactory factory = new RandomTeamFactory(pokemonFactory, new Random(42), size);
        assertEquals(size, factory.create("CPU").getMembers().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7})
    void testInvalidTeamSizeIsRejected(int size) {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomTeamFactory(pokemonFactory, new Random(42), size));
    }

    @Test
    void testTeamCannotExceedAvailableSpecies() {
        StubPokemonFactory smallRoster = new StubPokemonFactory(List.of("Abra", "Eevee"));
        assertThrows(IllegalArgumentException.class,
                () -> new RandomTeamFactory(smallRoster, new Random(42), 3));
    }

    @Test
    void testSortedUnmodifiableRosterIsNotChanged() {
        List<String> originalNames = List.copyOf(pokemonFactory.availableSpecies());
        TeamFactory factory = new RandomTeamFactory(pokemonFactory, new Random(42), 6);

        Team team = factory.create("CPU");

        assertEquals(originalNames, pokemonFactory.availableSpecies());
        assertTrue(originalNames.containsAll(names(team)));
    }

    @Test
    void testRepeatedCreationsUseFreshPokemon() {
        StubPokemonFactory roster = new StubPokemonFactory(
                List.of("Abra", "Bulbasaur", "Charmander", "Eevee", "Geodude", "Pidgey"));
        TeamFactory factory = new RandomTeamFactory(roster, new Random(42), 6);
        Team first = factory.create("First");
        first.getMembers().forEach(pokemon -> pokemon.takeDamage(30));

        Team second = factory.create("Second");

        Map<String, Pokemon> firstByName = first.getMembers().stream()
                .collect(Collectors.toMap(Pokemon::getName, Function.identity()));
        for (Pokemon pokemon : second.getMembers()) {
            assertNotSame(firstByName.get(pokemon.getName()), pokemon);
            assertEquals(100, pokemon.getCurrentHp(), pokemon.getName());
        }
    }

    private static List<String> names(Team team) {
        return team.getMembers().stream().map(Pokemon::getName).toList();
    }
}
