package oop.pokemon.team;

import oop.pokemon.model.Pokemon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChosenTeamFactoryTest {
    private final StubPokemonFactory pokemonFactory = new StubPokemonFactory();

    @Test
    void testCreatesChosenMembersInOrderForTrainer() {
        TeamFactory factory = new ChosenTeamFactory(pokemonFactory,
                List.of("Squirtle", "Charmander", "Bulbasaur"));

        Team team = factory.create("Red");

        assertEquals("Red", team.getTrainerName());
        assertEquals(List.of("Squirtle", "Charmander", "Bulbasaur"),
                team.getMembers().stream().map(Pokemon::getName).toList());
        assertSame(team.getMembers().get(0), team.getActive());
    }

    @Test
    void testDuplicateSpeciesAndRepeatedCreationsHaveIndependentHealth() {
        TeamFactory factory = new ChosenTeamFactory(pokemonFactory, List.of("Eevee", "Eevee"));
        Team first = factory.create("First");
        Team second = factory.create("Second");
        Pokemon damaged = first.getMembers().get(0);

        damaged.takeDamage(30);

        assertEquals(70, damaged.getCurrentHp());
        assertNotSame(damaged, first.getMembers().get(1));
        assertEquals(100, first.getMembers().get(1).getCurrentHp());
        for (Pokemon pokemon : second.getMembers()) {
            for (Pokemon previous : first.getMembers()) {
                assertNotSame(previous, pokemon);
            }
            assertEquals(100, pokemon.getCurrentHp());
        }
        assertNotSame(second.getMembers().get(0), second.getMembers().get(1));
    }

    @Test
    void testUnknownSpeciesIsRejected() {
        ChosenTeamFactory factory = new ChosenTeamFactory(pokemonFactory, List.of("Missingno"));
        assertThrows(IllegalArgumentException.class, () -> factory.create("Red"));
    }

    @Test
    void testCallerCannotChangeChosenSelectionsAfterConstruction() {
        List<String> choices = new ArrayList<>(List.of("Pikachu", "Abra"));
        TeamFactory factory = new ChosenTeamFactory(pokemonFactory, choices);
        choices.clear();
        choices.add("Squirtle");

        assertEquals(List.of("Pikachu", "Abra"),
                factory.create("Red").getMembers().stream().map(Pokemon::getName).toList());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7})
    void testInvalidChosenTeamSizeIsRejected(int size) {
        assertThrows(IllegalArgumentException.class,
                () -> new ChosenTeamFactory(pokemonFactory, Collections.nCopies(size, "Eevee")));
    }
}
