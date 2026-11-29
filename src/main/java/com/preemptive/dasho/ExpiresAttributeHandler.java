package com.preemptive.dasho;

import com.preemptive.dasho.AcceptAllCookieSpec;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.TextPredicates;
import java.io.Serializable;
import java.util.BitSet;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class ExpiresAttributeHandler
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    public static final TimeZone TIME_ZONE;
    private static final BitSet DELIMITER_BITS;
    private static final Map<String, Integer> PATTERN_FLAGS;
    private static final Pattern MONTH_PATTERN;
    private static final Pattern WEEKDAY_PATTERN;
    private static final Pattern TIME_PATTERN;
    private static final Pattern DELIMITER_PATTERN;

    @Override
   public void parse(SetCookie param1, String param2) throws MalformedCookieException {
      ArgumentAssertions.checkNotNull(param1, "Cookie");
      if (!TextPredicates.isNumeric(param2)) {
         var v3 = new BoundsCounter(0, param2.length());
         var v4 = new StringBuilder();
         int v5 = 0;
         int v6 = 0;
         int v7 = 0;
         int v8 = 0;
         int v9 = 0;
         int v10 = 0;
         boolean v11 = false;
         boolean v12 = false;
         boolean v13 = false;
         boolean v14 = false;

         try {
            while (!v3.hasNext()) {
               this.parseValue(param2, v3);
               v4.setLength(0);
               this.appendValue(param2, v3, v4);
               if (v4.length() == 0) {
                  break;
               }

               if (!v11) {
                  var v15 = MONTH_PATTERN.matcher(v4);
                  if (v15.matches()) {
                     v11 = true;
                     v7 = Integer.parseInt(v15.group(1));
                     v6 = Integer.parseInt(v15.group(2));
                     v5 = Integer.parseInt(v15.group(3));
                     continue;
                  }
               }

               if (!v12) {
                  var var17 = WEEKDAY_PATTERN.matcher(v4);
                  if (var17.matches()) {
                     v12 = true;
                     v8 = Integer.parseInt(var17.group(1));
                     continue;
                  }
               }

               if (!v13) {
                  var var18 = TIME_PATTERN.matcher(v4);
                  if (var18.matches()) {
                     v13 = true;
                     v9 = PATTERN_FLAGS.get(var18.group(1).toLowerCase(Locale.ROOT));
                     continue;
                  }
               }

               if (!v14) {
                  var var19 = DELIMITER_PATTERN.matcher(v4);
                  if (var19.matches()) {
                     v14 = true;
                     v10 = Integer.parseInt(var19.group(1));
                  }
               }
            }
         } catch (NumberFormatException var16) {
            throw new MalformedCookieException("Invalid 'expires' attribute: " + param2);
         }

         if (v11 && v12 && v13 && v14) {
            if (v10 >= 70 && v10 <= 99) {
               v10 += 1900;
            }

            if (v10 >= 0 && v10 <= 69) {
               v10 += 2000;
            }

            if (v8 >= 1 && v8 <= 31 && v10 >= 1601 && v7 <= 23 && v6 <= 59 && v5 <= 59) {
               var var20 = Calendar.getInstance();
               var20.setTimeZone(TIME_ZONE);
               var20.setTimeInMillis(0L);
               var20.set(13, v5);
               var20.set(12, v6);
               var20.set(11, v7);
               var20.set(5, v8);
               var20.set(2, v9);
               var20.set(1, v10);
               param1.setExpiryDate(var20.getTime());
            } else {
               throw new MalformedCookieException("Invalid 'expires' attribute: " + param2);
            }
         } else {
            throw new MalformedCookieException("Invalid 'expires' attribute: " + param2);
         }
      }
   }

    private final void parseValue(CharSequence param1, BoundsCounter param2) {
        char v7;
        int v3 = param2.getLowerBound();
        int v4 = param2.getLowerBound();
        int v5 = param2.getUpperBound();
        int v6 = v4;
        while (v6 < v5 && DELIMITER_BITS.get(v7 = param1.charAt(v6))) {
            ++v3;
            ++v6;
        }
        param2.setCurrent(v3);
    }

    private final void appendValue(CharSequence param1, BoundsCounter param2, StringBuilder param3) {
        int v4 = param2.getLowerBound();
        int v5 = param2.getLowerBound();
        int v6 = param2.getUpperBound();
        int v7 = v5;
        while (true) {
            char v8;
            if (v7 >= v6 || DELIMITER_BITS.get(v8 = param1.charAt(v7))) {
                param2.setCurrent(v4);
                return;
            }
            ++v4;
            param3.append(v8);
            ++v7;
        }
    }

    @Override
    public String getAttributeName() {
        return "expires";
    }

    static {
        int v1;
        TIME_ZONE = TimeZone.getTimeZone("UTC");
        BitSet v2 = new BitSet();
        v2.set(9);
        for (v1 = 32; v1 <= 47; ++v1) {
            v2.set(v1);
        }
        for (v1 = 59; v1 <= 64; ++v1) {
            v2.set(v1);
        }
        for (v1 = 91; v1 <= 96; ++v1) {
            v2.set(v1);
        }
        v1 = 123;
        while (true) {
            if (v1 > 126) {
                DELIMITER_BITS = v2;
                ConcurrentHashMap<String, Integer> v3 = new ConcurrentHashMap<String, Integer>(12);
                v3.put("jan", 0);
                v3.put("feb", 1);
                v3.put("mar", 2);
                v3.put("apr", 3);
                v3.put("may", 4);
                v3.put("jun", 5);
                v3.put("jul", 6);
                v3.put("aug", 7);
                v3.put("sep", 8);
                v3.put("oct", 9);
                v3.put("nov", 10);
                v3.put("dec", 11);
                PATTERN_FLAGS = v3;
                MONTH_PATTERN = Pattern.compile("^([0-9]{1,2}):([0-9]{1,2}):([0-9]{1,2})([^0-9].*)?$");
                WEEKDAY_PATTERN = Pattern.compile("^([0-9]{1,2})([^0-9].*)?$");
                TIME_PATTERN = Pattern.compile("^(jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)(.*)?$", 2);
                DELIMITER_PATTERN = Pattern.compile("^([0-9]{2,4})([^0-9].*)?$");
                break;
            }
            v2.set(v1);
            ++v1;
        }
    }
}

