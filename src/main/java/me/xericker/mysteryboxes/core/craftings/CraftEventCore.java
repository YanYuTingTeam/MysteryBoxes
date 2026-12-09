package me.xericker.mysteryboxes.core.craftings;

import java.util.Date;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.entity.Player;

public class CraftEventCore {
   public CraftEventCore(Player player, Box box) {
      tryCraft(player, box);
   }

   public static boolean tryCraft(Player player, Box box) {
      if (CraftTryResults.sendCraftFeedback(player, box)) return false;
      PlayerData data = PlayerDataManager.getPlayerData(player);
      if (!Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_DUST))) {
         data.setDust(data.getDust() - box.getCraftingSettings().requiredDust);
      }
      data.setBoxes(box, data.getBoxes(box) + 1);
      data.setStatistic(PlayerData.Statistic.BOXES_CRAFTED, data.getStatistic(PlayerData.Statistic.BOXES_CRAFTED) + 1);
      data.setLastCrafting(new Date());
      player.sendMessage(PlaceholderUtils.translate(player, box,
            LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_CRAFTED)));
      return true;
   }
}
