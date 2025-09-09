package fr.paladrillspigot;

import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.commands.BackpackCommand;
import fr.paladrillspigot.commands.CapeCommand;
import fr.paladrillspigot.commands.DayCommand;
import fr.paladrillspigot.commands.EclCommand;
import fr.paladrillspigot.commands.EnderChestCommand;
import fr.paladrillspigot.commands.FactionCommand;
import fr.paladrillspigot.commands.FeedCommand;
import fr.paladrillspigot.commands.FurnaceCommand;
import fr.paladrillspigot.commands.Gm0Command;
import fr.paladrillspigot.commands.Gm1Command;
import fr.paladrillspigot.commands.Gm2Command;
import fr.paladrillspigot.commands.Gm3Command;
import fr.paladrillspigot.commands.HealCommand;
import fr.paladrillspigot.commands.InvSeeAdvancedCommand;
import fr.paladrillspigot.commands.MinageCommand;
import fr.paladrillspigot.commands.NightCommand;
import fr.paladrillspigot.commands.PaladrillCommand;
import fr.paladrillspigot.commands.RainCommand;
import fr.paladrillspigot.commands.RandomTeleportCommand;
import fr.paladrillspigot.commands.RepairCommand;
import fr.paladrillspigot.commands.RocketCommand;
import fr.paladrillspigot.commands.SpeedCommand;
import fr.paladrillspigot.commands.SunCommand;
import fr.paladrillspigot.commands.TrashCommand;
import fr.paladrillspigot.commands.FlyCommand;
import fr.paladrillspigot.commands.VisionCommand;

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

        // Register commands
        registerCommands();

        getLogger().info("PalaDrill is so cool!");
    }

    @Override
    public void onDisable() {
        // Save backpack data when plugin is disabled
        if (backpackCommand != null) {
            backpackCommand.onDisable();
        }
    }

    private void registerCommands() {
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
        getCommand("heal").setExecutor(new HealCommand());
        getCommand("paladrill").setExecutor(new PaladrillCommand(null, configManager));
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
    }

    /**
     * Get the config manager instance
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }
}
