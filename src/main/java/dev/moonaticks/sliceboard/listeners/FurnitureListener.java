package dev.moonaticks.sliceboard.listeners;

import dev.lone.itemsadder.api.Events.FurnitureBreakEvent;
import dev.lone.itemsadder.api.Events.FurnitureInteractEvent;
import dev.moonaticks.sliceboard.SliceBoardPlugin;
import dev.moonaticks.sliceboard.managers.BoardManager;
import dev.moonaticks.sliceboard.managers.ConfigManager;
import dev.moonaticks.sliceboard.managers.ItemManager;
import dev.moonaticks.sliceboard.managers.RecipeManager;
import dev.moonaticks.sliceboard.utils.CutStatus;
import dev.moonaticks.sliceboard.utils.PdcKeys;
import dev.moonaticks.sliceboard.utils.PdcUtils;
import dev.moonaticks.sliceboard.utils.RecipeOutput;
import dev.moonaticks.sliceboard.utils.SliceRecipe;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class FurnitureListener implements Listener {
    private final SliceBoardPlugin plugin;
    private final ConfigManager configManager;
    private final RecipeManager recipeManager;
    private final ItemManager itemManager;
    private final BoardManager boardManager;
    private final NamespacedKey stationKey;
    private final NamespacedKey roleKey;

    public FurnitureListener(
            SliceBoardPlugin plugin,
            ConfigManager configManager,
            RecipeManager recipeManager,
            ItemManager itemManager,
            BoardManager boardManager
    ) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.recipeManager = recipeManager;
        this.itemManager = itemManager;
        this.boardManager = boardManager;
        this.stationKey = PdcUtils.key(plugin, PdcKeys.STATION_ID);
        this.roleKey = PdcUtils.key(plugin, PdcKeys.ROLE);
    }

    @EventHandler
    public void onFurnitureInteract(FurnitureInteractEvent event) {
        if (!configManager.getFurnitureIds().contains(event.getNamespacedID())) {
            return;
        }

        Player player = event.getPlayer();
        Entity furnitureEntity = event.getBukkitEntity();
        UUID stationId = getOrCreateStationId(furnitureEntity);
        Location location = furnitureEntity.getLocation();
        boardManager.ensure(stationId, location);

        Optional<ItemStack> placed = boardManager.getPlacedItem(stationId);
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

        if (placed.isPresent()) {
            handleCutOrTake(player, location, stationId, placed.get(), mainHand, offHand);
            event.setCancelled(true);
            return;
        }

        if (mainHand == null || mainHand.getType().isAir()) {
            return;
        }

        if (!boardManager.place(stationId, location, mainHand)) {
            return;
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            mainHand.setAmount(mainHand.getAmount() - 1);
        }

        boardManager.getPlacedItem(stationId).ifPresent(item -> createOrUpdateDisplay(stationId, location, item));
        player.swingMainHand();
        location.getWorld().playSound(location, Sound.ENTITY_ITEM_FRAME_ADD_ITEM, 1.0F, 1.0F);
        event.setCancelled(true);
    }

    @EventHandler
    public void onFurnitureBreak(FurnitureBreakEvent event) {
        if (!configManager.getFurnitureIds().contains(event.getNamespacedID())) {
            return;
        }

        Entity furnitureEntity = event.getBukkitEntity();
        Location location = furnitureEntity.getLocation();
        UUID stationId = getOrCreateStationId(furnitureEntity);

        boardManager.take(stationId).ifPresent(item -> location.getWorld().dropItemNaturally(location, item));
        removeDisplay(stationId, location);
        boardManager.clearStation(stationId);
    }

    private void handleCutOrTake(Player player, Location location, UUID stationId, ItemStack source, ItemStack mainHand, ItemStack offHand) {
        Optional<SliceRecipe> recipeOpt = recipeManager.findRecipe(source, itemManager);
        if (recipeOpt.isEmpty()) {
            takeItem(location, stationId, player);
            return;
        }

        SliceRecipe recipe = recipeOpt.get();
        boolean mainValid = recipeManager.hasValidTool(recipe, mainHand, itemManager);
        boolean offValid = recipeManager.hasValidTool(recipe, offHand, itemManager);

        if (!mainValid && !offValid) {
            takeItem(location, stationId, player);
            return;
        }

        boardManager.take(stationId);
        removeDisplay(stationId, location);

        for (ItemStack out : buildOutputs(recipe)) {
            location.getWorld().dropItemNaturally(location, out);
        }

        damageTool(player, mainValid);
        location.getWorld().playSound(location, Sound.ENTITY_VILLAGER_WORK_FLETCHER, 1.0F, 1.8F);
        location.getWorld().spawnParticle(Particle.SWEEP_ATTACK, location.clone().add(0, 0.4, 0), 1, 0, 0, 0, 0);
    }

    private List<ItemStack> buildOutputs(SliceRecipe recipe) {
        List<ItemStack> outputs = new ArrayList<>();
        for (RecipeOutput output : recipe.getOutputs()) {
            if (ThreadLocalRandom.current().nextDouble() > output.getChance()) {
                continue;
            }
            int amount = random(output.getMin(), output.getMax());
            ItemStack stack = itemManager.create(output.getItem(), amount);
            if (stack != null && !stack.getType().isAir()) {
                outputs.add(stack);
            }
        }
        return outputs;
    }

    private void takeItem(Location location, UUID stationId, Player player) {
        boardManager.take(stationId).ifPresent(item -> location.getWorld().dropItemNaturally(location, item));
        removeDisplay(stationId, location);
        player.swingMainHand();
        location.getWorld().playSound(location, Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 1.0F, 1.0F);
    }

    private void damageTool(Player player, boolean mainHand) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        ItemStack tool = mainHand ? player.getInventory().getItemInMainHand() : player.getInventory().getItemInOffHand();
        if (tool == null || tool.getType().isAir()) {
            return;
        }
        tool.damage(1, player);
        if (mainHand) {
            player.swingMainHand();
        } else {
            player.swingOffHand();
        }
    }

    private UUID getOrCreateStationId(Entity entity) {
        return PdcUtils.getString(entity.getPersistentDataContainer(), stationKey)
                .map(this::parseUuid)
                .orElseGet(() -> {
                    UUID stationId = entity.getUniqueId();
                    entity.getPersistentDataContainer().set(stationKey, PersistentDataType.STRING, stationId.toString());
                    return stationId;
                });
    }

    private UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private void createOrUpdateDisplay(UUID stationId, Location center, ItemStack itemStack) {
        ItemDisplay existing = findDisplay(stationId, center);
        if (existing != null) {
            existing.setItemStack(itemStack);
            return;
        }

        Location at = center.clone().add(0.0, 0.5 + configManager.getItemDisplayYOffset(), 0.0);
        ItemDisplay display = center.getWorld().spawn(at, ItemDisplay.class);
        display.setItemStack(itemStack);
        display.getPersistentDataContainer().set(stationKey, PersistentDataType.STRING, stationId.toString());
        display.getPersistentDataContainer().set(roleKey, PersistentDataType.STRING, PdcKeys.ROLE_ITEM);

        float scale = configManager.getItemDisplayScale();
        display.setTransformation(new Transformation(
                new Vector3f(0.0F, 0.0F, 0.0F),
                new Quaternionf().rotateX((float) Math.toRadians(90.0D)),
                new Vector3f(scale, scale, scale),
                new Quaternionf()
        ));
    }

    private void removeDisplay(UUID stationId, Location center) {
        ItemDisplay display = findDisplay(stationId, center);
        if (display != null) {
            display.remove();
        }
    }

    private ItemDisplay findDisplay(UUID stationId, Location center) {
        return center.getWorld().getNearbyEntities(center, 1.2, 1.2, 1.2).stream()
                .filter(entity -> entity instanceof ItemDisplay)
                .map(entity -> (ItemDisplay) entity)
                .filter(display -> PdcUtils.getString(display.getPersistentDataContainer(), stationKey)
                        .map(stationId.toString()::equals)
                        .orElse(false))
                .filter(display -> PdcUtils.getString(display.getPersistentDataContainer(), roleKey)
                        .map(PdcKeys.ROLE_ITEM::equals)
                        .orElse(false))
                .findFirst()
                .orElse(null);
    }

    private int random(int min, int max) {
        return min == max ? min : ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}