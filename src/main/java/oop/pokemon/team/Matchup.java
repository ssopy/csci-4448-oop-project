package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;

import java.util.List;

/** Adapter target: the battle operations needed by a team battle. */
public interface Matchup {
    boolean isOver();

    List<AttackResult> playTurn(Move playerMove);
}
