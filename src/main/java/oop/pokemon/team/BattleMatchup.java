package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.battle.Battle;
import oop.pokemon.model.Move;

import java.util.List;
import java.util.Objects;

/** Adapter pattern: exposes the existing Battle through the Matchup interface. */
public class BattleMatchup implements Matchup {
    private final Battle battle;

    public BattleMatchup(Battle battle) {
        this.battle = Objects.requireNonNull(battle);
    }

    @Override
    public boolean isOver() {
        return battle.isOver();
    }

    @Override
    public List<AttackResult> playTurn(Move playerMove) {
        return battle.playTurn(playerMove);
    }
}
