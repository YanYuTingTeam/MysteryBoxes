package me.xericker.mysteryboxes.classic;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class OpeningSequenceTest {
   @Test public void keepingTheGiftDoesNotRescheduleSettlementOrResults() {
      YamlConfiguration config = new YamlConfiguration();
      assertTrue(new OpeningSequence(config).keepGiftDuringResult);
      config.set("gift.keep-during-result", false);
      config.set("timing.result-ticks", 50);
      OpeningSequence legacy = new OpeningSequence(config);
      assertFalse(legacy.keepGiftDuringResult);
      assertEquals(160, legacy.rewardTick);
      assertEquals(50, legacy.resultTicks);
      assertFalse(ClassicOpening.hasDistinctHeading("§aBox", "§7Box"));
      assertFalse(ClassicOpening.hasDistinctHeading("Box", "§7"));
      assertTrue(ClassicOpening.hasDistinctHeading("Box", "Rare prize"));
   }

   @Test public void giftReachesApexEarlyAndSpinsUntilBurst() {
      OpeningSequence sequence = new OpeningSequence(new YamlConfiguration());
      assertEquals(0.5, sequence.giftHeight(0), 1e-8);
      assertEquals(1.45, sequence.giftHeight(30), 1e-8);
      for (int tick = 60; tick < sequence.rewardTick; tick++) {
         assertEquals(2.4, sequence.giftHeight(tick), 1e-8);
      }
      for (int tick = 0; tick < sequence.burstTick; tick++) {
         assertEquals(tick * 4.5 % 360, sequence.giftYaw(tick), 1e-6);
      }
      assertEquals(120, sequence.burstTick);
      assertEquals(160, sequence.rewardTick);
   }

   @Test public void burstFacesOpenersPositionIgnoringHeightAndViewDirection() {
      Location gift = new Location(null, 10, 8, -5, 27F, 0F);
      assertEquals(0F, ClassicOpening.yawToward(gift, new Location(null, 10, 2, -4, 68F, 80F)), 1e-6);
      assertEquals(-90F, ClassicOpening.yawToward(gift, new Location(null, 12, 3, -5)), 1e-6);
      assertEquals(135F, ClassicOpening.yawToward(gift, new Location(null, 9, 4, -6)), 1e-6);
      assertEquals(27F, ClassicOpening.yawToward(gift, new Location(null, 10, 4, -5)), 1e-6);
   }

   @Test public void riseDurationCanChangeWithoutReschedulingBurstOrReward() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("gift.rise-ticks", 40);
      OpeningSequence sequence = new OpeningSequence(config);
      assertEquals(1.45, sequence.giftHeight(20), 1e-8);
      assertEquals(2.4, sequence.giftHeight(40), 1e-8);
      assertEquals(120, sequence.burstTick);
      assertEquals(160, sequence.rewardTick);
   }

   @Test public void riseDurationIsAtLeastOneTickAndNoLongerThanTheBurstDelay() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("gift.rise-ticks", 0);
      OpeningSequence fast = new OpeningSequence(config);
      assertEquals(0.5, fast.giftHeight(0), 1e-8);
      assertEquals(2.4, fast.giftHeight(1), 1e-8);
      config.set("timing.burst-tick", 20);
      config.set("gift.rise-ticks", 80);
      OpeningSequence capped = new OpeningSequence(config);
      assertEquals(1.45, capped.giftHeight(10), 1e-8);
      assertEquals(2.4, capped.giftHeight(20), 1e-8);
   }

   @Test public void ringStartsAtFullRadiusWithFourEvenlySpacedChests() {
      OpeningSequence sequence = new OpeningSequence(new YamlConfiguration());
      assertEquals(Material.ENDER_CHEST, sequence.orbitMaterial);
      assertEquals(0.5, sequence.orbitHeight, 1e-8);
      assertEquals(1.35, sequence.orbitRadius, 1e-8);
      assertEquals(4, sequence.orbitCount);
      assertTrue(sequence.smallOrbiters);
   }

   @Test public void orbitSpacingIncludesTheClosingGapAtEveryConfiguredCount() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("orbit.period-ticks", 73);
      for (int count : new int[]{1, 3, 4, 5, 8}) {
         config.set("orbit.count", count);
         OpeningSequence sequence = new OpeningSequence(config);
         assertEquals(count, sequence.orbitCount);
         for (int tick : new int[]{0, 17, 72}) {
            double firstAngle = sequence.orbitAngle(tick, 0);
            for (int i = 0; i < count; i++) {
               double angle = sequence.orbitAngle(tick, i);
               double next = i + 1 < count ? sequence.orbitAngle(tick, i + 1) : firstAngle + 2 * Math.PI;
               assertEquals(2 * Math.PI / count, next - angle, 1e-8);
               assertEquals(2 * Math.PI, sequence.orbitAngle(tick + 73, i) - angle, 1e-8);
            }
         }
      }
   }

   @Test public void orbitersMoveAroundTheGiftWithoutChangingWorldFacing() {
      YamlConfiguration config = new YamlConfiguration();
      org.bukkit.Location origin = new org.bukkit.Location(null, 4, 60, -3, 72, -37);
      for (String facing : new String[]{null, "SOUTH", " east ", "WEST", "NORTH", "invalid"}) {
         config.set("orbit.facing", facing);
         OpeningSequence sequence = new OpeningSequence(config);
         float expected = " east ".equals(facing) ? -90 : "WEST".equals(facing) ? 90 : "NORTH".equals(facing) ? 180 : 0;
         for (int i = 0; i < sequence.orbitCount; i++) {
            for (int tick = 0; tick < sequence.burstTick; tick++) {
               org.bukkit.Location feet = sequence.orbiterFeet(origin, tick, i, 1);
               assertEquals(expected, feet.getYaw(), 0);
               assertEquals(0, feet.getPitch(), 0);
               double angle = sequence.orbitAngle(tick, i);
               assertEquals(4 + sequence.orbitRadius * Math.cos(angle), feet.getX(), 1e-8);
               assertEquals(-3 + sequence.orbitRadius * Math.sin(angle), feet.getZ(), 1e-8);
            }
         }
      }
   }

   @Test public void orbitCountIsBoundedAndFullSizeCanBeSelected() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("orbit.count", 0);
      config.set("orbit.small", false);
      OpeningSequence sequence = new OpeningSequence(config);
      assertEquals(1, sequence.orbitCount);
      assertFalse(sequence.smallOrbiters);
      config.set("orbit.count", 17);
      assertEquals(16, new OpeningSequence(config).orbitCount);
   }

   @Test public void risingScoreRetainsItsFastIntroAndFinalAscendingNote() {
      OpeningSequence sequence = new OpeningSequence(new YamlConfiguration());
      List<Sound> instruments = new ArrayList<>();
      List<Float> notes = new ArrayList<>();
      OpeningSequence.SoundSink recorder = (sound, volume, pitch) -> {
         instruments.add(sound);
         notes.add(pitch);
      };
      sequence.play(0, recorder);
      sequence.play(59, recorder);
      sequence.play(60, recorder);
      sequence.play(118, recorder);
      sequence.play(119, recorder);
      assertEquals(Arrays.asList(Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_SNARE,
            Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS), instruments);
      assertEquals(Arrays.asList(2F, 0.7F, 1F, 2F), notes.subList(0, 4));
      assertEquals(1.36F, notes.get(4), 1e-5);
      assertEquals(1.82F, notes.get(5), 1e-5);
   }

   @Test public void packagedDefaultsGiveOldConfigsOneBurstThenThreeBassNotes() throws Exception {
      YamlConfiguration old = new YamlConfiguration();
      try (InputStreamReader input = new InputStreamReader(getClass().getResourceAsStream("/classic-341.yml"), StandardCharsets.UTF_8)) {
         old.setDefaults(YamlConfiguration.loadConfiguration(input));
      }
      OpeningSequence sequence = new OpeningSequence(old.getConfigurationSection("animation"));
      assertFalse(sequence.giftTexture.isEmpty());
      List<Integer> ticks = new ArrayList<>();
      List<Sound> sounds = new ArrayList<>();
      List<Float> pitches = new ArrayList<>();
      for (int tick = sequence.burstTick; tick <= sequence.rewardTick + sequence.resultTicks; tick++) {
         final int now = tick;
         sequence.play(tick, (sound, volume, pitch) -> {
            ticks.add(now);
            sounds.add(sound);
            pitches.add(pitch);
         });
      }
      assertEquals(Arrays.asList(120, 140, 142, 144), ticks);
      assertEquals(Arrays.asList(Sound.ENTITY_GENERIC_EXPLODE, Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS), sounds);
      assertEquals(Arrays.asList(1F, 1F, 0.7F, 0.5F), pitches);
   }

   @Test public void revealSettingsControlAllThreeAttacksAndAcceptLegacySoundName() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("timing.burst-tick", 75);
      config.set("reveal-bass.sound", "NOTE_BASS");
      config.set("reveal-bass.volume", 0.55);
      config.set("reveal-bass.delay-ticks", 3);
      config.set("reveal-bass.interval-ticks", 4);
      config.set("reveal-bass.pitches", Arrays.asList(0.8, 1, 1.2));
      OpeningSequence sequence = new OpeningSequence(config);
      List<Integer> ticks = new ArrayList<>();
      List<Float> pitches = new ArrayList<>();
      for (int tick = sequence.burstTick + 1; tick <= sequence.rewardTick; tick++) {
         final int now = tick;
         sequence.play(tick, (sound, volume, pitch) -> {
            assertEquals(Sound.BLOCK_NOTE_BASS, sound);
            assertEquals(0.55F, volume, 1e-6);
            ticks.add(now);
            pitches.add(pitch);
         });
      }
      assertEquals(Arrays.asList(78, 82, 86), ticks);
      assertEquals(Arrays.asList(0.8F, 1F, 1.2F), pitches);
      config.set("reveal-bass.enabled", false);
      sequence = new OpeningSequence(config);
      for (int tick = sequence.burstTick + 1; tick <= sequence.rewardTick; tick++) {
         sequence.play(tick, (sound, volume, pitch) -> fail("Disabled bass played"));
      }
   }

   @Test public void malformedBassSettingsStillKeepThreeNotesInsideThePause() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("timing.hover-ticks", 8);
      config.set("reveal-bass.delay-ticks", 500);
      config.set("reveal-bass.interval-ticks", 0);
      config.set("reveal-bass.sound", "unknown");
      config.set("reveal-bass.pitches", Arrays.asList(1, "bad", -1));
      OpeningSequence sequence = new OpeningSequence(config);
      List<Float> pitches = new ArrayList<>();
      for (int tick = sequence.burstTick + 1; tick < sequence.rewardTick; tick++) {
         sequence.play(tick, (sound, volume, pitch) -> {
            assertEquals(Sound.BLOCK_NOTE_BASS, sound);
            pitches.add(pitch);
         });
      }
      assertEquals(Arrays.asList(1F, 0.7F, 0.5F), pitches);
   }

   @Test public void revealBassCannotRepeatTheBurstEvenWithAnExplosiveSoundConfigured() {
      for (String explosion : Arrays.asList("ENTITY_GENERIC_EXPLODE", "ENTITY_FIREWORK_BLAST", "EXPLODE", "FIREWORK_BLAST")) {
         YamlConfiguration config = new YamlConfiguration();
         config.set("reveal-bass.sound", explosion);
         OpeningSequence sequence = new OpeningSequence(config);
         List<Sound> sounds = new ArrayList<>();
         for (int tick = sequence.burstTick + 1; tick <= sequence.rewardTick; tick++) {
            sequence.play(tick, (sound, volume, pitch) -> sounds.add(sound));
         }
         assertEquals(Arrays.asList(Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS, Sound.BLOCK_NOTE_BASS), sounds);
      }
   }
}
