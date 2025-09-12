package fr.paladrillspigot;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.commands.*;

public final class PalaDrillSpigot extends JavaPlugin {
    private static PalaDrillSpigot instance;
    private BackpackCommand backpackCommand;

    @Override
    public void onEnable() {
        instance = this;

        // Sauvegarde la config par défaut depuis le JAR
        saveDefaultConfig();

        backpackCommand = new BackpackCommand();

        registerCommands();

        getLogger().info("PalaDrill is so cool!");
    }

    @Override
    public void onDisable() {
        if (backpackCommand != null) {
            backpackCommand.onDisable();
        }
        instance = null;
    }

    private void registerCommands() {
        getCommand("cape").setExecutor(new CapeCommand());
        getCommand("vision").setExecutor(new VisionCommand());
        getCommand("gm0").setExecutor(new Gm0Command());
        getCommand("gm1").setExecutor(new Gm1Command());
        getCommand("gm2").setExecutor(new Gm2Command());
        getCommand("gm3").setExecutor(new Gm3Command());
        getCommand("ecls").setExecutor(new EclCommand());
        getCommand("minage").setExecutor(new MinageCommand());
        getCommand("fac").setExecutor(new FactionCommand());
        getCommand("feed").setExecutor(new FeedCommand());
        getCommand("furnace").setExecutor(new FurnaceCommand());
        getCommand("ec").setExecutor(new EnderChestCommand());
        getCommand("backpack").setExecutor(backpackCommand);
        getCommand("rtp").setExecutor(new RandomTeleportCommand());
        getCommand("heal").setExecutor(new HealCommand());
        getCommand("paladrill").setExecutor(new PaladrillCommand());
        getCommand("day").setExecutor(new DayCommand());
        getCommand("night").setExecutor(new NightCommand());
        getCommand("invsee").setExecutor(new InvSeeAdvancedCommand());
        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("rocket").setExecutor(new RocketCommand());
        getCommand("speed").setExecutor(new SpeedCommand());
        getCommand("trash").setExecutor(new TrashCommand());
        getCommand("repair").setExecutor(new RepairCommand());
        getCommand("rain").setExecutor(new RainCommand());
        getCommand("sun").setExecutor(new SunCommand());
        getCommand("lobby").setExecutor(new LobbyCommand());

    }

    public static PalaDrillSpigot getInstance() {
        return instance;
    }

    public static FileConfiguration getConfigFile() {
        return getInstance().getConfig();
    }
}