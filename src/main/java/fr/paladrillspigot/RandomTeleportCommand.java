package fr.paladrillspigot;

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

import java.util.List;
import java.util.Random;

public class RandomTeleportCommand implements CommandExecutor {
    
    private final JavaPlugin plugin;
    private final Random random;
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    public RandomTeleportCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }
        
        Player player = (Player) sender;
        
        // Get allowed worlds from config
        List<String> allowedWorlds = plugin.getConfig().getStringList("rtp.allowed-worlds");
        if (allowedWorlds.isEmpty()) {
            player.sendMessage(globalPrefix + ChatColor.RED + " No worlds are configured for random teleport!");
            return true;
        }
        
        // Check if player's current world is allowed
        String currentWorldName = player.getWorld().getName();
        if (!allowedWorlds.contains(currentWorldName)) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Random teleport is not allowed in this world!");
            return true;
        }
        
        // Get teleport parameters from config
        int maxRadius = plugin.getConfig().getInt("rtp.max-radius", 5000);
        int minRadius = plugin.getConfig().getInt("rtp.min-radius", 100);
        int maxAttempts = plugin.getConfig().getInt("rtp.max-attempts", 10);
        
        player.sendMessage(globalPrefix + ChatColor.YELLOW + " Searching for a safe location...");
        
        // Try to find a safe location
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Location safeLocation = findSafeLocation(player.getWorld(), minRadius, maxRadius, maxAttempts);
            
            // Return to main thread for teleportation
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (safeLocation != null) {
                    player.teleport(safeLocation);
                    player.sendMessage(globalPrefix + ChatColor.GREEN + " You have been teleported to a random location!");
                    player.sendMessage(globalPrefix + ChatColor.GRAY + " Coordinates: " + 
                                     (int)safeLocation.getX() + ", " + 
                                     (int)safeLocation.getY() + ", " + 
                                     (int)safeLocation.getZ());
                } else {
                    player.sendMessage(globalPrefix + ChatColor.RED + " Could not find a safe location. Try again later.");
                }
            });
        });
        
        return true;
    }
    
    private Location findSafeLocation(World world, int minRadius, int maxRadius, int maxAttempts) {
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            // Generate random X and Z coordinates
            int x = random.nextInt(maxRadius - minRadius + 1) + minRadius;
            int z = random.nextInt(maxRadius - minRadius + 1) + minRadius;
            
            // Randomly make coordinates negative
            if (random.nextBoolean()) x = -x;
            if (random.nextBoolean()) z = -z;
            
            // Find the highest safe Y coordinate
            Location safeLocation = findSafeYLocation(world, x, z);
            if (safeLocation != null) {
                return safeLocation;
            }
        }
        
        return null; // No safe location found after max attempts
    }
    
    private Location findSafeYLocation(World world, int x, int z) {
        // Start from build height and work down
        for (int y = world.getMaxHeight() - 1; y >= 1; y--) {
            Location loc = new Location(world, x + 0.5, y, z + 0.5);
            
            if (isSafeLocation(loc)) {
                return loc;
            }
        }
        
        return null; // No safe Y found
    }
    
    private boolean isSafeLocation(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        
        // Check if location is within world border
        if (!world.getWorldBorder().isInside(location)) {
            return false;
        }
        
        // Get blocks at and around the location
        Block groundBlock = world.getBlockAt(x, y - 1, z);
        Block feetBlock = world.getBlockAt(x, y, z);
        Block headBlock = world.getBlockAt(x, y + 1, z);
        
        // Check if ground block is solid and safe
        if (!isSafeGroundMaterial(groundBlock.getType())) {
            return false;
        }
        
        // Check if feet and head positions are clear (air or safe materials)
        if (!isSafeClearMaterial(feetBlock.getType()) || !isSafeClearMaterial(headBlock.getType())) {
            return false;
        }
        
        // Additional safety checks
        return !isNearDanger(location) && !isInWater(location) && !isInLava(location);
    }
    
    private boolean isSafeGroundMaterial(Material material) {
        // Safe ground materials
        return material.isSolid() && 
               material != Material.LAVA && 
               material != Material.WATER && 
               material != Material.CACTUS &&
               material != Material.MAGMA &&
               !material.name().contains("PRESSURE_PLATE");
    }
    
    private boolean isSafeClearMaterial(Material material) {
        // Materials that are safe to have in feet/head position
        return material == Material.AIR || 
               material == Material.GRASS ||
               material == Material.PUMPKIN ||
               material.name().contains("FLOWERS") ||
               material.name().contains("SAPLING");
    }
    
    private boolean isNearDanger(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        
        // Check 3x3 area around player for dangerous blocks
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    Block block = world.getBlockAt(x + dx, y + dy, z + dz);
                    Material material = block.getType();
                    
                    // Check for dangerous materials nearby
                    if (material == Material.LAVA ||
                        material == Material.CACTUS ||
                        material.name().contains("FIRE")) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    private boolean isInWater(Location location) {
        Block block = location.getBlock();
        return block.getType() == Material.WATER;
    }
    
    private boolean isInLava(Location location) {
        Block block = location.getBlock();
        return block.getType() == Material.LAVA;
    }
}