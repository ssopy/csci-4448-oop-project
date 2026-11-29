package oop.pokemon.status;

import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.observer.HealthChangedEvent; 
import oop.pokemon.observer.PokemonObserver; 
import oop.pokemon.observer.StatusEvent; 
import oop.pokemon.testutil.PokemonTestFactory; 

import java.util.ArrayList; 
import java.util.List; 

//helpers for Status tests
public final class StatusFixtures {
    private static final PokemonTestFactory FACTORY = new PokemonTestFactory();

    private StatusFixtures(){}

    //helper to create a normal pokemon with 100 HP, 50 atk/def, set speed and TACKLE
    public static Pokemon pokemon(String name, int speed){
        return FACTORY.createPokemon(name, Type.NORMAL, 100, speed, PokemonTestFactory.TACKLE);
    }

    //register an observer on the pokemon and return the events
    public static List<StatusEvent> recordStatusEvents(Pokemon pokemon){
        List<StatusEvent> events = new ArrayList<>(); //live list of events that occur to the pokemon
        //attach an observer to the pokemon
        pokemon.addObserver(new PokemonObserver() {
            @Override 
            public void onHealthChanged(HealthChangedEvent event){}

            @Override 
            public void onStatusEvent(StatusEvent event){
                events.add(event);
            }
        });
        return events;
    }
}