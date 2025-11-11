package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.PalaDrillSpigot;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class CapeCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public CapeCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        FileConfiguration config = PalaDrillSpigot.getInstance().config;

        if (!(sender instanceof Player)) {
                  sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player", "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /cape <help / clear / cape's URL>");
            return true;
        }

        String arg = args[0];
        Player player = (Player) sender;

        String protocol = config.getBoolean("api.secure") ? "https://" : "http://";
        String domain = config.getString("api.domain");
        int port = config.getInt("api.port");
        String route = config.getString("api.route");
        String key = config.getString("api.key");

        String urlString = protocol + domain + ":" + port + "/" + route;

        switch (arg) {
            case "help":
                player.sendMessage(ChatColor.DARK_GREEN
                        + "========================\n"
                        + ChatColor.GOLD + "/cape help : Show this message\n"
                        + ChatColor.GOLD + "/cape clear : Remove your cape after reconnect\n"
                        + ChatColor.GOLD
                        + "/cape https://url-of-cape-with-optfine-format.gif : Need to be the exact syntax\n"
                        + ChatColor.GOLD + "Any troubles ? Contact Staff\n"
                        + ChatColor.GOLD + "How to make your own cape ? \n"
                        + ChatColor.BLUE + "https://autocape.app/   Use this website to make your own cape \n"
                        + ChatColor.GRAY + "After created your cape, copy the image url link and paste it here\n"
                        + ChatColor.DARK_GREEN + "========================");
                break;

            case "clear":
                // Send initial message
                player.sendMessage(globalPrefix + ChatColor.YELLOW + " Processing your request...");
                
                // Execute HTTP request asynchronously to avoid blocking the main thread
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    try {
                        // Only encode capeURL as it may contain special characters
                        String encodedCapeURL = URLEncoder.encode(arg, StandardCharsets.UTF_8.name());
                        String uuid = player.getUniqueId().toString();
                        
                        String fullUrl = urlString + "?capeURL=" + encodedCapeURL 
                                + "&uuid=" + uuid + "&key=" + key;
                        
                        URL apiUrl = new URL(fullUrl);
                        HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(10000); // 10 seconds
                        conn.setReadTimeout(30000); // 30 seconds
                        
                        int responseCode = conn.getResponseCode();
                        
                        // Read response
                        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                                responseCode >= 200 && responseCode < 300 
                                    ? conn.getInputStream() 
                                    : conn.getErrorStream()))) {
                            StringBuilder response = new StringBuilder();
                            String inputLine;
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            
                            final String finalResponse = response.toString();
                            final int finalResponseCode = responseCode;
                            
                            // Return to main thread to send message to player
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (finalResponseCode >= 200 && finalResponseCode < 300) {
                                    player.sendMessage(globalPrefix + ChatColor.GREEN + " Your custom cape has been reset!");
                                } else {
                                    player.sendMessage(globalPrefix + ChatColor.RED + " Error: Failed to reset cape. Please try again.");
                                    plugin.getLogger().warning("Cape clear API returned error: " + finalResponseCode + " - " + finalResponse);
                                }
                                player.sendMessage(globalPrefix + ChatColor.GRAY 
                                        + " [NOTE] You need to wait for 2 seconds after each new request.");
                            });
                        }
                        conn.disconnect();
                    } catch (Exception e) {
                        plugin.getLogger().severe("Error in cape clear command: " + e.getMessage());
                        e.printStackTrace();
                        
                        // Return to main thread to send error message
                        Bukkit.getScheduler().runTask(plugin, () -> {
                            player.sendMessage(globalPrefix + ChatColor.RED 
                                    + " An error occurred while processing your request. Please try again later.");
                        });
                    }
                });
                break;
                
            default:
                // Send initial message
                player.sendMessage(globalPrefix + ChatColor.YELLOW + " Processing your cape request...");
                
                // Execute HTTP request asynchronously to avoid blocking the main thread
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    try {
                        // Only encode capeURL as it may contain special characters
                        String encodedCapeURL = URLEncoder.encode(arg, StandardCharsets.UTF_8.name());
                        String uuid = player.getUniqueId().toString();
                        
                        String fullUrl = urlString + "?capeURL=" + encodedCapeURL 
                                + "&uuid=" + uuid + "&key=" + key;
                        
                        URL apiUrl = new URL(fullUrl);
                        HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(10000); // 10 seconds
                        conn.setReadTimeout(30000); // 30 seconds
                        
                        int responseCode = conn.getResponseCode();
                        
                        // Read response
                        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                                responseCode >= 200 && responseCode < 300 
                                    ? conn.getInputStream() 
                                    : conn.getErrorStream()))) {
                            StringBuilder response = new StringBuilder();
                            String inputLine;
                            while ((inputLine = in.readLine()) != null) {
                                response.append(inputLine);
                            }
                            
                            final String finalResponse = response.toString();
                            final int finalResponseCode = responseCode;
                            
                            // Return to main thread to send message to player
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (finalResponseCode >= 200 && finalResponseCode < 300) {
                                    player.sendMessage(globalPrefix + ChatColor.GREEN + " Your cape has been updated successfully!");
                                    player.sendMessage(globalPrefix + ChatColor.GRAY + " Reconnect to see your new cape.");
                                } else {
                                    player.sendMessage(globalPrefix + ChatColor.RED + " Error: Failed to update cape. Please check the URL and try again.");
                                    plugin.getLogger().warning("Cape update API returned error: " + finalResponseCode + " - " + finalResponse);
                                }
                                player.sendMessage(globalPrefix + ChatColor.GRAY 
                                        + " [NOTE] You need to wait for 2 seconds after each new request.");
                            });
                        }
                        conn.disconnect();
                    } catch (Exception e) {
                        plugin.getLogger().severe("Error in cape command: " + e.getMessage());
                        e.printStackTrace();
                        
                        // Return to main thread to send error message
                        Bukkit.getScheduler().runTask(plugin, () -> {
                            player.sendMessage(globalPrefix + ChatColor.RED 
                                    + " An error occurred while processing your request. Please check the URL and try again.");
                        });
                    }
                });
                break;
        }
        return true;
    }
}