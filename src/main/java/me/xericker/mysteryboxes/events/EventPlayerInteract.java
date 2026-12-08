package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class EventPlayerInteract implements Listener {
   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent event) {
      if ((event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_BLOCK) && event.getHand() == EquipmentSlot.HAND) {
         Player player = event.getPlayer();
         Block block = event.getClickedBlock();
         if (!block.isLiquid()) {
            Location blockLoc = block.getLocation();
            if (me.xericker.mysteryboxes.classic.ClassicVaultMode.interact(player, blockLoc)) {
               event.setCancelled(true);
            } else {
               if (VaultManager.getVault(blockLoc) != null) {
                  String openPermission = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_OPEN_PERMISSION);
                  if (!PermissionUtils.hasPermission(player, openPermission)) {
                     event.setCancelled(true);
                     return;
                  }

                  event.setCancelled(true);
                  if (event.getAction() == Action.RIGHT_CLICK_BLOCK) VaultManager.openVault(player, blockLoc);
               }
            }
         }
      }
   }
}
