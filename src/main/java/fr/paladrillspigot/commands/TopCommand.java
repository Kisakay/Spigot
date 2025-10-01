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

public class TopCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public TopCommand() {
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

        // Si aucun argument, téléporte le joueur au sommet
        if (args.length == 0) {
            teleportToTop(player, player);
            return true;
        }

        // Si un argument est fourni, vérifie la permission pour téléporter un autre
        // joueur
        if (args.length == 1) {
            if (!player.hasPermission("paladrill.top.others")) {
                player.sendMessage(globalPrefix + ChatColor.RED
                        + " You don't have permission to teleport other players to the top.");
                return true;
            }

            String targetName = args[0];
            Player targetPlayer = Bukkit.getPlayer(targetName);

            if (targetPlayer == null || !targetPlayer.isOnline()) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + targetName + "' is not online.");
                return true;
            }

            teleportToTop(targetPlayer, player);
            return true;
        }

        // Trop d'arguments
        player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /top [player]");
        return true;
    }

    private void teleportToTop(Player target, Player executor) {
        Location currentLocation = target.getLocation();
        World world = currentLocation.getWorld();

        if (world == null) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " Unable to determine the world.");
            return;
        }

        int x = currentLocation.getBlockX();
        int z = currentLocation.getBlockZ();
        int highestY = findHighestNonAirBlock(world, x, z);

        if (highestY == -1) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " No solid block found above " +
                    (target.equals(executor) ? "you" : target.getName()) + ".");
            return;
        }

        // Créer la nouvelle location (sur le bloc le plus haut + 1)
        Location topLocation = new Location(world, x + 0.5, highestY + 1, z + 0.5);
        topLocation.setYaw(currentLocation.getYaw());
        topLocation.setPitch(currentLocation.getPitch());

        // Téléporter le joueur
        target.teleport(topLocation);

        // Messages appropriés
        if (target.equals(executor)) {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the top! (Y: "
                    + (highestY + 1) + ")");
        } else {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the top by "
                    + executor.getName() + "! (Y: " + (highestY + 1) + ")");
            executor.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName()
                    + " has been teleported to the top! (Y: " + (highestY + 1) + ")");
        }
    }

    private int findHighestNonAirBlock(World world, int x, int z) {
        // Commencer par le point le plus haut du monde et descendre
        int maxHeight = world.getMaxHeight() - 1;

        for (int y = maxHeight; y > 0; y--) {
            Block block = world.getBlockAt(x, y, z);

            // Vérifier si le bloc n'est pas de l'air
            if (block.getType() != Material.AIR) {
                return y; // Retourner la hauteur du bloc solide
            }
        }

        return -1; // Aucun bloc solide trouvé
    }
}