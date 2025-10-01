package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import fr.paladrillspigot.PalaDrillSpigot;

public class RocketCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public RocketCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check permission
        if (!sender.hasPermission("paladrill.rocket")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        Player target;

        // Determine target player
        if (args.length == 0) {
            // Rocket self (only if sender is player)
            if (!(sender instanceof Player)) {
                sender.sendMessage(globalPrefix + ChatColor.RED + " You must specify a player name from console!");
                return true;
            }
            target = (Player) sender;
        } else {
            // Rocket another player
            if (!sender.hasPermission("paladrill.rocket.others")) {
                sender.sendMessage(
                        globalPrefix + ChatColor.RED + " You don't have permission to rocket other players!");
                return true;
            }

            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(
                        globalPrefix + ChatColor.RED + " Player '" + args[0] + "' not found or is not online!");
                return true;
            }
        }

        // Launch the player
        Vector velocity = new Vector(0, 2.5, 0); // Adjust height as needed
        target.setVelocity(velocity);

        // Play sound effect
        try {
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_FIREWORK_LAUNCH, 1.0f, 1.0f);
        } catch (Exception e) {
            // Fallback for older versions
            try {
                target.getWorld().playSound(target.getLocation(), Sound.valueOf("FIREWORK_LAUNCH"), 1.0f, 1.0f);
            } catch (Exception ex) {
                // No sound if neither work
            }
        }

        // Send messages
        if (sender instanceof Player && target.equals(sender)) {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Whoosh! You've been rocketed into the sky!");
        } else {
            sender.sendMessage(
                    globalPrefix + ChatColor.GREEN + " " + target.getName() + " has been rocketed into the sky!");
            target.sendMessage(globalPrefix + ChatColor.YELLOW + " You've been rocketed by " + sender.getName() + "!");
        }

        return true;
    }
}