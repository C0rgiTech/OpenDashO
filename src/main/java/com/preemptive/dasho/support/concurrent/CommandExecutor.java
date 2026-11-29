package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.app.analytics.OsInfo;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;

public class CommandExecutor {
    private static final String process = "PATH";
    private static final String command = "cmd.exe";
    private static final String workingDirectory = ".exe";
    private static final String outStream = "/C";
    private static final String errorStream = "\"";
    private static final String exitValue = "&&";
    private static final String timeout = "exit";
    private static final String streamPump = "%%ERRORLEVEL%%" + errorStream;
    private static final String inputReader = "/bin/sh";
    private static final String outputReader = "-c";
    private static final String errorReader = "Executing:";
    private static final String environment = errorStream + errorStream;
    private static final String shell = " ";
    private static final String osName = "\\\\ ";
    private static final String osVersion = "stream closed";
    private final String commandLine;
    private PrintStream started = System.out;
    private PrintStream finished = System.err;
    private boolean exitCode;
    private StreamPumpThread outputText;
    private StreamPumpThread errorText;

    public CommandExecutor(String param1) {
        this.commandLine = param1;
    }

    public void setOutStream(PrintStream param1) {
        this.started = param1 == null ? System.out : param1;
    }

    public void setErrorStream(PrintStream param1) {
        this.finished = param1 == null ? System.err : param1;
    }

    public Process exec(String[] param1) throws IOException {
        return this.execInDirectory(null, param1);
    }

    public Process execInDirectory(File param1, String[] param2) throws IOException {
        ArrayList<String> v3;
        block11: {
            block9: {
                block10: {
                    block8: {
                        block7: {
                            v3 = new ArrayList<String>();
                            if (!OsInfo.isWindows()) break block7;
                            if (this.commandLine.toLowerCase().endsWith(".exe")) break block8;
                            v3.add("cmd.exe");
                            v3.add("/C");
                            v3.add("\"" + CommandExecutor.readError(this.commandLine));
                            if (param2 == null) break block9;
                            break block10;
                        }
                        v3.add("/bin/sh");
                        v3.add("-c");
                        StringBuffer v4 = new StringBuffer(CommandExecutor.readOutput(this.commandLine));
                        if (param2 != null) {
                            for (int v5 = 0; v5 < param2.length; ++v5) {
                                v4.append(' ').append(CommandExecutor.readOutput(param2[v5]));
                            }
                        }
                        v3.add(v4.toString());
                        break block11;
                    }
                    v3.add(CommandExecutor.readError(this.commandLine));
                    if (param2 != null) {
                        for (int v4 = 0; v4 < param2.length; ++v4) {
                            v3.add(CommandExecutor.readError(param2[v4]));
                        }
                    }
                    break block11;
                }
                for (int v4 = 0; v4 < param2.length; ++v4) {
                    v3.add(CommandExecutor.readError(param2[v4]));
                }
            }
            v3.add("&&");
            v3.add("exit");
            v3.add(streamPump);
        }
        if (this.exitCode) {
            System.out.println("Executing:");
            Iterator v4 = v3.iterator();
            while (v4.hasNext()) {
                System.out.print('[');
                System.out.print(v4.next());
                System.out.print(']');
                System.out.print(' ');
            }
            System.out.println();
        }
        String v4 = Thread.currentThread().getName();
        Process v5 = Runtime.getRuntime().exec(v3.toArray(new String[v3.size()]), null, param1);
        this.outputText = new StreamPumpThread(v4 + "-stdout", v5.getInputStream(), this.started);
        this.outputText.start();
        this.errorText = new StreamPumpThread(v4 + "-stderr", v5.getErrorStream(), this.finished);
        this.errorText.start();
        return v5;
    }

    public void waitForProcess() {
        try {
            if (this.outputText != null) {
                this.outputText.join();
            }
        }
        catch (InterruptedException interruptedException) {
        }
        finally {
            this.outputText = null;
        }
        try {
            if (this.errorText == null) return;
            this.errorText.join();
            return;
        }
        catch (InterruptedException interruptedException) {
            return;
        }
        finally {
            this.errorText = null;
        }
    }

    private static String readOutput(String param0) {
        String string;
        if (param0.length() == 0) {
            string = environment;
            return string;
        }
        string = param0.replaceAll(" ", "\\\\ ");
        return string;
    }

    private static String readError(String param0) {
        String string;
        if (param0.length() != 0 && param0.indexOf(32) < 0) {
            string = param0;
            return string;
        }
        string = "\"" + param0 + "\"";
        return string;
    }

    public static /* synthetic */ String getCommandLine() {
        return "stream closed";
    }

    private static class StreamPumpThread
    extends Thread {
        public final BufferedReader stream;
        public final PrintStream reader;

        public StreamPumpThread(String param1, InputStream param2, PrintStream param3) {
            this.setName(param1 + "@" + this.hashCode());
            this.stream = new BufferedReader(new InputStreamReader(param2));
            this.reader = param3;
        }

        public void pumpStream() {
            try {
                this.stream.close();
            }
            catch (IOException iOException) {}
            this.reader.flush();
        }

        public void run() {
            try {
                String v1 = null;
                while (true) {
                    v1 = this.stream.readLine();
                    if (v1 == null) return;
                    this.reader.println(v1);
                    StreamPumpThread.yield();
                }
            }
            catch (IOException v1) {
                if (v1.getMessage().equalsIgnoreCase("stream closed")) return;
                v1.printStackTrace(this.reader);
                return;
            }
            finally {
                this.pumpStream();
                return;
            }
        }
    }
}
