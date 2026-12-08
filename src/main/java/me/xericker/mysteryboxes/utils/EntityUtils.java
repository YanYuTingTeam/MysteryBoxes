package me.xericker.mysteryboxes.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public class EntityUtils {
   public static List<Entity> getNearbyEntities(Location location, double radius) {
      return getNearbyEntities(location, new ArrayList<>(), radius);
   }

   public static List<Entity> getNearbyEntities(Location location, Entity ignoreEntity, double radius) {
      return getNearbyEntities(location, Collections.singletonList(ignoreEntity), radius);
   }

   public static List<Entity> getNearbyEntities(Location location, List<Entity> ignoreEntities, double radius) {
      List<Entity> entities = new ArrayList<>();

      for (Entity entity : location.getWorld().getEntities()) {
         if (!ignoreEntities.contains(entity) && entity.getLocation().distance(location) <= radius) {
            entities.add(entity);
         }
      }

      return entities;
   }
}
