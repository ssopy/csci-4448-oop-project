package oop.pokemon.strategy;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.Objects;
import java.util.Random;

public class RandomMoveStrategy extends AbstractMoveStrategy {
    private final Random random;

    public RandomMoveStrategy(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    @Override
    protected Move pick(Pokemon self, Pokemon opponent) {
        return self.getMoves().get(random.nextInt(self.getMoves().size()));
    }
}
