package fr.paladrillspigot.events;

import java.util.List;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnExplode implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    public OnExplode() {
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent e) {
        Entity ent = e.getEntity();
        String worldName = ent.getWorld().getName();

        EntityType entt = e.getEntity().getType();
        List<String> worlds = this.plugin.config.getStringList("Only-Unallowed-Worlds-For-Explosion");

        if (worlds.contains(worldName)) {

            if (entt == EntityType.CREEPER) {
                if (this.plugin.getConfig().getBoolean("Creeper-Keep-Effect")) {
                    ent.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, e.getEntity().getLocation(), 0);
                    e.setCancelled(this.plugin.getConfig().getBoolean("Creeper-Cancel-Explosions"));
                } else {
                    e.setCancelled(this.plugin.getConfig().getBoolean("Creeper-Cancel-Explosions"));
                }

                if (this.plugin.getConfig().getBoolean("Creeper-Keep-Sound")) {
                    e.getEntity().getWorld().playSound(ent.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
                }
            }

            if (entt == EntityType.PRIMED_TNT) {
                if (this.plugin.getConfig().getBoolean("TNT-Keep-Effect")) {
                    ent.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, e.getEntity().getLocation(), 0);
                    e.setCancelled(this.plugin.getConfig().getBoolean("TNT-Cancel-Explosions"));
                } else {
                    e.setCancelled(this.plugin.getConfig().getBoolean("TNT-Cancel-Explosions"));
                }

                if (this.plugin.getConfig().getBoolean("TNT-Keep-Sound")) {
                    e.getEntity().getWorld().playSound(ent.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
                }
            }
        }
    }
}
