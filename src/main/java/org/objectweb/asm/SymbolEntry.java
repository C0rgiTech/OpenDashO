package org.objectweb.asm;

public final class SymbolEntry extends Symbol {
   public final int hashCode;
   public SymbolEntry next;

   public SymbolEntry(int param1, int param2, String param3, String param4, String param5, long param6, int param8) {
      super(param1, param2, param3, param4, param5, param6);
      this.hashCode = param8;
   }

   public SymbolEntry(int param1, int param2, String param3, int param4) {
      super(param1, param2, null, null, param3, 0L);
      this.hashCode = param4;
   }

   public SymbolEntry(int param1, int param2, String param3, long param4, int param6) {
      super(param1, param2, null, null, param3, param4);
      this.hashCode = param6;
   }

   public SymbolEntry(int param1, int param2, String param3, String param4, int param5) {
      super(param1, param2, null, param3, param4, 0L);
      this.hashCode = param5;
   }

   public SymbolEntry(int param1, int param2, long param3, int param5) {
      super(param1, param2, null, null, null, param3);
      this.hashCode = param5;
   }
}
