package oop.pokemon.model;

import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.assertEquals;

//moved out of DamageCalculatorTest, and loops over a fixed array instead
class TypeTest {
    private static final Type[] ORIGINAL = {Type.NORMAL, Type.FIRE, Type.WATER, Type.GRASS};

    @Test 
    void testTypeChart(){
        double[][] expected = {
                {1.0, 1.0, 1.0, 1.0},
                {1.0, 0.5, 0.5, 2.0},
                {1.0, 2.0, 0.5, 0.5},
                {1.0, 0.5, 2.0, 0.5}
        };
        for(int a = 0; a< ORIGINAL.length; a++){
            for(int i =0; i < ORIGINAL.length;i++){
                assertEquals(expected[a][i], ORIGINAL[a].multiplierAgainst(ORIGINAL[i]), ORIGINAL[a] + " vs " + ORIGINAL[i]);
            }
        }
    }
}