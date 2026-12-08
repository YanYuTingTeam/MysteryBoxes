package me.xericker.mysteryboxes.other;

import java.util.NavigableMap;
import java.util.Random;
import java.util.TreeMap;

public class RandomCollection<E> {
   private final NavigableMap<Double, E> NAVIGABLE_MAP = new TreeMap<>();
   private final Random RANDOM;
   private double total = 0.0;

   public RandomCollection() {
      this(new Random());
   }

   public RandomCollection(Random RANDOM) {
      this.RANDOM = RANDOM;
   }

   public RandomCollection<E> add(double weight, E result) {
      if (weight <= 0.0) {
         return this;
      } else {
         this.total += weight;
         this.NAVIGABLE_MAP.put(this.total, result);
         return this;
      }
   }

   public E next() {
      double value = this.RANDOM.nextDouble() * this.total;
      return this.NAVIGABLE_MAP.higherEntry(value).getValue();
   }
}
