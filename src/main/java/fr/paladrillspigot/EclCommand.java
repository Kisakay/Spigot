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
import org.bukkit.entity.Player;
import org.bukkit.GameMode;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;


public class EclCommand implements CommandExecutor {
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }

        Player player = (Player) sender;
        player.sendMessage(globalPrefix + ChatColor.RED + " You are now cleared all of you potions");

        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
        player.setGameMode(GameMode.SURVIVAL);
        return true;
    }
}