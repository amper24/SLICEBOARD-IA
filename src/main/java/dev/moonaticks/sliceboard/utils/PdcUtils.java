package dev.moonaticks.sliceboard.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class PdcUtils {
    private PdcUtils() {
    }

    public static NamespacedKey key(Plugin plugin, String value) {
        return new NamespacedKey(plugin, value);
    }

    public static void setString(PersistentDataContainer container, NamespacedKey key, String value) {
        container.set(key, PersistentDataType.STRING, value);
    }

    public static Optional<String> getString(PersistentDataContainer container, NamespacedKey key) {
        return Optional.ofNullable(container.get(key, PersistentDataType.STRING));
    }
}