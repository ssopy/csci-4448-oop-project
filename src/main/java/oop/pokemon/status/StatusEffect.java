package oop.pokemon.status;

import java.util.Random;

public enum StatusEffect{
    //for moves that can inflict statuses
    //polymorphism: enum constant bodies, overrides create(Random) so effects -> Statuses don't need a switch statement
    NONE {
        @Override 
        public StatusCondition create(Random random){
            return Healthy.INSTANCE;
        }
    },
    BURN {
        @Override 
        public StatusCondition create(Random random){
            return new Burned();
        }
    },
    PARALYSIS {
        @Override 
        public StatusCondition create(Random random){
            return new Paralyzed(random);
        }
    },
    SLEEP {
        //sleeps 1-3 turns
        @Override 
        public StatusCondition create(Random random){
            return new Asleep(1 + random.nextInt(3));
        }
    },
    POISON{
        @Override 
        public StatusCondition create(Random random){
            return new Poisoned();
        }
    };

    public abstract StatusCondition create(Random random);
}