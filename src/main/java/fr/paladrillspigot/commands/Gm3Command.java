package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.GameMode;

public class Gm3Command implements CommandExecutor {
    public static String globalPrefix;

    public Gm3Command(JavaPlugin plugin) {
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }
        Player player = (Player) sender;
        player.sendMessage(globalPrefix + ChatColor.RED + " You are now in SPECTATOR's Gamemode");

        player.setGameMode(GameMode.SPECTATOR);
        return true;
    }
}