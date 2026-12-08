package me.xericker.mysteryboxes.menus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitTask;

public class MenuData {
   private UUID playerId;
   private Inventory inventory;
   private String inventoryTitle;
   private int menuPage;
   private MenuManager.MenuType currentMenuType;
   private MenuManager.MenuType previousMenuType;
   private Map<Integer, Object> menuIcons = new HashMap<>();
   private Map<MenuManager.MenuType, BukkitTask> menuTasks = new HashMap<>();

   MenuData(UUID playerId) {
      this.playerId = playerId;
   }

   public UUID getPlayerId() {
      return this.playerId;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setInventory(Inventory inventory) {
      this.inventory = inventory;
   }

   public String getInventoryTitle() {
      return this.inventoryTitle;
   }

   public void setInventoryTitle(String inventoryTitle) {
      this.inventoryTitle = inventoryTitle;
   }

   public int getMenuPage() {
      return this.menuPage;
   }

   public void setMenuPage(int menuPage) {
      this.menuPage = menuPage;
   }

   public MenuManager.MenuType getCurrentMenuType() {
      return this.currentMenuType;
   }

   public void setCurrentMenuType(MenuManager.MenuType currentMenuType) {
      this.currentMenuType = currentMenuType;
   }

   public MenuManager.MenuType getPreviousMenuType() {
      return this.previousMenuType;
   }

   public void setPreviousMenuType(MenuManager.MenuType previousMenuType) {
      this.previousMenuType = previousMenuType;
   }

   public Map<Integer, Object> getMenuIcons() {
      return this.menuIcons;
   }

   public Map<MenuManager.MenuType, BukkitTask> getMenuTasks() {
      return this.menuTasks;
   }
}
