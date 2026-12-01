package oop.pokemon.team;

import oop.pokemon.model.Pokemon;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class Team {
    public static final int MAX_SIZE = 6;

    private final String trainerName;
    private final List<Pokemon> members;
    private int activeIndex;

    public Team(String trainerName, List<Pokemon> members) {
        if (trainerName == null || trainerName.isBlank()) {
            throw new IllegalArgumentException("A team needs a trainer name.");
        }
        Objects.requireNonNull(members);
        if (members.isEmpty() || members.size() > MAX_SIZE) {
            throw new IllegalArgumentException("A team must contain 1 to 6 Pokemon.");
        }
        this.members = List.copyOf(members);
        Set<Pokemon> unique = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Pokemon member : this.members) {
            if (!unique.add(member)) {
                throw new IllegalArgumentException("A Pokemon instance cannot appear twice in a team.");
            }
        }
        this.trainerName = trainerName;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public Pokemon getActive() {
        return members.get(activeIndex);
    }

    public boolean hasUsablePokemon() {
        return members.stream().anyMatch(member -> !member.isFainted());
    }

    /**
     * Selects the next non-fainted replacement, wrapping in roster order.
     * If no other member can fight, returns empty and keeps the active member.
     */
    public Optional<Pokemon> sendOutNext() {
        for (int offset = 1; offset < members.size(); offset++) {
            int nextIndex = (activeIndex + offset) % members.size();
            Pokemon next = members.get(nextIndex);
            if (!next.isFainted()) {
                activeIndex = nextIndex;
                return Optional.of(next);
            }
        }
        return Optional.empty();
    }

    public List<Pokemon> getMembers() {
        return members;
    }
}
