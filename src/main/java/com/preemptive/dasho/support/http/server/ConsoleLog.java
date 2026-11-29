package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.logging.AbstractLoggerProvider;
import com.preemptive.dasho.support.collections.DateCache;
import com.preemptive.dasho.support.logging.Logger;
import java.io.PrintStream;
import java.security.AccessControlException;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Jetty StdErr Logging Implementation")
public class ConsoleLog
extends AbstractLoggerProvider {
    private static final String logFileName;
    private static final Object[] levelFilterArgs;
    private static int currentIndentLevel;
    private static DateCache logFileWriter;
    private static final boolean debugEnabled;
    private static final boolean initialized;
    private static final boolean indentEnabled;
    private int indentWidth;
    private int stackTraceDepth;
    private PrintStream printStream;
    private boolean verbose;
    private boolean timestampEnabled = initialized;
    private final String logFileNamePrefix;
    public final String logFileExtension;
    private boolean appendToFile = false;

    static {
        logFileName = System.lineSeparator();
        levelFilterArgs = new Object[0];
        indentEnabled = Boolean.parseBoolean(ResourceLoader.properties.getProperty("org.eclipse.jetty.util.log.stderr.ESCAPE", "true"));
        debugEnabled = Boolean.parseBoolean(ResourceLoader.properties.getProperty("org.eclipse.jetty.util.log.SOURCE", ResourceLoader.properties.getProperty("org.eclipse.jetty.util.log.stderr.SOURCE", "false")));
        initialized = Boolean.parseBoolean(ResourceLoader.properties.getProperty("org.eclipse.jetty.util.log.stderr.LONG", "false"));
    }

    public static int configure(Properties param0, String param1) {
        int v2 = AbstractLoggerProvider.getLevelFromProperties((Properties)param0, (String)param1);
        if (v2 == -1 && (v2 = AbstractLoggerProvider.getLevelFromProperties((Properties)param0, (String)"log")) == -1) {
            v2 = 2;
        }
        return v2;
    }

    public ConsoleLog() {
        this(null);
    }

    public ConsoleLog(String param1) {
        this(param1, null);
    }

    public ConsoleLog(String param1, Properties param2) {
        String v4;
        boolean v3;
        boolean bl = v3 = param2 != ResourceLoader.properties;
        if (param2 != null && v3) {
            ResourceLoader.properties.putAll((Map<?, ?>)param2);
        }
        this.logFileNamePrefix = param1 == null ? "" : param1;
        this.logFileExtension = AbstractLoggerProvider.trimLevel((String)this.logFileNamePrefix);
        this.stackTraceDepth = this.indentWidth = ConsoleLog.configure(ResourceLoader.properties, this.logFileNamePrefix);
        try {
            v4 = AbstractLoggerProvider.getProperty((Properties)ResourceLoader.properties, (String)this.logFileNamePrefix, (String)"SOURCE");
            this.verbose = v4 == null ? debugEnabled : Boolean.parseBoolean(v4);
        }
        catch (AccessControlException accessControlException) {
            this.verbose = debugEnabled;
        }
        try {
            v4 = AbstractLoggerProvider.getProperty((Properties)ResourceLoader.properties, (String)this.logFileNamePrefix, (String)"STACKS");
            this.appendToFile = v4 != null && !Boolean.parseBoolean(v4);
            return;
        }
        catch (AccessControlException accessControlException) {
            return;
        }
    }

    @Override
    public String getLogFileName() {
        return this.logFileNamePrefix;
    }

    public void setVerbose(boolean param1) {
        this.timestampEnabled = param1;
    }

    public boolean isVerbose() {
        return this.appendToFile;
    }

    @Override
    public void debug2(String param1, Object ... param2) {
        if (this.indentWidth <= 3) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":WARN:", param1, param2);
            this.appendIndent(v3);
        }
    }

    @Override
    public void debug(Throwable param1) {
        this.warnWithError("", param1);
    }

    @Override
    public void warnWithError(String param1, Throwable param2) {
        if (this.indentWidth <= 3) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":WARN:", param1, param2);
            this.appendIndent(v3);
        }
    }

    @Override
    public void info(String param1, Object ... param2) {
        if (this.indentWidth <= 2) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":INFO:", param1, param2);
            this.appendIndent(v3);
        }
    }

    @Override
    public void debugWithError(String param1, Throwable param2) {
        if (this.indentWidth <= 2) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":INFO:", param1, param2);
            this.appendIndent(v3);
        }
    }

    @Override
    @ManagedAttribute(value="is debug enabled for root logger Log.LOG")
    public boolean isDebugEnabled() {
        if (this.indentWidth > 1) return false;
        return true;
    }

    @Override
    public void setDebugEnabled(boolean param1) {
        int v2 = param1 ? 1 : this.getIndentLevel();
        this.setIndentLevel(v2);
        String v3 = this.getLogFileName();
        Iterator<Logger> v4 = ResourceLoader.getEntries().values().iterator();
        while (v4.hasNext()) {
            Logger v5 = v4.next();
            if (!v5.getLogFileName().startsWith(v3) || !(v5 instanceof ConsoleLog)) continue;
            ConsoleLog v6 = (ConsoleLog)v5;
            v2 = param1 ? 1 : v6.getIndentLevel();
            v6.setIndentLevel(v2);
        }
        return;
    }

    private final int getIndentLevel() {
        return this.stackTraceDepth;
    }

    public void setIndentLevel(int param1) {
        this.indentWidth = param1;
    }

    @Override
    public void debug(String param1, Object ... param2) {
        if (this.isDebugEnabled()) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":DBUG:", param1, param2);
            this.appendIndent(v3);
        }
    }

    @Override
    public void debugElapsed(String param1, long param2) {
        if (this.isDebugEnabled()) {
            StringBuilder v4 = new StringBuilder(64);
            this.appendFormatted(v4, ":DBUG:", param1, param2);
            this.appendIndent(v4);
        }
    }

    @Override
    public void debugThrowable(Throwable param1) {
        this.debugThrowableMessage("", param1);
    }

    @Override
    public void debugThrowableMessage(String param1, Throwable param2) {
        if (this.isDebugEnabled()) {
            StringBuilder v3 = new StringBuilder(64);
            this.appendFormatted(v3, ":DBUG:", param1, param2);
            this.appendIndent(v3);
        }
    }

    private final void appendIndent(StringBuilder param1) {
        if (this.printStream != null) {
            this.printStream.println(param1);
            return;
        }
        System.err.println(param1);
    }

   private final void appendFormatted(StringBuilder param1, String param2, String param3, Object... param4) {
      long v5 = System.currentTimeMillis();
      int v7 = (int)(v5 % 1000L);
      var v8 = logFileWriter.format(v5);
      this.appendTruncated(param1, v8, v7, param2);
      var v9 = levelFilterArgs;
      int v10 = 0;
      Throwable v11 = null;
      if (param4 != null) {
         v9 = param4;
         v10 = param4.length;
         if (v10 > 0 && param4[v10 - 1] instanceof Throwable) {
            v11 = (Throwable)param4[v10 - 1];
            v10 += -1;
         }
      }

      if (param3 == null) {
         param3 = "";

         for (int v12 = 0; v12 < v10; v12++) {
            param3 = param3 + "{} ";
         }
      }

      int v13 = 0;

      for (int v14 = 0; v14 < v10; v14++) {
         var v15 = v9[v14];
         int v16 = param3.indexOf("{}", v13);
         if (v16 < 0) {
            this.appendMessage(param1, param3.substring(v13));
            param1.append(" ");
            if (v15 != null) {
               param1.append(v15);
            }

            v13 = param3.length();
         } else {
            this.appendMessage(param1, param3.substring(v13, v16));
            if (v15 != null) {
               param1.append(v15);
            }

            v13 = v16 + 2;
         }
      }

      this.appendMessage(param1, param3.substring(v13));
      if (v11 != null) {
         if (this.isVerbose()) {
            param1.append(": ").append(v11);
         } else {
            this.appendThrowable(param1, v11, "");
         }
      }
   }

    private final void appendThrowable(StringBuilder param1, Throwable param2, String param3) {
        param1.append("\n").append(param3);
        this.appendMessage(param1, param2.toString());
        StackTraceElement[] v4 = param2.getStackTrace();
        for (int v5 = 0; v4 != null && v5 < v4.length; ++v5) {
            param1.append("\n").append(param3).append("\tat ");
            this.appendMessage(param1, v4[v5].toString());
        }
        Throwable[] v9 = param2.getSuppressed();
        int v6 = v9.length;
        int v7 = 0;
        while (true) {
            if (v7 >= v6) {
                Throwable v5 = param2.getCause();
                if (v5 == null) return;
                if (v5 == param2) return;
                param1.append("\n").append(param3).append("Caused by: ");
                this.appendThrowable(param1, (Throwable)v5, param3);
                return;
            }
            Throwable v8 = v9[v7];
            param1.append("\n").append(param3).append("Suppressed: ");
            this.appendThrowable(param1, v8, "\t|" + param3);
            ++v7;
        }
    }

   private final void appendMessage(StringBuilder param1, String param2) {
      if (indentEnabled) {
         for (int v3 = 0; v3 < param2.length(); v3++) {
            int v4 = param2.charAt(v3);
            if (Character.isISOControl(v4)) {
               if (v4 == '\n') {
                  param1.append('|');
               } else if (v4 == '\r') {
                  param1.append('<');
               } else {
                  param1.append('?');
               }
            } else {
               param1.append(v4);
            }
         }
      } else {
         param1.append(param2);
      }
   }

   private final void appendTruncated(StringBuilder param1, String param2, int param3, String param4) {
      param1.setLength(0);
      param1.append(param2);
      if (param3 > 99) {
         param1.append('.');
      } else if (param3 > 9) {
         param1.append(".0");
      } else {
         param1.append(".00");
      }

      param1.append(param3).append(param4);
      var v5 = this.timestampEnabled ? this.logFileNamePrefix : this.logFileExtension;
      var v6 = Thread.currentThread().getName();
      int v7 = currentIndentLevel > 0 ? v5.length() + v6.length() - currentIndentLevel : 0;
      if (v7 < 0) {
         param1.append(v5).append(':').append("                                                  ", 0, -v7).append(v6);
      } else if (v7 == 0) {
         param1.append(v5).append(':').append(v6);
      }

      param1.append(':');
      if (this.verbose) {
         var v8 = new Throwable();

         for (StackTraceElement v12 : v8.getStackTrace()) {
            var v13 = v12.getClassName();
            if (!v13.equals(ConsoleLog.class.getName()) && !v13.equals(ResourceLoader.class.getName())) {
               if (!this.timestampEnabled && v13.startsWith("org.eclipse.jetty.")) {
                  param1.append(AbstractLoggerProvider.trimLevel(v13));
               } else {
                  param1.append(v13);
               }

               param1.append('#').append(v12.getMethodName());
               if (v12.getFileName() != null) {
                  param1.append('(').append(v12.getFileName()).append(':').append(v12.getLineNumber()).append(')');
               }

               param1.append(':');
               break;
            }
         }
      }

      param1.append(' ');
   }

    @Override
    public Logger getLogger2(String param1) {
        ConsoleLog v2 = new ConsoleLog(param1);
        v2.setVerbose(this.timestampEnabled);
        v2.printStream = this.printStream;
        if (this.indentWidth != this.stackTraceDepth) {
            v2.indentWidth = this.indentWidth;
        }
        return v2;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("StdErrLog:");
        v1.append(this.logFileNamePrefix);
        v1.append(":LEVEL=");
        switch (this.indentWidth) {
            default: {
                v1.append("?");
                return v1.toString();
            }
            case 3: {
                v1.append("WARN");
                return v1.toString();
            }
            case 1: {
                v1.append("DEBUG");
                return v1.toString();
            }
            case 0: {
                v1.append("ALL");
                return v1.toString();
            }
            case 2:
        }
        v1.append("INFO");
        return v1.toString();
    }

    @Override
   public void fatal(Throwable param1) {
      if (this.indentWidth <= 0) {
         var v2 = new StringBuilder(64);
         this.appendFormatted(v2, ":IGNORED:", "", param1);
         this.appendIndent(v2);
      }
   }

   static {
      var v0 = new String[]{"DEBUG", "org.eclipse.jetty.util.log.DEBUG", "org.eclipse.jetty.util.log.stderr.DEBUG"};

      for (int v2 = 0; v2 < 3; v2++) {
         var v3 = v0[v2];
         if (System.getProperty(v3) != null) {
            System.err.printf("System Property [%s] has been deprecated! (Use org.eclipse.jetty.LEVEL=DEBUG instead)%n", v3);
         }
      }

      try {
         logFileWriter = new DateCache("yyyy-MM-dd HH:mm:ss");
      } catch (Exception var4) {
         var4.printStackTrace(System.err);
      }
   }
}
