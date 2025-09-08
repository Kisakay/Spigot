package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BackpackCommand implements CommandExecutor, Listener {
    
    // Custom class to serialize ItemStacks safely
    public static class SerializableItem {
        public String material;
        public int amount;
        public String displayName;
        public List<String> lore;
        public short durability;
        
        public SerializableItem() {}
        
        public SerializableItem(ItemStack item) {
            if (item == null || item.getType() == Material.AIR) {
                this.material = "AIR";
                this.amount = 0;
                return;
            }
            
            this.material = item.getType().name();
            this.amount = item.getAmount();
            this.durability = item.getDurability();
            
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (meta.hasDisplayName()) {
                    this.displayName = meta.getDisplayName();
                }
                if (meta.hasLore()) {
                    this.lore = meta.getLore();
                }
            }
        }
        
        public ItemStack toItemStack() {
            if (material == null || material.equals("AIR") || amount <= 0) {
                return null;
            }
            
            try {
                Material mat = Material.valueOf(material);
                ItemStack item = new ItemStack(mat, amount);
                item.setDurability(durability);
                
                if (displayName != null || lore != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        if (displayName != null) {
                            meta.setDisplayName(displayName);
                        }
                        if (lore != null) {
                            meta.setLore(lore);
                        }
                        item.setItemMeta(meta);
                    }
                }
                
                return item;
            } catch (IllegalArgumentException e) {
                // Material doesn't exist, return null
                return null;
            }
        }
    }
    
    private final JavaPlugin plugin;
    private final File dataFolder;
    private final File backpackFile;
    private final Gson gson;
    private Map<UUID, SerializableItem[]> backpackData;
    
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    public BackpackCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "backpacks");
        this.backpackFile = new File(dataFolder, "backpacks.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.backpackData = new HashMap<>();
        
        // Create directory if it doesn't exist
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        
        // Load existing data
        loadBackpackData();
        
        // Register event listener
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " This command can only be executed by a player.");
            return true;
        }
        
        Player player = (Player) sender;
        openBackpack(player);
        
        return true;
    }
    
    private void openBackpack(Player player) {
        UUID playerUUID = player.getUniqueId();
        
        // Create inventory with double chest size (54 slots)
        Inventory backpack = Bukkit.createInventory(player, 54, ChatColor.DARK_PURPLE + "Backpack - " + player.getName());
        
        // Load player's backpack items if they exist
        if (backpackData.containsKey(playerUUID)) {
            SerializableItem[] items = backpackData.get(playerUUID);
            if (items != null) {
                // Ensure we don't exceed inventory size
                for (int i = 0; i < Math.min(items.length, backpack.getSize()); i++) {
                    if (items[i] != null) {
                        ItemStack item = items[i].toItemStack();
                        if (item != null) {
                            backpack.setItem(i, item);
                        }
                    }
                }
            }
        }
        
        player.openInventory(backpack);
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Your backpack has been opened!");
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        
        Player player = (Player) event.getPlayer();
        String title = event.getView().getTitle();
        
        // Check if it's a backpack inventory
        if (title.startsWith(ChatColor.DARK_PURPLE + "Backpack - ")) {
            saveBackpack(player, event.getInventory());
        }
    }
    
    private void saveBackpack(Player player, Inventory inventory) {
        UUID playerUUID = player.getUniqueId();
        
        // Convert inventory contents to SerializableItem array
        ItemStack[] contents = inventory.getContents();
        SerializableItem[] serializableItems = new SerializableItem[contents.length];
        
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] != null && contents[i].getType() != Material.AIR) {
                serializableItems[i] = new SerializableItem(contents[i]);
            } else {
                serializableItems[i] = null;
            }
        }
        
        // Store in memory
        backpackData.put(playerUUID, serializableItems);
        
        // Save to file asynchronously to avoid blocking the main thread
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            saveBackpackData();
        });
        
        player.sendMessage(globalPrefix + ChatColor.GREEN + " Your backpack has been saved!");
    }
    
    private void loadBackpackData() {
        if (!backpackFile.exists()) {
            return;
        }
        
        try (FileReader reader = new FileReader(backpackFile)) {
            Type type = new TypeToken<Map<String, SerializableItem[]>>(){}.getType();
            Map<String, SerializableItem[]> loadedData = gson.fromJson(reader, type);
            
            if (loadedData != null) {
                // Convert String UUIDs back to UUID objects
                for (Map.Entry<String, SerializableItem[]> entry : loadedData.entrySet()) {
                    try {
                        UUID uuid = UUID.fromString(entry.getKey());
                        backpackData.put(uuid, entry.getValue());
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid UUID in backpack data: " + entry.getKey());
                    }
                }
            }
            
            plugin.getLogger().info("Loaded backpack data for " + backpackData.size() + " players.");
            
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load backpack data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void saveBackpackData() {
        try (FileWriter writer = new FileWriter(backpackFile)) {
            // Convert UUID keys to strings for JSON serialization
            Map<String, SerializableItem[]> saveData = new HashMap<>();
            for (Map.Entry<UUID, SerializableItem[]> entry : backpackData.entrySet()) {
                saveData.put(entry.getKey().toString(), entry.getValue());
            }
            
            gson.toJson(saveData, writer);
            plugin.getLogger().info("Saved backpack data for " + backpackData.size() + " players.");
            
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save backpack data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Call this method when the plugin is being disabled to save all data
     */
    public void onDisable() {
        saveBackpackData();
    }
    
    /**
     * Get backpack data for a specific player (useful for admin commands)
     */
    public SerializableItem[] getPlayerBackpack(UUID playerUUID) {
        return backpackData.get(playerUUID);
    }
    
    /**
     * Clear backpack data for a specific player
     */
    public void clearPlayerBackpack(UUID playerUUID) {
        backpackData.remove(playerUUID);
        saveBackpackData();
    }
}