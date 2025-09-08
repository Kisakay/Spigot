package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class TrashCommand implements CommandExecutor {
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        // Check permission
        if (!player.hasPermission("paladrill.trash")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }
        
        // Create trash inventory (54 slots = double chest)
        Inventory trashInventory = Bukkit.createInventory(null, 54, ChatColor.RED + "Trash Can" + ChatColor.GRAY + " - Items will be deleted!");
        
        // Fill bottom row with barrier blocks as decoration
        ItemStack barrier = new ItemStack(Material.BARRIER);
        for (int i = 45; i < 54; i++) {
            trashInventory.setItem(i, barrier);
        }
        
        // Open trash inventory
        player.openInventory(trashInventory);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Trash can opened! Items placed here will be permanently deleted.");
        player.sendMessage(ChatColor.YELLOW + " Warning: " + ChatColor.RED + "This action cannot be undone!");
        
        return true;
    }
}