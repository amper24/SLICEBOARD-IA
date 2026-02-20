package dev.moonaticks.sliceboard.utils;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class CutResult {
    private final CutStatus status;
    private final boolean mainHand;
    private final List<ItemStack> outputs;

    public CutResult(CutStatus status, boolean mainHand, List<ItemStack> outputs) {
        this.status = status;
        this.mainHand = mainHand;
        this.outputs = List.copyOf(outputs);
    }

    public static CutResult noItem() {
        return new CutResult(CutStatus.NO_ITEM, true, List.of());
    }

    public static CutResult noRecipe() {
        return new CutResult(CutStatus.NO_RECIPE, true, List.of());
    }

    public static CutResult toolMissing() {
        return new CutResult(CutStatus.TOOL_MISSING, true, List.of());
    }

    public static CutResult cut(boolean mainHand, List<ItemStack> outputs) {
        return new CutResult(CutStatus.CUT, mainHand, outputs);
    }

    public CutStatus getStatus() {
        return status;
    }

    public boolean isMainHand() {
        return mainHand;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }
}