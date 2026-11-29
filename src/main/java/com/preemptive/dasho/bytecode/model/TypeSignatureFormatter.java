package com.preemptive.dasho.bytecode.model;

import java.util.HashMap;
import java.util.Map;

public class TypeSignatureFormatter {
    private static final Map<String, String> cache = new HashMap<String, String>();

    public static String getParameterTypes(String param0) {
        if (param0.charAt(0) == '(' && param0.charAt(1) == ')') {
            return "";
        }
        return TypeSignatureFormatter.decodeType(param0.substring(1, param0.indexOf(41)));
    }

    public static String getReturnType(String param0) {
        return TypeSignatureFormatter.getTypeName(TypeSignatureFormatter.getReturnDescriptor(param0));
    }

    public static String getReturnDescriptor(String param0) {
        return param0.substring(param0.indexOf(41) + 1);
    }

    public static String getTypeName(String param0) {
        if (param0.equals("V")) {
            return "void";
        }
        String string = TypeSignatureFormatter.decodeType(param0);
        return string;
    }

   private static String decodeType(String param0) {
      var v1 = cache.get(param0);
      if (v1 == null) {
         var v2 = new StringBuilder();
         int v3 = 0;
         int v4 = 0;
         int v5 = param0.length();

         while (v4 < v5) {
            Object v6 = null;
            switch (param0.charAt(v4)) {
               case 'B':
                  v6 = "byte";
                  break;
               case 'C':
                  v6 = "char";
                  break;
               case 'D':
                  v6 = "double";
                  break;
               case 'E':
               case 'G':
               case 'H':
               case 'K':
               case 'M':
               case 'N':
               case 'O':
               case 'P':
               case 'Q':
               case 'R':
               case 'T':
               case 'U':
               case 'V':
               case 'W':
               case 'X':
               case 'Y':
               default:
                  throw new IllegalArgumentException("Bad signature: " + param0);
               case 'F':
                  v6 = "float";
                  break;
               case 'I':
                  v6 = "int";
                  break;
               case 'J':
                  v6 = "long";
                  break;
               case 'L':
                  int v7 = param0.indexOf(59, v4 + 1);
                  if (v7 < 0) {
                     throw new IllegalArgumentException("Bad signature: " + param0);
                  }

                  v6 = param0.substring(v4 + 1, v7).replace('/', '.');
                  v4 = v7;
                  break;
               case 'S':
                  v6 = "short";
                  break;
               case 'Z':
                  v6 = "boolean";
                  break;
               case '[':
                  v3++;
            }

            v4++;
            if (v6 != null) {
               v2.append(v6);

               while (v3 > 0) {
                  v2.append("[]");
                  v3 += -1;
               }

               if (v4 < v5) {
                  v2.append(',');
               }
            }
         }

         v1 = v2.toString();
         cache.put(param0, v1);
      }

      return v1;
   }
}
