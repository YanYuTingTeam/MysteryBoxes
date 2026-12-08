package me.xericker.mysteryboxes.commands.commands;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.mysql.MySQLSync;
import me.xericker.mysteryboxes.other.RandomCollection;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteRoot {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      String function = args[1].toLowerCase();
      if (!CommandUtils.hasPermission(commandSender, function, true)) {
         return false;
      } else {
         Date date = new Date();
         DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy HH:mm:ss");
         commandSender.sendMessage("§eRoot Command | " + dateFormat.format(date));
         if (function.equalsIgnoreCase("testpercentage")) {
            Box box = BoxManager.getBox(args[2]);
            int boxesToOpen = Integer.parseInt(args[3]);
            commandSender.sendMessage("§7Test: §aBOX PERCENTAGE");
            commandSender.sendMessage("");
            commandSender.sendMessage("§7boxName = §f" + ChatColor.stripColor(box.getBoxSettings().boxName));
            commandSender.sendMessage("§7boxId = §f" + box.getBoxId());
            commandSender.sendMessage("§7boxesToOpen = §f" + boxesToOpen);
            List<BoxLoot> boxLoots = new ArrayList<>(box.getBoxLoots().keySet());
            RandomCollection<BoxLoot> randomCollection = new RandomCollection<>();

            for (BoxLoot boxLoot : boxLoots) {
               randomCollection.add(boxLoot.getLootSettings().lootChance, boxLoot);
            }

            Map<BoxLoot, Integer> boxLootAmounts = new HashMap<>();

            for (int i = 0; i < boxesToOpen; i++) {
               BoxLoot boxLoot = randomCollection.next();
               boxLootAmounts.put(boxLoot, boxLootAmounts.getOrDefault(boxLoot, 0) + 1);
            }

            commandSender.sendMessage("");

            for (BoxLoot boxLoot : boxLootAmounts.keySet()) {
               commandSender.sendMessage(
                  "§f• §r"
                     + boxLoot.getLootSettings().lootName
                     + " §7(Chance: §f"
                     + boxLoot.getLootSettings().lootChance
                     + "%§7) (Amount: §f"
                     + boxLootAmounts.get(boxLoot)
                     + "§7)"
               );
            }
         }

         if (function.equalsIgnoreCase("testplaytime")) {
            int pointsThreshold = Integer.parseInt(args[2]);
            int skipPointsChance = Integer.parseInt(args[3]);
            int halfPointsChance = Integer.parseInt(args[4]);
            int doublePointsChance = Integer.parseInt(args[5]);
            commandSender.sendMessage("§7Test: §aBOX FINDER PLAYTIME");
            commandSender.sendMessage("");
            commandSender.sendMessage("§7pointsThreshold = §f" + pointsThreshold);
            commandSender.sendMessage("§7skipPointsChance = §f" + skipPointsChance);
            commandSender.sendMessage("§7halfPointsChance = §f" + halfPointsChance);
            commandSender.sendMessage("§7doublePointsChance = §f" + doublePointsChance);
            commandSender.sendMessage("");
            int totalTime = 0;
            double totalPoints = 0.0;
            int skippedPoints = 0;
            int halvedPoints = 0;
            int doubledPoints = 0;

            while (totalPoints < pointsThreshold) {
               double pointsToAdd = 5.0;
               int skipPointsRandomChance = Main.getRandom().nextInt(100) + 1;
               int halfPointsRandomChance = Main.getRandom().nextInt(100) + 1;
               int doublePointsRandomChance = Main.getRandom().nextInt(100) + 1;
               if (skipPointsRandomChance <= skipPointsChance) {
                  pointsToAdd = 0.0;
                  skippedPoints++;
               }

               if (halfPointsRandomChance <= halfPointsChance) {
                  pointsToAdd /= 2.0;
                  halvedPoints++;
               }

               if (doublePointsRandomChance <= doublePointsChance) {
                  pointsToAdd *= 2.0;
                  doubledPoints++;
               }

               totalTime += 5;
               totalPoints += pointsToAdd;
            }

            commandSender.sendMessage("§7To reach §f" + pointsThreshold + " §7playtime");
            commandSender.sendMessage("§7points, it took §a" + totalTime + "s");
            commandSender.sendMessage("");
            commandSender.sendMessage("§7Points Skipped: §f" + skippedPoints);
            commandSender.sendMessage("§7Points Halved: §f" + halvedPoints);
            commandSender.sendMessage("§7Points Doubled: §f" + doubledPoints);
         }

         if (function.equalsIgnoreCase("resetopenlimit")) {
            PlayerData playerData = PlayerDataManager.getPlayerData((Player)commandSender);
            playerData.setOpenLimit(1);
            commandSender.sendMessage("§aYour OPEN LIMIT has been reset.");
         }

         if (function.equalsIgnoreCase("maxopenlimit")) {
            PlayerData playerData = PlayerDataManager.getPlayerData((Player)commandSender);
            playerData.setOpenLimit(9);
            commandSender.sendMessage("§aYour OPEN LIMIT has been maxed out.");
         }

         if (function.equalsIgnoreCase("pdclear")) {
            PlayerDataManager.getPlayerDataList().clear();
            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lPLAYER DATA");
            commandSender.sendMessage("§7ROOT: §rCleared!");
         }

         if (function.equalsIgnoreCase("pdsize")) {
            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lPLAYER DATA");
            commandSender.sendMessage("§7ROOT: §rSize: " + PlayerDataManager.getPlayerDataList().size());
         }

         if (function.equalsIgnoreCase("lhclear")) {
            for (PlayerData playerData : PlayerDataManager.getPlayerDataList()) {
               playerData.getLootHistoryList().clear();
            }

            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lLOOT HISTORY");
            commandSender.sendMessage("§7ROOT: §rCleared!");
         }

         if (function.equalsIgnoreCase("lhsize")) {
            int lootHistorySize = 0;

            for (PlayerData playerData : PlayerDataManager.getPlayerDataList()) {
               lootHistorySize += playerData.getLootHistoryList().size();
            }

            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lLOOT HISTORY");
            commandSender.sendMessage("§7ROOT: §rSize: " + lootHistorySize);
         }

         if (function.equalsIgnoreCase("dbload")) {
            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lREMOTE DB");
            commandSender.sendMessage("§7ROOT: §rSyncing...");

            for (Player player2 : Bukkit.getOnlinePlayers()) {
               MySQLSync MySQLSync = new MySQLSync(player2.getUniqueId());
               MySQLSync.loadDataAsync();
            }

            commandSender.sendMessage("§7ROOT: §rComplete!");
         }

         if (function.equalsIgnoreCase("dbsave")) {
            commandSender.sendMessage("");
            commandSender.sendMessage("§7ROOT: §c§lREMOTE DB");
            commandSender.sendMessage("§7ROOT: §rSyncing...");

            for (Player player2 : Bukkit.getOnlinePlayers()) {
               MySQLSync MySQLSync = new MySQLSync(player2.getUniqueId());
               MySQLSync.saveDataAsync();
            }

            commandSender.sendMessage("§7ROOT: §rComplete!");
         }

         if (function.equalsIgnoreCase("dbstatus")) {
            try {
               commandSender.sendMessage("§fMain.getMySQLConnection() == null §7result §a" + (Main.getMySQLConnection() == null));
               if (Main.getMySQLConnection() != null) {
                  commandSender.sendMessage("§fgetConnection() == null §7result §a" + (Main.getMySQLConnection().getConnection() == null));
                  commandSender.sendMessage("§fgetConnectionStatus().name() §7result §a" + Main.getMySQLConnection().getConnectionStatus().name());
                  commandSender.sendMessage("§fgetConnection().isClosed() §7result §a" + Main.getMySQLConnection().getConnection().isClosed());
                  commandSender.sendMessage("§fgetConnection().isReadOnly() §7result §a" + Main.getMySQLConnection().getConnection().isReadOnly());
               }
            } catch (Exception var20) {
               commandSender.sendMessage("");
               commandSender.sendMessage("§aGRANTED THE ROOT ACCESS FOR (§e" + function.toUpperCase() + "§a)");
               commandSender.sendMessage("§cAN UNEXPECTED ERROR HAS OCCURRED");
               commandSender.sendMessage("");
            }
         }

         return false;
      }
   }
}
