package oop.pokemon.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

final class Sprites {
    private static final Map<String, Optional<Image>> CACHE = new HashMap<>();

    private Sprites() {
    }

    static Optional<Image> front(String species) {
        return load("front", species);
    }

    static Optional<Image> back(String species) {
        return load("back", species);
    }

    static void show(ImageView view, Optional<Image> image, double scale) {
        view.setImage(image.orElse(null));
        view.setSmooth(false);
        view.setPreserveRatio(true);
        image.ifPresent(sprite -> view.setFitWidth(sprite.getWidth() * scale));
    }

    private static Optional<Image> load(String facing, String species) {
        String key = facing + "/" + species.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        return CACHE.computeIfAbsent(key, path -> {
            try (InputStream stream = Sprites.class.getResourceAsStream("sprites/" + path + ".gif")) {
                return stream == null ? Optional.empty() : Optional.of(new Image(stream));
            } catch (IOException e) {
                return Optional.empty();
            }
        });
    }
}
