package oop.pokemon.testutil;

import java.util.Random;

//shared test helper, nextDouble() will always be the same
public class FixedRandom extends Random {
    private final double value;

    public FixedRandom(double value) {
        super(0);
        this.value = value;
    }

    @Override
    public double nextDouble() {
        return value;
    }
}
