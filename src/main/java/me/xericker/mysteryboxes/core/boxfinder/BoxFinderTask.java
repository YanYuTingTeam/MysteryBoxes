package me.xericker.mysteryboxes.core.boxfinder;

import java.util.concurrent.TimeUnit;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class BoxFinderTask extends BukkitRunnable {
   public void run() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         for (BoxFinder boxFinder : BoxFinderManager.getBoxFinderList()) {
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            long blockedTimeDifference = playerData.getBoxFinderPenalty(boxFinder) - System.currentTimeMillis();
            boolean blockedTriggerEvent = blockedTimeDifference > 0L;
            if (!blockedTriggerEvent) {
               double playTimePoints = 5.0;
               int skipPointsChance = Main.getRandom().nextInt(100) + 1;
               int halfPointsChance = Main.getRandom().nextInt(100) + 1;
               int doublePointsChance = Main.getRandom().nextInt(100) + 1;
               if (skipPointsChance <= boxFinder.getSkipPointsChance()) {
                  playTimePoints = 0.0;
               } else if (halfPointsChance <= boxFinder.getHalfPointsChance()) {
                  playTimePoints /= 2.0;
               } else if (doublePointsChance <= boxFinder.getDoublePointsChance()) {
                  playTimePoints *= 2.0;
               }

               playerData.setBoxFinderPlayTime(boxFinder, playerData.getBoxFinderPlayTime(boxFinder) + playTimePoints);
               if (!(playerData.getBoxFinderPlayTime(boxFinder) < boxFinder.getPointsThreshold())) {
                  playerData.setBoxFinderPlayTime(boxFinder, 0.0);
                  if (boxFinder.getPointsPenalty() > 0L) {
                     long pointsPenalty = System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(boxFinder.getPointsPenalty(), TimeUnit.SECONDS);
                     playerData.setBoxFinderPenalty(boxFinder, pointsPenalty);
                  }

                  Box box = BoxManager.getBox(boxFinder.getBoxId());
                  if (box != null) {
                     playerData.setBoxes(box, playerData.getBoxes(box) + 1);
                     if (boxFinder.isFindTitleEnabled()) {
                        MessageUtils.sendTitle(player, 0, 60, 20, boxFinder.getFindTitleTop(), boxFinder.getFindTitleBottom());
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_PLING, 1.0F, 2.0F);
                     }
                  }
               }
            }
         }
      }
   }
}
