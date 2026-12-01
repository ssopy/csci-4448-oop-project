package oop.pokemon.ui;

import oop.pokemon.battle.AttackResult;

import java.util.Locale;

public final class AttackResultFormatter {
    public String format(AttackResult result) {
        return String.format(Locale.ROOT, "%s used %s: %d damage (x%.1f)%s",
                result.attacker(), result.move(), result.damage(), result.typeMultiplier(),
                result.critical() ? " Critical hit!" : "");
    }
}
