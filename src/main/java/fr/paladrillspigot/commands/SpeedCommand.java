package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import fr.paladrillspigot.PalaDrillSpigot;

public class SpeedCommand implements CommandExecutor {
    public static String globalPrefix;
    private final JavaPlugin plugin;

    public SpeedCommand() {
        this.plugin = PalaDrillSpigot.getInstance();
        globalPrefix = plugin.getConfig().getString("plugin_prefix", "§2[§aPalaDrill§2] §r");
    }    
    // Default Minecraft speeds
    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float DEFAULT_FLY_SPEED = 0.1f;

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Check if sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + plugin.getConfig().getString("lang.commmand_only_player",
                    "§c⚠️ This command can only be executed by a player!"));
            return true;
        }

        Player player = (Player) sender;

        // Check permissions
        if (!player.hasPermission("paladrill.speed")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to use this command!");
            return true;
        }

        // Show usage if no arguments
        if (args.length == 0) {
            showUsage(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "walk":
                return handleWalkSpeed(player, args);
            case "fly":
                return handleFlySpeed(player, args);
            case "reset":
                return handleResetSpeed(player, args);
            case "check":
                return handleCheckSpeed(player, args);
            default:
                // If it's a number, treat it as legacy syntax
                return handleLegacySpeed(player, args);
        }
    }

    private void showUsage(Player player) {
        player.sendMessage(globalPrefix + ChatColor.YELLOW + " === Speed Commands ===");
        player.sendMessage(ChatColor.YELLOW + " /speed walk <0-10> [player] " + ChatColor.GRAY + "- Change walk speed");
        player.sendMessage(ChatColor.YELLOW + " /speed fly <0-10> [player] " + ChatColor.GRAY + "- Change fly speed");
        player.sendMessage(ChatColor.YELLOW + " /speed reset [player] " + ChatColor.GRAY + "- Reset speeds to default");
        player.sendMessage(ChatColor.YELLOW + " /speed check [player] " + ChatColor.GRAY + "- Check current speeds");
        player.sendMessage(ChatColor.GRAY + " Current walk speed: " + formatSpeed(player.getWalkSpeed()));
        player.sendMessage(ChatColor.GRAY + " Current fly speed: " + formatSpeed(player.getFlySpeed()));
    }

    private boolean handleWalkSpeed(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /speed walk <0-10> [player]");
            return true;
        }

        float speed = parseSpeed(player, args[1]);
        if (speed == -1) return true;

        Player target = getTargetPlayer(player, args, 2);
        if (target == null) return true;

        target.setWalkSpeed(speed / 10.0f);
        sendSpeedMessage(player, target, "walk", formatSpeed(target.getWalkSpeed()));
        return true;
    }

    private boolean handleFlySpeed(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /speed fly <0-10> [player]");
            return true;
        }

        float speed = parseSpeed(player, args[1]);
        if (speed == -1) return true;

        Player target = getTargetPlayer(player, args, 2);
        if (target == null) return true;

        target.setFlySpeed(speed / 10.0f);
        sendSpeedMessage(player, target, "fly", formatSpeed(target.getFlySpeed()));
        return true;
    }

    private boolean handleResetSpeed(Player player, String[] args) {
        Player target = getTargetPlayer(player, args, 1);
        if (target == null) return true;

        target.setWalkSpeed(DEFAULT_WALK_SPEED);
        target.setFlySpeed(DEFAULT_FLY_SPEED);

        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Your speeds have been reset to default!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + "'s speeds have been reset to default!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Your speeds have been reset to default by " + player.getName() + "!");
        }
        return true;
    }

    private boolean handleCheckSpeed(Player player, String[] args) {
        Player target = getTargetPlayer(player, args, 1);
        if (target == null) return true;

        String targetName = target.equals(player) ? "Your" : target.getName() + "'s";
        player.sendMessage(globalPrefix + ChatColor.AQUA + " " + targetName + " speeds:");
        player.sendMessage(ChatColor.GRAY + " Walk: " + formatSpeed(target.getWalkSpeed()));
        player.sendMessage(ChatColor.GRAY + " Fly: " + formatSpeed(target.getFlySpeed()));
        return true;
    }

    private boolean handleLegacySpeed(Player player, String[] args) {
        float speed = parseSpeed(player, args[0]);
        if (speed == -1) return true;

        Player target = getTargetPlayer(player, args, 1);
        if (target == null) return true;

        float walkSpeed = speed / 10.0f;
        float flySpeed = speed / 10.0f;

        target.setWalkSpeed(walkSpeed);
        target.setFlySpeed(flySpeed);

        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Speed set to " + speed + "!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + "'s speed set to " + speed + "!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Your speed has been set to " + speed + " by " + player.getName() + "!");
        }
        return true;
    }

    private float parseSpeed(Player player, String speedStr) {
        try {
            float speed = Float.parseFloat(speedStr);
            if (speed < 0 || speed > 10) {
                player.sendMessage(globalPrefix + ChatColor.RED + " Speed must be between 0 and 10!");
                return -1;
            }
            return speed;
        } catch (NumberFormatException e) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Invalid speed value! Use a number between 0 and 10.");
            return -1;
        }
    }

    private Player getTargetPlayer(Player player, String[] args, int playerArgIndex) {
        if (args.length <= playerArgIndex) {
            return player; // No player specified, use the current player
        }

        // Check permission to modify others
        if (!player.hasPermission("paladrill.speed.others")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " You don't have permission to modify other players' speeds!");
            return null;
        }

        Player target = Bukkit.getPlayer(args[playerArgIndex]);
        if (target == null) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Player '" + args[playerArgIndex] + "' not found or offline!");
            return null;
        }

        return target;
    }

    private void sendSpeedMessage(Player player, Player target, String speedType, String speedValue) {
        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + speedType + " speed set to " + speedValue + "!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " " + target.getName() + "'s " + speedType + " speed set to " + speedValue + "!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Your " + speedType + " speed has been set to " + speedValue + " by " + player.getName() + "!");
        }
    }

    private String formatSpeed(float minecraftSpeed) {
        return String.format("%.1f", minecraftSpeed * 10);
    }
}