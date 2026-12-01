package oop.pokemon.model;

import java.util.EnumMap;
import java.util.Map;

public enum Type {
    NORMAL, FIRE, WATER, GRASS, ELECTRIC, ICE, GROUND, FLYING, ROCK, PSYCHIC;

    private static final Map<Type, Map<Type, Double>> CHART = new EnumMap<>(Type.class);

    static {
        for (Type type : values()) {
            CHART.put(type, new EnumMap<>(Type.class));
        }

        weak(NORMAL, ROCK);

        strong(FIRE, GRASS, ICE);
        weak(FIRE, FIRE, WATER, ROCK);

        strong(WATER, FIRE, GROUND, ROCK);
        weak(WATER, WATER, GRASS);

        strong(GRASS, WATER, GROUND, ROCK);
        weak(GRASS, FIRE, GRASS, FLYING);

        strong(ELECTRIC, WATER, FLYING);
        weak(ELECTRIC, ELECTRIC, GRASS);

        strong(ICE, GRASS, GROUND, FLYING);
        weak(ICE, FIRE, WATER, ICE);

        strong(GROUND, FIRE, ELECTRIC, ROCK);
        weak(GROUND, GRASS);

        strong(FLYING, GRASS);
        weak(FLYING, ELECTRIC, ROCK);

        strong(ROCK, FIRE, ICE, FLYING);
        weak(ROCK, GROUND);

        weak(PSYCHIC, PSYCHIC);

        // immunities as half damage.
        weak(ELECTRIC, GROUND);
        weak(GROUND, FLYING);
    }

    public double multiplierAgainst(Type defender) {
        return CHART.get(this).getOrDefault(defender, 1.0);
    }

    private static void strong(Type attacker, Type... defenders) {
        for (Type defender : defenders) {
            CHART.get(attacker).put(defender, 2.0);
        }
    }

    private static void weak(Type attacker, Type... defenders) {
        for (Type defender : defenders) {
            CHART.get(attacker).put(defender, 0.5);
        }
    }
}
