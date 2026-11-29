package com.preemptive.dasho;

import com.preemptive.dasho.NullOutputStream;
import com.preemptive.dasho.PlatformUtils;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ProcessRunner {
    public static final String COMMAND_JAVA;
    public static final String COMMAND_JAVAC;
    public static final String COMMAND_JAR;
    private static final String OPTION_CLASSPATH;
    private static final String OPTION_OUTPUT;
    private static final String OPTION_SOURCE;
    private static final String OPTION_TARGET;
    private static final String OPTION_ENCODING;
    private static final String OPTION_VERBOSE;
    private static final String OPTION_DEBUG;
    private static final String OPTION_RELEASE;
    private static final String OPTION_BOOTCLASSPATH;
    private static final String OPTION_EXTDIRS;
    private static final String OPTION_PROCESSORPATH;
    private static final String OPTION_ADDEMODULES;
    private static final String OPTION_PARAMETERS;
    private static final String OPTION_OVERWRITE;
    private final String executable;
    private PrintStream stdout = System.out;
    private PrintStream stderr = System.err;
    private boolean verbose;
    private StreamPumpThread stdoutPump;
    private StreamPumpThread stderrPump;
    private Map<String, String> environment = new HashMap<String, String>();
    private boolean inheritEnvironment = true;

    public ProcessRunner(String param1) {
        this.executable = param1;
    }

    public void setEnvironmentVariable(String param1, String param2) {
        this.environment.put(param1, param2);
    }

    public void setStdout(PrintStream param1) {
        this.stdout = param1 == null ? System.out : param1;
    }

    public void setStderr(PrintStream param1) {
        this.stderr = param1 == null ? System.err : param1;
    }

    public void setVerbose(boolean param1) {
        this.verbose = param1;
    }

    public Process run(String param1) throws IOException {
        return this.runIn(null, param1);
    }

    public Process runIn(File param1, String param2) throws IOException {
        return this.runCommandIn(param1, new String[]{param2});
    }

    public Process runCommand(String[] param1) throws IOException {
        return this.runCommandIn(null, param1);
    }

    public Process runCommandIn(File param1, String[] param2) throws IOException {
        Object v82;
        Object v4;
        ArrayList<String> v3;
        block13: {
            block9: {
                int v6;
                int v5;
                block10: {
                    block14: {
                        block11: {
                            block12: {
                                block8: {
                                    block7: {
                                        v3 = new ArrayList<String>();
                                        if (!PlatformUtils.getInstance().isWindows()) break block7;
                                        if (this.executable.toLowerCase().endsWith(".exe")) break block8;
                                        v3.add("cmd.exe");
                                        v3.add("/C");
                                        v3.add("\"" + ProcessRunner.quote(this.executable));
                                        if (param2 == null) break block9;
                                        v5 = param2.length;
                                        break block10;
                                    }
                                    v3.add("/bin/sh");
                                    v3.add("-c");
                                    v4 = new StringBuilder(this.execToString(this.executable));
                                    if (param2 == null) break block11;
                                    v6 = param2.length;
                                    break block12;
                                }
                                v3.add(ProcessRunner.quote(this.executable));
                                if (param2 == null) break block13;
                                v5 = param2.length;
                                break block14;
                            }
                            for (int v7 = 0; v7 < v6; ++v7) {
                                v82 = param2[v7];
                                ((StringBuilder)v4).append(' ').append(this.execToString((String)v82));
                            }
                        }
                        v3.add(((StringBuilder)v4).toString());
                        break block13;
                    }
                    for (v6 = 0; v6 < v5; ++v6) {
                        String v7 = param2[v6];
                        v3.add(ProcessRunner.quote(v7));
                    }
                    break block13;
                }
                for (v6 = 0; v6 < v5; ++v6) {
                    String v7 = param2[v6];
                    v3.add(ProcessRunner.quote(v7));
                }
            }
            v3.add("&&");
            v3.add("exit");
            v3.add(OPTION_DEBUG);
        }
        if (this.verbose) {
            System.out.println("Executing:");
            for (String v5 : v3) {
                System.out.print('[');
                System.out.print(v5);
                System.out.print(']');
                System.out.print(' ');
            }
            System.out.println();
        }
        v4 = Thread.currentThread().getName();
        ProcessBuilder v5 = new ProcessBuilder(new String[0]);
        v5.command(v3);
        v5.directory(param1);
        Map<String, String> v6 = v5.environment();
        for (java.util.Map.Entry<String, String> v83 : this.environment.entrySet()) {
            v6.put(v83.getKey(), v83.getValue());
        }
        boolean v7 = this.stdout == this.stderr;
        if (v7) {
            v5.redirectErrorStream(true);
        }
        Process v9 = v5.start();
        this.stdoutPump = new StreamPumpThread((String)v4 + "-stdout", v9.getInputStream(), this.stdout);
        this.stdoutPump.start();
        if (v7) return v9;
        this.stderrPump = new StreamPumpThread((String)v4 + "-stderr", v9.getErrorStream(), this.stderr);
        this.stderrPump.start();
        return v9;
    }

    public void waitForCompletion() {
        try {
            if (this.stdoutPump != null) {
                this.stdoutPump.join();
            }
        }
        catch (InterruptedException interruptedException) {
            this.stdoutPump = null;
        }
        finally {
            this.stdoutPump = null;
        }
        try {
            if (this.stderrPump == null) return;
            this.stderrPump.join();
            return;
        }
        catch (InterruptedException interruptedException) {
            return;
        }
        finally {
            this.stderrPump = null;
        }
    }

    private final String execToString(String param1) {
        String string;
        if (!this.inheritEnvironment) {
            return param1;
        }
        if (param1.length() == 0) {
            string = OPTION_PROCESSORPATH;
            return string;
        }
        string = param1.replaceAll(" ", "\\\\ ");
        return string;
    }

    private static String quote(String param0) {
        String string;
        block1: {
            if (param0.length() != 0 && param0.indexOf(32) < 0) break block1;
            string = "\"" + param0 + "\"";
            return string;
        }
        string = param0;
        return string;
    }

    private final void close() {
        this.inheritEnvironment = false;
    }

   public static String captureOutput(String[] param0) {
      var v1 = PlatformUtils.getInstance().getNativePath("PATH");
      if (v1 != null) {
         var v2 = v1.split(File.pathSeparator);
         int v3 = v2.length;
         if (v3 > 0) {
            for (String v7 : param0) {
               for (String v10 : v2) {
                  File v11 = new File(v10, v7);
                  if (v11.canRead()) {
                     try {
                        return v11.getCanonicalPath();
                     } catch (IOException var12) {
                        return v11.getAbsolutePath();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

    public static File getWorkingDirectory() {
        File v0 = PlatformUtils.getInstance().isWindows() ? new File(System.getenv("ProgramFiles")) : (PlatformUtils.getInstance().isMacOs() ? new File("/Applications") : new File("/usr/bin"));
        if (!v0.exists()) return null;
        File file = v0;
        return file;
    }

    public String execWithTimeout(int param1, boolean param2, String ... param3) {
        try {
            this.close();
            ByteArrayOutputStream v4 = new ByteArrayOutputStream();
            this.setStdout(new PrintStream(v4));
            if (param2) {
                this.setStderr(new PrintStream(NullOutputStream.INSTANCE));
            }
            this.runCommand(param3).waitFor(param1, TimeUnit.SECONDS);
            this.waitForCompletion();
            return v4.toString();
        }
        catch (IOException | InterruptedException exception) {
            return null;
        }
    }

    public static /* synthetic */ String getExecutable() {
        return "stream closed";
    }

    static {
        OPTION_CLASSPATH = "PATH";
        OPTION_OUTPUT = "cmd.exe";
        COMMAND_JAVA = ".exe";
        COMMAND_JAVAC = ".bat";
        OPTION_SOURCE = "/C";
        OPTION_TARGET = "\"";
        OPTION_ENCODING = "&&";
        OPTION_VERBOSE = "exit";
        OPTION_DEBUG = "%%ERRORLEVEL%%" + OPTION_TARGET;
        OPTION_RELEASE = "/bin/sh";
        OPTION_BOOTCLASSPATH = "-c";
        COMMAND_JAR = ".sh";
        OPTION_EXTDIRS = "Executing:";
        OPTION_PROCESSORPATH = OPTION_TARGET + OPTION_TARGET;
        OPTION_ADDEMODULES = " ";
        OPTION_PARAMETERS = "\\\\ ";
        OPTION_OVERWRITE = "stream closed";
    }

    private static class StreamPumpThread
    extends Thread {
        public final BufferedReader reader;
        public final PrintStream output;

        public StreamPumpThread(String param1, InputStream param2, PrintStream param3) {
            this.setName(param1 + "@" + this.hashCode());
            this.reader = new BufferedReader(new InputStreamReader(param2));
            this.output = param3;
        }

        public void run2() {
            try {
                this.reader.close();
            }
            catch (IOException iOException) {}
            this.output.flush();
        }

        @Override
        public void run() {
            try {
                String v1;
                while ((v1 = this.reader.readLine()) != null) {
                    this.output.println(v1);
                    StreamPumpThread.yield();
                }
                return;
            }
            catch (IOException v1) {
                if (v1.getMessage().equalsIgnoreCase("stream closed")) return;
                v1.printStackTrace(this.output);
                return;
            }
            finally {
                this.run2();
            }
        }
    }
}

