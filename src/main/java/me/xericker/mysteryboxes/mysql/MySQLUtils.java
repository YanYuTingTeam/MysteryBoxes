package me.xericker.mysteryboxes.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;

public class MySQLUtils {
   public static boolean isConnected() {
      return Main.getMySQLConnection() != null && Main.getMySQLConnection().getConnectionStatus() == MySQLConnection.ConnectionStatus.CONNECTED;
   }

   public static ResultSet query(String query) {
      MySQLConnection mySQLConnection = Main.getMySQLConnection();
      Connection connection = mySQLConnection.getConnection();

      try {
         if (!mySQLConnection.validateConnection()) {
            return null;
         } else {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            return preparedStatement.executeQuery();
         }
      } catch (Exception var4) {
         mySQLConnection.setConnectionStatus(MySQLConnection.ConnectionStatus.CONNECTION_LOST);
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: The error occurred at: query();");
         var4.printStackTrace();
         return null;
      }
   }

   public static void update(String query) {
      MySQLConnection mySQLConnection = Main.getMySQLConnection();
      Connection connection = mySQLConnection.getConnection();

      try {
         if (!mySQLConnection.validateConnection()) {
            return;
         }

         PreparedStatement preparedStatement = connection.prepareStatement(query);
         preparedStatement.execute();
      } catch (SQLException var4) {
         mySQLConnection.setConnectionStatus(MySQLConnection.ConnectionStatus.CONNECTION_LOST);
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: The error occurred at: update();");
         var4.printStackTrace();
      }
   }

   public static boolean isColumnMissing(String table, String column) {
      MySQLConnection mySQLConnection = Main.getMySQLConnection();

      try {
         if (!mySQLConnection.validateConnection()) {
            return false;
         } else {
            ResultSet resultSet = query("SHOW COLUMNS FROM `" + table + "` LIKE '" + column + "';");
            return resultSet == null || !resultSet.next();
         }
      } catch (Exception var4) {
         mySQLConnection.setConnectionStatus(MySQLConnection.ConnectionStatus.CONNECTION_LOST);
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: An unexpected error has occurred!");
         Main.getPlugin().getLogger().log(Level.WARNING, "| MySQL: The error occurred at: isColumnMissing();");
         var4.printStackTrace();
         return true;
      }
   }
}
