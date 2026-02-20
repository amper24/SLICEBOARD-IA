package dev.moonaticks.sliceboard.managers;

import dev.moonaticks.sliceboard.SliceBoardPlugin;
import dev.moonaticks.sliceboard.utils.ItemData;
import dev.moonaticks.sliceboard.utils.ItemType;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConfigManager {
    private final SliceBoardPlugin plugin;

    private boolean debug;
    private Set<String> furnitureIds;
    private List<ItemData> defaultTools;
    private float itemDisplayScale;
    private double itemDisplayYOffset;

    public ConfigManager(SliceBoardPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        FileConfiguration cfg = plugin.getConfig();
        this.debug = cfg.getBoolean("debug", false);
        this.furnitureIds = Set.copyOf(cfg.getStringList("boards.ia_furniture_ids"));
        if (furnitureIds.isEmpty()) {
            throw new IllegalArgumentException("config.yml: boards.ia_furniture_ids cannot be empty");
        }

        this.defaultTools = parseItemList(cfg.getMapList("defaults.tools"), true);
        this.itemDisplayScale = (float) cfg.getDouble("visual.item_display.scale", 0.75D);
        this.itemDisplayYOffset = cfg.getDouble("visual.item_display.y_offset", -0.425D);
    }

    public boolean isDebug() {
        return debug;
    }

    public Set<String> getFurnitureIds() {
        return furnitureIds;
    }

    public List<ItemData> getDefaultTools() {
        return defaultTools;
    }

    public float getItemDisplayScale() {
        return itemDisplayScale;
    }

    public double getItemDisplayYOffset() {
        return itemDisplayYOffset;
    }

    @SuppressWarnings("unchecked")
    public static List<ItemData> parseItemList(List<Map<?, ?>> maps, boolean allowIa) {
        List<ItemData> refs = new ArrayList<>();
        for (Map<?, ?> map : maps) {
            Object typeRawValue = map.containsKey("type") ? map.get("type") : "VANILLA";
            String typeRaw = String.valueOf(typeRawValue).toUpperCase();
            ItemType type = ItemType.valueOf(typeRaw);

            if (type == ItemType.IA) {
                if (!allowIa) {
                    throw new IllegalArgumentException("IA item type is not allowed for this plugin variant");
                }
                String id = String.valueOf(map.get("id"));
                if (id == null || id.isBlank() || "null".equalsIgnoreCase(id)) {
                    throw new IllegalArgumentException("defaults.tools[].id is required for IA type");
                }
                refs.add(ItemData.ia(id));
                continue;
            }

            String material = String.valueOf(map.get("material")).toUpperCase();
            if (material == null || material.isBlank() || "NULL".equals(material)) {
                throw new IllegalArgumentException("material is required for VANILLA type");
            }

            Integer customModelData = null;
            if (map.containsKey("customModelData")) {
                customModelData = Integer.parseInt(String.valueOf(map.get("customModelData")));
            }
            if (map.containsKey("custom_model_data")) {
                customModelData = Integer.parseInt(String.valueOf(map.get("custom_model_data")));
            }

            Map<String, String> pdcTags = new LinkedHashMap<>();
            Object rawTags = map.get("pdc_tags");
            if (rawTags instanceof Map<?, ?> tagMap) {
                for (Map.Entry<?, ?> entry : tagMap.entrySet()) {
                    pdcTags.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
                }
            }

            refs.add(ItemData.vanilla(material, customModelData, pdcTags));
        }
        return refs;
    }
}