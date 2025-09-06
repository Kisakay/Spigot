package fr.paladrillspigot;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.bukkit.ChatColor;

public class CapeCommand implements CommandExecutor {
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill"
            + ChatColor.DARK_GREEN + "]";

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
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
                        + ChatColor.BLUE + "https://autocape.app/   Use this website to make your own cape"
                        + ChatColor.GRAY + "After created your cape, copy the image url link and paste it here"
                        + ChatColor.DARK_GREEN + "========================");
                break;

            case "clear":
                try {
                    URL url = new URL("http://play.paladrill.ovh:50995/mon-api?capeURL=" + arg + "&nickname="
                            + player.getName() + "&key=zqsdsslbitches");

                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();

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
                    URL url = new URL("http://play.paladrill.ovh:50995/mon-api?capeURL=" + arg + "&nickname="
                            + player.getUniqueId() + "&key=zqsdsslbitches");

                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();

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