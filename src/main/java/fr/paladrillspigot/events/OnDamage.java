package fr.paladrillspigot.events;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnDamage implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    public OnDamage() {
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent e) {
        Entity entity = e.getEntity();
        String worldName = entity.getWorld().getName();

        List<String> worlds = this.plugin.config.getStringList("Only-Unallowed-Worlds-For-Explosion");

        if (worlds.contains(worldName)) {

            if (e.getEntity() instanceof Player) {
                if (e.getDamager().getType() == EntityType.CREEPER) {
                    e.setCancelled(this.plugin.getConfig().getBoolean("Cancel-Damage-From-Creeper-Explosions"));
                }

                if (e.getDamager().getType() == EntityType.PRIMED_TNT) {
                    e.setCancelled(this.plugin.getConfig().getBoolean("Cancel-Damage-From-TNT-Explosions"));
                }
            }
        }
    }
}
