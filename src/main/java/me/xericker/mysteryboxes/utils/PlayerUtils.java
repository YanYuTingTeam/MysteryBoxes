package me.xericker.mysteryboxes.utils;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.google.common.collect.Lists;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

public class PlayerUtils {
   public static void cleansePlayer(Player player) {
      player.setHealthScale(20.0);
      player.setHealth(player.getHealthScale());
      player.setFoodLevel(20);
      player.setSaturation(player.getFoodLevel());
      player.setLevel(0);
      player.setExp(0.0F);
      player.setExhaustion(0.0F);
      player.setFireTicks(0);
      player.setFallDistance(0.0F);
      player.setNoDamageTicks(0);
      player.setSprinting(false);
      player.setAllowFlight(false);
      player.setFlying(false);
      player.setFlySpeed(0.1F);
      player.setWalkSpeed(0.2F);
      player.closeInventory();
      player.getInventory().clear();
      player.getInventory().setHeldItemSlot(0);
      player.getInventory().setHelmet(null);
      player.getInventory().setChestplate(null);
      player.getInventory().setLeggings(null);
      player.getInventory().setBoots(null);
      player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
      clearPlayerListHeaderFooter(player);
      player.setPlayerListName(player.getName());
      player.setDisplayName(player.getName());
      player.setGameMode(GameMode.SURVIVAL);
      player.setCompassTarget(player.getLocation());
      player.resetPlayerTime();
      player.resetPlayerWeather();
      player.resetTitle();

      for (PotionEffect potionEffect : player.getActivePotionEffects()) {
         player.removePotionEffect(potionEffect.getType());
      }
   }

   private static void clearPlayerListHeaderFooter(Player player) {
      ProtocolManager manager = ProtocolLibrary.getProtocolManager();
      PacketContainer packet = manager.createPacket(PacketType.Play.Server.PLAYER_LIST_HEADER_FOOTER);
      WrappedChatComponent empty = WrappedChatComponent.fromText("");
      packet.getChatComponents().write(0, empty).write(1, empty);
      try {
         manager.sendServerPacket(player, packet);
      } catch (InvocationTargetException ex) {
         throw new IllegalStateException("Could not reset the player list header and footer", ex);
      }
   }

   public static List<Player> getPlayers(World world) {
      List<Player> players = new ArrayList<>();
      if (world == null) {
         return players;
      } else {
         for (Entity entity : world.getEntities()) {
            if (entity instanceof Player) {
               players.add((Player)entity);
            }
         }

         return players;
      }
   }

   public static List<Player> getNearbyPlayers(Location location, double radius) {
      return getNearbyPlayers(location, new ArrayList<>(), radius);
   }

   public static List<Player> getNearbyPlayers(Location location, Player ignorePlayer, double radius) {
      return getNearbyPlayers(location, Collections.singletonList(ignorePlayer), radius);
   }

   public static List<Player> getNearbyPlayers(Location location, List<Player> ignorePlayers, double radius) {
      List<Player> players = new ArrayList<>();
      if (location.getWorld() == null) {
         return players;
      } else {
         for (Player player : getPlayers(location.getWorld())) {
            if (!ignorePlayers.contains(player) && player.getLocation().distance(location) <= radius) {
               players.add(player);
            }
         }

         return players;
      }
   }

   public static Player getNearestPlayer(Location location) {
      return getNearestPlayer(location, new ArrayList<>());
   }

   public static Player getNearestPlayer(Location location, Player ignorePlayer) {
      return getNearestPlayer(location, Collections.singletonList(ignorePlayer));
   }

   public static Player getNearestPlayer(Location location, List<Player> ignorePlayers) {
      Player nearest = null;
      if (location.getWorld() == null) {
         return null;
      } else {
         for (Player player : getPlayers(location.getWorld())) {
            if (!ignorePlayers.contains(player) && (nearest == null || player.getLocation().distance(location) < nearest.getLocation().distance(location))) {
               nearest = player;
            }
         }

         return nearest;
      }
   }

   public static HashMap<String, Integer> getScoreboardScores(List<String> scores) {
      HashMap<String, Integer> toReturn = new HashMap<>();
      scores = Lists.reverse(scores);
      int spaces = 1;

      for (int i = 0; i < scores.size(); i++) {
         StringBuilder score = new StringBuilder(scores.get(i));
         if (score.toString().isEmpty()) {
            for (int j = 0; j < spaces; j++) {
               score.append(" ");
            }

            spaces++;
         }

         toReturn.put(score.toString(), i + 1);
      }

      return toReturn;
   }
}
