package fr.paladrillspigot.commands;

import fr.paladrillspigot.PalaDrillSpigot;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class PaladrillCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;
    public PaladrillCommand(JavaPlugin plugin) {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();
        if (plugin == null) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Plugin instance not available!");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(globalPrefix + ChatColor.YELLOW + " Available commands:");
            sender.sendMessage(
                    ChatColor.GREEN + " /paladrill reload " + ChatColor.WHITE + "- Reload plugin configuration");
            sender.sendMessage(
                    ChatColor.GREEN + " /paladrill version " + ChatColor.WHITE + "- Show plugin version");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            return handleReloadCommand(sender, plugin);
        }

        if (args[0].equalsIgnoreCase("version")) {
            return handleVersionCommand(sender, plugin);
        }

        sender.sendMessage(globalPrefix + ChatColor.RED + " Unknown command! Use /paladrill for help.");
        return true;
    }

    private boolean handleVersionCommand(CommandSender sender, PalaDrillSpigot plugin) {
        String version = plugin.getDescription().getVersion();
        sender.sendMessage(globalPrefix + ChatColor.AQUA + " Plugin version: " + ChatColor.WHITE + version);
        return true;
    }

    private boolean handleReloadCommand(CommandSender sender, PalaDrillSpigot plugin) {
        if (!sender.hasPermission("paladrill.reload")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        try {
            // ✅ RELOAD SIMPLE DE LA CONFIG
            plugin.reloadConfig();
            this.plugin.reloadConfig();
            plugin.config = plugin.getConfig();

            sender.sendMessage(
                    globalPrefix + ChatColor.GREEN + " Plugin configuration has been reloaded successfully!");

        } catch (Exception e) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " An error occurred while reloading the configuration!");
            plugin.getLogger().severe("Error reloading configuration: " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }
}