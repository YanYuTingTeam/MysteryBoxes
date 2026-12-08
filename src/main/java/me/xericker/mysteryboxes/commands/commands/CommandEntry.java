package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.Main;

class CommandEntry {
   private String mainArgument;
   private String restArguments;
   private String customPermission;

   CommandEntry(String mainArgument) {
      this.mainArgument = mainArgument;
   }

   CommandEntry(String mainArgument, String restArguments) {
      this.mainArgument = mainArgument;
      this.restArguments = restArguments;
   }

   public String getMainArgument() {
      return this.mainArgument;
   }

   public String getRestArguments() {
      return this.restArguments;
   }

   public String getPermission() {
      return Main.getPlugin().getName().toLowerCase() + ".command." + this.mainArgument.toLowerCase();
   }

   public boolean hasCustomPermission() {
      return this.customPermission != null && !this.customPermission.isEmpty();
   }

   public String getCustomPermission() {
      return this.customPermission;
   }

   public CommandEntry setCustomPermission(String customPermission) {
      this.customPermission = customPermission;
      return this;
   }
}
