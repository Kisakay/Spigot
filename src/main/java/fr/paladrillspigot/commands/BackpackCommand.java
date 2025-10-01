package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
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

import fr.paladrillspigot.PalaDrillSpigot;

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

        public SerializableItem() {
        }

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

    // Map pour stocker quel joueur regarde le backpack de qui
    private Map<UUID, UUID> viewingBackpacks;

    public static String globalPrefix;

    public BackpackCommand() {
        PalaDrillSpigot plugin = PalaDrillSpigot.getInstance();

        this.plugin = PalaDrillSpigot.getInstance();
        this.dataFolder = new File(plugin.getDataFolder(), "backpacks");
        this.backpackFile = new File(dataFolder, "backpacks.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.backpackData = new HashMap<>();
        this.viewingBackpacks = new HashMap<>();
        BackpackCommand.globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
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
                  sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player", "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;

        // Si aucun argument, ouvre le backpack du joueur
        if (args.length == 0) {
            openBackpack(player, player);
            return true;
        }

        // Si un argument est fourni, vérifie la permission
        if (args.length == 1) {
            if (!player.hasPermission("paladrill.anotherbackpack")) {
                player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to view other players' backpacks.");
                return true;
            }

            String targetName = args[0];
            OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(targetName);

            if (targetPlayer == null || (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline())) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + targetName + "' not found.");
                return true;
            }

            openBackpack(player, targetPlayer);
            return true;
        }

        // Trop d'arguments
        player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /backpack [player]");
        return true;
    }

    private void openBackpack(Player viewer, OfflinePlayer owner) {
        UUID ownerUUID = owner.getUniqueId();
        UUID viewerUUID = viewer.getUniqueId();

        // Détermine le titre de l'inventaire
        String title;
        if (ownerUUID.equals(viewerUUID)) {
            title = ChatColor.DARK_PURPLE + "Backpack - " + viewer.getName();
        } else {
            title = ChatColor.DARK_PURPLE + "Backpack - " + owner.getName() + ChatColor.GRAY + " (Viewing)";
        }

        // Create inventory with double chest size (54 slots)
        Inventory backpack = Bukkit.createInventory(viewer, 54, title);

        // Load owner's backpack items if they exist
        if (backpackData.containsKey(ownerUUID)) {
            SerializableItem[] items = backpackData.get(ownerUUID);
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

        // Enregistre qui regarde le backpack de qui
        viewingBackpacks.put(viewerUUID, ownerUUID);

        viewer.openInventory(backpack);
        
        if (ownerUUID.equals(viewerUUID)) {
            viewer.sendMessage(globalPrefix + ChatColor.GREEN + " Your backpack has been opened!");
        } else {
            viewer.sendMessage(globalPrefix + ChatColor.GREEN + " You are now viewing " + owner.getName() + "'s backpack!");
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player))
            return;

        Player player = (Player) event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        String title = event.getView().getTitle();

        // Check if it's a backpack inventory
        if (title.startsWith(ChatColor.DARK_PURPLE + "Backpack - ")) {
            // Récupère l'UUID du propriétaire du backpack
            UUID ownerUUID = viewingBackpacks.get(playerUUID);
            
            if (ownerUUID != null) {
                saveBackpack(player, event.getInventory(), ownerUUID);
                // Supprime l'entrée de la map
                viewingBackpacks.remove(playerUUID);
            }
        }
    }

    private void saveBackpack(Player player, Inventory inventory, UUID ownerUUID) {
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
        backpackData.put(ownerUUID, serializableItems);

        // Save to file asynchronously to avoid blocking the main thread
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            saveBackpackData();
        });

        // Message approprié selon si c'est son propre backpack ou celui d'un autre
        if (ownerUUID.equals(player.getUniqueId())) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Your backpack has been saved!");
        } else {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(ownerUUID);
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + owner.getName() + "'s backpack has been saved!");
        }
    }

    private void loadBackpackData() {
        if (!backpackFile.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(backpackFile)) {
            Type type = new TypeToken<Map<String, SerializableItem[]>>() {
            }.getType();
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