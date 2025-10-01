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

public class BottomCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public BottomCommand() {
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

        // Si aucun argument, téléporte le joueur au fond
        if (args.length == 0) {
            teleportToBottom(player, player);
            return true;
        }

        // Si un argument est fourni, vérifie la permission pour téléporter un autre
        // joueur
        if (args.length == 1) {
            if (!player.hasPermission("paladrill.bottom.others")) {
                player.sendMessage(globalPrefix + ChatColor.RED
                        + " You don't have permission to teleport other players to the bottom.");
                return true;
            }

            String targetName = args[0];
            Player targetPlayer = Bukkit.getPlayer(targetName);

            if (targetPlayer == null || !targetPlayer.isOnline()) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + targetName + "' is not online.");
                return true;
            }

            teleportToBottom(targetPlayer, player);
            return true;
        }

        // Trop d'arguments
        player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /bottom [player]");
        return true;
    }

    private void teleportToBottom(Player target, Player executor) {
        Location currentLocation = target.getLocation();
        World world = currentLocation.getWorld();

        if (world == null) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " Unable to determine the world.");
            return;
        }

        int x = currentLocation.getBlockX();
        int z = currentLocation.getBlockZ();
        int lowestY = findLowestNonAirBlock(world, x, z);

        if (lowestY == -1) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " No solid block found below " +
                    (target.equals(executor) ? "you" : target.getName()) + ".");
            return;
        }

        // Créer la nouvelle location (sur le bloc le plus bas + 1)
        Location bottomLocation = new Location(world, x + 0.5, lowestY + 1, z + 0.5);
        bottomLocation.setYaw(currentLocation.getYaw());
        bottomLocation.setPitch(currentLocation.getPitch());

        // Téléporter le joueur
        target.teleport(bottomLocation);

        // Messages appropriés
        if (target.equals(executor)) {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the bottom! (Y: "
                    + (lowestY + 1) + ")");
        } else {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the bottom by "
                    + executor.getName() + "! (Y: " + (lowestY + 1) + ")");
            executor.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName()
                    + " has been teleported to the bottom! (Y: " + (lowestY + 1) + ")");
        }
    }

    private int findLowestNonAirBlock(World world, int x, int z) {
        // Commencer par le point le plus bas du monde et monter
        int maxHeight = world.getMaxHeight() - 1;

        for (int y = 0; y < maxHeight; y++) {
            Block block = world.getBlockAt(x, y, z);

            // Vérifier si le bloc n'est pas de l'air
            if (block.getType() != Material.AIR) {
                return y; // Retourner la hauteur du bloc solide le plus bas
            }
        }

        return -1; // Aucun bloc solide trouvé
    }
}