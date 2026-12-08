package me.xericker.mysteryboxes.classic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import me.xericker.mysteryboxes.core.vaults.editor.VaultEditor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class ClassicVaultMode {
   private enum Mode { ADD, REMOVE }
   private static final Map<UUID, Mode> modes = new HashMap<>();

   static void select(Player player, int slot) {
      if (!ClassicMenus.canManage(player)) return;
      if (slot == 13) { clear(player); player.sendMessage("§7Vault mode disabled."); return; }
      if (slot != 12 && slot != 14) return;
      Mode mode = slot == 12 ? Mode.ADD : Mode.REMOVE;
      modes.put(player.getUniqueId(), mode);
      player.sendMessage(mode == Mode.ADD ? "§aClick a block to add a Mystery Vault." : "§cClick a Mystery Vault to remove it.");
   }

   public static void clear(Player player) { modes.remove(player.getUniqueId()); }

   public static boolean interact(Player player, Location location) {
      Mode mode = modes.get(player.getUniqueId());
      if (mode == null) return false;
      if (!ClassicMenus.canManage(player)) { clear(player); return false; }
      if (mode == Mode.ADD) VaultEditor.createVault(player, location);
      else VaultEditor.removeVault(player, location);
      return true;
   }
}
