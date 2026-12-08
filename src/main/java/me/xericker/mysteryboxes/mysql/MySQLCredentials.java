package me.xericker.mysteryboxes.mysql;

import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.utils.PluginUtils;

public class MySQLCredentials {
   private String host = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_HOST);
   private String port = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_PORT);
   private String name = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_NAME);
   private String user = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_USER);
   private String pass = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_PASS);
   private String variables = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_VARIABLES);

   public String getHost() {
      return this.host;
   }

   public String getPort() {
      return this.port;
   }

   public String getName() {
      return this.name;
   }

   public String getUser() {
      return this.user;
   }

   public String getPass() {
      return this.pass;
   }

   public String getVariables() {
      return this.variables;
   }

   public boolean validateCredentials() {
      return !PluginUtils.isStringEmpty(this.host)
         && !PluginUtils.isStringEmpty(this.port)
         && !PluginUtils.isStringEmpty(this.name)
         && !PluginUtils.isStringEmpty(this.user)
         && !PluginUtils.isStringEmpty(this.pass);
   }
}
