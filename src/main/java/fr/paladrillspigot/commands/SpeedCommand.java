package fr.paladrillspigot.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpeedCommand implements CommandExecutor {
    public static String globalPrefix = ChatColor.DARK_GREEN + "[" + ChatColor.GREEN + "PalaDrill" + ChatColor.DARK_GREEN + "]";
    
    // Vitesses par défaut de Minecraft
    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float DEFAULT_FLY_SPEED = 0.1f;

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // Vérifier si l'expéditeur est un joueur
        if (!(sender instanceof Player)) {
            sender.sendMessage(globalPrefix + ChatColor.RED + " Cette commande ne peut être utilisée que par les joueurs!");
            return true;
        }

        Player player = (Player) sender;

        // Vérifier les permissions
        if (!player.hasPermission("paladrill.speed")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Vous n'avez pas la permission d'utiliser cette commande!");
            return true;
        }

        // Afficher l'aide si aucun argument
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
                // Si c'est un nombre, on considère que c'est l'ancienne syntaxe (compatibilité)
                return handleLegacySpeed(player, args);
        }
    }

    private void showUsage(Player player) {
        player.sendMessage(globalPrefix + ChatColor.YELLOW + " === Commandes de vitesse ===");
        player.sendMessage(ChatColor.YELLOW + " /speed walk <0-10> [joueur] " + ChatColor.GRAY + "- Changer la vitesse de marche");
        player.sendMessage(ChatColor.YELLOW + " /speed fly <0-10> [joueur] " + ChatColor.GRAY + "- Changer la vitesse de vol");
        player.sendMessage(ChatColor.YELLOW + " /speed reset [joueur] " + ChatColor.GRAY + "- Remettre les vitesses par défaut");
        player.sendMessage(ChatColor.YELLOW + " /speed check [joueur] " + ChatColor.GRAY + "- Vérifier les vitesses actuelles");
        player.sendMessage(ChatColor.GRAY + " Vitesse actuelle de marche: " + formatSpeed(player.getWalkSpeed()));
        player.sendMessage(ChatColor.GRAY + " Vitesse actuelle de vol: " + formatSpeed(player.getFlySpeed()));
    }

    private boolean handleWalkSpeed(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /speed walk <0-10> [joueur]");
            return true;
        }

        float speed = parseSpeed(player, args[1]);
        if (speed == -1) return true;

        Player target = getTargetPlayer(player, args, 2);
        if (target == null) return true;

        target.setWalkSpeed(speed / 10.0f);
        sendSpeedMessage(player, target, "marche", formatSpeed(target.getWalkSpeed()));
        return true;
    }

    private boolean handleFlySpeed(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Usage: /speed fly <0-10> [joueur]");
            return true;
        }

        float speed = parseSpeed(player, args[1]);
        if (speed == -1) return true;

        Player target = getTargetPlayer(player, args, 2);
        if (target == null) return true;

        target.setFlySpeed(speed / 10.0f);
        sendSpeedMessage(player, target, "vol", formatSpeed(target.getFlySpeed()));
        return true;
    }

    private boolean handleResetSpeed(Player player, String[] args) {
        Player target = getTargetPlayer(player, args, 1);
        if (target == null) return true;

        target.setWalkSpeed(DEFAULT_WALK_SPEED);
        target.setFlySpeed(DEFAULT_FLY_SPEED);

        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Vos vitesses ont été remises par défaut!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Les vitesses de " + target.getName() + " ont été remises par défaut!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Vos vitesses ont été remises par défaut par " + player.getName() + "!");
        }
        return true;
    }

    private boolean handleCheckSpeed(Player player, String[] args) {
        Player target = getTargetPlayer(player, args, 1);
        if (target == null) return true;

        String targetName = target.equals(player) ? "Vos" : target.getName() + "'s";
        player.sendMessage(globalPrefix + ChatColor.AQUA + " " + targetName + " vitesses:");
        player.sendMessage(ChatColor.GRAY + " Marche: " + formatSpeed(target.getWalkSpeed()));
        player.sendMessage(ChatColor.GRAY + " Vol: " + formatSpeed(target.getFlySpeed()));
        return true;
    }

    // Compatibilité avec l'ancienne syntaxe /speed <nombre>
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
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Vitesse définie à " + speed + "!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Vitesse de " + target.getName() + " définie à " + speed + "!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Votre vitesse a été définie à " + speed + " par " + player.getName() + "!");
        }
        return true;
    }

    private float parseSpeed(Player player, String speedStr) {
        try {
            float speed = Float.parseFloat(speedStr);
            if (speed < 0 || speed > 10) {
                player.sendMessage(globalPrefix + ChatColor.RED + " La vitesse doit être entre 0 et 10!");
                return -1;
            }
            return speed;
        } catch (NumberFormatException e) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Valeur de vitesse invalide! Utilisez un nombre entre 0 et 10.");
            return -1;
        }
    }

    private Player getTargetPlayer(Player player, String[] args, int playerArgIndex) {
        if (args.length <= playerArgIndex) {
            return player; // Pas de joueur spécifié, utiliser le joueur actuel
        }

        // Vérifier les permissions pour modifier les autres joueurs
        if (!player.hasPermission("paladrill.speed.others")) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Vous n'avez pas la permission de modifier la vitesse des autres joueurs!");
            return null;
        }

        Player target = Bukkit.getPlayer(args[playerArgIndex]);
        if (target == null) {
            player.sendMessage(globalPrefix + ChatColor.RED + " Joueur '" + args[playerArgIndex] + "' non trouvé ou hors ligne!");
            return null;
        }

        return target;
    }

    private void sendSpeedMessage(Player player, Player target, String speedType, String speedValue) {
        if (target.equals(player)) {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Vitesse de " + speedType + " définie à " + speedValue + "!");
        } else {
            player.sendMessage(globalPrefix + ChatColor.GREEN + " Vitesse de " + speedType + " de " + target.getName() + " définie à " + speedValue + "!");
            target.sendMessage(globalPrefix + ChatColor.GREEN + " Votre vitesse de " + speedType + " a été définie à " + speedValue + " par " + player.getName() + "!");
        }
    }

    private String formatSpeed(float minecraftSpeed) {
        return String.format("%.1f", minecraftSpeed * 10);
    }
}