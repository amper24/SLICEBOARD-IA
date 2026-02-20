package dev.moonaticks.sliceboard.utils;

public final class RecipeOutput {
    private final ItemData item;
    private final int min;
    private final int max;
    private final double chance;

    public RecipeOutput(ItemData item, int min, int max, double chance) {
        this.item = item;
        this.min = min;
        this.max = max;
        this.chance = chance;
    }

    public ItemData getItem() {
        return item;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public double getChance() {
        return chance;
    }
}