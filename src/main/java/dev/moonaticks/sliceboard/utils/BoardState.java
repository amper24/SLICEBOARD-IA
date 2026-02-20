package dev.moonaticks.sliceboard.utils;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public final class BoardState {
    private final UUID id;
    private Location location;
    private ItemStack item;

    public BoardState(UUID id, Location location) {
        this.id = id;
        this.location = location;
    }

    public UUID getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack item) {
        this.item = item;
    }
}