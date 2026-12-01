package oop.pokemon.team;

import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static oop.pokemon.testutil.PokemonTestFactory.TACKLE;
import static org.junit.jupiter.api.Assertions.*;

class TeamTest {
    private final PokemonTestFactory pokemonFactory = new PokemonTestFactory();

    @Test
    void testTrainerAndFirstActive() {
        Pokemon first = pokemon("First");
        Pokemon second = pokemon("Second");
        Team team = new Team("Red", List.of(first, second));

        assertEquals("Red", team.getTrainerName());
        assertSame(first, team.getActive());
        assertEquals(List.of(first, second), team.getMembers());
        assertTrue(team.hasUsablePokemon());
    }

    @Test
    void testTeamSizeLimits() {
        assertThrows(IllegalArgumentException.class, () -> new Team("Red", List.of()));
        List<Pokemon> seven = IntStream.range(0, 7)
                .mapToObj(index -> pokemon("Pokemon " + index)).toList();
        assertThrows(IllegalArgumentException.class, () -> new Team("Red", seven));
        assertEquals(6, new Team("Red", seven.subList(0, 6)).getMembers().size());
    }

    @Test
    void testTrainerNameIsRequired() {
        List<Pokemon> members = List.of(pokemon("First"));
        assertThrows(IllegalArgumentException.class, () -> new Team(null, members));
        assertThrows(IllegalArgumentException.class, () -> new Team("  ", members));
    }

    @Test
    void testSameInstanceCannotAppearTwice() {
        Pokemon member = pokemon("First");
        assertThrows(IllegalArgumentException.class,
                () -> new Team("Red", List.of(member, member)));
        assertEquals(2, new Team("Red", List.of(pokemon("Same"), pokemon("Same")))
                .getMembers().size());
    }

    @Test
    void testMembersAreDefensivelyCopiedAndUnmodifiable() {
        Pokemon first = pokemon("First");
        List<Pokemon> input = new ArrayList<>(List.of(first));
        Team team = new Team("Red", input);
        input.clear();

        assertEquals(List.of(first), team.getMembers());
        assertThrows(UnsupportedOperationException.class,
                () -> team.getMembers().add(pokemon("Second")));
    }

    @Test
    void testSendOutNextSkipsFaintedMembersInOrder() {
        Pokemon first = pokemon("First");
        Pokemon second = pokemon("Second");
        Pokemon third = pokemon("Third");
        Pokemon fourth = pokemon("Fourth");
        Team team = new Team("Red", List.of(first, second, third, fourth));
        first.takeDamage(100);
        second.takeDamage(100);

        assertSame(third, team.sendOutNext().orElseThrow());
        assertSame(third, team.getActive());
        third.takeDamage(100);
        assertSame(fourth, team.sendOutNext().orElseThrow());
        assertSame(fourth, team.getActive());
    }

    @Test
    void testSendOutNextCanReturnToAHealedMember() {
        Pokemon first = pokemon("First");
        Pokemon second = pokemon("Second");
        Team team = new Team("Red", List.of(first, second));
        first.takeDamage(100);
        assertSame(second, team.sendOutNext().orElseThrow());
        first.heal(1);
        second.takeDamage(100);

        assertTrue(team.hasUsablePokemon());
        assertSame(first, team.sendOutNext().orElseThrow());
        assertSame(first, team.getActive());
    }

    @Test
    void testAllFaintedMeansNoReplacement() {
        Pokemon first = pokemon("First");
        Pokemon second = pokemon("Second");
        Team team = new Team("Red", List.of(first, second));
        first.takeDamage(100);
        assertSame(second, team.sendOutNext().orElseThrow());
        second.takeDamage(100);

        assertFalse(team.hasUsablePokemon());
        assertTrue(team.sendOutNext().isEmpty());
        assertSame(second, team.getActive());
    }

    @Test
    void testSingleMemberHasNoReplacement() {
        Pokemon only = pokemon("Only");
        Team team = new Team("Red", List.of(only));

        assertTrue(team.hasUsablePokemon());
        assertTrue(team.sendOutNext().isEmpty());
        assertSame(only, team.getActive());
        only.takeDamage(100);
        assertFalse(team.hasUsablePokemon());
        assertTrue(team.sendOutNext().isEmpty());
    }

    private Pokemon pokemon(String name) {
        return pokemonFactory.createPokemon(name, Type.NORMAL, 100, 50, TACKLE);
    }
}
