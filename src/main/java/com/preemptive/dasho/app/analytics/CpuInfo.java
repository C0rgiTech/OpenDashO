package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.regex.Pattern;

public class CpuInfo {
    private static final String KEY_VENDOR;
    private static final String KEY_MODEL_NAME;
    private static final String KEY_CPU_MHZ;
    private static final String KEY_CACHE_SIZE;
    private static final String KEY_FLAGS;
    private static final String KEY_BOGOMIPS;
    private static final String KEY_PROCESSOR;
    private static final String KEY_CPU_CORES;
    private static final String KEY_HARDWARE;
    private static CpuInfo instance;
    private static final Pattern CPU_LINE_PATTERN;
    private ArrayList<ExecutionTimingEntry> processors;

    public static CpuInfo getInstance() {
        if (instance != null) {
            return instance;
        }
        instance = new CpuInfo();
        return instance;
    }

   private CpuInfo() {
      LineNumberReader v1 = null;

      try {
         v1 = new LineNumberReader(new FileReader("/proc/cpuinfo"));
         var v2 = v1.readLine();

         while (v2 != null) {
            if (v2.startsWith("processor")) {
               v2 = this.parseValue(v1, v2);
            } else {
               v2 = v1.readLine();
            }
         }
      } catch (Throwable var10) {
      } finally {
         if (v1 != null) {
            try {
               v1.close();
            } catch (IOException var9) {
            }
         }
      }
   }

   private final String parseValue(LineNumberReader param1, String param2) throws IOException {
      var v3 = param2.split(":");
      var v4 = "cpu" + v3[1].trim();
      String v5 = null;
      String v6 = null;
      long v7 = 0L;
      long v9 = 0L;

      String v11;
      for (v11 = param1.readLine(); v11 != null; v11 = param1.readLine()) {
         v11 = v11.trim();
         if (v11.length() == 0) {
            break;
         }

         v3 = v11.split(":");
         if (v3.length > 1) {
            var v12 = v3[0].trim();
            var v13 = v3[1].trim();
            if (v12.equals("vendor_id")) {
               v5 = v13;
            } else if (v12.equals("model name")) {
               var v14 = CPU_LINE_PATTERN.matcher(v13);
               if (v14.matches()) {
                  v6 = v14.group(1).trim().replaceAll("  *", " ");
                  if (v6.charAt(v6.length() - 1) == '@') {
                     v6 = v6.substring(0, v6.length() - 1).trim();
                  }

                  v9 = (int)(parseFrequency(v14.group(2)) * 1000.0);
               } else {
                  v6 = v13.replaceAll("  *", " ");
               }
            } else if (v12.equals("cpu MHz")) {
               v7 = (int)parseFrequency(v13);
            }
         }
      }

      this.processors.add(new ExecutionTimingEntry(v4, v5, v6, 0, v7, v9));
      return v11;
   }

    public final Collection getProcessors() {
        return Collections.unmodifiableCollection(this.processors);
    }

    private static float parseFrequency(String param0) {
        float v1 = 0.0f;
        try {
            return Float.parseFloat(param0);
        }
        catch (NumberFormatException numberFormatException) {
            return v1;
        }
    }

    static {
        CPU_LINE_PATTERN = Pattern.compile("(.*)([1-9][0-9]*[.][0-9]*)[Gg][hH][Zz].*");
        KEY_VENDOR = "/proc/cpuinfo";
        KEY_MODEL_NAME = "processor";
        KEY_CPU_MHZ = ":";
        KEY_CACHE_SIZE = "cpu";
        KEY_FLAGS = "vendor_id";
        KEY_BOGOMIPS = "model name";
        KEY_PROCESSOR = "  *";
        KEY_CPU_CORES = " ";
        KEY_HARDWARE = "cpu MHz";
    }
}
