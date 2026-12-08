package me.xericker.mysteryboxes.utils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import me.xericker.mysteryboxes.Main;

public class PluginUtils {
   public static int getRandomInt(int min, int max) {
      return Main.getRandom().nextInt(max - min + 1) + min;
   }

   public static String convertToRoman(int mInt) {
      String[] rnChars = new String[]{"M", "CM", "D", "C", "XC", "L", "X", "IX", "V", "I"};
      int[] rnVals = new int[]{1000, 900, 500, 100, 90, 50, 10, 9, 5, 1};
      String retVal = "";

      for (int i = 0; i < rnVals.length; i++) {
         int numberInPlace = mInt / rnVals[i];
         if (numberInPlace != 0) {
            retVal = retVal + (numberInPlace == 4 && i > 0 ? rnChars[i] + rnChars[i - 1] : new String(new char[numberInPlace]).replace("\u0000", rnChars[i]));
            mInt %= rnVals[i];
         }
      }

      return retVal;
   }

   public static boolean isStringEmpty(String string) {
      try {
         return string == null || string.trim().isEmpty();
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean isInteger(String string) {
      try {
         Integer.parseInt(string);
         return true;
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean isDouble(String string) {
      try {
         Double.parseDouble(string);
         return true;
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean isFloat(String string) {
      try {
         Float.parseFloat(string);
         return true;
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean deleteFolder(File destFolder) {
      if (!destFolder.exists()) {
         return destFolder.delete();
      } else {
         File[] files = destFolder.listFiles();
         if (files == null) {
            return destFolder.delete();
         } else {
            for (File file : files) {
               if (file.isDirectory()) {
                  deleteFolder(file);
               } else {
                  file.delete();
               }
            }

            return destFolder.delete();
         }
      }
   }

   public static void copyFolder(File srcFolder, File destFolder) {
      try {
         if (!srcFolder.isDirectory()) {
            Files.copy(srcFolder.toPath(), destFolder.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return;
         }

         if (!destFolder.exists()) {
            destFolder.mkdir();
         }

         String[] files = srcFolder.list();

         for (String file : files) {
            File srcFile = new File(srcFolder, file);
            File destFile = new File(destFolder, file);
            copyFolder(srcFile, destFile);
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      }
   }
}
