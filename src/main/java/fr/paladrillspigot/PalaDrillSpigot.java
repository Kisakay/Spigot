package fr.paladrillspigot;

import java.io.File;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.commands.*;
import fr.paladrillspigot.events.*;
import fr.paladrillspigot.util.*;

public final class PalaDrillSpigot extends JavaPlugin implements Listener {
    private static PalaDrillSpigot instance;
    private BackpackCommand backpackCommand;
    public FileConfiguration config;

    private CapeManager capeManager;
    private CapeWebServer webServer;
    private File capesFolder;

    private double groundHorizMultiplier;
    private double groundVertMultiplier;
    private double airHorizMultiplier;
    private double airVertMultiplier;
    private boolean kbEnabled;
    private double sprintMultiplierHoriz;
    private double sprintMultiplierVert;
    private double sprintYawFactor;

    @Override
    public void onEnable() {
        this.config = this.getConfig();

        instance = this;

        saveDefaultConfig();

        backpackCommand = new BackpackCommand();

        registerCommands();
        registerEvents();

        capesFolder = new File(getDataFolder(), "capes");
        if (!capesFolder.exists()) {
            capesFolder.mkdirs();
        }

        File defaultCape = new File(capesFolder, "default.png");
        if (!defaultCape.exists()) {
            saveResource("capes/default.png", false);

            File saved = new File(getDataFolder(), "capes/default.png");
            if (!saved.exists()) {
                getLogger().warning("Impossible to copy-past the cape into the Plugins folder");
            }
        }

        capeManager = new CapeManager(this);

        int port = getConfig().getInt("web-server.port", 8080);
        String apiKey = getConfig().getString("web-server.api-key", "zqsdsslbitches");
        boolean enableWebServer = getConfig().getBoolean("web-server.enabled", true);

        if (enableWebServer) {
            webServer = new CapeWebServer(this, port, apiKey);
            webServer.start();
        }

        this.kbEnabled = this.getConfig().getBoolean("enabled");
        this.groundHorizMultiplier = this.getConfig().getDouble("ground_horizontal_multiplier");
        this.groundVertMultiplier = this.getConfig().getDouble("ground_vertical_multiplier");
        this.airHorizMultiplier = this.getConfig().getDouble("air_horizontal_multiplier");
        this.airVertMultiplier = this.getConfig().getDouble("air_vertical_multiplier");
        this.sprintMultiplierHoriz = this.getConfig().getDouble("sprint_multiplier_horizontal");
        this.sprintMultiplierVert = this.getConfig().getDouble("sprint_multiplier_vertical");
        this.sprintYawFactor = this.getConfig().getDouble("sprint_yaw_factor");

        getLogger().info("This plugin is so cool!");

        new HealthDisplay(this);
    }

    @Override
    public void onDisable() {
        if (webServer != null) {
            webServer.stop();
        }
        getLogger().info("CapeWebServer stopped");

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
        getCommand("paladrill").setExecutor(new PaladrillCommand(this));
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
        getCommand("top").setExecutor(new TopCommand());
        getCommand("warp").setExecutor(new WarpCommand());
        getCommand("warp").setTabCompleter(new WarpCommand());
        getCommand("craft").setExecutor(new CraftCommand());
        getCommand("bottom").setExecutor(new BottomCommand());
        getCommand("killhostile").setExecutor(new KillHostile());
        getCommand("up").setExecutor(new UpCommand());
        getCommand("down").setExecutor(new DownCommand());
        getCommand("knockback").setExecutor(new KnockbackCommand());
    }

    public void reloadKbConfig() {
        this.reloadConfig();

        this.kbEnabled = this.getConfig().getBoolean("kb_enabled");
        this.groundHorizMultiplier = this.getConfig().getDouble("ground_horizontal_multiplier");
        this.groundVertMultiplier = this.getConfig().getDouble("ground_vertical_multiplier");
        this.airHorizMultiplier = this.getConfig().getDouble("air_horizontal_multiplier");
        this.airVertMultiplier = this.getConfig().getDouble("air_vertical_multiplier");
        this.sprintMultiplierHoriz = this.getConfig().getDouble("sprint_multiplier_horizontal");
        this.sprintMultiplierVert = this.getConfig().getDouble("sprint_multiplier_vertical");
        this.sprintYawFactor = this.getConfig().getDouble("sprint_yaw_factor");
    }

    private void registerEvents() {
        this.getServer().getPluginManager().registerEvents(new OnExplode(), this);
        this.getServer().getPluginManager().registerEvents(new OnDamage(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerJoin(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerDeath(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerCommand(), this);
        this.getServer().getPluginManager().registerEvents(new OnPlayerChat(), this);
        this.getServer().getPluginManager().registerEvents(new OnPressurePlate(), this);
        this.getServer().getPluginManager().registerEvents(new OnDamageKb(this), this);
    }

    public static PalaDrillSpigot getInstance() {
        return instance;
    }

    public CapeManager getCapeManager() {
        return capeManager;
    }

    public File getCapesFolder() {
        return capesFolder;
    }

    public double getGroundHorizMultiplier() {
        return this.groundHorizMultiplier;
    }

    public void setGroundHorizMultiplier(double groundHorizMultiplier) {
        this.groundHorizMultiplier = groundHorizMultiplier;
    }

    public void setKbEnabled(boolean enabled) {
        this.kbEnabled = enabled;
    }

    public boolean isKbEnabled() {
        return this.kbEnabled;
    }

    public double getGroundVertMultiplier() {
        return this.groundVertMultiplier;
    }

    public void setGroundVertMultiplier(double groundVertMultiplier) {
        this.groundVertMultiplier = groundVertMultiplier;
    }

    public double getSprintMultiplierHoriz() {
        return this.sprintMultiplierHoriz;
    }

    public void setSprintMultiplierHoriz(double sprintMultiplierHoriz) {
        this.sprintMultiplierHoriz = sprintMultiplierHoriz;
    }

    public double getSprintMultiplierVert() {
        return this.sprintMultiplierVert;
    }

    public void setSprintMultiplierVert(double sprintMultiplierVert) {
        this.sprintMultiplierVert = sprintMultiplierVert;
    }

    public double getAirHorizMultiplier() {
        return this.airHorizMultiplier;
    }

    public void setAirHorizMultiplier(double airHorizMultiplier) {
        this.airHorizMultiplier = airHorizMultiplier;
    }

    public double getAirVertMultiplier() {
        return this.airVertMultiplier;
    }

    public void setAirVertMultiplier(double airVertMultiplier) {
        this.airVertMultiplier = airVertMultiplier;
    }

    public double getSprintYawFactor() {
        return this.sprintYawFactor;
    }

    public void setSprintYawFactor(double sprintYawFactor) {
        this.sprintYawFactor = sprintYawFactor;
    }
}