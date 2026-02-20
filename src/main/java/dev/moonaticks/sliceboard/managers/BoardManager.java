package dev.moonaticks.sliceboard.managers;

import dev.moonaticks.sliceboard.utils.BoardState;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BoardManager {
    private final Map<UUID, BoardState> states = new ConcurrentHashMap<>();

    public void ensure(UUID stationId, Location location) {
        states.compute(stationId, (id, state) -> {
            if (state == null) {
                return new BoardState(id, location);
            }
            state.setLocation(location);
            return state;
        });
    }

    public Optional<ItemStack> getPlacedItem(UUID stationId) {
        BoardState state = states.get(stationId);
        if (state == null || state.getItem() == null) {
            return Optional.empty();
        }
        return Optional.of(state.getItem().clone());
    }

    public boolean place(UUID stationId, Location location, ItemStack source) {
        if (source == null || source.getType().isAir()) {
            return false;
        }
        ensure(stationId, location);
        if (getPlacedItem(stationId).isPresent()) {
            return false;
        }
        ItemStack one = source.clone();
        one.setAmount(1);
        states.get(stationId).setItem(one);
        return true;
    }

    public Optional<ItemStack> take(UUID stationId) {
        BoardState state = states.get(stationId);
        if (state == null || state.getItem() == null) {
            return Optional.empty();
        }
        ItemStack item = state.getItem().clone();
        state.setItem(null);
        return Optional.of(item);
    }

    public void clearStation(UUID stationId) {
        states.remove(stationId);
    }
}