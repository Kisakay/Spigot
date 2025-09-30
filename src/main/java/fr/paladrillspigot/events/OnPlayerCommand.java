package fr.paladrillspigot.events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import fr.paladrillspigot.PalaDrillSpigot;
import net.md_5.bungee.api.ChatColor;

public class OnPlayerCommand implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    public OnPlayerCommand() {
    }

    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage().toLowerCase();

        if (message.contains("@e") && this.plugin.config.getBoolean("anti_@e", true)) {
            event.setCancelled(true);
            event
                    .getPlayer()
                    .sendMessage(ChatColor.RED + this.plugin.config.getString("anti_@e_msg",
                            "⚠️ This command is too dangerous! Using @e is forbidden on the server. You can be banned or kicked."));
        }
    }
}
