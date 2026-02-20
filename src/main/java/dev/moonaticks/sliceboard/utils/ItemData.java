package dev.moonaticks.sliceboard.utils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ItemData {
    private final ItemType type;
    private final String material;
    private final Integer customModelData;
    private final String iaId;
    private final Map<String, String> pdcTags;

    public ItemData(ItemType type, String material, Integer customModelData, String iaId, Map<String, String> pdcTags) {
        this.type = Objects.requireNonNull(type, "type");
        this.material = material;
        this.customModelData = customModelData;
        this.iaId = iaId;
        this.pdcTags = Collections.unmodifiableMap(new LinkedHashMap<>(pdcTags == null ? Map.of() : pdcTags));
    }

    public static ItemData ia(String iaId) {
        return new ItemData(ItemType.IA, null, null, iaId, Map.of());
    }

    public static ItemData vanilla(String material, Integer customModelData, Map<String, String> pdcTags) {
        return new ItemData(ItemType.VANILLA, material, customModelData, null, pdcTags);
    }

    public ItemType getType() {
        return type;
    }

    public String getMaterial() {
        return material;
    }

    public Integer getCustomModelData() {
        return customModelData;
    }

    public String getIaId() {
        return iaId;
    }

    public Map<String, String> getPdcTags() {
        return pdcTags;
    }
}