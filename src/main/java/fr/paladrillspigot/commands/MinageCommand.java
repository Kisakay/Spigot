package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class MinageCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public MinageCommand() {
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
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /minage <1 / 2>");
            return true;
        }
        int myInt;
        try {
            myInt = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Please enter a valid integer number!");
            return true;
        }

        Player player = (Player) sender;
        String worldName = player.getWorld().getName();

        if (!worldName.equals("lobby")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You can't go anywhere if you are not on the lobby!");
            return true;
        }
        switch (myInt) {
            case 1:
                player.sendMessage(globalPrefix + ChatColor.RED + " Your are been tp to faction 1 !");
                player.performCommand("tpj 20");
                break;
            case 2:
                player.sendMessage(globalPrefix + ChatColor.RED + " Your are been tp to faction 2 !");
                player.performCommand("tpj 21");
                break;
            default:
                player.sendMessage(globalPrefix + ChatColor.RED + " available faction : <1 / 2> !");
                break;
        }
        return true;
    }
}