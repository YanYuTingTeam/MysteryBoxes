package me.xericker.mysteryboxes.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.file.FileConfiguration;

public class LocationUtils {
   public static Location lookForLocation(Location location, BlockFace blockFace) {
      for (int i = 0; i < location.getWorld().getMaxHeight() && location.getBlock().isEmpty(); i++) {
         location.add(0.0, blockFace == BlockFace.UP ? 1.0 : -1.0, 0.0);
      }

      return location.add(0.0, blockFace == BlockFace.UP ? -1.0 : 1.0, 0.0);
   }

   public static Location lookForBlock(Location location, BlockFace blockFace) {
      return lookForLocation(location, blockFace).add(0.0, blockFace == BlockFace.UP ? 1.0 : -1.0, 0.0);
   }

   public static Location readLongFromConfig(FileConfiguration fileConfig, String path) {
      if (path.charAt(path.length() - 1) == '.') {
         path = path.substring(0, path.length() - 1);
      }

      World world = Bukkit.getWorld(fileConfig.getString(path + ".world"));
      if (world == null) {
         return null;
      } else {
         double x = fileConfig.getDouble(path + ".x");
         double y = fileConfig.getDouble(path + ".y");
         double z = fileConfig.getDouble(path + ".z");
         float yaw = (float)fileConfig.getDouble(path + ".yaw");
         float pitch = (float)fileConfig.getDouble(path + ".pitch");
         return new Location(world, x, y, z, yaw, pitch);
      }
   }

   public static void writeLongToConfig(FileConfiguration fileConfig, String path, Location location) {
      if (path.charAt(path.length() - 1) == '.') {
         path = path.substring(0, path.length() - 1);
      }

      fileConfig.set(path + ".w", location.getWorld().getName());
      fileConfig.set(path + ".x", location.getX());
      fileConfig.set(path + ".y", location.getY());
      fileConfig.set(path + ".z", location.getZ());
      fileConfig.set(path + ".y", location.getYaw());
      fileConfig.set(path + ".p", location.getPitch());
   }

   public static Location readShortFromConfig(FileConfiguration fileConfig, String path) {
      String[] strings = fileConfig.getString(path).split(";");
      return new Location(
         Bukkit.getWorld(strings[0]),
         Double.parseDouble(strings[1]),
         Double.parseDouble(strings[2]),
         Double.parseDouble(strings[3]),
         Float.parseFloat(strings[4]),
         Float.parseFloat(strings[5])
      );
   }

   public static void writeShortToConfig(FileConfiguration fileConfig, String path, Location location) {
      fileConfig.set(path, location.getWorld() + ";" + location.getX() + ";" + location.getY() + ";" + location.getZ() + ";" + location.getPitch());
   }

   public static List<Location> getCircle(Location location, double radius, int points) {
      List<Location> locations = new ArrayList<>();
      double increment = (Math.PI * 2) / points;

      for (int i = 0; i < points; i++) {
         double angle = i * increment;
         double x = location.getX() + Math.cos(angle) * radius;
         double z = location.getZ() + Math.sin(angle) * radius;
         locations.add(new Location(location.getWorld(), x, location.getY(), z));
      }

      return locations;
   }

   public static List<Block> getSphere(Location location, int radius) {
      List<Block> blocks = new ArrayList<>();
      int X = location.getBlockX();
      int Y = location.getBlockY();
      int Z = location.getBlockZ();
      int radiusSquared = radius * radius;

      for (int x = X - radius; x <= X + radius; x++) {
         for (int y = Y - radius; y <= Y + radius; y++) {
            for (int z = Z - radius; z <= Z + radius; z++) {
               if ((X - x) * (X - x) + (Z - z) * (Z - z) <= radiusSquared) {
                  blocks.add(location.getWorld().getBlockAt(x, y, z));
               }
            }
         }
      }

      return blocks;
   }

   public static List<Block> getCube(Location location, int radius) {
      List<Block> blocks = new ArrayList<>();
      int X = location.getBlockX() - radius / 2;
      int Y = location.getBlockY() - radius / 2;
      int Z = location.getBlockZ() - radius / 2;

      for (int x = X; x < X + radius; x++) {
         for (int y = Y; y < Y + radius; y++) {
            for (int z = Z; z < Z + radius; z++) {
               blocks.add(location.getWorld().getBlockAt(x, y, z));
            }
         }
      }

      return blocks;
   }
}
