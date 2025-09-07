package fr.paladrillspigot;

import org.bukkit.plugin.java.JavaPlugin;

public final class PalaDrillSpigot extends JavaPlugin {
    private BackpackCommand backpackCommand;
    private RandomTeleportCommand rtpCommand;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        configManager.initializeConfig();

        backpackCommand = new BackpackCommand(this);
        rtpCommand = new RandomTeleportCommand(this);

        // Register your commands one by one and provide an instance of the class
        getCommand("cape").setExecutor(new CapeCommand());
        getCommand("vision").setExecutor(new VisionCommand());
        getCommand("gm0").setExecutor(new Gm0Command());
        getCommand("gm1").setExecutor(new Gm1Command());
        getCommand("gm2").setExecutor(new Gm2Command());
        getCommand("gm3").setExecutor(new Gm3Command());
        getCommand("ecls").setExecutor(new EclCommand());
        getCommand("minage").setExecutor(new MinageCommand());
        getCommand("faction").setExecutor(new FactionCommand());
        getCommand("feed").setExecutor(new FeedCommand());
        getCommand("furnace").setExecutor(new FurnaceCommand());
        getCommand("ec").setExecutor(new EnderChestCommand());
        getCommand("backpack").setExecutor(backpackCommand);
        getCommand("rtp").setExecutor(rtpCommand);
        
        getLogger().info("PalaDrill is so cool!");
    }

    @Override
    public void onDisable() {
        // Save backpack data when plugin is disabled
        if (backpackCommand != null) {
            backpackCommand.onDisable();
        }
    }
}
