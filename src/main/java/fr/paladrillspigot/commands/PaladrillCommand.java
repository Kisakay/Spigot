package fr.paladrillspigot.commands;

import fr.paladrillspigot.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class PaladrillCommand implements CommandExecutor {
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    
    public PaladrillCommand(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if no arguments provided
        if (args.length == 0) {
            sender.sendMessage(globalPrefix + ChatColor.YELLOW + " Available commands:");
            sender.sendMessage(ChatColor.GREEN + "  /paladrill reload " + ChatColor.WHITE + "- Reload plugin configuration");
            return true;
        }
        
        // Handle reload subcommand
        if (args[0].equalsIgnoreCase("reload")) {
            return handleReloadCommand(sender);
        }
        
        // Unknown subcommand
        sender.sendMessage(globalPrefix + ChatColor.RED + " Unknown command! Use /paladrill for help.");
        return true;
    }
    
    private boolean handleReloadCommand(CommandSender sender) {
        // Check if sender has permission
        if (!sender.hasPermission("paladrill.reload")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }
        
        try {
            // Check if configManager is not null
            if (configManager == null) {
                sender.sendMessage(globalPrefix + ChatColor.RED + " Configuration manager is not initialized!");
                plugin.getLogger().severe("ConfigManager is null in PaladrillCommand!");
                return true;
            }
            
            // Reload the configuration using ConfigManager
            configManager.reloadConfig();
            
            // Send success message
            sender.sendMessage(globalPrefix + ChatColor.GREEN + " Plugin configuration has been reloaded successfully!");
        } catch (Exception e) {
            // Handle any errors during reload
            sender.sendMessage(globalPrefix + ChatColor.RED + " An error occurred while reloading the configuration!");
            plugin.getLogger().severe("Error reloading configuration: " + e.getMessage());
            e.printStackTrace();
        }
        
        return true;
    }
}