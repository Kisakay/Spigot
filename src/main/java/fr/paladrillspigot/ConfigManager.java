package fr.paladrillspigot;

import org.bukkit.plugin.java.JavaPlugin;
import java.util.Arrays;
import java.util.List;

public class ConfigManager {
    
    private final JavaPlugin plugin;
    
    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }
    
    public void initializeConfig() {
        // Create config file if it doesn't exist
        plugin.saveDefaultConfig();
        
        // Set default values for RTP settings
        if (!plugin.getConfig().contains("rtp")) {
            setupDefaultRTPConfig();
            plugin.saveConfig();
            plugin.getLogger().info("Default RTP configuration has been created!");
        }
        
        // Reload config to ensure all values are loaded
        plugin.reloadConfig();
    }
    
    private void setupDefaultRTPConfig() {
        // RTP Configuration Section
        plugin.getConfig().set("rtp.enabled", true);
        
        // Allowed worlds for random teleport
        plugin.getConfig().set("rtp.allowed-worlds", Arrays.asList(
            "world",
            "world_nether", 
            "world_the_end"
        ));
        
        // Teleport radius settings
        plugin.getConfig().set("rtp.max-radius", 5000);
        plugin.getConfig().set("rtp.min-radius", 100);
        
        // Maximum attempts to find safe location
        plugin.getConfig().set("rtp.max-attempts", 10);
        
        // Cooldown in seconds (0 to disable)
        plugin.getConfig().set("rtp.cooldown", 300); // 5 minutes
    }
    
    /**
     * Check if RTP is enabled in config
     */
    public boolean isRTPEnabled() {
        return plugin.getConfig().getBoolean("rtp.enabled", true);
    }
    
    /**
     * Get RTP cooldown in seconds
     */
    public int getRTPCooldown() {
        return plugin.getConfig().getInt("rtp.cooldown", 300);
    }
    
    /**
     * Get maximum radius for RTP
     */
    public int getMaxRadius() {
        return plugin.getConfig().getInt("rtp.max-radius", 5000);
    }
    
    /**
     * Get minimum radius for RTP
     */
    public int getMinRadius() {
        return plugin.getConfig().getInt("rtp.min-radius", 100);
    }
    
    /**
     * Get maximum attempts to find safe location
     */
    public int getMaxAttempts() {
        return plugin.getConfig().getInt("rtp.max-attempts", 10);
    }
    
    /**
     * Get list of allowed worlds for RTP
     */
    public List<String> getAllowedWorlds() {
        return plugin.getConfig().getStringList("rtp.allowed-worlds");
    }
    
    /**
     * Reload configuration from file
     */
    public void reloadConfig() {
        // Reload the configuration from disk
        plugin.reloadConfig();
        
        // Validate configuration after reload
        validateConfig();
        
        plugin.getLogger().info("Configuration reloaded successfully!");
    }
    
    /**
     * Validate configuration values after reload
     */
    private void validateConfig() {
        // Check if essential config sections exist, if not recreate them
        if (!plugin.getConfig().contains("rtp")) {
            plugin.getLogger().warning("RTP configuration section missing, recreating with defaults...");
            setupDefaultRTPConfig();
            plugin.saveConfig();
        }
        
        // Validate numeric values
        if (getMaxRadius() < getMinRadius()) {
            plugin.getLogger().warning("Max radius is smaller than min radius! Check your configuration.");
        }
        
        if (getMaxAttempts() <= 0) {
            plugin.getLogger().warning("Max attempts must be greater than 0! Using default value.");
        }
    }
    
    /**
     * Save current configuration to file
     */
    public void saveConfig() {
        plugin.saveConfig();
        plugin.getLogger().info("Configuration saved!");
    }
}