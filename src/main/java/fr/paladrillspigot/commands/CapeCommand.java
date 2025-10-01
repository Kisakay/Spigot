package fr.paladrillspigot.commands;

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
        player.sendMessage(globalPrefix + ChatColor.RED + " You entered the argument: " + arg);

        System.out.println(arg);

        String protocol = config.getBoolean("api.secure") ? "https://" : "http://";
        String domain = config.getString("api.domain");
        int port = config.getInt("api.port");
        String route = config.getString("api.route");
        String key = config.getString("api.key");

        String urlString = protocol + domain + ":" + port + "/" + route;

        URL apiUrl = null;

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
                try {
                    apiUrl = new URL(
                            urlString + "?capeURL=" + arg + "&uuid=" + player.getUniqueId() + "&key=" + key);

                    HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();

                    conn.setRequestMethod("GET");
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }

                    in.close();

                    // System.out.println(response.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                player.sendMessage(globalPrefix + ChatColor.GRAY
                        + " [NOTE] You need to wait for 2 seconds after each new request.");
                player.sendMessage(globalPrefix + ChatColor.RED + " Your custom cape has been reset !");

                break;
            default:
                try {
                    apiUrl = new URL(
                            urlString + "?capeURL=" + arg + "&uuid=" + player.getUniqueId() + "&key=" + key);

                    HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();

                    conn.setRequestMethod("GET");
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }

                    in.close();

                    // System.out.println(response.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                player.sendMessage(globalPrefix + ChatColor.GRAY
                        + " [NOTE] You need to wait for 2 seconds after each new request.");
                break;
        }
        return true;
    }
}