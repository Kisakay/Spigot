package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class UpCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public UpCommand() {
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

        // Si aucun argument, téléporte le joueur à l'étage du haut
        if (args.length == 0) {
            teleportUp(player, player);
            return true;
        }

        // Si un argument est fourni, vérifie la permission pour téléporter un autre
        // joueur
        if (args.length == 1) {
            if (!player.hasPermission("paladrill.up.others")) {
                player.sendMessage(
                        globalPrefix + ChatColor.RED + " You don't have permission to teleport other players up.");
                return true;
            }

            String targetName = args[0];
            Player targetPlayer = Bukkit.getPlayer(targetName);

            if (targetPlayer == null || !targetPlayer.isOnline()) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + targetName + "' is not online.");
                return true;
            }

            teleportUp(targetPlayer, player);
            return true;
        }

        // Trop d'arguments
        player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /up [player]");
        return true;
    }

    private void teleportUp(Player target, Player executor) {
        Location currentLocation = target.getLocation();
        World world = currentLocation.getWorld();

        if (world == null) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " Unable to determine the world.");
            return;
        }

        int x = currentLocation.getBlockX();
        int y = currentLocation.getBlockY();
        int z = currentLocation.getBlockZ();

        int nextFloorY = findNextFloor(world, x, y, z);

        if (nextFloorY == -1) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " No higher floor found above " +
                    (target.equals(executor) ? "you" : target.getName()) + ".");
            return;
        }

        Location upLocation = new Location(world, x + 0.5, nextFloorY + 1, z + 0.5);
        upLocation.setYaw(currentLocation.getYaw());
        upLocation.setPitch(currentLocation.getPitch());

        target.teleport(upLocation);

        if (target.equals(executor)) {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been moved up to the next floor! (Y: "
                    + (nextFloorY + 1) + ")");
        } else {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been moved up by " + executor.getName()
                    + "! (Y: " + (nextFloorY + 1) + ")");
            executor.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName()
                    + " has been moved up to the next floor! (Y: " + (nextFloorY + 1) + ")");
        }
    }

    private int findNextFloor(World world, int x, int startY, int z) {
        int maxHeight = world.getMaxHeight() - 1;

        // Chercher le bloc solide au-dessus du joueur
        for (int y = startY + 1; y <= maxHeight; y++) {
            Block block = world.getBlockAt(x, y, z);
            if (block.getType() != Material.AIR) {
                return y; // Retourne la hauteur du bloc solide
            }
        }

        return -1; // Aucun bloc solide trouvé
    }
}
