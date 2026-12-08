package me.xericker.mysteryboxes.core.openings.shorter;

import java.util.List;
import me.xericker.mysteryboxes.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class OpenAnimationShort extends BukkitRunnable {
   private Player player;
   private ArmorStand boxEntity;
   private Location boxCurrentLoc;
   private double boxLocIncrease = 0.0;
   private int animationValue = 0;
   private double circleSize = 0.0;
   private int circleStep = 0;

   public OpenAnimationShort(Player player, ArmorStand boxEntity) {
      this.player = player;
      this.boxEntity = boxEntity;
      this.boxCurrentLoc = boxEntity.getLocation();
   }

   public void run() {
      this.animationValue++;
      if (this.animationValue <= 20) {
         Location newBoxLoc = this.boxCurrentLoc.clone();
         this.boxLocIncrease += 0.05;
         newBoxLoc.add(0.0, this.boxLocIncrease, 0.0);
         this.boxEntity.teleport(newBoxLoc);
      } else if (this.animationValue <= 60) {
         this.boxLocIncrease += 0.035;
         Location newBoxLoc = this.boxCurrentLoc.clone();
         newBoxLoc.add(0.0, this.boxLocIncrease, 0.0);
         if (this.animationValue <= 40) {
            this.circleSize += 0.07;
         } else {
            this.circleSize -= 0.075;
         }

         if (this.circleSize < 0.0) {
            this.circleSize = 0.0;
         }

         List<Location> teleportLocs = LocationUtils.getCircle(newBoxLoc, this.circleSize, 50);
         Location teleportLoc = teleportLocs.get(this.circleStep).clone();
         teleportLoc.setYaw(this.player.getLocation().getYaw() - 180.0F);
         this.boxEntity.teleport(teleportLoc);
         this.circleStep++;
         if (this.circleStep == teleportLocs.size()) {
            this.circleStep = 0;
         }
      } else {
         Location teleportLoc = this.boxEntity.getLocation();
         teleportLoc.setYaw(this.player.getLocation().getYaw() - 180.0F);
         this.boxEntity.teleport(teleportLoc);
      }
   }
}
