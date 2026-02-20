package dev.moonaticks.sliceboard.utils;

import java.util.List;

public final class SliceRecipe {
    private final String id;
    private final ItemData input;
    private final List<ItemData> tools;
    private final List<RecipeOutput> outputs;

    public SliceRecipe(String id, ItemData input, List<ItemData> tools, List<RecipeOutput> outputs) {
        this.id = id;
        this.input = input;
        this.tools = List.copyOf(tools);
        this.outputs = List.copyOf(outputs);
    }

    public String getId() {
        return id;
    }

    public ItemData getInput() {
        return input;
    }

    public List<ItemData> getTools() {
        return tools;
    }

    public List<RecipeOutput> getOutputs() {
        return outputs;
    }
}