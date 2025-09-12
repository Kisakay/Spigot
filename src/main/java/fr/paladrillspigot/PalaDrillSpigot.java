package fr.paladrillspigot;

import java.util.List;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.commands.*;

public final class PalaDrillSpigot extends JavaPlugin implements Listener {
    private static PalaDrillSpigot instance;
    private BackpackCommand backpackCommand;

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);

        instance = this;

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
        getCommand("top").setExecutor(new TopCommand());
    }

    public static PalaDrillSpigot getInstance() {
        return instance;
    }

    public static FileConfiguration getConfigFile() {
        return getInstance().getConfig();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String worldName = player.getWorld().getName();

        List<String> worlds = this.getConfig().getStringList("keepInventory");

        if (worlds.contains(worldName)) {
            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.getDrops().clear();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Vérifie si le joueur est dans un véhicule avant de le faire sortir
        if (player.isInsideVehicle()) {
            player.leaveVehicle();
            player.kickPlayer("Trying to usebug");
        }
    }
}