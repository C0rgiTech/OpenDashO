package com.preemptive.dasho.app;

import com.preemptive.dasho.support.collections.CatalogEntryView;
import com.preemptive.dasho.support.concurrent.CommandExecutor;
import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import com.preemptive.dasho.app.analytics.OsInfo;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.LineNumberReader;
import java.io.PrintStream;
import java.io.StringReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Properties;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class JavaRuntimeInfo
implements CatalogEntryView {
    private static final String vmVersion;
    private static final String vmVendor;
    private static final String properties;
    private static final String osName;
    private static final String osArch;
    private static final String osVersion;
    private static final String home;
    private static final String classVersion;
    private static final String majorVersion;
    private static final String minorVersion;
    private static final String patchVersion;
    private static final String lineReader;
    private static final String counter;
    private static final String buildDate;
    private static final String vendorUrl;
    private static final String vendors;
    private static final String javaHome;
    private static final String runtimeName;
    private static final String specVersion;
    private static final TimeZone specVendor;
    private static final Pattern versionString;
    private Properties inputStream;

    private final synchronized Properties getProperties() {
        if (this.inputStream != null) return this.inputStream;
        this.inputStream = new Properties();
        CommandExecutor v1 = new CommandExecutor("systeminfo");
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        v1.setOutStream(new PrintStream(v2));
        try {
            v1.exec(new String[]{"/fo", "csv"}).waitFor();
            v1.waitForProcess();
            LineNumberReader v3 = new LineNumberReader(new StringReader(v2.toString()));
            String v4 = JavaRuntimeInfo.readLine(v3);
            String v5 = JavaRuntimeInfo.readLine(v3);
            if (v4 == null || v5 == null) return this.inputStream;
            String[] v6 = v4.split("\",\"");
            String[] v7 = v5.split("\",\"");
            for (int v8 = 0; v8 < v6.length; ++v8) {
                this.inputStream.setProperty(JavaRuntimeInfo.getProperty(v6[v8]), JavaRuntimeInfo.getProperty(v7[v8]));
            }
            return this.inputStream;
        }
        catch (Exception exception) {}
        return this.inputStream;
    }

    @Override
    public int getMajorVersion() {
        return JavaRuntimeInfo.readVersionProperty(this.getProperties(), "Total Physical Memory");
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public int getPatchVersion() {
        return 0;
    }

    @Override
    public String getVersionString() {
        return this.getProperties().getProperty("System Manufacturer");
    }

    @Override
    public String getDateTimeText() {
        return this.getProperties().getProperty("System Model");
    }

    @Override
    public Collection<ExecutionTimingEntry> readMemoryValues() {
        ArrayList<ExecutionTimingEntry> v1 = new ArrayList<ExecutionTimingEntry>();
        String v2 = OsInfo.normalizeOsName("PROCESSOR_IDENTIFIER");
        if (v2 != null) {
            int v3 = this.getClassFileVersion();
            String v4 = null;
            int v5 = v2.lastIndexOf(", ");
            if (v5 > 0) {
                v4 = v2.substring(v5 + 2);
                if (v4.startsWith("Genuine")) {
                    v4 = v4.substring(7);
                }
                v2 = v2.substring(0, v5);
            }
            String v6 = OsInfo.normalizeOsName("NUMBER_OF_PROCESSORS");
            int v7 = 1;
            if (v6 != null) {
                try {
                    v7 = Integer.parseInt(v6);
                }
                catch (NumberFormatException numberFormatException) {}
            }
            for (int v8 = 0; v8 < v7; ++v8) {
                v1.add(new ExecutionTimingEntry("cpu" + (v8 + 1), v4, v2, 0, v3, 0L));
            }
        }
        return v1;
    }

    public int getClassFileVersion() {
        int v1 = 0;
        String v2 = this.getProperties().getProperty("Processor(s)");
        if (v2 == null) return v1;
        Matcher v3 = versionString.matcher(v2);
        if (!v3.matches()) return v1;
        try {
            return Integer.parseInt(v3.group(1));
        }
        catch (NumberFormatException numberFormatException) {
            return v1;
        }
    }

    @Override
    public String getDescription() {
        return this.getProperties().getProperty("Product ID");
    }

    @Override
    public Calendar getTimestamp() {
        Calendar v1 = null;
        String v2 = this.getProperties().getProperty("Original Install Date");
        if (v2 == null) {
            return v1;
        }
        SimpleDateFormat v3 = new SimpleDateFormat("MM/dd/yyyy, hh:mm:ss a");
        try {
            Date v4 = v3.parse(v2);
            v1 = Calendar.getInstance(specVendor);
            v1.setTime(v4);
            return v1;
        }
        catch (ParseException parseException) {
            return v1;
        }
    }

    public final String getHomeDirectory() {
        return this.getProperties().getProperty("Domain");
    }

    public static String getProperty(String param0) {
        int v1;
        if (param0.length() > 0 && param0.charAt(0) == '\"') {
            param0 = param0.substring(1);
        }
        if ((v1 = param0.length() - 1) < 0 || param0.charAt(v1) != '\"') {
            return param0.trim();
        }
        param0 = param0.substring(0, v1);
        return param0.trim();
    }

    private static int readVersionProperty(Properties param0, String param1) {
        int v2 = 0;
        String v3 = param0.getProperty(param1);
        if (v3 == null) return v2;
        if (v3.endsWith(" MB")) {
            v3 = v3.substring(0, v3.length() - 3);
        }
        v3 = v3.replaceAll(",", "");
        try {
            return Integer.parseInt(v3);
        }
        catch (NumberFormatException numberFormatException) {
            return v2;
        }
    }

    public static String readLine(LineNumberReader param0) throws IOException {
        String v1 = null;
        while ((v1 = param0.readLine()) != null) {
            if ((v1 = v1.trim()).length() == 0) continue;
        }
        return v1;
    }

    static {
        specVendor = TimeZone.getTimeZone("GMT");
        versionString = Pattern.compile(".*[^1-9]([1-9][0-9]*) Mhz.*");
        vmVersion = "systeminfo";
        vmVendor = "/fo";
        properties = "csv";
        osName = "\",\"";
        osArch = "Total Physical Memory";
        osVersion = "System Manufacturer";
        home = "System Model";
        classVersion = "PROCESSOR_IDENTIFIER";
        majorVersion = ", ";
        minorVersion = "Genuine";
        patchVersion = "NUMBER_OF_PROCESSORS";
        lineReader = "cpu";
        counter = "Processor(s)";
        buildDate = "Product ID";
        vendorUrl = "Original Install Date";
        vendors = "MM/dd/yyyy, hh:mm:ss a";
        javaHome = "Domain";
        runtimeName = " MB";
        specVersion = ",";
    }
}
