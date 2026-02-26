package fr.paladrillspigot.util;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.World;
import org.bukkit.entity.Entity;

public class WrapperPlayServerEntityVelocity extends AbstractPacket {
   public static final PacketType TYPE;

   public WrapperPlayServerEntityVelocity() {
      super(new PacketContainer(TYPE), TYPE);
      this.handle.getModifier().writeDefaults();
   }

   public WrapperPlayServerEntityVelocity(PacketContainer packet) {
      super(packet, TYPE);
   }

   public int getEntityId() {
      return (Integer)this.handle.getIntegers().read(0);
   }

   public Entity getEntity(World world) {
      return (Entity)this.handle.getEntityModifier(world).read(0);
   }

   public Entity getEntity(PacketEvent event) {
      return this.getEntity(event.getPlayer().getWorld());
   }

   public void setEntityId(int value) {
      this.handle.getIntegers().write(0, value);
   }

   public double getVelocityX() {
      return (double)(Integer)this.handle.getIntegers().read(1) / 8000.0D;
   }

   public void setVelocityX(double value) {
      this.handle.getIntegers().write(1, (int)(value * 8000.0D));
   }

   public double getVelocityY() {
      return (double)(Integer)this.handle.getIntegers().read(2) / 8000.0D;
   }

   public void setVelocityY(double value) {
      this.handle.getIntegers().write(2, (int)(value * 8000.0D));
   }

   public double getVelocityZ() {
      return (double)(Integer)this.handle.getIntegers().read(3) / 8000.0D;
   }

   public void setVelocityZ(double value) {
      this.handle.getIntegers().write(3, (int)(value * 8000.0D));
   }

   static {
      TYPE = Server.ENTITY_VELOCITY;
   }
}
