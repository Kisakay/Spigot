package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class FlyCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public FlyCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            // Console usage: must specify a player
            if (args.length == 0) {
                sender.sendMessage(globalPrefix + ChatColor.RED + " You must specify a player name from console!");
                return true;
            }

            return handleFlyForOthers(sender, args[0]);
        }

        Player player = (Player) sender;

        // Check permission
        if (!player.hasPermission("paladrill.fly")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        // Handle different arguments
        if (args.length == 0) {
            // Toggle fly for self
            return toggleFly(player, player);
        } else {
            // Toggle fly for another player
            if (!player.hasPermission("paladrill.fly.others")) {
                player.sendMessage(
                        globalPrefix + ChatColor.RED + " You don't have permission to toggle fly for other players!");
                return true;
            }

            return handleFlyForOthers(player, args[0]);
        }
    }

    private boolean handleFlyForOthers(CommandSender sender, String targetName) {
        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            sender.sendMessage(
                    globalPrefix + ChatColor.RED + " Player '" + targetName + "' not found or is not online!");
            return true;
        }

        return toggleFly(sender, target);
    }

    private boolean toggleFly(CommandSender sender, Player target) {
        // Check if player is in creative or spectator mode (already can fly)
        if (target.getGameMode() == GameMode.CREATIVE || target.getGameMode() == GameMode.SPECTATOR) {
            sender.sendMessage(
                    globalPrefix + ChatColor.YELLOW + " " + target.getName() + " is already in a flying game mode!");
            return true;
        }

        // Toggle fly ability
        boolean newFlyState = !target.getAllowFlight();
        target.setAllowFlight(newFlyState);

        // If disabling flight and player is flying, make them fall safely
        if (!newFlyState && target.isFlying()) {
            target.setFlying(false);
        }

        // Send messages
        if (sender instanceof Player && target.equals(sender)) {
            // Player toggling their own fly
            if (newFlyState) {
                target.sendMessage(globalPrefix + ChatColor.GREEN + " Flight enabled! Use space to fly.");
            } else {
                target.sendMessage(globalPrefix + ChatColor.RED + " Flight disabled!");
            }
        } else {
            // Someone else toggling fly
            if (newFlyState) {
                sender.sendMessage(globalPrefix + ChatColor.GREEN + " Flight enabled for " + target.getName() + "!");
                target.sendMessage(
                        globalPrefix + ChatColor.GREEN + " Flight has been enabled by " + sender.getName() + "!");
            } else {
                sender.sendMessage(globalPrefix + ChatColor.RED + " Flight disabled for " + target.getName() + "!");
                target.sendMessage(
                        globalPrefix + ChatColor.RED + " Flight has been disabled by " + sender.getName() + "!");
            }
        }

        return true;
    }
}