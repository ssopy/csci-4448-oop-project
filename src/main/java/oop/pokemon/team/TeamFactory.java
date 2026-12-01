package oop.pokemon.team;

/** Factory pattern: creates teams without tying it to member selection. */
public interface TeamFactory {
    Team create(String trainerName);
}
