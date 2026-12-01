package oop.pokemon.team;

import oop.pokemon.model.Pokemon;

/** Observer pattern: receives team switches and a single terminal battle result. */
public interface TeamObserver {
    default void onSwitchIn(Team team, Pokemon pokemon) { }

    default void onBattleEnded(Team winner, Team loser, int turns) { }

    /** Called instead of onBattleEnded when both teams lose their final Pokemon. */
    default void onBattleDraw(Team player, Team cpu, int turns) { }
}
