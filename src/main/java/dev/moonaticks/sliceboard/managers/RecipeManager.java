package dev.moonaticks.sliceboard.managers;

import dev.moonaticks.sliceboard.utils.ItemData;
import dev.moonaticks.sliceboard.utils.ItemType;
import dev.moonaticks.sliceboard.utils.RecipeOutput;
import dev.moonaticks.sliceboard.utils.SliceRecipe;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RecipeManager {
    private final List<SliceRecipe> recipes = new ArrayList<>();

    public void loadRecipes(File directory, List<ItemData> defaultTools) {
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Cannot create recipes directory: " + directory.getAbsolutePath());
        }

        File[] files = directory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            throw new IllegalStateException("Cannot read recipes directory: " + directory.getAbsolutePath());
        }

        recipes.clear();
        for (File file : files) {
            parseFile(file, defaultTools);
        }
    }

    public List<SliceRecipe> getRecipes() {
        return Collections.unmodifiableList(recipes);
    }

    public Optional<SliceRecipe> findRecipe(ItemStack input, ItemManager itemManager) {
        return recipes.stream().filter(r -> itemManager.matches(input, r.getInput())).findFirst();
    }

    public boolean hasValidTool(SliceRecipe recipe, ItemStack itemStack, ItemManager itemManager) {
        return recipe.getTools().stream().anyMatch(tool -> itemManager.matches(itemStack, tool));
    }

    private void parseFile(File file, List<ItemData> defaultTools) {
        FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection recipesSection = configuration.getConfigurationSection("recipes");
        if (recipesSection == null) {
            throw new IllegalArgumentException("File " + file.getName() + " must contain 'recipes' section");
        }

        for (String recipeId : recipesSection.getKeys(false)) {
            ConfigurationSection section = recipesSection.getConfigurationSection(recipeId);
            if (section == null) {
                throw new IllegalArgumentException("recipes." + recipeId + " must be an object");
            }

            ConfigurationSection inputSection = section.getConfigurationSection("input");
            if (inputSection == null) {
                throw new IllegalArgumentException("recipes." + recipeId + ".input is required");
            }

            ItemData input = parseItem(inputSection, true);
            List<ItemData> tools = parseItemList(section.getMapList("tools"), true);
            if (tools.isEmpty()) {
                tools = List.copyOf(defaultTools);
            }

            List<RecipeOutput> outputs = parseOutputs(section.getMapList("outputs"), true);
            if (outputs.isEmpty()) {
                throw new IllegalArgumentException("recipes." + recipeId + ".outputs cannot be empty");
            }

            recipes.add(new SliceRecipe(recipeId, input, tools, outputs));
        }
    }

    private ItemData parseItem(ConfigurationSection section, boolean allowIa) {
        String typeRaw = section.getString("type", "VANILLA").toUpperCase();
        ItemType type = ItemType.valueOf(typeRaw);

        if (type == ItemType.IA) {
            if (!allowIa) {
                throw new IllegalArgumentException("IA is not allowed in this plugin variant");
            }
            String id = section.getString("id");
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("IA id is required");
            }
            return ItemData.ia(id);
        }

        String material = section.getString("material");
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("material is required for VANILLA item");
        }

        Integer cmd = section.contains("customModelData") ? section.getInt("customModelData") : null;
        if (section.contains("custom_model_data")) {
            cmd = section.getInt("custom_model_data");
        }

        Map<String, String> tags = new LinkedHashMap<>();
        ConfigurationSection tagSection = section.getConfigurationSection("pdc_tags");
        if (tagSection != null) {
            for (String key : tagSection.getKeys(false)) {
                tags.put(key, tagSection.getString(key, ""));
            }
        }

        return ItemData.vanilla(material.toUpperCase(), cmd, tags);
    }

    private List<ItemData> parseItemList(List<Map<?, ?>> list, boolean allowIa) {
        List<ItemData> result = new ArrayList<>();
        for (Map<?, ?> map : list) {
            result.add(parseItemMap(map, allowIa));
        }
        return result;
    }

    private ItemData parseItemMap(Map<?, ?> map, boolean allowIa) {
        Object typeRawValue = map.containsKey("type") ? map.get("type") : "VANILLA";
        ItemType type = ItemType.valueOf(String.valueOf(typeRawValue).toUpperCase());

        if (type == ItemType.IA) {
            if (!allowIa) {
                throw new IllegalArgumentException("IA is not allowed in this plugin variant");
            }
            Object id = map.get("id");
            if (id == null || String.valueOf(id).isBlank()) {
                throw new IllegalArgumentException("IA id is required");
            }
            return ItemData.ia(String.valueOf(id));
        }

        Object material = map.get("material");
        if (material == null || String.valueOf(material).isBlank()) {
            throw new IllegalArgumentException("material is required for VANILLA item");
        }

        Integer cmd = null;
        if (map.containsKey("customModelData")) {
            cmd = Integer.parseInt(String.valueOf(map.get("customModelData")));
        }
        if (map.containsKey("custom_model_data")) {
            cmd = Integer.parseInt(String.valueOf(map.get("custom_model_data")));
        }

        Map<String, String> tags = new LinkedHashMap<>();
        Object rawTags = map.get("pdc_tags");
        if (rawTags instanceof Map<?, ?> tagsMap) {
            for (Map.Entry<?, ?> entry : tagsMap.entrySet()) {
                tags.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
            }
        }

        return ItemData.vanilla(String.valueOf(material).toUpperCase(), cmd, tags);
    }

    private List<RecipeOutput> parseOutputs(List<Map<?, ?>> list, boolean allowIa) {
        List<RecipeOutput> outputs = new ArrayList<>();
        for (Map<?, ?> map : list) {
            Object itemRaw = map.get("item");
            if (!(itemRaw instanceof Map<?, ?> itemMap)) {
                throw new IllegalArgumentException("output item must be an object");
            }

            int min = map.containsKey("min") ? Integer.parseInt(String.valueOf(map.get("min"))) : 1;
            int max = map.containsKey("max") ? Integer.parseInt(String.valueOf(map.get("max"))) : min;
            double chance = map.containsKey("chance") ? Double.parseDouble(String.valueOf(map.get("chance"))) : 1.0D;

            if (min <= 0 || max < min) {
                throw new IllegalArgumentException("invalid output amount range");
            }
            if (chance < 0.0D || chance > 1.0D) {
                throw new IllegalArgumentException("chance must be in [0.0, 1.0]");
            }

            outputs.add(new RecipeOutput(parseItemMap(itemMap, allowIa), min, max, chance));
        }
        return outputs;
    }
}