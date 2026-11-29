package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.support.json.FieldNamingStrategy;
import java.lang.reflect.Field;
import java.util.Locale;

public enum NameTransformMode implements FieldNamingStrategy
{
    NONE{

        @Override
        public String transform(Field param1) {
            return param1.getName();
        }
    }
    ,
    PREFIX{

        @Override
      public String transform(Field param1) {
         return param1.getName();
      }
    }
    ,
    SUFFIX{

        @Override
      public String transform(Field param1) {
         return param1.getName();
      }
    }
    ,
    HASH{

        @Override
      public String transform(Field param1) {
         return param1.getName();
      }
    }
    ,
    SHORT{

        @Override
      public String transform(Field param1) {
         return param1.getName();
      }
    }
    ,
    FULL{

        @Override
      public String transform(Field param1) {
         return param1.getName();
      }
    };

    private NameTransformMode() {
    }

    public static String apply(String param0, String param1) {
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        int v4 = param0.length();
        while (v3 < v4) {
            char v5 = param0.charAt(v3);
            if (Character.isUpperCase(v5) && v2.length() > 0) {
                v2.append(param1);
            }
            v2.append(v5);
            ++v3;
        }
        return v2.toString();
    }

    public static String transform(String param0) {
        int v1;
        int v2 = param0.length() - 1;
        for (v1 = 0; !Character.isLetter(param0.charAt(v1)) && v1 < v2; ++v1) {
        }
        char v3 = param0.charAt(v1);
        if (Character.isUpperCase(v3)) {
            return param0;
        }
        char v4 = Character.toUpperCase(v3);
        if (v1 == 0) {
            return v4 + param0.substring(1);
        }
        return param0.substring(0, v1) + v4 + param0.substring(v1 + 1);
    }

    NameTransformMode(String param1, int param2) {
    }
}
