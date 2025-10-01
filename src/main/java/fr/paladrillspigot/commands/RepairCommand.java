package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class RepairCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public RepairCommand() {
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
        if (!player.hasPermission("paladrill.repair")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        // No arguments → repair item in hand
        if (args.length == 0) {
            return repairItemInHand(player);
        } else if (args[0].equalsIgnoreCase("all")) {
            // Repair all items
            if (!player.hasPermission("paladrill.repair.all")) {
                player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to repair all items!");
                return true;
            }
            return repairAllItems(player);
        } else {
            // Repair another player's item
            if (!player.hasPermission("paladrill.repair.others")) {
                player.sendMessage(
                        globalPrefix + ChatColor.RED + " You don't have permission to repair other players' items!");
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(
                        globalPrefix + ChatColor.RED + " Player '" + args[0] + "' not found or is not online!");
                return true;
            }

            return repairItemInHand(target);
        }
    }

    private boolean repairItemInHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand(); // works in 1.12.2

        // Check if item exists
        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You must hold an item to repair it!");
            return true;
        }

        // Check if item is repairable
        if (item.getType().getMaxDurability() <= 0) {
            player.sendMessage(globalPrefix + ChatColor.RED + " This item cannot be repaired!");
            return true;
        }

        // Check if item already fully repaired
        if (item.getDurability() == 0) {
            player.sendMessage(globalPrefix + ChatColor.YELLOW + " This item is already fully repaired!");
            return true;
        }

        // Repair the item
        item.setDurability((short) 0);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Item repaired successfully!");
        return true;
    }

    private boolean repairAllItems(Player player) {
        int repairedCount = 0;

        // Repair inventory items
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType().getMaxDurability() > 0 && item.getDurability() > 0) {
                item.setDurability((short) 0);
                repairedCount++;
            }
        }

        // Repair armor items
        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null && item.getType().getMaxDurability() > 0 && item.getDurability() > 0) {
                item.setDurability((short) 0);
                repairedCount++;
            }
        }

        if (repairedCount == 0) {
            player.sendMessage(globalPrefix + ChatColor.YELLOW + " No items needed repairing!");
        } else {
            player.sendMessage(
                    globalPrefix + ChatColor.GREEN + " Repaired " + repairedCount + " item(s) successfully!");
        }

        return true;
    }
}
