package me.xericker.mysteryboxes.playerdata.loothistory;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.inventory.ItemStack;

public class LootHistoryUtils {
   public static ItemStack getIcon(LootHistory lootHistory) {
      Date currentDate = new Date();
      Date acquireDate = lootHistory.getAcquireDate();
      long timeDifference = currentDate.getTime() - acquireDate.getTime();
      long timePassed = TimeUnit.SECONDS.convert(timeDifference, TimeUnit.MILLISECONDS);
      DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy HH:mm:ss");
      String name = "§7Box: §r" + lootHistory.getBoxName();
      List<String> lore = new ArrayList<>();
      lore.add("§7Loot: §r" + lootHistory.getLootName());
      lore.add("");
      lore.add("§7Acquired §f" + translateDateSyntax(getDateSyntax(timePassed), timePassed) + " ago");
      lore.add("§f" + dateFormat.format(lootHistory.getAcquireDate()));
      return ItemStackUtils.getItemStack(lootHistory.getIconType(), 1, true, name, lore);
   }

   private static String getDateSyntax(long timePassed) {
      String syntax;
      if (timePassed <= 59L) {
         syntax = "{SECONDS}s";
      } else if (timePassed <= 3599L) {
         syntax = "{MINUTES}m";
      } else if (timePassed <= 86399L) {
         syntax = "{HOURS}h {MINUTES}m";
      } else {
         syntax = "{DAYS}d";
      }

      return syntax;
   }

   private static String translateDateSyntax(String syntax, long timePassed) {
      long seconds = timePassed % 60L;
      long minutes = timePassed % 3600L / 60L;
      long hours = timePassed % 86400L / 3600L;
      long days = timePassed / 86400L;
      syntax = syntax.replace("{DAYS}", "" + days);
      syntax = syntax.replace("{HOURS}", "" + hours);
      syntax = syntax.replace("{MINUTES}", "" + minutes);
      return syntax.replace("{SECONDS}", "" + seconds);
   }
}
