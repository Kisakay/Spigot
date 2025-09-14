package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CraftCommand implements CommandExecutor {
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill"
            + ChatColor.DARK_GREEN + "]";

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {        
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }
        
        Player player = (Player) sender;
        
        // Open crafting table for the player
        player.openWorkbench(null, true);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Crafting table opened!");
        
        return true;
    }
}