package com.preemptive.dasho.support.logging;

public class ParseException
extends Exception {
    private static final long serialVersionUID = -5437299376222011036L;

   public static String escapeNonPrintable(String param0) {
      var v1 = param0.toCharArray();
      int v2 = 0;

      while (v2 < v1.length && v1[v2] >= ' ') {
         v2++;
      }

      if (v2 == v1.length) {
         return param0;
      } else {
         var v3 = new StringBuilder(v1.length << 1);

         for (int var6 = 0; var6 < v1.length; var6++) {
            int v4 = v1[var6];
            if (v4 < ' ') {
               v3.append("[0x");
               var v5 = Integer.toHexString(var6);
               if (v5.length() == 1) {
                  v3.append("0");
               }

               v3.append(v5);
               v3.append("]");
            } else {
               v3.append(v4);
            }
         }

         return v3.toString();
      }
   }

    public ParseException() {
    }

    public ParseException(String param1) {
        super(ParseException.escapeNonPrintable(param1));
    }

    public ParseException(String param1, Throwable param2) {
        super(ParseException.escapeNonPrintable(param1));
        this.initCause(param2);
    }
}
