package dev.moonaticks.sliceboard;

import dev.moonaticks.sliceboard.commands.SliceCommand;
import dev.moonaticks.sliceboard.listeners.FurnitureListener;
import dev.moonaticks.sliceboard.managers.BoardManager;
import dev.moonaticks.sliceboard.managers.ConfigManager;
import dev.moonaticks.sliceboard.managers.ItemManager;
import dev.moonaticks.sliceboard.managers.RecipeManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class SliceBoardPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private RecipeManager recipeManager;
    private ItemManager itemManager;
    private BoardManager boardManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.recipeManager = new RecipeManager();
        this.itemManager = new ItemManager(this);
        this.boardManager = new BoardManager();

        bootstrapRecipes();
        reloadPluginData();

        getServer().getPluginManager().registerEvents(
                new FurnitureListener(this, configManager, recipeManager, itemManager, boardManager),
                this
        );

        PluginCommand slice = getCommand("slice");
        if (slice != null) {
            SliceCommand command = new SliceCommand(this);
            slice.setExecutor(command);
            slice.setTabCompleter(command);
        }

        getLogger().info("SliceBoard-ia enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("SliceBoard-ia disabled");
    }

    public void reloadPluginData() {
        configManager.load();
        File recipesDir = new File(getDataFolder(), "recipes");
        recipeManager.loadRecipes(recipesDir, configManager.getDefaultTools());
        getLogger().info("Loaded recipes: " + recipeManager.getRecipes().size());
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    private void bootstrapRecipes() {
        File recipesDir = new File(getDataFolder(), "recipes");
        if (!recipesDir.exists() && !recipesDir.mkdirs()) {
            throw new IllegalStateException("Failed to create recipes directory: " + recipesDir.getAbsolutePath());
        }

        File sample = new File(recipesDir, "example.yml");
        if (!sample.exists()) {
            saveResource("recipes/example.yml", false);
        }
    }
}