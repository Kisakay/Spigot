package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpeedCommand implements CommandExecutor {
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        // Check permission
        if (!player.hasPermission("paladrill.speed")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }
        
        // Show usage if no arguments
        if (args.length == 0) {
            player.sendMessage(globalPrefix + ChatColor.YELLOW + " Usage: /speed <0-10> [player]");
            player.sendMessage(ChatColor.GRAY + " Current walk speed: " + (player.getWalkSpeed() * 10));
            player.sendMessage(ChatColor.GRAY + " Current fly speed: " + (player.getFlySpeed() * 10));
            return true;
        }
        
        // Parse speed value
        float speed;
        try {
            speed = Float.parseFloat(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Invalid speed value! Use a number between 0 and 10.");
            return true;
        }
        
        // Validate speed range
        if (speed < 0 || speed > 10) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Speed must be between 0 and 10!");
            return true;
        }
        
        // Convert to Minecraft speed (0-1 range)
        float walkSpeed = speed / 10.0f;
        float flySpeed = speed / 10.0f;
        
        // Determine target player
        Player target = player;
        if (args.length >= 2) {
            if (!player.hasPermission("paladrill.speed.others")) {
                player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to change others' speed!");
                return true;
            }
            
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + args[1] + "' not found or is not online!");
                return true;
            }
        }
        
        // Set speeds
        target.setWalkSpeed(walkSpeed);
        target.setFlySpeed(flySpeed);
        
        // Send messages
        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Speed set to " + speed + "!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + "'s speed set to " + speed + "!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Your speed has been set to " + speed + " by " + player.getName() + "!");
        }
        
        return true;
    }
}