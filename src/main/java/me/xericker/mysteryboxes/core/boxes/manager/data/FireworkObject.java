package me.xericker.mysteryboxes.core.boxes.manager.data;

import java.util.List;
import org.bukkit.Color;
import org.bukkit.FireworkEffect.Type;

public class FireworkObject {
   private Type type;
   private boolean flicker;
   private boolean trail;
   private int power;
   private List<Color> colors;
   private List<Color> fadeColors;

   FireworkObject(Type type, boolean flicker, boolean trail, int power, List<Color> colors, List<Color> fadeColors) {
      this.type = type;
      this.flicker = flicker;
      this.trail = trail;
      this.power = power;
      this.colors = colors;
      this.fadeColors = fadeColors;
   }

   public Type getType() {
      return this.type;
   }

   public boolean isFlicker() {
      return this.flicker;
   }

   public boolean isTrail() {
      return this.trail;
   }

   public int getPower() {
      return this.power;
   }

   public List<Color> getColors() {
      return this.colors;
   }

   public List<Color> getFadeColors() {
      return this.fadeColors;
   }
}
