package fr.paladrillspigot;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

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
     * Reload configuration from file
     */
    public void reloadConfig() {
        plugin.reloadConfig();
        plugin.getLogger().info("Configuration reloaded!");
    }
}