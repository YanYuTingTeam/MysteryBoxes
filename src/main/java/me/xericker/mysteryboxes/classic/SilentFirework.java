package me.xericker.mysteryboxes.classic;

import java.util.List;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Location;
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

   private SilentFirework() {}

   static void display(Location center, FireworkObject firework, boolean fading, int count, double radius) {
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
