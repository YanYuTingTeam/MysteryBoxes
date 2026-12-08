package me.xericker.mysteryboxes.core.vaults;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.LocationUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class VaultManager {
   private static List<Vault> vaultList = new ArrayList<>();

   public static List<Vault> getVaultList() {
      return vaultList;
   }

   public static Vault getVault(Location location) {
      for (Vault vault : getVaultList()) {
         if (vault.getLocation().getWorld().equals(location.getWorld()) && vault.getLocation().getBlockX() == location.getBlockX()
            && vault.getLocation().getBlockY() == location.getBlockY()
            && vault.getLocation().getBlockZ() == location.getBlockZ()) {
            return vault;
         }
      }

      return null;
   }

   public static void registerVaults() {
      Map<Location, Vault> previous = new java.util.HashMap<>();
      for (Vault vault : vaultList) previous.put(vault.getLocation(), vault);
      vaultList.clear();
      FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.VAULTS);
      if (configFile != null && !configFile.getKeys(false).isEmpty()) {
         for (String vaultId : configFile.getKeys(false)) {
            Location location = readLocation(vaultId);
            Date creationDate = readCreationDate(vaultId);
            if (location != null && creationDate != null && getVault(location) == null) {
               boolean nearbyVaultFound = false;

               for (Block block : LocationUtils.getCube(location, 7)) {
                  if (getVault(block.getLocation()) != null) {
                     nearbyVaultFound = true;
                     break;
                  }
               }

               if (!nearbyVaultFound) {
                  Vault previousVault = previous.get(location);
                  vaultList.add(previousVault == null ? new Vault(location, creationDate) : previousVault);
               }
            }
         }
      }
   }

   public static boolean openVault(Player player, Location location) {
      if (getVault(location) == null) {
         return false;
      } else {
         PlayerData playerData = PlayerDataManager.getPlayerData(player);
         Vault vault = getVault(location);
         if (playerData.isBusyOpening()) {
            player.sendMessage(me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.get(
                  me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_DURING_OPENING));
            return true;
         }
         if (vault.isDuringOpening()) {
            player.sendMessage(me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.get(
                  me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.LanguageValue.VAULT_RELATED_VAULT_BUSY));
            return true;
         }
         playerData.setClickedVault(vault);
         me.xericker.mysteryboxes.classic.ClassicMenus.vault(player, vault);
         return true;
      }
   }

   public static void writeVault(Location location) {
      FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.VAULTS);
      if (configFile != null) {
         DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy,HH:mm:ss");
         String path = location.getWorld().getName() + ";" + location.getBlockX() + ";" + location.getBlockY() + ";" + location.getBlockZ();
         configFile.set(path + ".creation-date", dateFormat.format(Calendar.getInstance().getTime()));
      }
   }

   public static void eraseVault(Location location) {
      FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.VAULTS);
      if (configFile != null) {
         String path = location.getWorld().getName() + ";" + location.getBlockX() + ";" + location.getBlockY() + ";" + location.getBlockZ();
         configFile.set(path, null);
      }
   }

   public static Date readCreationDate(String vaultId) {
      try {
         FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.VAULTS);
         DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy,HH:mm:ss");
         return dateFormat.parse(configFile.getString(vaultId + ".creation-date"));
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   public static Location readLocation(String string) {
      String[] vaultIdParts = string.split(";");
      return Bukkit.getWorld(vaultIdParts[0]) == null
         ? null
         : new Location(
            Bukkit.getWorld(vaultIdParts[0]), Integer.parseInt(vaultIdParts[1]), Integer.parseInt(vaultIdParts[2]), Integer.parseInt(vaultIdParts[3])
         );
   }
}
