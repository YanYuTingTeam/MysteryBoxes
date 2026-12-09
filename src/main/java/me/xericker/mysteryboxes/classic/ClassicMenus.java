package me.xericker.mysteryboxes.classic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.PermissionUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.utils.BoxIconUtils;
import me.xericker.mysteryboxes.core.craftings.CraftEventCore;
import me.xericker.mysteryboxes.core.craftings.CraftTryResults;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues.ConfigValue;
import me.xericker.mysteryboxes.menus.MenuManager.MenuType;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ClassicMenus implements Listener {
   private enum Page { VAULT, CRAFT, CONFIRM, MANAGER }

   private static final class Screen implements InventoryHolder {
      final Inventory inventory;
      final Page page;
      final Vault vault;
      final Box selected;
      final Map<Integer, Box> boxes = new HashMap<>();
      boolean pending;
      Screen(Page page, Vault vault, Box selected) {
         this.page = page;
         this.vault = vault;
         this.selected = selected;
         this.inventory = Bukkit.createInventory(this, page == Page.CONFIRM ? 27 : page == Page.MANAGER ? 45 : 54,
               ClassicSettings.text(page.name().toLowerCase(java.util.Locale.ROOT)));
      }
      @Override public Inventory getInventory() { return inventory; }
   }

   public static void vault(Player player, Vault vault) { show(player, new Screen(Page.VAULT, vault, null)); }
   public static void manager(Player player) {
      if (canManage(player)) show(player, new Screen(Page.MANAGER, null, null));
      else player.sendMessage(me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.get(
            me.xericker.mysteryboxes.config.instances.LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_PERMISSION));
   }

   static boolean canManage(Player player) {
      return PermissionUtils.hasMenuPermission(player, MenuType.VAULT_MANAGER)
            || PermissionUtils.hasPermission(player, "mysteryboxes.menu.mysteryvaultmanager");
   }

   private static boolean unlimited() {
      return Boolean.parseBoolean(ConfigInstanceValues.get(ConfigValue.UNLOCK_BOXES));
   }

   static int batchSize(int owned, boolean unlimited) {
      return unlimited ? 5 : Math.min(5, Math.max(0, owned));
   }

   private static void show(Player player, Screen screen) {
      PlayerData data = PlayerDataManager.getPlayerData(player);
      data.setClickedVault(screen.vault);
      Inventory inv = screen.inventory;
      if (screen.page == Page.CONFIRM) {
         String available = ClassicSettings.text("available").replace("{AVAILABLE}", String.valueOf(data.getAvailableBoxes(screen.selected)));
         String name = screen.selected.getBoxSettings().boxName;
         inv.setItem(11, item(Material.ENDER_CHEST, 1, ClassicSettings.text("one"), "", ClassicSettings.text("open-one").replace("{BOX}", name), "", available, "", ClassicSettings.text("irreversible"), ClassicSettings.text("click-open")));
         inv.setItem(15, item(Material.ENDER_CHEST, 5, ClassicSettings.text("multiple"), "", ClassicSettings.text("open-multiple").replace("{BOX}", name), "", available, "", ClassicSettings.text("irreversible"), ClassicSettings.text("click-open")));
         inv.setItem(13, item(Material.BARRIER, 1, ClassicSettings.text("back"), ClassicSettings.text("go-back")));
      } else if (screen.page == Page.MANAGER) {
         managerButton(inv, 12, (short)5, "§aAdd Mode");
         managerButton(inv, 14, (short)14, "§cRemove Mode");
         inv.setItem(13, item(Material.BARRIER, 1, "§cExit Mode"));
      } else {
         boolean craft = screen.page == Page.CRAFT;
         if (craft) {
            inv.setItem(49, item(Material.ARROW, 1, ClassicSettings.text("go-back")));
         } else {
            if (ClassicSettings.enabled("craft") && PermissionUtils.hasMenuPermission(player, MenuType.CRAFT_BOXES)) {
               inv.setItem(ClassicSettings.slot("craft-slot", 48, 54), item(Material.ANVIL, 1, ClassicSettings.text("craft-label"), "", ClassicSettings.text("craftl1"), ClassicSettings.text("craftl2"), "", dust(data), "", ClassicSettings.text("clicktoview")));
            }
            if (ClassicSettings.enabled("statistics")) inv.setItem(ClassicSettings.slot("statistics-slot", 49, 54), item(Material.BOOK, 1, ClassicSettings.text("statistics"),
                  dust(data), ClassicSettings.text("gained").replace("{GAINED}", String.valueOf(data.getStatistic(PlayerData.Statistic.DUST_GAINED))),
                  ClassicSettings.text("opened").replace("{OPENED}", String.valueOf(data.getStatistic(PlayerData.Statistic.BOXES_OPENED))),
                  ClassicSettings.text("crafted").replace("{CRAFTED}", String.valueOf(data.getStatistic(PlayerData.Statistic.BOXES_CRAFTED))), ClassicSettings.text("time").replace("{TIME}", String.valueOf(data.getStatistic(PlayerData.Statistic.TIME_SPENT)))));
         }
         List<Box> boxes = new ArrayList<>(BoxManager.getBoxList());
         boxes.sort(Comparator.comparingInt(ClassicSettings::animation).thenComparing(Box::getBoxId));
         int slot = ClassicSettings.slot("start-slot", 0, 54);
         for (Box box : boxes) {
            if (box.getBoxStatus() != Box.BoxStatus.ENABLED) continue;
            int owned = data.getAvailableBoxes(box);
            if (!craft && owned <= 0 && !unlimited()) continue;
            int copies = !craft && !ClassicSettings.grouped() ? Math.max(1, Math.min(54, owned)) : 1;
            for (int i = 0; i < copies; i++) {
               while (slot < inv.getSize() && inv.getItem(slot) != null && inv.getItem(slot).getType() != Material.AIR) slot++;
               if (slot >= inv.getSize()) break;
               inv.setItem(slot, craft ? craftIcon(player, box) : vaultIcon(player, box, owned));
               screen.boxes.put(slot++, box);
            }
         }
      }
      player.openInventory(inv);
   }

   private static ItemStack craftIcon(Player player, Box box) {
      String name = box.getBoxSettings().boxName;
      String plainName = ChatColor.stripColor(name);
      CraftTryResults.CraftTryResult result = CraftTryResults.getCraftFeedback(player, box);
      String hint = result == CraftTryResults.CraftTryResult.CLICK_TO_CRAFT ? ClassicSettings.text("click-craft")
            : CraftTryResults.translateTryResult(box, result, "{TRY_RESULT}");
      ItemStack icon = BoxIconUtils.getCraftBoxIcon(player, box, false, result);
      icon.setAmount(1);
      ItemMeta meta = icon.getItemMeta();
      meta.setDisplayName(ClassicSettings.text("craft-item-name").replace("{BOX}", name));
      meta.addEnchant(Enchantment.SILK_TOUCH, 1, true);
      meta.removeItemFlags(ItemFlag.HIDE_ENCHANTS);
      meta.setLore(Arrays.asList("", ClassicSettings.text("craft-description-1").replace("{BOX}", plainName),
            ClassicSettings.text("craft-description-2").replace("{BOX}", plainName), "",
            ClassicSettings.text("craft-price").replace("{COST}", String.valueOf(box.getCraftingSettings().requiredDust)),
            "", ClassicSettings.text("irreversible"), hint));
      icon.setItemMeta(meta);
      return icon;
   }

   private static ItemStack vaultIcon(Player player, Box box, int owned) {
      OpenTryResults.OpenTryResult result = OpenTryResults.getTryResult(player, box, 1);
      String hint = result == OpenTryResults.OpenTryResult.CLICK_TO_OPEN ? ClassicSettings.text("click-open") :
            (result == OpenTryResults.OpenTryResult.NO_PERMISSION ? "§cNo permission!" : "§cNot available!");
      ItemStack icon = item(box.getIconSettings().iconType, 1, box.getIconSettings().iconName, "",
            ClassicSettings.text("description-1"), ClassicSettings.text("description-2"), ClassicSettings.text("description-3"),
            ClassicSettings.text("description-4"), "", ClassicSettings.text("available").replace("{AVAILABLE}", String.valueOf(owned)),
            "", hint);
      icon.setDurability(box.getIconSettings().iconData);
      if (box.getIconSettings().iconGlow) {
         ItemMeta meta = icon.getItemMeta();
         meta.addEnchant(Enchantment.SILK_TOUCH, 1, true);
         meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
         icon.setItemMeta(meta);
      }
      return icon;
   }

   private static void managerButton(Inventory inventory, int slot, short color, String name) {
      ItemStack button = item(Material.STAINED_CLAY, 1, name);
      button.setDurability(color);
      inventory.setItem(slot, button);
   }

   public static void closeAll() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         if (player.getOpenInventory().getTopInventory().getHolder() instanceof Screen) player.closeInventory();
         ClassicVaultMode.clear(player);
      }
   }

   private static String dust(PlayerData data) { return ClassicSettings.text("dust").replace("{DUST}", String.valueOf(data.getDust())); }
   private static ItemStack item(Material type, int amount, String name, String... lore) {
      ItemStack item = new ItemStack(type, amount);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(name);
      meta.setLore(Arrays.asList(lore));
      item.setItemMeta(meta);
      return item;
   }

   @EventHandler public void drag(InventoryDragEvent event) {
      if (event.getView().getTopInventory().getHolder() instanceof Screen) event.setCancelled(true);
   }

   @EventHandler public void click(InventoryClickEvent event) {
      Inventory top = event.getView().getTopInventory();
      if (!(top.getHolder() instanceof Screen)) return;
      event.setCancelled(true);
      int slot = event.getRawSlot();
      if (!(event.getWhoClicked() instanceof Player) || slot < 0 || slot >= top.getSize()
            || event.getClick() != ClickType.LEFT || top.getItem(slot) == null) return;
      Screen screen = (Screen)top.getHolder();
      if (screen.pending) return;
      screen.pending = true;
      Player player = (Player)event.getWhoClicked();
      Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
         screen.pending = false;
         if (!player.isOnline() || player.getOpenInventory().getTopInventory().getHolder() != screen) return;
         if (screen.vault != null && VaultManager.getVault(screen.vault.getLocation()) != screen.vault) { player.closeInventory(); return; }
         PlayerData data = PlayerDataManager.getPlayerData(player);
         data.setClickedVault(screen.vault);
         Box box = screen.boxes.get(slot);
         switch (screen.page) {
            case VAULT:
               if (ClassicSettings.enabled("craft") && slot == ClassicSettings.slot("craft-slot", 48, 54) && PermissionUtils.hasMenuPermission(player, MenuType.CRAFT_BOXES)) {
                  show(player, new Screen(Page.CRAFT, screen.vault, null));
               } else if (box != null && !OpenTryResults.sendTryResult(player, box, 1)) {
                  if (ClassicSettings.confirmation()) show(player, new Screen(Page.CONFIRM, screen.vault, box));
                  else open(player, data, box, 1);
               }
               break;
            case CONFIRM:
               if (slot == 13) vault(player, screen.vault);
               else if (slot == 11 || slot == 15) {
                  int count = slot == 11 ? 1 : batchSize(data.getAvailableBoxes(screen.selected), unlimited());
                  open(player, data, screen.selected, Math.max(1, count));
               }
               break;
            case CRAFT:
               if (slot == 49) vault(player, screen.vault);
               else if (box != null && PermissionUtils.hasMenuPermission(player, MenuType.CRAFT_BOXES)) {
                  if (CraftEventCore.tryCraft(player, box)) player.closeInventory();
                  else show(player, new Screen(Page.CRAFT, screen.vault, null));
               }
               break;
            case MANAGER:
               if (canManage(player)) {
                  ClassicVaultMode.select(player, slot);
                  player.closeInventory();
               }
               break;
         }
      });
   }

   private static void open(Player player, PlayerData data, Box box, int amount) {
      if (OpenTryResults.sendTryResult(player, box, amount)) return;
      player.closeInventory();
      data.setBoxToOpen(box);
      data.setBoxesToOpen(amount);
      OpenEventCore.openBox(player);
   }
}

