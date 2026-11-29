package org.objectweb.asm;

public final class LabelEntry {
   public final int tag;
   public final Label label;
   public LabelEntry next;

   public LabelEntry(int param1, Label param2) {
      this.tag = param1;
      this.label = param2;
   }
}
