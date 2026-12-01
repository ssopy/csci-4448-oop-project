package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.ArrayList;
import java.util.List;

final class FakeMatchup implements Matchup {
    record Turn(int damageToPlayer, int damageToCpu, List<AttackResult> results) {
        Turn(int damageToPlayer, int damageToCpu) {
            this(damageToPlayer, damageToCpu, List.of());
        }
    }

    private final Pokemon player;
    private final Pokemon cpu;
    private final List<Turn> script;
    private final List<Move> chosenMoves = new ArrayList<>();

    FakeMatchup(Pokemon player, Pokemon cpu, Turn... script) {
        this.player = player;
        this.cpu = cpu;
        this.script = List.of(script);
    }

    @Override
    public boolean isOver() {
        return player.isFainted() || cpu.isFainted();
    }

    @Override
    public List<AttackResult> playTurn(Move move) {
        if (isOver()) {
            throw new IllegalStateException("The matchup is over.");
        }
        Turn turn = script.get(chosenMoves.size());
        chosenMoves.add(move);
        player.takeDamage(turn.damageToPlayer());
        cpu.takeDamage(turn.damageToCpu());
        return turn.results();
    }

    List<Move> getChosenMoves() {
        return List.copyOf(chosenMoves);
    }
}
