package fr.paladrillspigot.events;

import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import fr.paladrillspigot.PalaDrillSpigot;

public class OnPlayerChat implements Listener {
    private final PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

    private Map<String, MessageData> playerMessageData = new java.util.HashMap<>();

    private static class MessageData {
        String lastMessage;
        long lastTimestamp;

        MessageData(String lastMessage, long lastTimestamp) {
            this.lastMessage = lastMessage;
            this.lastTimestamp = lastTimestamp;
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {

        if (!this.plugin.config.getBoolean("antispam.enabled", false)) {
            return;
        }

        Player player = event.getPlayer();
        String playerId = player.getUniqueId().toString();
        String message = event.getMessage().trim();
        long currentTime = System.currentTimeMillis();

        int minInterval = this.plugin.config.getInt("antispam.interval", 1200);
        double similarityThreshold = this.plugin.config.getDouble("antispam.similarity_threshold", 0.85);

        MessageData lastData = playerMessageData.get(playerId);

        if (lastData != null) {
            if (currentTime - lastData.lastTimestamp < minInterval) {
                event.setCancelled(true);
                player.sendMessage(this.plugin.config.getString("antispam.message_warning",
                        "§cYou are sending messages too quickly. Please wait a moment."));
                return;
            }

            double similarity = stringSimilarity(lastData.lastMessage, message);
            if (similarity >= similarityThreshold) {
                event.setCancelled(true);
                player.sendMessage(this.plugin.config.getString("antispam.duplicate_warning",
                        "§cPlease avoid sending the same or very similar messages."));
                return;
            }
        }

        playerMessageData.put(playerId, new MessageData(message, currentTime));
    }

    private double stringSimilarity(String a, String b) {
        a = a.toLowerCase();
        b = b.toLowerCase();
        int distance = levenshteinDistance(a, b);
        int maxLength = Math.max(a.length(), b.length());
        if (maxLength == 0)
            return 1.0;
        return 1.0 - ((double) distance / maxLength);
    }

    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++)
            dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++)
            dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost);
            }
        }

        return dp[a.length()][b.length()];
    }
}
