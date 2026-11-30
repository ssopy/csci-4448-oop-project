package oop.pokemon.strategy;

import java.util.Random;

public enum Difficulty {
    //difficulty for the CPUs
    EASY("Easy"){
        @Override 
        public MoveStrategy create(Random random){
            return new RandomMoveStrategy(random);
        }
    },
    MEDIUM("Medium"){
        @Override 
        public MoveStrategy create(Random random){
            return new MixedMoveStrategy(new SuperEffectiveMoveStrategy(), new RandomMoveStrategy(random), 0.5, random);
        }
    },
    HARD("Hard"){
        @Override 
        public MoveStrategy create(Random random){
            return new SuperEffectiveMoveStrategy();
        }
    };

    public abstract MoveStrategy create(Random random);

    private final String displayName; 

    Difficulty(String displayName){
        this.displayName = displayName;
    }

    public String displayName(){
        return displayName;
    }
}