package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import fr.paladrillspigot.PalaDrillSpigot;

public class InvSeeAdvancedCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public InvSeeAdvancedCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player",
                    "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;

        // Check permission
        if (!player.hasPermission("paladrill.invsee")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        // Show usage if no arguments
        if (args.length == 0) {
            showUsage(player);
            return true;
        }

        // Handle different subcommands
        if (args.length >= 2) {
            String subCommand = args[0].toLowerCase();
            String targetName = args[1];

            switch (subCommand) {
                case "inv":
                case "inventory":
                    return openInventory(player, targetName);
                case "ec":
                case "enderchest":
                    return openEnderChest(player, targetName);
                case "armor":
                case "armour":
                    return viewArmor(player, targetName);
                default:
                    showUsage(player);
                    return true;
            }
        } else {
            // Default behavior: open inventory
            return openInventory(player, args[0]);
        }
    }

    private boolean openInventory(Player player, String targetName) {
        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            player.sendMessage(
                    globalPrefix + ChatColor.RED + " Player '" + targetName + "' not found or is not online!");
            return true;
        }

        player.sendMessage(globalPrefix + ChatColor.GREEN + " Opening " + target.getName() + "'s inventory...");
        player.openInventory(target.getInventory());
        return true;
    }

    private boolean openEnderChest(Player player, String targetName) {
        if (!player.hasPermission("paladrill.invsee.enderchest")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to view enderchests!");
            return true;
        }

        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            player.sendMessage(
                    globalPrefix + ChatColor.RED + " Player '" + targetName + "' not found or is not online!");
            return true;
        }

        player.sendMessage(globalPrefix + ChatColor.GREEN + " Opening " + target.getName() + "'s enderchest...");
        player.openInventory(target.getEnderChest());
        return true;
    }

    private boolean viewArmor(Player player, String targetName) {
        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            player.sendMessage(
                    globalPrefix + ChatColor.RED + " Player '" + targetName + "' not found or is not online!");
            return true;
        }

        player.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + "'s armor:");
        player.sendMessage(ChatColor.YELLOW + "Helmet: " + ChatColor.WHITE +
                (target.getInventory().getHelmet() != null ? target.getInventory().getHelmet().getType().name()
                        : "None"));
        player.sendMessage(ChatColor.YELLOW + "Chestplate: " + ChatColor.WHITE +
                (target.getInventory().getChestplate() != null ? target.getInventory().getChestplate().getType().name()
                        : "None"));
        player.sendMessage(ChatColor.YELLOW + "Leggings: " + ChatColor.WHITE +
                (target.getInventory().getLeggings() != null ? target.getInventory().getLeggings().getType().name()
                        : "None"));
        player.sendMessage(ChatColor.YELLOW + "Boots: " + ChatColor.WHITE +
                (target.getInventory().getBoots() != null ? target.getInventory().getBoots().getType().name()
                        : "None"));

        return true;
    }

    private void showUsage(Player player) {
        player.sendMessage(globalPrefix + ChatColor.YELLOW + " InvSee Commands:");
        player.sendMessage(ChatColor.GREEN + "  /invsee <player>" + ChatColor.WHITE + " - Open player's inventory");
        player.sendMessage(ChatColor.GREEN + "  /invsee inv <player>" + ChatColor.WHITE + " - Open player's inventory");
        player.sendMessage(ChatColor.GREEN + "  /invsee ec <player>" + ChatColor.WHITE + " - Open player's enderchest");
        player.sendMessage(ChatColor.GREEN + "  /invsee armor <player>" + ChatColor.WHITE + " - View player's armor");
    }
}