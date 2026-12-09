package me.xericker.mysteryboxes.classic;

import java.util.List;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

/** A rocket detonation also plays a client-side blast. Draw the configured sparks directly. */
final class SilentFirework {
   private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
   private static final double[][] CREEPER = {
      {-0.5, 0.7}, {-0.1, 0.7}, {-0.1, 0.3}, {0.1, 0.3}, {0.1, 0.7}, {0.5, 0.7},
      {0.5, 0.3}, {0.2, 0.3}, {0.2, 0}, {0.4, 0}, {0.4, -0.7}, {0.1, -0.7},
      {0.1, -0.4}, {-0.1, -0.4}, {-0.1, -0.7}, {-0.4, -0.7}, {-0.4, 0}, {-0.2, 0},
      {-0.2, 0.3}, {-0.5, 0.3}
   };

   private final boolean whiteBall;
   private final int points;
   private final double radius;
   final int fadeTicks;

   SilentFirework(ConfigurationSection animation) {
      whiteBall = animation.getBoolean("reveal-firework.white-ball.enabled", true);
      // Existing installations keep their prize-effect geometry when they select that style.
      String path = whiteBall ? "reveal-firework.white-ball." : "reveal-firework.";
      points = OpeningSequence.integer(animation, path + "points", whiteBall ? 40 : 24, 8, 64);
      radius = OpeningSequence.decimal(animation, path + "radius", whiteBall ? 1.6 : 0.8, 0.1, 3);
      fadeTicks = OpeningSequence.integer(animation, path + "fade-ticks", whiteBall ? 10 : 5, 1, 20);
   }

   void display(Location center, List<FireworkObject> fireworks, int age) {
      if (whiteBall) {
         if (age % 2 == 0 || age == fadeTicks) whiteBurst(center, age);
      } else if (age == 0 || age == fadeTicks) {
         for (FireworkObject firework : fireworks) prizeBurst(center, firework, age > 0, points, radius);
      }
   }

   private void whiteBurst(Location center, int age) {
      // Native rocket sparks travel between frames. Re-emit along the same rays as they slow and fall.
      double t = (double)age / fadeTicks;
      double distance = radius * (1 - (1 - t) * (1 - t));
      double fall = radius * 0.2 * t * t;
      float speed = (float)(2 * radius / fadeTicks * (1 - t));
      float downwardSpeed = (float)(0.4 * radius * t / fadeTicks);
      for (int i = 0; i < points; i++) {
         if (t >= 0.75 && i % 2 == 0) continue;
         Vector ray = direction(Type.BALL, i, points, 0);
         Location spark = center.clone().add(ray.getX() * distance, ray.getY() * distance - fall, ray.getZ() * distance);
         ClassicParticles.emit(spark, Effect.FIREWORKS_SPARK, (float)ray.getX() * speed,
               (float)ray.getY() * speed - downwardSpeed, (float)ray.getZ() * speed, 1F, 0);
      }
   }

   private static void prizeBurst(Location center, FireworkObject firework, boolean fading, int count, double radius) {
      Type type = firework.getType();
      Location origin = center.clone().add(0, Math.max(0, firework.getPower()), 0);
      List<Color> palette = fading ? firework.getFadeColors() : firework.getColors();
      if (type == Type.BALL_LARGE) radius *= 1.6;
      if (fading) radius *= 1.35;
      for (int i = 0; i < count; i++) {
         if (fading && firework.isFlicker() && i % 2 == 0) continue;
         Vector direction = direction(type, i, count, Math.toRadians(center.getYaw()));
         Location spark = origin.clone().add(direction.clone().multiply(radius));
         if (fading) spark.subtract(0, 0.15, 0);
         Color color = palette.get(i % palette.size());
         // For a zero-count legacy coloured-dust packet, RGB is encoded in the three offsets.
         ClassicParticles.emit(spark, Effect.COLOURED_DUST, Math.max(0.0001F, color.getRed() / 255F),
               color.getGreen() / 255F, color.getBlue() / 255F, 1F, 0);
         if (!fading || firework.isFlicker()) {
            ClassicParticles.emit(spark, Effect.FIREWORKS_SPARK, (float) direction.getX(), (float) direction.getY(),
                  (float) direction.getZ(), 0.12F, 0);
         }
         if (firework.isTrail()) {
            ClassicParticles.emit(origin.clone().add(direction.multiply(radius * 0.72)), Effect.FIREWORKS_SPARK,
                  0, 0, 0, 0, 1);
         }
      }
   }

   private static Vector direction(Type type, int index, int count, double yaw) {
      double progress = (double) index / count;
      if (type == Type.STAR || type == Type.CREEPER) {
         int vertices = type == Type.STAR ? 10 : CREEPER.length;
         double segment = progress * vertices;
         int from = (int) segment;
         int to = (from + 1) % vertices;
         Vector start = vertex(type, from, yaw);
         return start.add(vertex(type, to, yaw).subtract(start).multiply(segment - from));
      }
      // A Fibonacci sphere distributes white sparks uniformly, including at the poles.
      double y = 1 - 2 * (index + 0.5) / count;
      double horizontal = Math.sqrt(1 - y * y);
      Vector ray = new Vector(horizontal * Math.cos(index * GOLDEN_ANGLE), y, horizontal * Math.sin(index * GOLDEN_ANGLE));
      if (type == Type.BURST) ray.setY(y * 0.5 + 0.5).setZ(ray.getZ() + 0.5);
      return ray;
   }

   private static Vector vertex(Type type, int vertex, double yaw) {
      double x, y;
      if (type == Type.STAR) {
         double radius = vertex % 2 == 0 ? 1 : 0.4;
         double angle = vertex * Math.PI / 5;
         x = radius * Math.sin(angle);
         y = radius * Math.cos(angle);
      } else {
         x = CREEPER[vertex][0];
         y = CREEPER[vertex][1];
      }
      return new Vector(x * Math.cos(yaw), y, x * Math.sin(yaw));
   }
}
