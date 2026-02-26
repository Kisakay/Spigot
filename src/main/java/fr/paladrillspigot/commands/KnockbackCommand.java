package fr.paladrillspigot.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import fr.paladrillspigot.PalaDrillSpigot;

public class KnockbackCommand implements CommandExecutor {
   private PalaDrillSpigot plugin;

   public KnockbackCommand() {
      this.plugin = PalaDrillSpigot.getInstance();
   }

   private void mainMenu(CommandSender sender) {
      sender.sendMessage(ChatColor.AQUA + "Knockback editor");
      sender.sendMessage(ChatColor.GRAY + "----------------");
      sender.sendMessage(ChatColor.AQUA + "Reload knockback from config:");
      sender.sendMessage(ChatColor.DARK_AQUA + "/knockback reload");
      sender.sendMessage(ChatColor.AQUA + "Toggle custom knockback:");
      sender.sendMessage(ChatColor.DARK_AQUA + "/knockback <on/off>");
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (cmd.getName().equalsIgnoreCase("knockback")) {
         if (sender instanceof Player && !sender.hasPermission("knockback.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to execute this command.");
            return true;
         }

         if (args.length == 0) {
            this.mainMenu(sender);
            return true;
         }

         if (args.length == 1) {
            if (args[0].equalsIgnoreCase("on")) {
               this.plugin.setKbEnabled(true);
               sender.sendMessage(ChatColor.AQUA + "Custom knockback enabled!");
            } else if (args[0].equalsIgnoreCase("off")) {
               this.plugin.setKbEnabled(false);
               sender.sendMessage(ChatColor.AQUA + "Custom knockback disabled!");
            } else if (args[0].equalsIgnoreCase("reload")) {
               this.plugin.reloadConfig();
               sender.sendMessage(ChatColor.AQUA + "Knockback config reloaded!");
            } else if (args[0].equalsIgnoreCase("debugnormal")) {
               if (!(sender instanceof Player)) {
                  sender.sendMessage("Only players can do this.");
                  return true;
               }
               Player p = (Player) sender;
               p.setVelocity(new Vector(1.0D * this.plugin.getGroundHorizMultiplier(),
                     1.0D * this.plugin.getGroundVertMultiplier(), 0.0D));
               p.sendMessage("You've been knocked back. (NORMAL)");
            } else if (args[0].equalsIgnoreCase("debugsprint")) {
               if (!(sender instanceof Player)) {
                  sender.sendMessage("Only players can do this.");
                  return true;
               }
               Player p = (Player) sender;
               p.setVelocity(new Vector(
                     1.0D * this.plugin.getGroundHorizMultiplier() * this.plugin.getSprintMultiplierHoriz(),
                     1.0D * this.plugin.getGroundVertMultiplier() * this.plugin.getSprintMultiplierVert(), 0.0D));
               p.sendMessage("You've been knocked back. (SPRINT)");
            } else {
               this.mainMenu(sender);
            }
         } else {
            this.mainMenu(sender);
         }
      }

      return true;
   }
}