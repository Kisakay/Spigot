package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import fr.paladrillspigot.PalaDrillSpigot;

public class VisionCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public VisionCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
                  sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player", "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /vision <give / clear>");
            return true;
        }

        String arg = args[0];
        Player player = (Player) sender;

        switch (arg) {
            case "give":
                player.addPotionEffect(
                        new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
                player.sendMessage(globalPrefix + ChatColor.RED + " Your night vision effect has been gived!");
                break;
            case "clear":
                player.removePotionEffect(PotionEffectType.NIGHT_VISION);
                player.sendMessage(globalPrefix + ChatColor.RED + " Your night vision effect has been cleared!");
                break;
            default:
                player.sendMessage(ChatColor.DARK_GREEN
                        + "========================\n"
                        + ChatColor.GOLD + "/vision give : Give night vision effect for you\n"
                        + ChatColor.GOLD + "/vision clear : Remove night vision effect for you\n"
                        + ChatColor.GOLD + "Any troubles ? Contact Staff\n"
                        + ChatColor.DARK_GREEN
                        + "========================");
                break;
        }
        return true;
    }
}