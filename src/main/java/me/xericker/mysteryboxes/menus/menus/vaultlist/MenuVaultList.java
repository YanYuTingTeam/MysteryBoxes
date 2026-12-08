package me.xericker.mysteryboxes.menus.menus.vaultlist;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.VaultListInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologram;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuVaultList implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.MENU_ROWS));
            String menuTitle = VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.VAULT_LIST);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuVaultList.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean goBackIconEnabled = Boolean.parseBoolean(VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.GO_BACK_ICON_ENABLED));
      final MenuIconBuilder previousPageIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_LIST), "icon-go-back"
      );
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(
         VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.PREVIOUS_MENU_ICON_ENABLED)
      );
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_LIST), "icon-previous-menu"
      );
      BukkitTask bukkitTask = (new BukkitRunnable() {
            public void run() {
               inventory.clear();
               int slot = 0;

               for (Vault vault : VaultManager.getVaultList()) {
                  List<String> lore = new ArrayList<>();
                  DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                  lore.add(
                     "§f• "
                        + vault.getLocation().getWorld().getName()
                        + " §7(x:"
                        + vault.getLocation().getBlockX()
                        + " y:"
                        + vault.getLocation().getBlockY()
                        + " z:"
                        + vault.getLocation().getBlockZ()
                        + ")"
                  );
                  lore.add("");
                  lore.add("§7Hologram Example:");
                  if (!vault.getHolograms().isEmpty()) {
                     VaultHologram vaultHologram = vault.getHolograms().get(0);
                     List<ArmorStand> mysteryHolograms = vaultHologram.getHolograms();
                     if (!mysteryHolograms.isEmpty()) {
                        for (int i = 1; i < mysteryHolograms.size() + 1; i++) {
                           lore.add("§8#" + i + " §r" + mysteryHolograms.get(mysteryHolograms.size() - i).getCustomName());
                        }
                     } else {
                        lore.add("§f• §cUnavailable");
                     }
                  }

                  lore.add("");
                  lore.add("§7Material: §f" + vault.getLocation().getBlock().getType());
                  lore.add("§7Data: §f" + vault.getLocation().getBlock().getData());
                  lore.add("");
                  lore.add("§7Creation Date:");
                  lore.add("§f• " + dateFormat.format(vault.getCreationDate()));
                  ItemStack mysteryVaultIcon = ItemStackUtils.getItemStack(Material.ENDER_CHEST, slot + 1, true, "§7Location:", lore);
                  inventory.setItem(slot, mysteryVaultIcon);
                  if (++slot == inventory.getSize() - 9) {
                     break;
                  }
               }

               if (goBackIconEnabled) {
                  previousPageIcon.build();
               }

               if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
                  previousMenuIcon.build();
               }
            }
         })
         .runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.VAULT_LIST, bukkitTask);
   }
}
