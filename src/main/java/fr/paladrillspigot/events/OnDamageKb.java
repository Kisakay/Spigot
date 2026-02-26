package fr.paladrillspigot.events;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import fr.paladrillspigot.Hit;
import fr.paladrillspigot.PalaDrillSpigot;
import fr.paladrillspigot.util.WrapperPlayServerEntityVelocity;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.Vector;

public class OnDamageKb implements Listener {
   private final PalaDrillSpigot plugin;
   private Map<UUID, Hit> damaged;

   public OnDamageKb(PalaDrillSpigot plugin) {
      this.plugin = plugin;
      this.damaged = new ConcurrentHashMap();
      ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(plugin, new PacketType[]{Server.ENTITY_VELOCITY}) {
         public void onPacketSending(PacketEvent event) {
            OnDamageKb.this.velocityHandler(event);
         }
      });
      Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
         public void run() {
            long currTime = System.currentTimeMillis();
            Iterator var3 = Bukkit.getOnlinePlayers().iterator();

            while(var3.hasNext()) {
               Player p = (Player)var3.next();
               Hit hit = (Hit)OnDamageKb.this.damaged.get(p.getUniqueId());
               if (hit != null && currTime - hit.getTime() > 1000L) {
                  OnDamageKb.this.damaged.remove(p.getUniqueId());
               }
            }

         }
      }, 1L, 1L);
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player && e.getDamager() instanceof Player) {
         Player attacker = (Player)e.getDamager();
         Player victim = (Player)e.getEntity();
         Vector direction = new Vector(victim.getLocation().getX() - attacker.getLocation().getX(), 0.0D, victim.getLocation().getZ() - attacker.getLocation().getZ());
         int kbEnchantLevel = attacker.getItemInHand().getEnchantmentLevel(Enchantment.KNOCKBACK);
         Hit hit = new Hit(direction.normalize(), attacker.isSprinting(), kbEnchantLevel, attacker, System.currentTimeMillis());
         this.damaged.put(victim.getUniqueId(), hit);
      }
   }

   private void velocityHandler(PacketEvent event) {
      WrapperPlayServerEntityVelocity velPacketWrapped = new WrapperPlayServerEntityVelocity(event.getPacket());
      Player player = null;
      int idFromPacket = velPacketWrapped.getEntityId();
      Iterator var5 = Bukkit.getOnlinePlayers().iterator();

      while(var5.hasNext()) {
         Player p = (Player)var5.next();
         if (p.getEntityId() == idFromPacket) {
            player = p;
            break;
         }
      }

      if (player != null) {
         if (this.damaged.containsKey(player.getUniqueId())) {
            Hit hit = (Hit)this.damaged.get(player.getUniqueId());
            this.damaged.remove(player.getUniqueId());
            if (this.plugin.isKbEnabled() && hit != null) {
               Vector initKb = hit.getDirection().setY(1);
               Vector attackerYaw = hit.getAttacker().getLocation().getDirection().normalize().setY(1);
               Vector resultKb;
               if (hit.isSprintKb()) {
                  resultKb = initKb.clone().multiply(1.0D - this.plugin.getSprintYawFactor()).add(attackerYaw.clone().multiply(this.plugin.getSprintYawFactor()));
                  resultKb.setX(resultKb.getX() * this.plugin.getSprintMultiplierHoriz());
                  resultKb.setY(resultKb.getY() * this.plugin.getSprintMultiplierVert());
                  resultKb.setZ(resultKb.getZ() * this.plugin.getSprintMultiplierHoriz());
               } else {
                  resultKb = initKb;
               }

               double horizMultiplier = player.isOnGround() ? this.plugin.getGroundHorizMultiplier() : this.plugin.getAirHorizMultiplier();
               double vertMultiplier = player.isOnGround() ? this.plugin.getGroundVertMultiplier() : this.plugin.getAirVertMultiplier();
               resultKb = new Vector(resultKb.getX() * horizMultiplier, resultKb.getY() * vertMultiplier, resultKb.getZ() * horizMultiplier);
               if (hit.getKbEnchantLevel() < 0) {
                  double KBEnchAdder = (double)hit.getKbEnchantLevel() * 0.45D;
                  double distance = Math.sqrt(Math.pow(resultKb.getX(), 2.0D) + Math.pow(resultKb.getZ(), 2.0D));
                  double ratioX = resultKb.getX() / distance;
                  ratioX = ratioX * KBEnchAdder + resultKb.getX();
                  double ratioZ = resultKb.getZ() / distance;
                  ratioZ = ratioZ * KBEnchAdder + resultKb.getZ();
                  resultKb = new Vector(ratioX, resultKb.getY(), ratioZ);
               }

               velPacketWrapped.setVelocityX(resultKb.getX());
               velPacketWrapped.setVelocityY(resultKb.getY());
               velPacketWrapped.setVelocityZ(resultKb.getZ());
            }

         }
      }
   }

   @EventHandler
   public void quitHandler(PlayerQuitEvent event) {
      Player player = event.getPlayer();
      this.damaged.remove(player.getUniqueId());
   }
}
