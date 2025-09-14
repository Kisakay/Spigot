package fr.paladrillspigot;

import java.util.List;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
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
    public FileConfiguration config;

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);
        this.config = this.getConfig();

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
        getCommand("warp").setExecutor(new WarpCommand(this));
        getCommand("warp").setTabCompleter(new WarpCommand(this));
        getCommand("craft").setExecutor(new CraftCommand());
        getCommand("bottom").setExecutor(new BottomCommand());
    }

    public static PalaDrillSpigot getInstance() {
        return instance;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String worldName = player.getWorld().getName();

        List<String> worlds = this.config.getStringList("keepInventory");

        if (worlds.contains(worldName)) {
            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.getDrops().clear();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (this.config.getBoolean("usebug_boat_on_join.enabled")) {
            int delay = this.config.getInt("usebug_boat_on_join.tick_delay");

            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (player.isOnline() && player.isInsideVehicle()) {
                    player.leaveVehicle();

                    String sanction = this.config.getString("usebug_boat_on_join.sanction");
                    String reason = this.config.getString("usebug_boat_on_join.sanction_message");

                    switch (sanction) {
                        case "kick":
                            player.kickPlayer(reason != null ? reason : "Trying to use bug");
                            break;
                        case "ban":
                            Bukkit.getBanList(BanList.Type.NAME).addBan(player.getName(), reason, null, "Server");
                            player.kickPlayer(reason != null ? reason : "Trying to use bug");
                        default:
                            player.kickPlayer(reason != null ? reason : "Trying to use bug");
                            break;
                    }
                }
            }, delay);
        }
    }
}