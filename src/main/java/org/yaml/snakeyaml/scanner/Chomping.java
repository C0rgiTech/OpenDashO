package org.yaml.snakeyaml.scanner;

public class Chomping {
   private final Boolean auto;
   private final int increment;

   public Chomping(Boolean param1, int param2) {
      this.auto = param1;
      this.increment = param2;
   }

   public boolean isAuto() {
      return this.auto == null || this.auto;
   }

   public boolean isStrict() {
      return this.auto != null && this.auto;
   }

   public int getIncrement() {
      return this.increment;
   }
}
