package oop.pokemon.battle;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.Objects;
import java.util.Random;

public class DamageCalculator {
    static final double CRITICAL_CHANCE = 1.0 / 16.0;
    static final double CRITICAL_MULTIPLIER = 1.5;

    private final Random random;

    public DamageCalculator(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    public DamageRoll calculate(Pokemon attacker, Pokemon defender, Move move) {
        //status can change attack
        int attack = attacker.getStatus().modifyAttack(attacker.getStats().attack());

        double base = move.power() * (double) attack / defender.getStats().defense();
        double effectiveness = move.type().multiplierAgainst(defender.getType());
        boolean critical = random.nextDouble() < CRITICAL_CHANCE;
        double criticalMultiplier = critical ? CRITICAL_MULTIPLIER : 1.0;//if landed on crit, 50% more damage
        int damage = Math.max(1, (int) Math.floor(base * effectiveness * criticalMultiplier));
        return new DamageRoll(damage, critical, effectiveness);
    }
}
