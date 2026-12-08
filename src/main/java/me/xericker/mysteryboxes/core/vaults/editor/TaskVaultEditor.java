package me.xericker.mysteryboxes.core.vaults.editor;

import java.util.Arrays;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.other.ColorAnimation;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TaskVaultEditor extends BukkitRunnable {
   private ColorAnimation colorAnimation = new ColorAnimation(Arrays.asList(ChatColor.GREEN, ChatColor.DARK_GREEN));

   public TaskVaultEditor() {
      this.runTaskTimer(Main.getPlugin(), 0L, 20L);
   }

   public void run() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         PlayerData playerData = PlayerDataManager.getPlayerData(player);
         if (playerData.isVaultEditor()) {
            MessageUtils.sendActionBar(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.1F, 2.0F, "Mystery Vault Editor: " + this.colorAnimation.next() + "§lON");
         }
      }
   }
}
