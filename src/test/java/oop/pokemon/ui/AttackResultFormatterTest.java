package oop.pokemon.ui;

import oop.pokemon.battle.AttackResult;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttackResultFormatterTest {
    private final AttackResultFormatter formatter = new AttackResultFormatter();

    @Test
    void testCriticalHitFormatting() {
        assertEquals("Charmander used Ember: 84 damage (x2.0) Critical hit!",
                formatter.format(new AttackResult("Charmander", "Bulbasaur", "Ember", 84, true, 2.0)));
    }

    @Test
    void testDecimalFormattingDoesNotFollowDefaultLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            assertEquals("Squirtle used Water Gun: 20 damage (x0.5)",
                    formatter.format(new AttackResult("Squirtle", "Bulbasaur", "Water Gun", 20, false, 0.5)));
            assertEquals("Eevee used Tackle: 40 damage (x1.0)",
                    formatter.format(new AttackResult("Eevee", "Pikachu", "Tackle", 40, false, 1.0)));
        } finally {
            Locale.setDefault(previous);
        }
    }
}
