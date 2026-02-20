package dev.moonaticks.sliceboard.commands;

import dev.moonaticks.sliceboard.SliceBoardPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.List;

public final class SliceCommand implements TabExecutor {
    private final SliceBoardPlugin plugin;

    public SliceCommand(SliceBoardPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage("§eИспользование: /slice reload");
            return true;
        }

        if (!sender.hasPermission("slice.reload")) {
            sender.sendMessage("§cНедостаточно прав: slice.reload");
            return true;
        }

        try {
            long start = System.currentTimeMillis();
            plugin.reloadPluginData();
            long ms = System.currentTimeMillis() - start;
            sender.sendMessage("§aSliceBoard перезагружен за §f" + ms + "ms");
            sender.sendMessage("§7Рецептов: §f" + plugin.getRecipeManager().getRecipes().size());
        } catch (Exception ex) {
            sender.sendMessage("§cОшибка перезагрузки: " + ex.getMessage());
            plugin.getLogger().severe("Reload error: " + ex.getMessage());
            ex.printStackTrace();
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase())) {
            return List.of("reload");
        }
        return List.of();
    }
}