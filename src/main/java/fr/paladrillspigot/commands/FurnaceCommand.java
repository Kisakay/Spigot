package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;
import fr.paladrillspigot.PalaDrillSpigot;

public class FurnaceCommand implements CommandExecutor {

    public static String globalPrefix;
    private final JavaPlugin plugin;

    public FurnaceCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player",
                    "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getType() == Material.AIR) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You must hold an item to smelt!");
            return true;
        }

        // Search for a furnace recipe that uses this item as input
        FurnaceRecipe foundRecipe = null;
        Iterator<Recipe> recipeIterator = Bukkit.recipeIterator();

        while (recipeIterator.hasNext()) {
            Recipe recipe = recipeIterator.next();
            if (recipe instanceof FurnaceRecipe) {
                FurnaceRecipe furnaceRecipe = (FurnaceRecipe) recipe;
                // Check if the input matches our item type
                if (furnaceRecipe.getInput().getType() == itemInHand.getType()) {
                    foundRecipe = furnaceRecipe;
                    break;
                }
            }
        }

        if (foundRecipe == null) {
            player.sendMessage(globalPrefix + ChatColor.RED + " This item cannot be smelted!");
            return true;
        }

        // Create the result item with the same amount as the input
        ItemStack result = foundRecipe.getResult().clone();
        result.setAmount(itemInHand.getAmount());

        // Replace the item in player's hand
        player.getInventory().setItemInMainHand(result);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Your item has been smelted!");

        return true;
    }
}