package me.xericker.mysteryboxes.classic;

import org.bukkit.Sound;

/** A score and a motion clock in server ticks. One clock per opening, including batch openings. */
final class OpeningSequence {
   static final int RISE_TICKS = 60;
   static final int BURST_TICK = 120;
   static final int REWARD_TICK = 160;
   static final int ORBITERS = 4;
   private static final float[] BASS_PHRASE = {0.70F, 0.60F, 0.80F, 0.70F};

   interface SoundSink {
      void play(Sound sound, float volume, float pitch);
   }

   static void play(int tick, SoundSink sink) {
      if (tick < BURST_TICK) {
         if (tick < RISE_TICKS) sink.play(Sound.BLOCK_NOTE_BASS, 0.35F, 2F);
         if (tick % 2 == 0) {
            int note = tick / 2;
            float pitch = BASS_PHRASE[note % 4] + (note / 4) * 0.08F;
            sink.play(Sound.BLOCK_NOTE_BASS, 0.9F, pitch);
         }
         if (tick % 8 == 0) sink.play(Sound.BLOCK_NOTE_SNARE, 0.45F, 1F);
      } else if (tick == BURST_TICK || tick == BURST_TICK + 20) {
         sink.play(Sound.ENTITY_GENERIC_EXPLODE, tick == BURST_TICK ? 0.85F : 0.42F, 1F);
      }
   }

   static double giftHeight(int tick) {
      return 0.08 + 2.02 * Math.min(tick, RISE_TICKS) / RISE_TICKS;
   }

   static double orbitRadius(int tick) {
      return 1.15 * Math.min(1.0, tick / 8.0);
   }

   static double orbitAngle(int tick, int index) {
      return Math.PI * 2 * (tick / 80.0 + index / (double) ORBITERS);
   }

   private OpeningSequence() {}
}
