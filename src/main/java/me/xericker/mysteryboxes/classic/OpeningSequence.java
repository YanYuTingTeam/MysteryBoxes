package me.xericker.mysteryboxes.classic;

import java.util.List;
import java.util.Locale;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;

/** An immutable score shared by openings. Each opening advances its own tick counter. */
final class OpeningSequence {
   private static final float[] RISING_PHRASE = {0.70F, 0.60F, 0.80F, 0.70F};
   private static final float[] REVEAL_PHRASE = {1.0F, 0.7F, 0.5F};
   private static final Sound BASS = sound("BLOCK_NOTE_BASS", "NOTE_BASS");
   private static final Sound SNARE = sound("BLOCK_NOTE_SNARE", "NOTE_SNARE_DRUM");
   private static final Sound EXPLOSION = sound("ENTITY_GENERIC_EXPLODE", "EXPLODE");

   final int burstTick;
   final int rewardTick;
   final int resultTicks;
   final boolean keepGiftDuringResult;
   final double labelOffset;
   final double lineSpacing;
   final int orbitCount;
   final boolean smallOrbiters;
   final double orbitRadius;
   final double orbitHeight;
   private final float orbitYaw;
   final Material orbitMaterial;
   final String giftTexture;
   private final int orbitPeriod;
   private final double startHeight;
   private final double riseDistance;
   private final int riseTicks;
   private final double spinSpeed;
   private final boolean risingNotes;
   private final boolean burstSound;
   private final boolean revealBass;
   private final Sound revealSound;
   private final int bassStart;
   private final int bassInterval;
   private final float bassVolume;
   private final float[] bassPitches;
   private final ClassicParticles particles;

   OpeningSequence(ConfigurationSection config) {
      burstTick = integer(config, "timing.burst-tick", 120, 1, 1200);
      int hover = integer(config, "timing.hover-ticks", 40, 4, 1200);
      rewardTick = burstTick + hover;
      resultTicks = integer(config, "timing.result-ticks", 35, 1, 1200);
      keepGiftDuringResult = config.getBoolean("gift.keep-during-result", true);
      labelOffset = decimal(config, "hologram.label-offset", -0.18, -4, 4);
      lineSpacing = decimal(config, "hologram.line-spacing", 0.26, 0.1, 2);
      orbitCount = integer(config, "orbit.count", 4, 1, 16);
      smallOrbiters = config.getBoolean("orbit.small", true);
      orbitRadius = decimal(config, "orbit.radius", 1.35, 0.05, 8);
      orbitHeight = decimal(config, "orbit.height", 0.5, 0, 8);
      orbitYaw = facingYaw(config.getString("orbit.facing", "SOUTH"));
      orbitPeriod = integer(config, "orbit.period-ticks", 80, 1, 1200);
      Material material = Material.matchMaterial(config.getString("orbit.material", "ENDER_CHEST"));
      orbitMaterial = material == null ? Material.ENDER_CHEST : material;
      startHeight = decimal(config, "gift.start-height", 0.5, 0, 8);
      riseDistance = decimal(config, "gift.rise-distance", 1.9, 0, 8);
      riseTicks = integer(config, "gift.rise-ticks", 60, 1, burstTick);
      spinSpeed = decimal(config, "gift.spin-degrees-per-tick", 4.5, -360, 360);
      String texture = config.getString("gift.texture-url");
      giftTexture = texture == null ? "" : texture.trim();
      risingNotes = config.getBoolean("rising-notes-enabled", true);
      burstSound = config.getBoolean("burst-sound-enabled", true);
      revealBass = config.getBoolean("reveal-bass.enabled", true);
      Sound configured = sound(config.getString("reveal-bass.sound", "BLOCK_NOTE_BASS"));
      // NOTE_BASS (1.8) and BLOCK_NOTE_BASS (1.12) resolve to the local bass instrument.
      revealSound = configured == null || ClassicRevealEffects.isBlast(configured.name()) ? BASS : configured;
      bassVolume = (float) decimal(config, "reveal-bass.volume", 1, 0, 16);
      bassInterval = integer(config, "reveal-bass.interval-ticks", 2, 1, (hover - 1) / 2);
      // Keep all three attacks in the pause even after a shorter hover is configured.
      bassStart = burstTick + integer(config, "reveal-bass.delay-ticks", 20, 0, hover - 1 - 2 * bassInterval);
      bassPitches = pitches(config.getList("reveal-bass.pitches"));
      particles = new ClassicParticles(config, orbitCount);
   }

   private static Sound sound(String... names) {
      for (String name : names) {
         try {
            return Sound.valueOf(name.trim().toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException ignored) {
            // Try the other name on legacy Bukkit.
         }
      }
      return null;
   }

   static int integer(ConfigurationSection config, String path, int fallback, int min, int max) {
      return Math.max(min, Math.min(max, config.getInt(path, fallback)));
   }

   static double decimal(ConfigurationSection config, String path, double fallback, double min, double max) {
      double value = config.getDouble(path, fallback);
      return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
   }

   private static float[] pitches(List<?> values) {
      if (values == null || values.size() != REVEAL_PHRASE.length) return REVEAL_PHRASE;
      float[] result = new float[values.size()];
      for (int i = 0; i < result.length; i++) {
         if (!(values.get(i) instanceof Number)) return REVEAL_PHRASE;
         float pitch = ((Number) values.get(i)).floatValue();
         if (!Float.isFinite(pitch) || pitch <= 0) return REVEAL_PHRASE;
         result[i] = pitch;
      }
      return result;
   }

   interface SoundSink {
      void play(Sound sound, float volume, float pitch);
   }

   void play(int tick, SoundSink sink) {
      if (tick < burstTick && risingNotes) {
         if (tick < 60 && BASS != null) sink.play(BASS, 0.35F, 2F);
         if (tick % 2 == 0 && BASS != null) {
            int note = tick / 2;
            float pitch = RISING_PHRASE[note % 4] + (note / 4) * 0.08F;
            sink.play(BASS, 0.9F, pitch);
         }
         if (tick % 8 == 0 && SNARE != null) sink.play(SNARE, 0.45F, 1F);
      }
      if (tick == burstTick && burstSound && EXPLOSION != null) sink.play(EXPLOSION, 0.85F, 1F);
      int elapsed = tick - bassStart;
      if (revealBass && revealSound != null && elapsed >= 0 && elapsed % bassInterval == 0) {
         int note = elapsed / bassInterval;
         if (note < bassPitches.length) sink.play(revealSound, bassVolume, bassPitches[note]);
      }
   }

   double giftHeight(int tick) {
      return startHeight + riseDistance * Math.min(tick, riseTicks) / riseTicks;
   }

   float giftYaw(int tick) {
      return (float) (tick * spinSpeed % 360);
   }

   private static float facingYaw(String facing) {
      switch (facing.trim().toUpperCase(Locale.ROOT)) {
         case "EAST": return -90F;
         case "WEST": return 90F;
         case "NORTH": return 180F;
         default: return 0F; // SOUTH (+Z), also used for unrecognized values.
      }
   }

   Location orbiterFeet(Location origin, int tick, int index, double helmetOffset) {
      double angle = orbitAngle(tick, index);
      Location feet = origin.clone().add(orbitRadius * Math.cos(angle), orbitHeight - helmetOffset,
            orbitRadius * Math.sin(angle));
      feet.setYaw(orbitYaw);
      feet.setPitch(0);
      return feet;
   }

   double orbitAngle(int tick, int index) {
      return 2 * Math.PI * (tick / (double) orbitPeriod + index / (double) orbitCount);
   }

   void risingParticles(Location origin, int tick) {
      particles.rise(origin, tick, orbitHeight);
      int lead = Math.min(20, burstTick);
      if (tick == burstTick - lead) {
         particles.gatherRunes(origin.clone().add(0, giftHeight(burstTick), 0), lead);
      }
   }

   void linkParticles(int tick, Location gift, Location satellite) {
      particles.link(tick, gift, satellite);
   }

   void lavaBurst(Location center, int age) {
      particles.lavaBurst(center, age);
   }
}
