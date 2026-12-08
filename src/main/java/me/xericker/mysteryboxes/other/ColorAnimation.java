package me.xericker.mysteryboxes.other;

import java.util.List;
import org.bukkit.ChatColor;

public class ColorAnimation {
   private List<ChatColor> chatColors;
   private int index;

   public ColorAnimation(List<ChatColor> chatColors) {
      this.chatColors = chatColors;
      this.index = -1;
   }

   public ChatColor next() {
      this.index++;
      if (this.index == this.chatColors.size()) {
         this.index = 0;
      }

      return this.chatColors.get(this.index);
   }
}
