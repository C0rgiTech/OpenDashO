package com.preemptive.dasho.support.crypto;

import java.util.Random;

public class PasswordGenerator {
    private static final Random random = new Random();

    public static String generate(int param0) {
        return PasswordGenerator.generateAlphaNumeric(param0, true, true);
    }

    public static String generateAlphaNumeric(int param0, boolean param1, boolean param2) {
        return PasswordGenerator.generateWithClasses(param0, 0, 0, param1, param2);
    }

    public static String generateWithClasses(int param0, int param1, int param2, boolean param3, boolean param4) {
        return PasswordGenerator.generateCustom(param0, param1, param2, param3, param4, null, random);
    }

   public static String generateCustom(int param0, int param1, int param2, boolean param3, boolean param4, char[] param5, Random param6) {
      if (param0 == 0) {
         return "";
      } else if (param0 < 0) {
         throw new IllegalArgumentException("Requested random string length " + param0 + " is less than 0.");
      } else if (param5 != null && param5.length == 0) {
         throw new IllegalArgumentException("The chars array must not be empty");
      } else {
         if (param1 == 0 && param2 == 0) {
            if (param5 != null) {
               param2 = param5.length;
            } else if (!param3 && !param4) {
               param2 = 1114111;
            } else {
               param2 = 123;
               param1 = 32;
            }
         } else if (param2 <= param1) {
            throw new IllegalArgumentException("Parameter end (" + param2 + ") must be greater than start (" + param1 + ")");
         }

         if (param5 != null || (!param4 || param2 > 48) && (!param3 || param2 > 65)) {
            var v7 = new StringBuilder(param0);
            int v8 = param2 - param1;

            while (true) {
               int var10000 = param0;
               param0 += -1;
               if (var10000 == 0) {
                  return v7.toString();
               }

               int v9;
               if (param5 == null) {
                  v9 = param6.nextInt(v8) + param1;
                  switch (Character.getType(v9)) {
                     case 0:
                     case 18:
                     case 19:
                        param0++;
                        continue;
                  }
               } else {
                  v9 = param5[param6.nextInt(v8) + param1];
               }

               int v10 = Character.charCount(v9);
               if (param0 == 0 && v10 > 1) {
                  param0++;
               } else if (param3 && Character.isLetter(v9) || param4 && Character.isDigit(v9) || !param3 && !param4) {
                  v7.appendCodePoint(v9);
                  if (v10 == 2) {
                     param0 += -1;
                  }
               } else {
                  param0++;
               }
            }
         } else {
            throw new IllegalArgumentException(
               "Parameter end (" + param2 + ") must be greater then (" + 48 + ") for generating digits or greater then (" + 65 + ") for generating letters."
            );
         }
      }
   }
}
