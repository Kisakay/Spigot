package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class KillHostile implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public KillHostile() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player",
                    "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("paladrill.killhostile")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        World world = player.getWorld();

        // Kill all hostile mobs in the player's world
        for (LivingEntity entity : world.getLivingEntities()) {
            if (entity instanceof Monster) { // Tous les mobs hostiles
                entity.remove();
            }
        }

        player.sendMessage(globalPrefix + ChatColor.GREEN + " All hostile mobs in this world have been removed!");
        return true;
    }
}
