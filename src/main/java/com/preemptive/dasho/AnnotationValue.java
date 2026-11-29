package com.preemptive.dasho;

import com.preemptive.dasho.CachedAttribute;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnnotationValue<V>
extends CachedAttribute<V> {
    private static final int[] intValues = new int[]{-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 31, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 26, -1, 27, 30, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 28, 29, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, -1};
    private final AnnotationValue<V>[] nestedValues;
    private final List<AnnotationValue<V>> stringValues = new ArrayList<AnnotationValue<V>>();
    private final char charValue;
    private String typeName;
    private V singleValue;

    public AnnotationValue() {
        super(true);
        this.nestedValues = new AnnotationValue[32];
        this.charValue = '\u0000';
    }

    private AnnotationValue(char param1) {
        super(true);
        this.nestedValues = new AnnotationValue[32];
        this.charValue = param1;
    }

    @Override
    public void clear() {
        Arrays.fill(this.nestedValues, null);
        this.stringValues.clear();
        this.typeName = null;
        this.singleValue = null;
    }

   public boolean put(String param1, V param2) {
      var v3 = this;
      int v4 = param1.length();

      for (int v5 = 0; v5 < v4; v5++) {
         int v6 = param1.charAt(v5);
         int v7 = v6 >= 0 && v6 < 127 ? intValues[v6] : -1;
         if (v7 >= 0) {
            if (v3.nestedValues[v7] == null) {
               v3.nestedValues[v7] = new AnnotationValue((char)v6);
            }

            v3 = v3.nestedValues[v7];
         } else {
            AnnotationValue v8 = null;
            int v9 = v3.stringValues.size();

            while (true) {
               int var10000 = v9;
               v9 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v8 = v3.stringValues.get(v9);
               if (v8.charValue == v6) {
                  break;
               }

               v8 = null;
            }

            if (v8 == null) {
               v8 = new AnnotationValue((char)v6);
               v3.stringValues.add(v8);
            }

            v3 = v8;
         }
      }

      v3.typeName = param2 == null ? null : param1;
      v3.singleValue = (V)param2;
      return true;
   }

    @Override
   public V getSubstring(String param1, int param2, int param3) {
      var v4 = this;

      for (int v5 = 0; v5 < param3; v5++) {
         int v6 = param1.charAt(param2 + v5);
         int v7 = v6 >= 0 && v6 < 127 ? intValues[v6] : -1;
         if (v7 >= 0) {
            if (v4.nestedValues[v7] == null) {
               return null;
            }

            v4 = v4.nestedValues[v7];
         } else {
            AnnotationValue v8 = null;
            int v9 = v4.stringValues.size();

            while (true) {
               int var10000 = v9;
               v9 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v8 = v4.stringValues.get(v9);
               if (v8.charValue == v6) {
                  break;
               }

               v8 = null;
            }

            if (v8 == null) {
               return null;
            }

            v4 = v8;
         }
      }

      return v4.singleValue;
   }

   public V parseByteValue(byte[] param1, int param2, int param3) {
      var v4 = this;

      for (int v5 = 0; v5 < param3; v5++) {
         int v6 = param1[param2 + v5];
         int v7 = v6 >= 0 && v6 < 127 ? intValues[v6] : -1;
         if (v7 >= 0) {
            if (v4.nestedValues[v7] == null) {
               break;
            }

            v4 = v4.nestedValues[v7];
         } else {
            AnnotationValue v8 = null;
            int v9 = v4.stringValues.size();

            while (true) {
               int var10000 = v9;
               v9 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v8 = v4.stringValues.get(v9);
               if (v8.charValue == v6) {
                  break;
               }

               v8 = null;
            }

            if (v8 == null) {
               break;
            }

            v4 = v8;
         }

         if (v4.typeName != null) {
            var var10 = v4.parseByteValue(param1, param2 + v5 + 1, param3 - v5 - 1);
            if (var10 != null) {
               return (V)var10;
            }
            break;
         }
      }

      return v4.singleValue;
   }

    @Override
   public V getSubsequence(String param1, int param2, int param3) {
      var v4 = this;

      for (int v5 = 0; v5 < param3; v5++) {
         int v6 = (byte)(255 & param1.charAt(param2 + v5));
         int v7 = v6 >= 0 && v6 < 127 ? intValues[v6] : -1;
         if (v7 >= 0) {
            if (v4.nestedValues[v7] == null) {
               break;
            }

            v4 = v4.nestedValues[v7];
         } else {
            AnnotationValue v8 = null;
            int v9 = v4.stringValues.size();

            while (true) {
               int var10000 = v9;
               v9 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v8 = v4.stringValues.get(v9);
               if (v8.charValue == v6) {
                  break;
               }

               v8 = null;
            }

            if (v8 == null) {
               break;
            }

            v4 = v8;
         }

         if (v4.typeName != null) {
            var var10 = v4.getSubsequence(param1, param2 + v5 + 1, param3 - v5 - 1);
            if (var10 != null) {
               return (V)var10;
            }
            break;
         }
      }

      return v4.singleValue;
   }

    @Override
    public V readFromBuffer(ByteBuffer param1, int param2, int param3) {
        if (param1.hasArray()) {
            return this.parseByteValue(param1.array(), param1.arrayOffset() + param1.position() + param2, param3);
        }
        return this.parseCharValue(param1, param2, param3);
    }

   private final V parseCharValue(ByteBuffer param1, int param2, int param3) {
      var v4 = this;
      int v5 = param1.position() + param2;

      for (int v6 = 0; v6 < param3; v6++) {
         int v7 = param1.get(v5++);
         int v8 = v7 >= 0 && v7 < 127 ? intValues[v7] : -1;
         if (v8 >= 0) {
            if (v4.nestedValues[v8] == null) {
               break;
            }

            v4 = v4.nestedValues[v8];
         } else {
            AnnotationValue v9 = null;
            int v10 = v4.stringValues.size();

            while (true) {
               int var10000 = v10;
               v10 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v9 = v4.stringValues.get(v10);
               if (v9.charValue == v7) {
                  break;
               }

               v9 = null;
            }

            if (v9 == null) {
               break;
            }

            v4 = v9;
         }

         if (v4.typeName != null) {
            var var11 = v4.readFromBuffer(param1, param2 + v6 + 1, param3 - v6 - 1);
            if (var11 != null) {
               return (V)var11;
            }
            break;
         }
      }

      return v4.singleValue;
   }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        AnnotationValue.appendTo(v1, this);
        if (v1.length() == 0) {
            return "{}";
        }
        v1.setCharAt(0, '{');
        v1.append('}');
        return v1.toString();
    }

   private static <V> void appendTo(Appendable param0, AnnotationValue<V> param1) {
      if (param1 != null) {
         if (param1.singleValue != null) {
            try {
               param0.append(',');
               param0.append(param1.typeName);
               param0.append('=');
               param0.append(param1.singleValue.toString());
            } catch (IOException var3) {
               throw new RuntimeException(var3);
            }
         }

         for (int v2 = 0; v2 < 32; v2++) {
            if (param1.nestedValues[v2] != null) {
               appendTo(param0, param1.nestedValues[v2]);
            }
         }

         int var4 = param1.stringValues.size();

         while (true) {
            int var10000 = var4;
            var4 += -1;
            if (var10000 <= 0) {
               break;
            }

            appendTo(param0, param1.stringValues.get(var4));
         }
      }
   }

    @Override
    public Set<String> keySet() {
        HashSet<String> v1 = new HashSet<String>();
        AnnotationValue.collectNestedValues(v1, this);
        return v1;
    }

    private static <V> void collectNestedValues(Set<String> param0, AnnotationValue<V> param1) {
        if (param1 != null) {
            int v2;
            if (param1.typeName != null) {
                param0.add(param1.typeName);
            }
            for (v2 = 0; v2 < 32; ++v2) {
                if (param1.nestedValues[v2] == null) continue;
                AnnotationValue.collectNestedValues(param0, param1.nestedValues[v2]);
            }
            v2 = param1.stringValues.size();
            while (true) {
                int n = v2;
                v2 += -1;
                if (n <= 0) break;
                AnnotationValue.collectNestedValues(param0, param1.stringValues.get(v2));
            }
        }
    }

    @Override
    public boolean isEmpty() {
        return false;
    }
}

