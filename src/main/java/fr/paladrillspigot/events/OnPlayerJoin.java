package fr.paladrillspigot.events;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnPlayerJoin implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    public OnPlayerJoin() {
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();

        if (this.plugin.config.getBoolean("usebug_boat_on_join.enabled")) {
            int delay = this.plugin.config.getInt("usebug_boat_on_join.tick_delay");

            Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                if (player.isOnline() && player.isInsideVehicle()) {
                    player.leaveVehicle();

                    String sanction = this.plugin.config.getString("usebug_boat_on_join.sanction");
                    String reason = this.plugin.config.getString("usebug_boat_on_join.sanction_message");

                    switch (sanction) {
                        case "kick":
                            player.kickPlayer(reason != null ? reason : "Trying to use bug");
                            break;
                        case "ban":
                            Bukkit.getBanList(BanList.Type.NAME).addBan(player.getName(), reason, null, "Server");
                            player.kickPlayer(reason != null ? reason : "Trying to use bug");
                            break;
                        case "nothing":
                            break;
                        case "freeze":
                            player.setFlySpeed(0);
                            player.setWalkSpeed(0);
                            break;
                    }
                }
            }, delay);
        }
    }
}
