package dev.moonaticks.sliceboard.managers;

import dev.lone.itemsadder.api.CustomStack;
import dev.moonaticks.sliceboard.SliceBoardPlugin;
import dev.moonaticks.sliceboard.utils.ItemData;
import dev.moonaticks.sliceboard.utils.ItemType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;

public final class ItemManager {
    private final SliceBoardPlugin plugin;

    public ItemManager(SliceBoardPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean matches(ItemStack stack, ItemData itemData) {
        if (stack == null || stack.getType().isAir() || itemData == null) {
            return false;
        }

        if (itemData.getType() == ItemType.IA) {
            CustomStack custom = CustomStack.byItemStack(stack);
            return custom != null && custom.getNamespacedID().equalsIgnoreCase(itemData.getIaId());
        }

        Material material = Material.matchMaterial(itemData.getMaterial());
        if (material == null || stack.getType() != material) {
            return false;
        }

        ItemMeta meta = stack.getItemMeta();
        if (itemData.getCustomModelData() != null) {
            if (meta == null || !meta.hasCustomModelData() || meta.getCustomModelData() != itemData.getCustomModelData()) {
                return false;
            }
        }

        if (!itemData.getPdcTags().isEmpty()) {
            if (meta == null) {
                return false;
            }
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            for (Map.Entry<String, String> entry : itemData.getPdcTags().entrySet()) {
                NamespacedKey key = parseKey(entry.getKey());
                String val = pdc.get(key, PersistentDataType.STRING);
                if (val == null || !val.equals(entry.getValue())) {
                    return false;
                }
            }
        }

        return true;
    }

    public ItemStack create(ItemData itemData, int amount) {
        if (itemData == null || amount <= 0) {
            return null;
        }

        if (itemData.getType() == ItemType.IA) {
            CustomStack custom = CustomStack.getInstance(itemData.getIaId());
            if (custom == null) {
                plugin.getLogger().warning("Unknown IA item: " + itemData.getIaId());
                return null;
            }
            ItemStack stack = custom.getItemStack();
            stack.setAmount(amount);
            return stack;
        }

        Material material = Material.matchMaterial(itemData.getMaterial());
        if (material == null) {
            plugin.getLogger().warning("Unknown material: " + itemData.getMaterial());
            return null;
        }

        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (itemData.getCustomModelData() != null) {
                meta.setCustomModelData(itemData.getCustomModelData());
            }
            for (Map.Entry<String, String> entry : itemData.getPdcTags().entrySet()) {
                meta.getPersistentDataContainer().set(parseKey(entry.getKey()), PersistentDataType.STRING, entry.getValue());
            }
            stack.setItemMeta(meta);
        }

        return stack;
    }

    private NamespacedKey parseKey(String raw) {
        if (raw.contains(":")) {
            String[] parts = raw.split(":", 2);
            return new NamespacedKey(parts[0], parts[1]);
        }
        return new NamespacedKey(plugin, raw);
    }
}