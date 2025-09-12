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

public class TopCommand implements CommandExecutor {

    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill"
            + ChatColor.DARK_GREEN + "]";

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }

        Player player = (Player) sender;

        // Si aucun argument, téléporte le joueur au sommet
        if (args.length == 0) {
            teleportToTop(player, player);
            return true;
        }

        // Si un argument est fourni, vérifie la permission pour téléporter un autre joueur
        if (args.length == 1) {
            if (!player.hasPermission("paladrill.top.others")) {
                player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to teleport other players to the top.");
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
        int highestY = findHighestSafeLocation(world, x, z);

        if (highestY == -1) {
            executor.sendMessage(globalPrefix + ChatColor.RED + " No safe location found above " + 
                (target.equals(executor) ? "you" : target.getName()) + ".");
            return;
        }

        // Créer la nouvelle location
        Location topLocation = new Location(world, x + 0.5, highestY, z + 0.5);
        topLocation.setYaw(currentLocation.getYaw());
        topLocation.setPitch(currentLocation.getPitch());

        // Téléporter le joueur
        target.teleport(topLocation);

        // Messages appropriés
        if (target.equals(executor)) {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the top! (Y: " + highestY + ")");
        } else {
            target.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to the top by " + executor.getName() + "! (Y: " + highestY + ")");
            executor.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + " has been teleported to the top! (Y: " + highestY + ")");
        }
    }

    private int findHighestSafeLocation(World world, int x, int z) {
        // Commencer par le point le plus haut du monde et descendre
        int maxHeight = world.getMaxHeight() - 1;
        
        for (int y = maxHeight; y > 0; y--) {
            Block block = world.getBlockAt(x, y, z);
            Block blockAbove = world.getBlockAt(x, y + 1, z);
            Block blockTwoAbove = world.getBlockAt(x, y + 2, z);

            // Vérifier si c'est un endroit sûr pour se téléporter
            if (isSafeToStand(block, blockAbove, blockTwoAbove)) {
                return y + 1; // +1 pour être au-dessus du bloc solide
            }
        }

        return -1; // Aucun endroit sûr trouvé
    }

    private boolean isSafeToStand(Block groundBlock, Block feetBlock, Block headBlock) {
        // Le bloc du sol doit être solide (pas de l'air, de l'eau, de la lave, etc.)
        if (!groundBlock.getType().isSolid()) {
            return false;
        }

        // Les blocs où le joueur sera (pieds et tête) doivent être passables
        if (!isPassable(feetBlock.getType()) || !isPassable(headBlock.getType())) {
            return false;
        }

        // Vérifier que ce n'est pas des blocs dangereux
        if (isDangerousBlock(groundBlock.getType()) || 
            isDangerousBlock(feetBlock.getType()) || 
            isDangerousBlock(headBlock.getType())) {
            return false;
        }

        return true;
    }

    private boolean isPassable(Material material) {
        // Liste des matériaux à travers lesquels un joueur peut passer
        switch (material) {
            case AIR:
            case GRASS:
            case GRASS_PATH:
            case DEAD_BUSH:
            case SEA_LANTERN:
            case VINE:
            case SNOW:
            case TORCH:
            case REDSTONE_TORCH_OFF:
            case REDSTONE_COMPARATOR_ON:
            case LEVER:
            case STONE_BUTTON:
            case TRIPWIRE_HOOK:
            case TRIPWIRE:
            case FLOWER_POT:
            case COBBLE_WALL:
                return true;
            default:
                // Vérifier si c'est une fleur ou une plante
                String name = material.name();
                return name.contains("FLOWER") || 
                       name.contains("TULIP") || 
                       name.contains("ORCHID") || 
                       name.contains("ALLIUM") || 
                       name.contains("BLUET") || 
                       name.contains("POPPY") || 
                       name.contains("DAISY") || 
                       name.contains("CORNFLOWER") || 
                       name.contains("LILY") || 
                       name.contains("SAPLING");
        }
    }

    private boolean isDangerousBlock(Material material) {
        // Liste des blocs dangereux
        switch (material) {
            case LAVA:
            case FIRE:
            case SOUL_SAND:
            case CACTUS:
            case MAGMA:
            return true;
            default:
                return false;
        }
    }
}