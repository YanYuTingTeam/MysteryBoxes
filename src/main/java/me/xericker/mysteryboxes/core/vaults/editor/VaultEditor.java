package me.xericker.mysteryboxes.core.vaults.editor;

import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologramManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.LocationUtils;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public class VaultEditor {
   public static void enableEditor(Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      playerData.setVaultEditor(true);
      MessageUtils.sendMessage(player, Sound.BLOCK_NOTE_PLING, 1.0F, 2.0F, "§dMysteryBoxes§8> §eMystery Vault Editor: §a§lON");
   }

   public static void disableEditor(Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      playerData.setVaultEditor(false);
      MessageUtils.sendMessage(player, Sound.BLOCK_NOTE_BASS, 1.0F, 2.0F, "§dMysteryBoxes§8> §eMystery Vault Editor: §c§lOFF");
   }

   public static void createVault(Player player, Location location) {
      for (Block block : LocationUtils.getCube(location, 7)) {
         if (VaultManager.getVault(block.getLocation()) != null) {
            player.sendMessage("§cA Mystery Vault is already nearby.");
            return;
         }
      }
      VaultManager.writeVault(location);
      saveVaults();
      player.sendMessage("§aMystery Vault created.");
   }

   public static void removeVault(Player player, Location location) {
      me.xericker.mysteryboxes.core.vaults.Vault vault = VaultManager.getVault(location);
      if (vault == null || vault.isDuringOpening() || vault.isDuringCrafting()) {
         player.sendMessage("§cSelect an idle Mystery Vault.");
         return;
      }
      for (me.xericker.mysteryboxes.core.vaults.holograms.VaultHologram display : new java.util.ArrayList<>(vault.getHolograms())) {
         VaultHologramManager.unregisterHologram(display);
      }
      VaultManager.eraseVault(location);
      saveVaults();
      player.sendMessage("§aMystery Vault removed.");
   }

   private static void saveVaults() {
      ConfigInstanceManager.saveInstance(ConfigInstanceManager.ConfigInstance.VAULTS);
      VaultManager.registerVaults();
   }
}
