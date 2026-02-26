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
      sender.sendMessage(ChatColor.AQUA + "Set custom knockback:");
      sender.sendMessage(ChatColor.DARK_AQUA
            + "/knockback set <ground horizontal multiplier> <ground vertical multiplier> <air horizontal multiplier> <air vertical multiplier> <sprint multiplier horizontal> <sprint multiplier vertical> <sprint yaw factor>");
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
               this.plugin.getConfig().set("kb_enabled", true);
               this.plugin.saveConfig();
               sender.sendMessage(ChatColor.AQUA + "Custom knockback enabled!");
            } else if (args[0].equalsIgnoreCase("off")) {
               this.plugin.setKbEnabled(false);
               this.plugin.getConfig().set("kb_enabled", false);
               this.plugin.saveConfig();
               sender.sendMessage(ChatColor.AQUA + "Custom knockback disabled!");
            } else if (args[0].equalsIgnoreCase("set")) {
               sender.sendMessage(ChatColor.RED
                     + "Usage: /knockback set <horizontal multiplier> <vertical multiplier> <sprint multiplier horizontal> <sprint multiplier vertical>");
            } else {
               Player p;
               if (args[0].equalsIgnoreCase("debugnormal")) {
                  if (!(sender instanceof Player)) {
                     sender.sendMessage("Only players can do this.");
                     return true;
                  }

                  p = (Player) sender;
                  p.setVelocity(new Vector(1.0D * this.plugin.getGroundHorizMultiplier(),
                        1.0D * this.plugin.getGroundVertMultiplier(), 0.0D));
                  p.sendMessage("You've been knocked back. (NORMAL)");
               } else if (args[0].equalsIgnoreCase("debugsprint")) {
                  if (!(sender instanceof Player)) {
                     sender.sendMessage("Only players can do this.");
                     return true;
                  }

                  p = (Player) sender;
                  p.setVelocity(new Vector(
                        1.0D * this.plugin.getGroundHorizMultiplier() * this.plugin.getSprintMultiplierHoriz(),
                        1.0D * this.plugin.getGroundVertMultiplier() * this.plugin.getSprintMultiplierVert(), 0.0D));
                  p.sendMessage("You've been knocked back. (SPRINT)");
               } else {
                  this.mainMenu(sender);
               }
            }
         } else if (args.length == 8 && args[0].equalsIgnoreCase("set")) {
            try {
               this.plugin.setGroundHorizMultiplier(Double.parseDouble(args[1]));
               this.plugin.setGroundVertMultiplier(Double.parseDouble(args[2]));
               this.plugin.setAirHorizMultiplier(Double.parseDouble(args[3]));
               this.plugin.setAirVertMultiplier(Double.parseDouble(args[4]));
               this.plugin.setSprintMultiplierHoriz(Double.parseDouble(args[5]));
               this.plugin.setSprintMultiplierVert(Double.parseDouble(args[6]));
               this.plugin.setSprintYawFactor(Double.parseDouble(args[7]));
               this.plugin.getConfig().set("ground_horizontal_multiplier", this.plugin.getGroundHorizMultiplier());
               this.plugin.getConfig().set("ground_vertical_multiplier", this.plugin.getGroundVertMultiplier());
               this.plugin.getConfig().set("air_horizontal_multiplier", this.plugin.getAirHorizMultiplier());
               this.plugin.getConfig().set("air_vertical_multiplier", this.plugin.getAirVertMultiplier());
               this.plugin.getConfig().set("sprint_multiplier_horizontal", this.plugin.getSprintMultiplierHoriz());
               this.plugin.getConfig().set("sprint_multiplier_vertical", this.plugin.getSprintMultiplierVert());
               this.plugin.getConfig().set("sprint_yaw_factor", this.plugin.getSprintYawFactor());
               this.plugin.saveConfig();
               sender.sendMessage(ChatColor.AQUA + "Knockback set!");
            } catch (NumberFormatException var6) {
               sender.sendMessage(ChatColor.RED + "The multipliers must be numbers!");
            }
         } else {
            this.mainMenu(sender);
         }
      }

      return true;
   }
}
