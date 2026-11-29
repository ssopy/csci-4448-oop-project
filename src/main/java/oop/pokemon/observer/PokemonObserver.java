package oop.pokemon.observer;

@FunctionalInterface
public interface PokemonObserver {
    void onHealthChanged(HealthChangedEvent event);

    default void onStatusEvent(StatusEvent event){}
}
