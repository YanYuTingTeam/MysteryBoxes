package me.xericker.mysteryboxes.classic;

import org.junit.Test;
import static org.junit.Assert.*;

public class OpeningSequenceTest {
   @Test public void riseStopsBeforeTheBurst() {
      assertEquals(2.10, OpeningSequence.giftHeight(60), 1e-5);
      assertTrue(OpeningSequence.giftHeight(0) < OpeningSequence.giftHeight(30));
      assertEquals(OpeningSequence.giftHeight(60), OpeningSequence.giftHeight(159), 0);
      assertEquals(120, OpeningSequence.BURST_TICK);
      assertEquals(160, OpeningSequence.REWARD_TICK);
   }

   @Test public void ringKeepsItsRadiusUntilRemoval() {
      assertEquals(0, OpeningSequence.orbitRadius(0), 0);
      assertEquals(1.15, OpeningSequence.orbitRadius(8), 0);
      assertEquals(1.15, OpeningSequence.orbitRadius(119), 0);
      for (int i = 0; i < 3; i++) {
         assertEquals(OpeningSequence.orbitAngle(0, i+1), OpeningSequence.orbitAngle(20, i), 1e-8);
      }
   }
}
