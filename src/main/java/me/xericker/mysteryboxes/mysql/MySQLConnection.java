package me.xericker.mysteryboxes.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;

public class MySQLConnection {
   private Connection connection;
   private MySQLConnection.ConnectionStatus connectionStatus;
   private MySQLCredentials mySQLCredentials;

   public MySQLConnection() {
      try {
         this.mySQLCredentials = new MySQLCredentials();
         if (!this.mySQLCredentials.validateCredentials()) {
            Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: An unexpected error has occurred!");
            Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: The plugin tried to MySQLCredentials(), but it failed.");
            Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: Please, check the credentials and try again.");
            this.connectionStatus = MySQLConnection.ConnectionStatus.INVALID_CREDENTIALS;
            return;
         }

         this.connectionStatus = MySQLConnection.ConnectionStatus.WAITING;
      } catch (Exception var2) {
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: The plugin tried to MySQLConnection(), but it failed.");
         this.connectionStatus = MySQLConnection.ConnectionStatus.CONNECTION_LOST;
      }
   }

   public void openConnection() {
      try {
         if (this.connectionStatus != MySQLConnection.ConnectionStatus.WAITING) {
            return;
         }

         Class.forName("com.mysql.jdbc.Driver");
         this.connection = DriverManager.getConnection(
            "jdbc:mysql://"
               + this.mySQLCredentials.getHost()
               + ":"
               + this.mySQLCredentials.getPort()
               + "/"
               + this.mySQLCredentials.getName()
               + "?"
               + this.mySQLCredentials.getVariables(),
            this.mySQLCredentials.getUser(),
            this.mySQLCredentials.getPass()
         );
         this.connectionStatus = MySQLConnection.ConnectionStatus.CONNECTED;
      } catch (Exception var2) {
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: The plugin tried to openConnection(), but it failed.");
         this.connectionStatus = MySQLConnection.ConnectionStatus.CONNECTION_LOST;
      }
   }

   public void closeConnection() {
      try {
         if (this.connectionStatus != MySQLConnection.ConnectionStatus.CONNECTED) {
            return;
         }

         this.connection.close();
         this.connectionStatus = MySQLConnection.ConnectionStatus.WAITING;
      } catch (Exception var2) {
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: The plugin tried to closeConnection(), but it failed.");
         this.connectionStatus = MySQLConnection.ConnectionStatus.CONNECTION_LOST;
      }
   }

   public boolean validateConnection() {
      try {
         if (this.connection == null
            || this.connectionStatus != MySQLConnection.ConnectionStatus.CONNECTED
            || this.connection.isClosed()
            || this.connection.isReadOnly()) {
            if (this.connection != null) {
               this.closeConnection();
            }

            this.openConnection();
         }

         return this.connection != null && !this.connection.isClosed() && this.connectionStatus == MySQLConnection.ConnectionStatus.CONNECTED;
      } catch (Exception var2) {
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.INFO, "| MySQL: The plugin tried to validateConnection(), but it failed.");
         this.connectionStatus = MySQLConnection.ConnectionStatus.CONNECTION_LOST;
         return false;
      }
   }

   public Connection getConnection() {
      return this.connection;
   }

   public MySQLCredentials getMySQLCredentials() {
      return this.mySQLCredentials;
   }

   public MySQLConnection.ConnectionStatus getConnectionStatus() {
      return this.connectionStatus;
   }

   public void setConnectionStatus(MySQLConnection.ConnectionStatus connectionStatus) {
      this.connectionStatus = connectionStatus;
   }

   public static enum ConnectionStatus {
      WAITING,
      CONNECTED,
      CONNECTION_LOST,
      INVALID_CREDENTIALS;
   }
}
