package me.xericker.mysteryboxes.core.boxes.manager.data;

import org.bukkit.Particle;

public class ParticleObject {
   private Particle particle;
   private float offsetX;
   private float offsetY;
   private float offsetZ;
   private float speed;
   private int amount;

   private ParticleObject(Particle particle, float offsetX, float offsetY, float offsetZ, float speed, int amount) {
      this.particle = particle;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.offsetZ = offsetZ;
      this.speed = speed;
      this.amount = amount;
   }

   public Particle getParticle() {
      return this.particle;
   }

   public float getOffsetX() {
      return this.offsetX;
   }

   public float getOffsetY() {
      return this.offsetY;
   }

   public float getOffsetZ() {
      return this.offsetZ;
   }

   public float getSpeed() {
      return this.speed;
   }

   public int getAmount() {
      return this.amount;
   }
}
