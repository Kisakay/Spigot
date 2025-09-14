package fr.paladrillspigot.events;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnPlayerDeath implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    public OnPlayerDeath() {
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        Player player = e.getEntity();
        String worldName = player.getWorld().getName();

        List<String> worlds = this.plugin.config.getStringList("keepInventory");

        if (worlds.contains(worldName)) {
            e.setKeepInventory(true);
            e.setKeepLevel(true);
            e.getDrops().clear();
        }
    }
}
