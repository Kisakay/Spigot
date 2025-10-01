package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class TrashCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public TrashCommand() {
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
        if (!player.hasPermission("paladrill.trash")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        // Create trash inventory (54 slots = double chest)
        Inventory trashInventory = Bukkit.createInventory(null, 54,
                ChatColor.RED + "Trash Can" + ChatColor.GRAY + " - Items will be deleted!");

        // Open trash inventory
        player.openInventory(trashInventory);
        player.sendMessage(
                globalPrefix + ChatColor.GREEN + " Trash can opened! Items placed here will be permanently deleted.");
        player.sendMessage(ChatColor.YELLOW + " Warning: " + ChatColor.RED + "This action cannot be undone!");

        return true;
    }
}