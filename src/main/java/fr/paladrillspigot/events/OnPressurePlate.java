package fr.paladrillspigot.events;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnPressurePlate implements Listener {

    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        List<String> allowedWorlds = plugin.config.getStringList("gold_plate_boost.allowed-worlds");
        Player player = e.getPlayer();

        // Check if player's current world is allowed
        String currentWorldName = player.getWorld().getName();
        if (!allowedWorlds.contains(currentWorldName)) {
            return;
        }

        // IMPORTANT : évite spam inutile
        if (e.getFrom().getBlockX() == e.getTo().getBlockX()
                && e.getFrom().getBlockY() == e.getTo().getBlockY()
                && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) {
            return;
        }

        Material blockType = player.getLocation().getBlock().getType();

        if (blockType != Material.GOLD_PLATE)
            return;

        // ===== BOOST =====
        Vector direction = player.getLocation().getDirection().normalize();

        double boostForward = 1.8;
        double boostUp = 1.1;

        Vector velocity = direction.multiply(boostForward);
        velocity.setY(boostUp);

        player.setVelocity(velocity);

        // ===== EFFETS =====
        player.getWorld().playSound(player.getLocation(), Sound.PISTON_EXTEND, 1.0f, 1.0f);
        player.getWorld().playEffect(player.getLocation(), Effect.SMOKE, 1);
    }
}