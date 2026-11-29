package org.objectweb.asm;

public final class AttributeSet {
   private int count;
   private Attribute[] attributes = new Attribute[6];

   public final void add(Attribute param1) {
      for (Attribute v2 = param1; v2 != null; v2 = v2.nextAttribute) {
         if (!this.contains(v2)) {
            this.store(v2);
         }
      }
   }

   public final Attribute[] toArray() {
      var v1 = new Attribute[this.count];
      System.arraycopy(this.attributes, 0, v1, 0, this.count);
      return v1;
   }

   private final boolean contains(Attribute param1) {
      for (int v2 = 0; v2 < this.count; v2++) {
         if (this.attributes[v2].type.equals(param1.type)) {
            return true;
         }
      }

      return false;
   }

   private final void store(Attribute param1) {
      if (this.count >= this.attributes.length) {
         var v2 = new Attribute[this.attributes.length + 6];
         System.arraycopy(this.attributes, 0, v2, 0, this.count);
         this.attributes = v2;
      }

      this.attributes[this.count++] = param1;
   }
}
