package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.support.collections.CatalogEntryView;
import com.preemptive.dasho.support.concurrent.CommandExecutor;
import java.io.ByteArrayOutputStream;
import java.io.LineNumberReader;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.Calendar;
import java.util.Collection;

public final class MemoryUsageMonitor
implements CatalogEntryView {
    private static final String FREE_COMMAND = "free";
    private static final String MEMORY_FLAG = "-m";
    private static final String MEM_PREFIX = "Mem:";
    private static final String SEPARATOR = " ";
    private static MemoryUsageMonitor instance;
    private int totalMemoryMb;

    public static MemoryUsageMonitor getInstance() {
        if (instance != null) {
            return instance;
        }
        instance = new MemoryUsageMonitor();
        return instance;
    }

    private MemoryUsageMonitor() {
        CommandExecutor v1 = new CommandExecutor("free");
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        v1.setOutStream(new PrintStream(v2));
        try {
            v1.exec(new String[]{"-m"}).waitFor();
            v1.waitForProcess();
            LineNumberReader v3 = new LineNumberReader(new StringReader(v2.toString()));
            String v4 = v3.readLine();
            while (v4 != null) {
                if (v4.startsWith("Mem:")) {
                    String[] v5 = v4.split(" ");
                    if (v5.length < 2) return;
                    try {
                        this.totalMemoryMb = Integer.parseInt(v5[1].trim());
                        return;
                    }
                    catch (NumberFormatException numberFormatException) {
                        return;
                    }
                }
                v4 = v3.readLine();
            }
            return;
        }
        catch (Exception exception) {
            return;
        }
    }

    public Collection readMemoryValues() {
        return CpuInfo.getInstance().getProcessors();
    }

    public int getMajorVersion() {
        return this.totalMemoryMb;
    }

    public int getMinorVersion() {
        return 0;
    }

    public int getPatchVersion() {
        return 0;
    }

    public Calendar getTimestamp() {
        return null;
    }

    public String getDescription() {
        return null;
    }

    public String getVersionString() {
        return null;
    }

    public String getDateTimeText() {
        return null;
    }
}
