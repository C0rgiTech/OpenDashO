package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.util.Properties;

public abstract class AbstractLoggerProvider
implements Logger {
    @Override
    public final Logger getLogger(String param1) {
        if (AbstractLoggerProvider.isBlank(param1)) {
            return this;
        }
        String v2 = this.getLogFileName();
        String v3 = AbstractLoggerProvider.isBlank(v2) || ResourceLoader.getLog() == this ? param1 : v2 + "." + param1;
        Logger v4 = ResourceLoader.getEntries().get(v3);
        if (v4 != null) return v4;
        Logger v5 = this.getLogger2(v3);
        v4 = ResourceLoader.getCache().putIfAbsent(v3, v5);
        if (v4 != null) return v4;
        return v5;
    }

    public abstract Logger getLogger2(String var1);

    private static boolean isBlank(String param0) {
        if (param0 == null) {
            return true;
        }
        int v1 = param0.length();
        int v2 = 0;
        while (v2 < v1) {
            char v3 = param0.charAt(v2);
            if (!Character.isWhitespace(v3)) {
                return false;
            }
            ++v2;
        }
        return true;
    }

   public static int getLevelFromProperties(Properties param0, String param1) {
      if (param0 != null && !param0.isEmpty() && param1 != null) {
         var v2 = param1;

         while (v2 != null && v2.length() > 0) {
            var v3 = param0.getProperty(v2 + ".LEVEL");
            int v4 = parseLevel(v2 + ".LEVEL", v3);
            if (v4 != -1) {
               return v4;
            }

            int v5 = v2.lastIndexOf(46);
            if (v5 >= 0) {
               v2 = v2.substring(0, v5);
            } else {
               v2 = null;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

    public static String getProperty(Properties param0, String param1, String param2) {
        String v3 = param1;
        while (true) {
            if (v3 == null) return null;
            if (v3.length() <= 0) {
                return null;
            }
            String v4 = param0.getProperty(v3 + "." + param2);
            if (v4 != null) {
                return v4;
            }
            int v5 = v3.lastIndexOf(46);
            if (v5 < 0) return null;
            v3 = v3.substring(0, v5);
        }
    }

    public static int parseLevel(String param0, String param1) {
        if (param1 == null) {
            return -1;
        }
        String v2 = param1.trim();
        if ("ALL".equalsIgnoreCase(v2)) {
            return 0;
        }
        if ("DEBUG".equalsIgnoreCase(v2)) {
            return 1;
        }
        if ("INFO".equalsIgnoreCase(v2)) {
            return 2;
        }
        if ("WARN".equalsIgnoreCase(v2)) {
            return 3;
        }
        if (!"OFF".equalsIgnoreCase(v2)) {
            System.err.println("Unknown StdErrLog level [" + param0 + "]=[" + v2 + "], expecting only [ALL, DEBUG, INFO, WARN, OFF] as values.");
            return -1;
        }
        return 10;
    }

   public static String trimLevel(String param0) {
      if (param0 != null && !param0.isEmpty()) {
         int v1 = param0.length();
         var v2 = new StringBuilder(v1);
         boolean v3 = false;
         boolean v4 = false;
         int v5 = -1;
         int v6 = -1;

         for (int v7 = 0; v7 < v1; v7++) {
            char v8 = param0.charAt(v7);
            if (!v3) {
               v3 = Character.isJavaIdentifierStart(v8);
               if (v3) {
                  if (v5 >= 0) {
                     v2.append(param0.charAt(v5));
                     v4 = true;
                  }

                  v5 = v7;
               }
            }

            if (v3) {
               if (!Character.isJavaIdentifierPart(v8)) {
                  v3 = false;
               } else {
                  v6 = v7;
               }
            }
         }

         if (v5 >= 0 && v6 >= v5) {
            if (v4) {
               v2.append('.');
            }

            v2.append(param0, v5, v6 + 1);
         }

         return v2.toString();
      } else {
         return "";
      }
   }

    @Override
    public void debugElapsed(String param1, long param2) {
        if (this.isDebugEnabled()) {
            this.debug(param1, new Object[]{new Long(param2)});
        }
    }
}

