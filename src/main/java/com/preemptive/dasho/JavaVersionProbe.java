package com.preemptive.dasho;

import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.MutableBoolean;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.ProcessRunner;
import com.preemptive.dasho.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JavaVersionProbe {
    private static final Pattern javaHome = Pattern.compile("(.*)?full version *\"([^0-9]*(?:([1-9][0-9]*)(?:[.]([0-9]*))?)?.*)\"");
    private final Platform versionOutput;

    public JavaVersionProbe(Platform param1) {
        this.versionOutput = param1;
    }

    public ProcessResult runCommand(String param1, boolean param2) throws IOException, InterruptedException {
        return this.runWithTimeout(param1, 1000L, param2);
    }

    public ProcessResult runWithTimeout(String param1, long param2, boolean param4) throws IOException, InterruptedException {
        String v5 = this.execute(param1, "-fullversion", param2, param4);
        if (v5 == null) {
            return null;
        }
        return this.run(v5);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final String execute(String param1, String param2, long param3, boolean param5) throws IOException, InterruptedException {
      File v6 = new File(param1);
      if (!v6.exists()) {
         return null;
      }
      if (v6.isDirectory()) {
         v6 = new File(v6, "bin/java" + (this.versionOutput.isWindows() ? ".exe" : ""));
      }
      if (!v6.exists()) {
         return null;
      }
      ByteArrayOutputStream v7 = new ByteArrayOutputStream();
      ByteArrayOutputStream v11 = new ByteArrayOutputStream();
      PrintStream v9 = new PrintStream(v7);
      String v18 = null;
      try {
         PrintStream v13 = new PrintStream(v11);
         try {
            ProcessRunner v15 = new ProcessRunner(v6.getAbsolutePath());
            v15.setVerbose(param5);
            v15.setStdout(v9);
            v15.setStderr(v13);
            Process v16 = v15.run(param2);
            int v17 = param3 <= 0L ? v16.waitFor() : this.awaitProcess(v16, param3, param5);
            if (v17 == 0) {
               v15.waitForCompletion();
               v18 = v7.toString(StandardCharsets.UTF_8.name()) + HtmlTextUtils.LINE_SEPARATOR + v11.toString(StandardCharsets.UTF_8.name());
            }
         } finally {
            v13.close();
         }
      } finally {
         v9.close();
      }
      return v18;
   }

   private final int awaitProcess(Process param1, long param2, final boolean param4) throws InterruptedException {
      final MutableBoolean v5 = new MutableBoolean(true);
      final MutableBoolean v6 = new MutableBoolean(true);
      final Object v7 = new Object();
      Thread v9 = new Thread(new Runnable() {
         public void run() {
            synchronized (v7) {
               try {
                  v7.wait(param2);
               } catch (InterruptedException interruptedException) {
               }
               v6.reset();
               if (!v5.booleanValue()) {
                  return;
               }
               param1.destroy();
               if (!param4) {
                  return;
               }
               System.out.println("[bin/java -fullversion terminated early]");
            }
         }
      });
      v9.start();
      int v8 = param1.waitFor();
      synchronized (v7) {
         if (v6.booleanValue()) {
            v5.reset();
            v7.notify();
         }
      }
      return v8;
   }

   private final ProcessResult run(String param1) {
      String v4 = null;
      Matcher v2 = null;
      Scanner v3 = new Scanner(param1);
      while (v3.hasNextLine()) {
         String v5 = v3.nextLine();
         if (!v5.isEmpty()) {
            v4 = v5;
            v2 = javaHome.matcher(v5);
            if (v2.matches()) {
               break;
            }
            v2 = null;
         }
      }
      v3.close();
      if (v4 == null) {
         return null;
      }
      v4 = this.getJavaVersion(v4);
      String v6;
      String v7;
      String var10;
      if (v2 == null) {
         v6 = "unknown";
         var10 = "unknown";
         v7 = "unknown";
      } else {
         v6 = this.readOutput(v2.group(1));
         var10 = this.readOutput(v2.group(2));
         String v8 = v2.group(3);
         if (StringUtils.isNumeric(v8)) {
            v7 = "unknown";
         } else if (v8.equals("1")) {
            v7 = this.readOutput(v2.group(4));
         } else {
            v7 = this.parseVersion(v8);
         }
      }
      return new ProcessResult(v4, v6, var10, v7);
   }

   private final String readOutput(String param1) {
      return StringUtils.isNumeric(param1) ? "unknown" : this.getJavaVersion(param1.trim());
   }

   private final String getJavaVersion(String param1) {
      param1 = param1.replaceAll("[^-A-Za-z0-9._+ \"'()]", "");
      return this.parseVersion(param1);
   }

   private final String parseVersion(String param1) {
      return StringUtils.substring(param1, 0, 128);
   }

    public static class ProcessResult {
        public final String exitCode;
        public final String output;
        public final String errorOutput;
        public final String durationMillis;

        public ProcessResult(String param1, String param2, String param3, String param4) {
            this.exitCode = param1;
            this.output = param2;
            this.errorOutput = param3;
            this.durationMillis = param4;
        }
    }
}
