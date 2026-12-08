package me.xericker.mysteryboxes.core.boxes.manager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.ConfigAPI;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;

public class BoxManager {
   private static List<Box> boxList = new ArrayList<>();

   public static List<Box> getBoxList() {
      return boxList;
   }

   public static Box getBox(String boxId) {
      for (Box box : getBoxList()) {
         if (box.getBoxId().equalsIgnoreCase(boxId)) {
            return box;
         }
      }

      return null;
   }

   public static void registerBoxes() {
      boxList.clear();
      File file = new File(Main.getPlugin().getDataFolder() + "/mystery-boxes");
      if (!file.exists()) {
         file.mkdirs();
      }

      boolean generateCommonBox = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.DEFAULT_CONFIG_GENERATE_COMMON_BOX));
      if (generateCommonBox) {
         ConfigAPI.registerConfig("common-box", "common-box.yml", Main.getPlugin().getDataFolder().getPath() + "/mystery-boxes", true, Main.getPlugin());
      }

      boolean generateRareBox = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.DEFAULT_CONFIG_GENERATE_RARE_BOX));
      if (generateRareBox) {
         ConfigAPI.registerConfig("rare-box", "rare-box.yml", Main.getPlugin().getDataFolder().getPath() + "/mystery-boxes", true, Main.getPlugin());
      }

      boolean generateEpicBox = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.DEFAULT_CONFIG_GENERATE_EPIC_BOX));
      if (generateEpicBox) {
         ConfigAPI.registerConfig("epic-box", "epic-box.yml", Main.getPlugin().getDataFolder().getPath() + "/mystery-boxes", true, Main.getPlugin());
      }

      boolean generateCraftedBox = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.DEFAULT_CONFIG_GENERATE_CRAFTED_BOX));
      if (generateCraftedBox) {
         ConfigAPI.registerConfig("crafted-box", "crafted-box.yml", Main.getPlugin().getDataFolder().getPath() + "/mystery-boxes", true, Main.getPlugin());
      }

      if (file.listFiles() != null) {
         for (File boxFile : file.listFiles()) {
            String boxId = boxFile.getName();
            boxId = boxId.replace(".yml", "");
            boxId = boxId.replace(" ", "_");
            boxId = boxId.toLowerCase();
            if (getBox(boxId) != null) {
               Main.getPlugin().getLogger().log(Level.INFO, "| THE MYSTERY BOX  '" + boxId + "' IS ALREADY REGISTERED!");
            } else {
               ConfigAPI.registerConfig(boxId, boxId + ".yml", Main.getPlugin().getDataFolder().getPath() + "/mystery-boxes", false, Main.getPlugin());
               Box box = new Box(boxId, ConfigAPI.getConfig(boxId).getFileConfig());
               if (box.getBoxStatus() == Box.BoxStatus.INVALID_BOX_SETTINGS) {
                  Main.getPlugin().getLogger().log(Level.INFO, "| THE MYSTERY BOX  '" + boxId + "' IS INVALID!");
               } else {
                  boxList.add(box);
               }
            }
         }
      }
   }
}
