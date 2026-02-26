package fr.paladrillspigot;

import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class Hit {
   private Vector direction;
   private boolean sprintKb;
   private int kbEnchantLevel;
   private Player attacker;
   private long time;

   public Hit(Vector direction, boolean sprintKb, int kbEnchantLevel, Player attacker, long time) {
      this.direction = direction;
      this.sprintKb = sprintKb;
      this.kbEnchantLevel = kbEnchantLevel;
      this.attacker = attacker;
      this.time = time;
   }

   public Vector getDirection() {
      return this.direction;
   }

   public void setDirection(Vector direction) {
      this.direction = direction;
   }

   public boolean isSprintKb() {
      return this.sprintKb;
   }

   public void setSprintKb(boolean sprintKb) {
      this.sprintKb = sprintKb;
   }

   public int getKbEnchantLevel() {
      return this.kbEnchantLevel;
   }

   public void setKbEnchantLevel(int kbEnchantLevel) {
      this.kbEnchantLevel = kbEnchantLevel;
   }

   public Player getAttacker() {
      return this.attacker;
   }

   public long getTime() {
      return this.time;
   }
}
