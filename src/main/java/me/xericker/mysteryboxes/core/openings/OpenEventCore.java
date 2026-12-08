package me.xericker.mysteryboxes.core.openings;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.other.CustomHead;
import me.xericker.mysteryboxes.other.RandomCollection;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistoryManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class OpenEventCore {
   public static void openBox(Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      Box box = playerData.getBoxToOpen();
      int amount = playerData.getBoxesToOpen();
      playerData.setBoxToOpen(null);
      playerData.setBoxesToOpen(0);
      me.xericker.mysteryboxes.classic.ClassicOpening.start(player, box, amount);
   }

   public static void updateBox(ArmorStand boxEntity, OpenEventCore.BoxEntityUpdate boxEntityUpdate, Box box, BoxLoot boxLoot) {
      if (boxEntity != null && boxEntityUpdate != null && box != null && boxLoot != null) {
         Box.AnimationSettings animationSettings = box.getAnimationSettings();
         BoxLoot.AnimationSettings lootAnimationSettings = boxLoot.getAnimationSettings();
         boolean playerHead = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
            ? box.getAnimationSettings().firstStateBoxPlayerHead
            : boxLoot.getAnimationSettings().secondStateBoxPlayerHead;
         boolean customPlayerHead = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
            ? box.getAnimationSettings().firstStateBoxCustomHead
            : boxLoot.getAnimationSettings().secondStateBoxCustomHead;
         ItemStack itemStack;
         if (playerHead) {
            String playerName = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
               ? animationSettings.firstStateBoxPlayerHeadOwner
               : lootAnimationSettings.secondStateBoxPlayerHeadOwner;
            itemStack = ItemStackUtils.getPlayerHead(playerName, 1, true, null, null);
         } else if (customPlayerHead) {
            String playerHeadValue = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
               ? animationSettings.firstStateBoxCustomHeadValue
               : lootAnimationSettings.secondStateBoxCustomHeadValue;
            itemStack = CustomHead.headFromBase64(playerHeadValue);
         } else {
            Material material = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
               ? animationSettings.firstStateBoxType
               : lootAnimationSettings.secondStateBoxType;
            byte data = boxEntityUpdate == OpenEventCore.BoxEntityUpdate.FIRST_STATE
               ? animationSettings.firstStateBoxData
               : lootAnimationSettings.secondStateBoxData;
            itemStack = ItemStackUtils.getItemStack(material, 1, data, true, null, null);
         }

         if (boxEntity.getEquipment() != null) {
            boxEntity.getEquipment().setHelmet(itemStack);
         }
      } else {
         if (boxEntity != null && boxEntity.getEquipment() != null) {
            boxEntity.getEquipment().setHelmet(null);
         }
      }
   }

   public static void updateEntity(ArmorStand boxEntity) {
      updateEntity(boxEntity, null);
   }

   public static void updateEntity(ArmorStand boxEntity, String customName) {
      boxEntity.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
      boxEntity.setRemoveWhenFarAway(false);
      boxEntity.setGravity(false);
      boxEntity.setVisible(false);
      boxEntity.setMarker(false);
      boxEntity.setCollidable(false);
      if (customName != null) {
         boxEntity.setCustomName(customName);
         boxEntity.setCustomNameVisible(true);
      }
   }

   public static List<BoxLoot> getBoxLoots(Box box, int boxesToOpen) {
      List<BoxLoot> boxLoots = new ArrayList<>();
      List<BoxLoot> randomBoxLoots = new ArrayList<>(box.getBoxLoots().keySet());
      RandomCollection<BoxLoot> randomCollection = new RandomCollection<>();

      for (BoxLoot boxLoot : randomBoxLoots) {
         randomCollection.add(boxLoot.getLootSettings().lootChance, boxLoot);
      }

      for (int i = 0; i < boxesToOpen; i++) {
         boxLoots.add(randomCollection.next());
      }

      return boxLoots;
   }

   public static void lootMessages(Player player, Box box, BoxLoot boxLoot) {
      if (boxLoot.getMessageSettings().enabled) {
         for (String message : boxLoot.getMessageSettings().messages) {
            message = PlaceholderUtils.translate(player, box, boxLoot, message);
            player.sendMessage(message);
         }
      }
   }

   public static void lootBroadcasts(Player player, Box box, BoxLoot boxLoot) {
      if (boxLoot.getBroadcastSettings().enabled) {
         boolean broadcastToPlayer = boxLoot.getBroadcastSettings().broadcastToPlayer;

         for (String message : boxLoot.getBroadcastSettings().broadcasts) {
            message = PlaceholderUtils.translate(player, box, boxLoot, message);

            for (Player player2 : Bukkit.getOnlinePlayers()) {
               if (broadcastToPlayer || player2 != player) {
                  player2.sendMessage(message);
               }
            }
         }
      }
   }

   public static void lootCommands(Player player, Box box, BoxLoot boxLoot) {
      if (boxLoot.getCommandSettings().enabled) {
         boolean executeAsPlayer = boxLoot.getCommandSettings().executeAsPlayer;

         for (String command : boxLoot.getCommandSettings().commands) {
            command = PlaceholderUtils.translate(player, box, boxLoot, command);
            if (executeAsPlayer) {
               player.performCommand(command);
            } else {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
         }
      }
   }

   public static void saveLootHistory(Player player, Box box, BoxLoot boxLoot) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      LootHistoryManager.createNewData(
         playerData, box.getBoxId(), box.getIconSettings().iconType, boxLoot.getLootSettings().lootName, box.getBoxSettings().boxName
      );
   }

   public static enum BoxEntityUpdate {
      FIRST_STATE,
      SECOND_STATE;
   }
}
