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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class RandomTeleportCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final Random random;
    private final Map<UUID, Long> cooldowns;

    public static String globalPrefix;

    public RandomTeleportCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        this.random = new Random();
        this.cooldowns = new HashMap<>();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
                  sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player", "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;
        UUID playerId = player.getUniqueId();

        // Check if RTP is enabled
        if (!PalaDrillSpigot.getInstance().config.getBoolean("rtp.enabled", true)) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Random teleport is currently disabled!");
            return true;
        }

        // Check cooldown
        int cooldownTime = PalaDrillSpigot.getInstance().config.getInt("rtp.cooldown", 300);
        if (cooldownTime > 0 && cooldowns.containsKey(playerId)) {
            long timeLeft = (cooldowns.get(playerId) + (cooldownTime * 1000L)) - System.currentTimeMillis();
            if (timeLeft > 0) {
                int secondsLeft = (int) (timeLeft / 1000);
                int minutes = secondsLeft / 60;
                int seconds = secondsLeft % 60;

                if (minutes > 0) {
                    player.sendMessage(globalPrefix + ChatColor.RED + " You must wait " + minutes + "m " + seconds
                            + "s before using /rtp again!");
                } else {
                    player.sendMessage(
                            globalPrefix + ChatColor.RED + " You must wait " + seconds + "s before using /rtp again!");
                }
                return true;
            }
        }

        // Get allowed worlds from config
        List<String> allowedWorlds = PalaDrillSpigot.getInstance().config.getStringList("rtp.allowed-worlds");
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
        int maxRadius = PalaDrillSpigot.getInstance().config.getInt("rtp.max-radius", 5000);
        int minRadius = PalaDrillSpigot.getInstance().config.getInt("rtp.min-radius", 100);
        int maxAttempts = PalaDrillSpigot.getInstance().config.getInt("rtp.max-attempts", 10);

        player.sendMessage(globalPrefix + ChatColor.YELLOW + " Searching for a safe location...");

        // Set cooldown
        if (cooldownTime > 0) {
            cooldowns.put(playerId, System.currentTimeMillis());
        }

        // Try to find a safe location
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Location safeLocation = findSafeLocation(player.getWorld(), minRadius, maxRadius, maxAttempts);

            // Return to main thread for teleportation
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (safeLocation != null) {
                    player.teleport(safeLocation);
                    player.sendMessage(
                            globalPrefix + ChatColor.GREEN + " You have been teleported to a random location!");
                    player.sendMessage(globalPrefix + ChatColor.GRAY + " Coordinates: " +
                            (int) safeLocation.getX() + ", " +
                            (int) safeLocation.getY() + ", " +
                            (int) safeLocation.getZ());
                } else {
                    player.sendMessage(
                            globalPrefix + ChatColor.RED + " Could not find a safe location. Try again later.");
                    // Remove cooldown if teleport failed
                    if (cooldownTime > 0) {
                        cooldowns.remove(playerId);
                    }
                }
            });
        });

        return true;
    }

    /**
     * Find a safe location within the specified radius range
     */
    private Location findSafeLocation(World world, int minRadius, int maxRadius, int maxAttempts) {
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            // Generate random X and Z coordinates
            int x = random.nextInt(maxRadius - minRadius + 1) + minRadius;
            int z = random.nextInt(maxRadius - minRadius + 1) + minRadius;

            // Randomly make coordinates negative
            if (random.nextBoolean())
                x = -x;
            if (random.nextBoolean())
                z = -z;

            // Find the highest safe Y coordinate
            Location safeLocation = findSafeYLocation(world, x, z);
            if (safeLocation != null) {
                return safeLocation;
            }
        }

        return null; // No safe location found after max attempts
    }

    /**
     * Find a safe Y coordinate at the given X and Z position
     */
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

    /**
     * Check if a location is safe for player teleportation
     */
    private boolean isSafeLocation(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        // // Check if location is within world border
        // if (!world.getWorldBorder().isInside(location)) {
        //     return false;
        // }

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

    /**
     * Check if a material is safe to stand on
     */
    private boolean isSafeGroundMaterial(Material material) {
        // Safe ground materials
        return material.isSolid() &&
                material != Material.LAVA &&
                material != Material.WATER &&
                material != Material.CACTUS &&
                material != Material.MAGMA_CREAM &&
                !material.name().contains("PRESSURE_PLATE");
    }

    /**
     * Check if a material is safe to have in player's space
     */
    private boolean isSafeClearMaterial(Material material) {
        // Materials that are safe to have in feet/head position
        return material == Material.AIR ||
                material == Material.GRASS ||
                material == Material.PUMPKIN ||
                material.name().contains("FLOWERS") ||
                material.name().contains("SAPLING");
    }

    /**
     * Check if location has dangerous blocks nearby
     */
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

    /**
     * Check if player would be teleported into water
     */
    private boolean isInWater(Location location) {
        Block block = location.getBlock();
        return block.getType() == Material.WATER;
    }

    /**
     * Check if player would be teleported into lava
     */
    private boolean isInLava(Location location) {
        Block block = location.getBlock();
        return block.getType() == Material.LAVA;
    }

    /**
     * Clear all cooldowns (useful for plugin reload)
     */
    public void clearCooldowns() {
        cooldowns.clear();
    }

    /**
     * Remove cooldown for a specific player
     */
    public void removeCooldown(UUID playerId) {
        cooldowns.remove(playerId);
    }

    /**
     * Get remaining cooldown time for a player in seconds
     */
    public int getRemainingCooldown(UUID playerId) {
        if (!cooldowns.containsKey(playerId)) {
            return 0;
        }

        int cooldownTime = PalaDrillSpigot.getInstance().config.getInt("rtp.cooldown", 300);
        long timeLeft = (cooldowns.get(playerId) + (cooldownTime * 1000L)) - System.currentTimeMillis();

        return timeLeft > 0 ? (int) (timeLeft / 1000) : 0;
    }
}