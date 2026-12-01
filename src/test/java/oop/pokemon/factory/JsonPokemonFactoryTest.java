package oop.pokemon.factory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JsonPokemonFactoryTest {
    @Test
    void testAvailableSpeciesAreSortedCanonicalAndUnmodifiable() throws Exception {
        try (InputStreamReader reader = bundledReader()) {
            PokemonFactory factory = new JsonPokemonFactory(reader);
            List<String> names = factory.availableSpecies();
            assertTrue(names.size() >= 12);
            assertEquals(names.stream().sorted().toList(), names);
            for (String name : names) {
                assertEquals(name, factory.createPokemon(name).getName());
            }
            assertThrows(UnsupportedOperationException.class, () -> names.add("Missingno"));
        }
    }

    @Test
    void testBundledRosterHasFourMovesAndCoversEveryType() throws Exception {
        try (InputStreamReader reader = bundledReader()) {
            PokemonFactory factory = new JsonPokemonFactory(reader);
            Set<Type> covered = EnumSet.noneOf(Type.class);
            for (String name : factory.availableSpecies()) {
                Pokemon pokemon = factory.createPokemon(name);
                assertEquals(4, pokemon.getMoves().size(), name);
                covered.add(pokemon.getType());
            }
            assertEquals(EnumSet.allOf(Type.class), covered);
        }
    }

    @Test
    void testEachCreationHasIndependentHealth() throws Exception {
        try (InputStreamReader reader = bundledReader()) {
            PokemonFactory factory = new JsonPokemonFactory(reader);
            for (String name : factory.availableSpecies()) {
                Pokemon first = factory.createPokemon(name);
                Pokemon second = factory.createPokemon(name);
                assertNotSame(first, second, name);
                first.takeDamage(1);
                assertEquals(second.getStats().maxHp(), second.getCurrentHp(), name);
                assertEquals(first.getStats().maxHp() - 1, first.getCurrentHp(), name);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Charmander, FIRE, Ember, 40",
            "Squirtle, WATER, Water Gun, 40",
            "Bulbasaur, GRASS, Vine Whip, 45"
    })
    void testOriginalStartersRemainCompatible(String name, Type type, String secondMove, int power)
            throws Exception {
        try (InputStreamReader reader = bundledReader()) {
            Pokemon pokemon = new JsonPokemonFactory(reader).createPokemon(name);
            assertEquals(type, pokemon.getType());
            assertEquals(120, pokemon.getStats().maxHp());
            assertEquals("Tackle", pokemon.getMoves().get(0).name());
            assertEquals(Type.NORMAL, pokemon.getMoves().get(0).type());
            assertEquals(40, pokemon.getMoves().get(0).power());
            assertEquals(secondMove, pokemon.getMoves().get(1).name());
            assertEquals(type, pokemon.getMoves().get(1).type());
            assertEquals(power, pokemon.getMoves().get(1).power());
        }
    }

    @Test
    void testRawMoveEffectsAndChancesAreValid() throws Exception {
        Set<String> supportedEffects = Set.of("BURN", "PARALYSIS", "SLEEP", "POISON");
        for (JsonElement species : bundledJson()) {
            for (JsonElement entry : species.getAsJsonObject().getAsJsonArray("moves")) {
                JsonObject move = entry.getAsJsonObject();
                String name = move.get("name").getAsString();
                assertTrue(move.get("power").getAsInt() > 0, name);
                double chance = move.has("effectChance") ? move.get("effectChance").getAsDouble() : 0.0;
                assertTrue(chance >= 0.0 && chance <= 1.0, name);
                if (move.has("effect")) {
                    assertTrue(supportedEffects.contains(move.get("effect").getAsString()), name);
                    assertTrue(move.has("effectChance"), name);
                } else {
                    assertEquals(0.0, chance, name + " has a chance without an effect");
                }
            }
        }
    }

    @Test
    void testNamedMoveEffects() throws Exception {
        JsonArray roster = bundledJson();
        assertMoveEffect(roster, "Ember", "BURN", 0.1);
        assertMoveEffect(roster, "Thunder Shock", "PARALYSIS", 0.1);
        assertMoveEffect(roster, "Body Slam", "PARALYSIS", 0.3);
        assertMoveEffect(roster, "Ice Beam", null, 0.0);
    }

    private static void assertMoveEffect(JsonArray roster, String name, String effect, double chance) {
        int matches = 0;
        for (JsonElement species : roster) {
            for (JsonElement entry : species.getAsJsonObject().getAsJsonArray("moves")) {
                JsonObject move = entry.getAsJsonObject();
                if (name.equals(move.get("name").getAsString())) {
                    matches++;
                    if (effect == null) {
                        assertFalse(move.has("effect"), name);
                    } else {
                        assertEquals(effect, move.get("effect").getAsString(), name);
                    }
                    assertEquals(chance,
                            move.has("effectChance") ? move.get("effectChance").getAsDouble() : 0.0, name);
                }
            }
        }
        assertTrue(matches > 0, "Missing move: " + name);
    }

    private static JsonArray bundledJson() throws Exception {
        try (InputStreamReader reader = bundledReader()) {
            return JsonParser.parseReader(reader).getAsJsonArray();
        }
    }

    private static InputStreamReader bundledReader() {
        return new InputStreamReader(Objects.requireNonNull(
                JsonPokemonFactoryTest.class.getResourceAsStream("/pokemon.json")), StandardCharsets.UTF_8);
    }
}
