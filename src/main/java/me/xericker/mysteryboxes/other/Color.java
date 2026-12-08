package me.xericker.mysteryboxes.other;

public enum Color {
   AQUA(org.bukkit.Color.AQUA),
   BLACK(org.bukkit.Color.BLACK),
   BLUE(org.bukkit.Color.BLUE),
   FUCHSIA(org.bukkit.Color.FUCHSIA),
   GRAY(org.bukkit.Color.GRAY),
   GREEN(org.bukkit.Color.GREEN),
   LIME(org.bukkit.Color.LIME),
   MAROON(org.bukkit.Color.MAROON),
   NAVY(org.bukkit.Color.NAVY),
   OLIVE(org.bukkit.Color.OLIVE),
   ORANGE(org.bukkit.Color.ORANGE),
   PURPLE(org.bukkit.Color.PURPLE),
   RED(org.bukkit.Color.RED),
   SILVER(org.bukkit.Color.SILVER),
   TEAL(org.bukkit.Color.TEAL),
   WHITE(org.bukkit.Color.WHITE),
   YELLOW(org.bukkit.Color.YELLOW);

   private org.bukkit.Color color;

   private Color(org.bukkit.Color color) {
      this.color = color;
   }

   public org.bukkit.Color getColor() {
      return this.color;
   }
}
