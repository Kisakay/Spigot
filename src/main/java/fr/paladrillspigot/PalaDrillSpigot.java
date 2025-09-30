package fr.paladrillspigot;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.commands.*;
import fr.paladrillspigot.events.*;

public final class PalaDrillSpigot extends JavaPlugin implements Listener {
    private static PalaDrillSpigot instance;
    private BackpackCommand backpackCommand;
    public FileConfiguration config;

    @Override
    public void onEnable() {
        this.config = this.getConfig();

        instance = this;

        saveDefaultConfig();

        backpackCommand = new BackpackCommand();

        registerCommands();
        registerEvents();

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
        getCommand("cape").setExecutor(new CapeCommand(this));
        getCommand("vision").setExecutor(new VisionCommand(this));
        getCommand("gm0").setExecutor(new Gm0Command(this));
        getCommand("gm1").setExecutor(new Gm1Command(this));
        getCommand("gm2").setExecutor(new Gm2Command(this));
        getCommand("gm3").setExecutor(new Gm3Command(this));
        getCommand("ecls").setExecutor(new EclCommand(this));
        getCommand("minage").setExecutor(new MinageCommand(this));
        getCommand("fac").setExecutor(new FactionCommand(this));
        getCommand("feed").setExecutor(new FeedCommand(this));
        getCommand("furnace").setExecutor(new FurnaceCommand(this));
        getCommand("ec").setExecutor(new EnderChestCommand(this));
        getCommand("backpack").setExecutor(backpackCommand);
        getCommand("rtp").setExecutor(new RandomTeleportCommand(this));
        getCommand("heal").setExecutor(new HealCommand(this));
        getCommand("paladrill").setExecutor(new PaladrillCommand(this));
        getCommand("day").setExecutor(new DayCommand(this));
        getCommand("night").setExecutor(new NightCommand(this));
        getCommand("invsee").setExecutor(new InvSeeAdvancedCommand(this));
        getCommand("fly").setExecutor(new FlyCommand(this));
        getCommand("rocket").setExecutor(new RocketCommand(this));
        getCommand("speed").setExecutor(new SpeedCommand(this));
        getCommand("trash").setExecutor(new TrashCommand(this));
        getCommand("repair").setExecutor(new RepairCommand(this));
        getCommand("rain").setExecutor(new RainCommand(this));
        getCommand("sun").setExecutor(new SunCommand(this));
        getCommand("lobby").setExecutor(new LobbyCommand(this));
        getCommand("top").setExecutor(new TopCommand(this));
        getCommand("warp").setExecutor(new WarpCommand(this));
        getCommand("warp").setTabCompleter(new WarpCommand(this));
        getCommand("craft").setExecutor(new CraftCommand(this));
        getCommand("bottom").setExecutor(new BottomCommand(this));
        getCommand("killhostile").setExecutor(new KillHostile(this));
        getCommand("up").setExecutor(new UpCommand(this));
        getCommand("down").setExecutor(new DownCommand(this));
    }

    private void registerEvents() {
        this.getServer().getPluginManager().registerEvents(new OnExplode(), this);
        this.getServer().getPluginManager().registerEvents(new OnDamage(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerJoin(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerDeath(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerCommand(), this);
    }

    public static PalaDrillSpigot getInstance() {
        return instance;
    }
}