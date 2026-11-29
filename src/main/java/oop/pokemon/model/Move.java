package oop.pokemon.model;

import oop.pokemon.status.StatusEffect;

public record Move(String name, Type type, int power, StatusEffect effect, double effectChance) {
    public Move {
        if (name == null || name.isBlank() || type == null || power <= 0) {
            throw new IllegalArgumentException("A move needs a name, supported type, and positive power.");
        }
        //added statuses effect -> status move inflicts, chance is obv chance it gets inflicted
        if(effect == null){
            effect = StatusEffect.NONE;
        }

        //!(in range), NaN rejected too
        if(!(effectChance >= 0.0 && effectChance <= 1.0)){
            throw new IllegalArgumentException("effectChance must be between 0.0 and 1.0");
        }
    }

    //original 3 arg ctor
    public Move(String name, Type type, int power){
        this(name, type, power, StatusEffect.NONE, 0.0);
    }
}
