package fr.paladrillspigot;

import org.bukkit.plugin.java.JavaPlugin;

public final class PalaDrillSpigot extends JavaPlugin {
    @Override
    public void onEnable() {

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
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
