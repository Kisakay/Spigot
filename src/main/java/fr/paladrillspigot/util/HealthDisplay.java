package fr.paladrillspigot.util;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;

public class HealthDisplay {

    private JavaPlugin plugin;
    private Scoreboard scoreboard;
    private Objective objective;

    public HealthDisplay(JavaPlugin plugin) {
        this.plugin = plugin;
        setup();
        startTask();
    }

    private void setup() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        scoreboard = manager.getNewScoreboard();

        objective = scoreboard.registerNewObjective("health", "dummy");
        objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
        objective.setDisplayName(ChatColor.RED + "❤");
    }

    private void startTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                updateHealth();
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void updateHealth() {
        for (Player player : Bukkit.getOnlinePlayers()) {

            if (this.plugin.getConfig().getList("Allowed-Worlds-For-Health-Display")
                    .contains(player.getWorld().getName())) {
                double health = player.getHealth();
                int hearts = (int) Math.ceil(health);

                Score score = objective.getScore(player.getName());
                score.setScore(hearts);

                player.setScoreboard(scoreboard);

            } else {
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            }
        }
    }
}