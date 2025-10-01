package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.PalaDrillSpigot;

public class LobbyCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public LobbyCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
                  sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player", "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;
        FileConfiguration config = PalaDrillSpigot.getInstance().config;

        double x = config.getDouble("lobby.x");
        double y = config.getDouble("lobby.y");
        double z = config.getDouble("lobby.z");
        float pitch = (float) config.getDouble("lobby.pitch");
        float yaw = (float) config.getDouble("lobby.yaw");
        String worldName = config.getString("lobby.world", "world");

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            player.sendMessage(globalPrefix + ChatColor.RED + " The lobby world '" + worldName + "' does not exist!");
            return true;
        }

        Location lobbyLocation = new Location(world, x, y, z, yaw, pitch);

        player.teleport(lobbyLocation);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the lobby!");

        return true;
    }
}