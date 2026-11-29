package org.yaml.snakeyaml.constructor;

public class Tuple<T, K> {
   private final T first;
   private final K second;

   public Tuple(T param1, K param2) {
      this.first = (T)param1;
      this.second = (K)param2;
   }

   public K getSecond() {
      return this.second;
   }

   public T getFirst() {
      return this.first;
   }
}
