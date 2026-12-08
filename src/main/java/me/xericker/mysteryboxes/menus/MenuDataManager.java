package me.xericker.mysteryboxes.menus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;

public class MenuDataManager {
   private static List<MenuData> menuDataList = new ArrayList<>();

   public static List<MenuData> getMenuDataList() {
      return menuDataList;
   }

   public static MenuData getMenuData(Player player) {
      return getMenuData(player.getUniqueId());
   }

   public static MenuData getMenuData(UUID playerId) {
      for (MenuData menuData : getMenuDataList()) {
         if (menuData.getPlayerId().equals(playerId)) {
            return menuData;
         }
      }

      menuDataList.add(new MenuData(playerId));
      return getMenuData(playerId);
   }

   public static void removeMenuData(Player player) {
      removeMenuData(player.getUniqueId());
   }

   public static void removeMenuData(UUID playerId) {
      for (int i = 0; i < getMenuDataList().size(); i++) {
         MenuData menuData = getMenuDataList().get(i);
         if (menuData.getPlayerId().equals(playerId)) {
            getMenuDataList().remove(menuData);
         }
      }
   }
}
