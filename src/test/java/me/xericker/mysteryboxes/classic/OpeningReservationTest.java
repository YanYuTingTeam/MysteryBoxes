package me.xericker.mysteryboxes.classic;

import java.util.UUID;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData.BoxReservation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class OpeningReservationTest {
   private final PlayerData player = new PlayerData(UUID.randomUUID());
   private final Box box = new Box("", new YamlConfiguration());

   @Test public void simultaneousDrawsOnlyReserveTheirOwnShare() {
      player.setBoxes(box, 6);
      BoxReservation five = player.reserveBoxes(box, 5);
      assertNull(player.reserveBoxes(box, 2));
      BoxReservation one = player.reserveBoxes(box, 1);
      assertEquals(0, player.getAvailableBoxes(box));
      assertEquals(6, player.getBoxes(box));
      assertTrue(five.consumeOne());
      five.release();
      five.release();
      assertEquals(4, player.getAvailableBoxes(box));
      assertTrue(one.consumeOne());
      assertFalse(one.consumeOne());
      assertEquals(4, player.getBoxes(box));
   }

   @Test public void revokedStockCannotGrantAFreeRewardOrLeaveAReservation() {
      player.setBoxes(box, 5);
      BoxReservation five = player.reserveBoxes(box, 5);
      player.setBoxes(box, 1);
      assertEquals(0, player.getAvailableBoxes(box));
      assertTrue(five.consumeOne());
      assertFalse(five.consumeOne());
      five.release();
      player.setBoxes(box, 2);
      assertEquals(2, player.getAvailableBoxes(box));
      BoxReservation two = player.reserveBoxes(box, 2);
      player.setBoxes(box, 0);
      assertFalse(two.consumeOne());
      two.release();
      assertEquals(0, player.getBoxes(box));
   }
}
