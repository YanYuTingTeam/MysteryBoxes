package me.xericker.mysteryboxes.core.boxfinder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.ConfigAPI;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;

public class BoxFinderManager {
   private static final List<BoxFinder> boxFinderList = new ArrayList<>();

   public static List<BoxFinder> getBoxFinderList() {
      return boxFinderList;
   }

   public static BoxFinder getBoxFinder(String boxFinderId) {
      for (BoxFinder boxFinder : boxFinderList) {
         if (boxFinder.getBoxId().equalsIgnoreCase(boxFinderId)) {
            return boxFinder;
         }
      }

      return null;
   }

   public static void registerBoxFinders() {
      boxFinderList.clear();
      File file = new File(Main.getPlugin().getDataFolder() + "/box-finders");
      if (!file.exists()) {
         file.mkdirs();
      }

      boolean generateExampleBoxFinder = Boolean.parseBoolean(
         ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.DEFAULT_CONFIG_GENERATE_EXAMPLE_BOX_FINDER)
      );
      if (generateExampleBoxFinder) {
         ConfigAPI.registerConfig(
            "example-box-finder", "example-box-finder.yml", Main.getPlugin().getDataFolder().getPath() + "/box-finders", true, Main.getPlugin()
         );
      }

      if (file.listFiles() != null) {
         for (File boxFinderFile : file.listFiles()) {
            String boxFinderId = boxFinderFile.getName();
            boxFinderId = boxFinderId.replace(".yml", "");
            boxFinderId = boxFinderId.replace(" ", "_");
            boxFinderId = boxFinderId.toLowerCase();
            if (getBoxFinder(boxFinderId) != null) {
               Main.getPlugin().getLogger().log(Level.INFO, "| THE BOX FINDER  '" + boxFinderId + "' IS ALREADY REGISTERED!");
            } else {
               ConfigAPI.registerConfig(boxFinderId, boxFinderId + ".yml", Main.getPlugin().getDataFolder().getPath() + "/box-finders", false, Main.getPlugin());
               BoxFinder boxFinder = new BoxFinder(boxFinderId, ConfigAPI.getConfig(boxFinderId).getFileConfig());
               boxFinderList.add(boxFinder);
            }
         }
      }
   }
}
