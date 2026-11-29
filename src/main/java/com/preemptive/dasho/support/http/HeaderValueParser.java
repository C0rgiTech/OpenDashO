package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import java.util.BitSet;

public class HeaderValueParser {
    public static final HeaderValueParser INSTANCE = new HeaderValueParser();

    public static BitSet toBitSet(int ... param0) {
        BitSet v1 = new BitSet();
        for (int v4 : param0) {
            v1.set(v4);
        }
        return v1;
    }

    public static boolean isTokenChar(char param0) {
        return param0 == ' ' || param0 == '\t' || param0 == '\r' || param0 == '\n';
    }

    public String parseValue(GrowableCharBuffer param1, BoundsCounter param2, BitSet param3) {
        StringBuilder v4 = new StringBuilder();
        boolean v5 = false;
        boolean bl = true;
        block0: while (true) {
            if (!bl || (bl = false) || !true) {
                if (v5 && v4.length() > 0) {
                    v4.append(' ');
                }
                this.parseParameters(param1, param2, param3, v4);
                v5 = false;
            }
            while (!param2.hasNext()) {
                char v6 = param1.charAt(param2.getLowerBound());
                if (param3 != null && param3.get(v6)) {
                    return v4.toString();
                }
                if (!HeaderValueParser.isTokenChar(v6)) continue block0;
                this.skipValue(param1, param2);
                v5 = true;
            }
            return v4.toString();
        }
    }

    public String parseQuotedValue(GrowableCharBuffer param1, BoundsCounter param2, BitSet param3) {
        StringBuilder v4;
        block9: {
            char v6;
            boolean v5;
            block8: {
                v4 = new StringBuilder();
                v5 = false;
                if (!true) break block8;
                if (param2.hasNext()) return v4.toString();
                v6 = param1.charAt(param2.getLowerBound());
                if (param3 != null && param3.get(v6)) break block9;
            }
            do {
                if (HeaderValueParser.isTokenChar(v6)) {
                    this.skipValue(param1, param2);
                    v5 = true;
                } else if (v6 == '\"') {
                    if (v5 && v4.length() > 0) {
                        v4.append(' ');
                    }
                    this.parseElements(param1, param2, v4);
                    v5 = false;
                } else {
                    if (v5 && v4.length() > 0) {
                        v4.append(' ');
                    }
                    this.parseExtendedParameters(param1, param2, param3, v4);
                    v5 = false;
                }
                if (param2.hasNext()) return v4.toString();
                v6 = param1.charAt(param2.getLowerBound());
            } while (param3 == null || !param3.get(v6));
        }
        return v4.toString();
    }

    public void skipValue(GrowableCharBuffer param1, BoundsCounter param2) {
        char v7;
        int v3 = param2.getLowerBound();
        int v4 = param2.getLowerBound();
        int v5 = param2.getUpperBound();
        for (int v6 = v4; v6 < v5 && HeaderValueParser.isTokenChar(v7 = param1.charAt(v6)); ++v6) {
            ++v3;
        }
        param2.setCurrent(v3);
    }

    public void parseParameters(GrowableCharBuffer param1, BoundsCounter param2, BitSet param3, StringBuilder param4) {
        int v5 = param2.getLowerBound();
        int v6 = param2.getLowerBound();
        int v7 = param2.getUpperBound();
        for (int v8 = v6; v8 < v7; ++v8) {
            char v9 = param1.charAt(v8);
            if (param3 != null && param3.get(v9)) break;
            if (HeaderValueParser.isTokenChar(v9)) break;
            ++v5;
            param4.append(v9);
        }
        param2.setCurrent(v5);
    }

   public void parseExtendedParameters(GrowableCharBuffer param1, BoundsCounter param2, BitSet param3, StringBuilder param4) {
      int v5 = param2.getLowerBound();
      int v6 = param2.getLowerBound();
      int v7 = param2.getUpperBound();

      for (int v8 = v6; v8 < v7; v8++) {
         char v9 = param1.charAt(v8);
         if (param3 != null && param3.get(v9) || isTokenChar(v9) || v9 == '"') {
            break;
         }

         v5++;
         param4.append(v9);
      }

      param2.setCurrent(v5);
   }

   public void parseElements(GrowableCharBuffer param1, BoundsCounter param2, StringBuilder param3) {
      if (!param2.hasNext()) {
         int v4 = param2.getLowerBound();
         int v5 = param2.getLowerBound();
         int v6 = param2.getUpperBound();
         int v7 = param1.charAt(v4);
         if (v7 == '"') {
            v4++;
            v5++;
            boolean v8 = false;

            for (int v9 = v5; v9 < v6; v4++) {
               v7 = param1.charAt(v9);
               if (v8) {
                  if (v7 != '"' && v7 != '\\') {
                     param3.append('\\');
                  }

                  param3.append(v7);
                  v8 = false;
               } else {
                  if (v7 == '"') {
                     v4++;
                     break;
                  }

                  if (v7 == '\\') {
                     v8 = true;
                  } else if (v7 != '\r' && v7 != '\n') {
                     param3.append(v7);
                  }
               }

               v9++;
            }

            param2.setCurrent(v4);
         }
      }
   }
}
