package me.xericker.mysteryboxes.menus.menus.earlyaccess;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.other.CustomHead;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class MenuEarlyAccess implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = 6;
            String menuTitle = "Early Access §c(Alpha Features)";
            MenuData menuData = MenuDataManager.getMenuData(player);
            Inventory menuInv = Bukkit.createInventory(null, menuRows * 9, menuTitle);

            for (MenuManager.MenuType menuType : menuData.getMenuTasks().keySet()) {
               if (menuData.getMenuTasks().get(menuType) != null) {
                  menuData.getMenuTasks().get(menuType).cancel();
               }
            }

            MenuManager.MenuType previousMenu = menuData.getCurrentMenuType();
            MenuDataManager.removeMenuData(player);
            player.openInventory(menuInv);
            menuData = MenuDataManager.getMenuData(player);
            menuData.setCurrentMenuType(MenuManager.MenuType.EARLY_ACCESS);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuEarlyAccess.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(Inventory inventory, Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      UUID targetPlayerId = player.getUniqueId();
      String greenHeadValue = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDMxMmNhNDYzMmRlZjVmZmFmMmViMGQ5ZDdjYzdiNTVhNTBjNGUzOTIwZDkwMzcyYWFiMTQwNzgxZjVkZmJjNCJ9fX0=";
      String redHeadValue = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmViNTg4YjIxYTZmOThhZDFmZjRlMDg1YzU1MmRjYjA1MGVmYzljYWI0MjdmNDYwNDhmMThmYzgwMzQ3NWY3In19fQ==";
      List<String> targetPlayerIconLore = new ArrayList<>();
      targetPlayerIconLore.add("§7Status: " + (player != null ? "§aONLINE" : "§cOFFLINE"));
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Mystery Boxes: §f{BOXES_AVAILABLE}"));
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Mystery Dust: §f{DUST_AVAILABLE}"));
      targetPlayerIconLore.add("");
      targetPlayerIconLore.add("§aOpening Statistics");
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Total Openings: §f{STATISTIC_BOXES_OPENED}"));
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Last Opening: §f{STATISTIC_LAST_OPENING}"));
      targetPlayerIconLore.add("");
      targetPlayerIconLore.add("§aCrafting Statistics");
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Total Craftings: §f{STATISTIC_BOXES_CRAFTED}"));
      targetPlayerIconLore.add(PlaceholderUtils.translate(targetPlayerId, "§7Last Crafting: §f{STATISTIC_LAST_CRAFTING}"));
      ItemStack targetPlayerIcon = ItemStackUtils.getPlayerHead(targetPlayerId, 1, true);
      ItemStackUtils.setItemStackName(targetPlayerIcon, "§a" + player.getName() + "'s Statistics");
      ItemStackUtils.setItemStackLore(targetPlayerIcon, targetPlayerIconLore);
      inventory.setItem(13, targetPlayerIcon);
      String lockOpeningName = "§eSetting: §aLock Opening";
      List<String> lockOpeningLore = new ArrayList<>();
      lockOpeningLore.add("");
      lockOpeningLore.add("§7Decide whether the player");
      lockOpeningLore.add("§7can open boxes or not.");
      lockOpeningLore.add("");
      lockOpeningLore.add("§cOnce Locked: §7the player will");
      lockOpeningLore.add("§7receive a notification that");
      lockOpeningLore.add("§7they no longer can open boxes.");
      lockOpeningLore.add("");
      lockOpeningLore.add("§eClick to §c§lLock");
      ItemStack lockOpeningIcon = CustomHead.headFromBase64(greenHeadValue);
      ItemStackUtils.setItemStackName(lockOpeningIcon, lockOpeningName);
      ItemStackUtils.setItemStackLore(lockOpeningIcon, lockOpeningLore);
      inventory.setItem(30, lockOpeningIcon);
      String lockCraftingName = "§eSetting: §aLock Crafting";
      List<String> lockCraftingLore = new ArrayList<>();
      lockCraftingLore.add("");
      lockCraftingLore.add("§7Decide whether the player");
      lockCraftingLore.add("§7can craft boxes or not.");
      lockCraftingLore.add("");
      lockCraftingLore.add("§cOnce Locked: §7the player will");
      lockCraftingLore.add("§7receive a notification that");
      lockCraftingLore.add("§7they no longer can craft boxes.");
      lockCraftingLore.add("");
      lockCraftingLore.add("§eClick to §c§lLock");
      ItemStack lockCraftingIcon = CustomHead.headFromBase64(greenHeadValue);
      ItemStackUtils.setItemStackName(lockCraftingIcon, lockCraftingName);
      ItemStackUtils.setItemStackLore(lockCraftingIcon, lockCraftingLore);
      inventory.setItem(31, lockCraftingIcon);
      String lockVaultsName = "§eSetting: §aLock Vaults";
      List<String> lockVaultsLore = new ArrayList<>();
      lockVaultsLore.add("");
      lockVaultsLore.add("§7Decide whether the player");
      lockVaultsLore.add("§7can open vaults or not.");
      lockVaultsLore.add("");
      lockVaultsLore.add("§cOnce Locked:");
      lockVaultsLore.add("§7The player won't be able");
      lockVaultsLore.add("to open any vault located");
      lockVaultsLore.add("on the server");
      lockVaultsLore.add("Their hologram will no longer");
      lockVaultsLore.add("be displayed to them");
      lockVaultsLore.add("");
      lockVaultsLore.add("§eClick to §c§lLock");
      ItemStack lockVaultsIcon = CustomHead.headFromBase64(greenHeadValue);
      ItemStackUtils.setItemStackName(lockVaultsIcon, lockVaultsName);
      ItemStackUtils.setItemStackLore(lockVaultsIcon, lockVaultsLore);
      inventory.setItem(32, lockVaultsIcon);
   }
}
