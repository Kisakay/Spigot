package fr.paladrillspigot.commands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;
import fr.paladrillspigot.PalaDrillSpigot;

public class WarpCommand implements CommandExecutor, TabCompleter {

    public static String globalPrefix;

    private final JavaPlugin plugin;
    private final File warpsFile;
    private final Gson gson;
    private Map<String, WarpData> warps;

    public WarpCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        this.warpsFile = new File(plugin.getDataFolder(), "warps.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.warps = new HashMap<>();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
        loadWarps();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "create":
            case "set":
                return handleCreate(sender, args);
            case "delete":
            case "remove":
                return handleDelete(sender, args);
            case "tp":
            case "teleport":
            case "go":
                return handleTeleport(sender, args);
            case "modify":
            case "move":
                return handleModify(sender, args);
            case "list":
                return handleList(sender);
            case "info":
                return handleInfo(sender, args);
            default:
                // Try to teleport directly to warp if it exists
                return handleTeleport(sender, new String[] { "tp", args[0] });
        }
    }

    private boolean handleCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Only players can create warps!");
            return true;
        }

        if (!sender.hasPermission("paladrillspigot.warp.create")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to create warps!");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /warp create <name>");
            return true;
        }

        String warpName = args[1].toLowerCase();
        Player player = (Player) sender;
        Location location = player.getLocation();

        if (warps.containsKey(warpName)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Warp '" + warpName
                    + "' already exists! Use /warp modify to change its location.");
            return true;
        }

        WarpData warpData = new WarpData(
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch(),
                player.getName(),
                System.currentTimeMillis());

        warps.put(warpName, warpData);
        saveWarps();

        sender.sendMessage(globalPrefix + ChatColor.GREEN + " Warp '" + warpName + "' created successfully!");
        return true;
    }

    private boolean handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("paladrillspigot.warp.delete")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to delete warps!");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /warp delete <name>");
            return true;
        }

        String warpName = args[1].toLowerCase();

        if (!warps.containsKey(warpName)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Warp '" + warpName + "' does not exist!");
            return true;
        }

        warps.remove(warpName);
        saveWarps();

        sender.sendMessage(globalPrefix + ChatColor.GREEN + " Warp '" + warpName + "' deleted successfully!");
        return true;
    }

    private boolean handleTeleport(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Only players can teleport to warps!");
            return true;
        }

        if (!sender.hasPermission("paladrillspigot.warp.teleport")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to teleport to warps!");
            return true;
        }

        String warpName;
        if (args.length < 2) {
            if (args.length == 1 && !args[0].equals("tp") && !args[0].equals("teleport") && !args[0].equals("go")) {
                warpName = args[0].toLowerCase();
            } else {
                sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /warp <name> or /warp tp <name>");
                return true;
            }
        } else {
            warpName = args[1].toLowerCase();
        }

        if (!warps.containsKey(warpName)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Warp '" + warpName + "' does not exist!");
            return true;
        }

        Player player = (Player) sender;
        WarpData warpData = warps.get(warpName);

        World world = Bukkit.getWorld(warpData.world);
        if (world == null) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " The world '" + warpData.world + "' for warp '"
                    + warpName + "' is not loaded!");
            return true;
        }

        Location location = new Location(world, warpData.x, warpData.y, warpData.z, warpData.yaw, warpData.pitch);
        player.teleport(location);

        sender.sendMessage(globalPrefix + ChatColor.GREEN + " Teleported to warp '" + warpName + "'!");
        return true;
    }

    private boolean handleModify(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Only players can modify warps!");
            return true;
        }

        if (!sender.hasPermission("paladrillspigot.warp.modify")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to modify warps!");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /warp modify <name>");
            return true;
        }

        String warpName = args[1].toLowerCase();

        if (!warps.containsKey(warpName)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Warp '" + warpName + "' does not exist!");
            return true;
        }

        Player player = (Player) sender;
        Location location = player.getLocation();

        WarpData oldWarpData = warps.get(warpName);
        WarpData newWarpData = new WarpData(
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch(),
                oldWarpData.creator,
                oldWarpData.createdAt);

        warps.put(warpName, newWarpData);
        saveWarps();

        sender.sendMessage(globalPrefix + ChatColor.GREEN + " Warp '" + warpName + "' location updated successfully!");
        return true;
    }

    private boolean handleList(CommandSender sender) {
        if (!sender.hasPermission("paladrillspigot.warp.list")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to list warps!");
            return true;
        }

        if (warps.isEmpty()) {
            sender.sendMessage(globalPrefix + ChatColor.YELLOW + " No warps have been created yet.");
            return true;
        }

        sender.sendMessage(globalPrefix + ChatColor.AQUA + " Available Warps (" + warps.size() + "):");

        List<String> warpNames = new ArrayList<>(warps.keySet());
        Collections.sort(warpNames);

        StringBuilder warpList = new StringBuilder();
        for (int i = 0; i < warpNames.size(); i++) {
            if (i > 0) {
                warpList.append(ChatColor.GRAY).append(", ");
            }
            warpList.append(ChatColor.WHITE).append(warpNames.get(i));
        }

        sender.sendMessage(warpList.toString());
        return true;
    }

    private boolean handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("paladrillspigot.warp.info")) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to view warp info!");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Usage: /warp info <name>");
            return true;
        }

        String warpName = args[1].toLowerCase();

        if (!warps.containsKey(warpName)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Warp '" + warpName + "' does not exist!");
            return true;
        }

        WarpData warpData = warps.get(warpName);

        sender.sendMessage(globalPrefix + ChatColor.AQUA + " Warp Information: " + ChatColor.WHITE + warpName);
        sender.sendMessage(ChatColor.GRAY + "World: " + ChatColor.WHITE + warpData.world);
        sender.sendMessage(ChatColor.GRAY + "Location: " + ChatColor.WHITE +
                String.format("%.1f, %.1f, %.1f", warpData.x, warpData.y, warpData.z));
        sender.sendMessage(ChatColor.GRAY + "Creator: " + ChatColor.WHITE + warpData.creator);
        sender.sendMessage(ChatColor.GRAY + "Created: " + ChatColor.WHITE +
                new Date(warpData.createdAt).toString());

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(globalPrefix + ChatColor.AQUA + " Warp Commands:");
        sender.sendMessage(ChatColor.GRAY + "/warp <name>" + ChatColor.WHITE + " - Teleport to a warp");
        sender.sendMessage(ChatColor.GRAY + "/warp create <name>" + ChatColor.WHITE + " - Create a new warp");
        sender.sendMessage(ChatColor.GRAY + "/warp delete <name>" + ChatColor.WHITE + " - Delete a warp");
        sender.sendMessage(ChatColor.GRAY + "/warp modify <name>" + ChatColor.WHITE + " - Update warp location");
        sender.sendMessage(ChatColor.GRAY + "/warp list" + ChatColor.WHITE + " - List all warps");
        sender.sendMessage(ChatColor.GRAY + "/warp info <name>" + ChatColor.WHITE + " - Show warp information");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("create", "delete", "tp", "modify", "list", "info");
            List<String> warpNames = new ArrayList<>(warps.keySet());

            completions.addAll(subCommands);
            completions.addAll(warpNames);

            return completions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .sorted()
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("delete") || subCommand.equals("tp") ||
                    subCommand.equals("modify") || subCommand.equals("info")) {
                return warps.keySet().stream()
                        .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                        .sorted()
                        .collect(Collectors.toList());
            }
        }

        return completions;
    }

    private void loadWarps() {
        if (!warpsFile.exists()) {
            plugin.getDataFolder().mkdirs();
            return;
        }

        try (FileReader reader = new FileReader(warpsFile)) {
            Type type = new TypeToken<Map<String, WarpData>>() {
            }.getType();
            Map<String, WarpData> loadedWarps = gson.fromJson(reader, type);
            if (loadedWarps != null) {
                warps = loadedWarps;
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Could not load warps from file: " + e.getMessage());
        }
    }

    private void saveWarps() {
        try (FileWriter writer = new FileWriter(warpsFile)) {
            gson.toJson(warps, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save warps to file: " + e.getMessage());
        }
    }

    public static class WarpData {
        public String world;
        public double x, y, z;
        public float yaw, pitch;
        public String creator;
        public long createdAt;

        public WarpData(String world, double x, double y, double z, float yaw, float pitch, String creator,
                long createdAt) {
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
            this.creator = creator;
            this.createdAt = createdAt;
        }
    }
}