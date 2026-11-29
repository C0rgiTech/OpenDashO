package com.preemptive.dasho.support.time;

import com.preemptive.dasho.support.concurrent.CommandExecutor;
import com.preemptive.dasho.app.JavaRuntimeInfo;
import java.io.ByteArrayOutputStream;
import java.io.LineNumberReader;
import java.io.PrintStream;
import java.io.StringReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.TimeZone;

public final class TimeProvider
extends JavaRuntimeInfo {
    private static TimeProvider INSTANCE;
    private static final String DATE_PATTERN;
    private static final String TIME_PATTERN;
    private static final String DATE_TIME_PATTERN;
    private static final String SHORT_DATE_PATTERN;
    private static final String SHORT_TIME_PATTERN;
    private static final String ISO_PATTERN;
    private static final String ZONE_PATTERN;
    private static final String LONG_DATE_PATTERN;
    private static final String LONG_TIME_PATTERN;
    private static final String MONTH_PATTERN;
    private static final String DAY_PATTERN;
    private static final String YEAR_PATTERN;
    private static final String HOUR_PATTERN;
    private static final String MINUTE_PATTERN;
    private static final String SECOND_PATTERN;
    private static final String MILLIS_PATTERN;
    private static final String AM_PM_PATTERN;
    private static final String WEEKDAY_PATTERN;
    private static final String EPOCH_PATTERN;
    private static final String RFC_PATTERN;
    private static final TimeZone timeZone;
    private String dateText;
    private String timeText;
    private String dateTimeText;
    private Calendar calendar;
    private int hour;
    private int minute;
    private int second;
    private int millisecond;
    private boolean initialized;
    private boolean dateDirty;
    private boolean timeDirty;
    private boolean dateTimeDirty;

    public static TimeProvider getInstance() {
        if (INSTANCE != null) {
            return INSTANCE;
        }
        INSTANCE = new TimeProvider();
        return INSTANCE;
    }

    private TimeProvider() {
    }

    public String getDescription() {
        this.updateDate();
        return this.dateText;
    }

    public Calendar getTimestamp() {
        this.updateDate();
        return this.calendar;
    }

    private final synchronized void updateDate() {
        if (!this.initialized) {
            Properties v1 = TimeProvider.loadProperties("OS", LONG_DATE_PATTERN)[0];
            this.dateText = v1.getProperty("SerialNumber");
            String v2 = v1.getProperty("InstallDate");
            this.calendar = TimeProvider.parseCalendar(v2);
            this.initialized = true;
        }
    }

    public String getVersionString() {
        this.updateTime();
        return this.timeText;
    }

    public String getDateTimeText() {
        this.updateTime();
        return this.dateTimeText;
    }

    private final synchronized void updateTime() {
        if (this.dateDirty) return;
        Properties v1 = TimeProvider.loadProperties("COMPUTERSYSTEM", YEAR_PATTERN)[0];
        this.timeText = v1.getProperty("Manufacturer");
        this.dateTimeText = v1.getProperty("Model");
        try {
            this.minute = (int)(Long.parseLong(v1.getProperty("TotalPhysicalMemory")) / 0x100000L);
        }
        catch (NumberFormatException numberFormatException) {}
        this.dateDirty = true;
    }

    public int getClassFileVersion() {
        this.updateDateTime();
        return this.hour;
    }

    private final synchronized void updateDateTime() {
        if (this.timeDirty) return;
        Properties v1 = TimeProvider.loadProperties("CPU", "MaxClockSpeed")[0];
        try {
            this.hour = Integer.parseInt(v1.getProperty("MaxClockSpeed"));
        }
        catch (NumberFormatException numberFormatException) {}
        this.timeDirty = true;
    }

    public int getMajorVersion() {
        this.updateTime();
        return this.minute;
    }

    public int getMinorVersion() {
        this.updateAll();
        return this.millisecond;
    }

    public int getPatchVersion() {
        this.updateAll();
        return this.second;
    }

    /*
     * Exception decompiling
     */
   private final synchronized void updateAll() {
      if (!this.dateTimeDirty) {
         var v1 = loadProperties("MEMORYCHIP", EPOCH_PATTERN);
         int v2 = Integer.MAX_VALUE;
         long v3 = 0L;

         for (Properties v8 : v1) {
            try {
               v3 += Long.parseLong(v8.getProperty("Capacity")) / 1048576L;
            } catch (NumberFormatException var10) {
            }

            try {
               v2 = Math.min(v2, Integer.parseInt(v8.getProperty("Speed")));
            } catch (NumberFormatException var9) {
            }
         }

         this.second = v2 != Integer.MAX_VALUE ? v2 : 0;
         this.millisecond = (int)v3;
         this.dateTimeDirty = true;
      }
   }

    private static Properties[] loadProperties(String param0, String param1) {
        ArrayList<Properties> v2;
        block6: {
            String v8;
            String v7;
            LineNumberReader v6;
            v2 = new ArrayList<Properties>();
            CommandExecutor v3 = new CommandExecutor("wmic");
            ByteArrayOutputStream v4 = new ByteArrayOutputStream();
            v3.setOutStream(new PrintStream(v4));
            ByteArrayOutputStream v5 = new ByteArrayOutputStream();
            v3.setErrorStream(new PrintStream(v5));
            try {
                v3.exec(new String[]{param0, "get", param1, "/format:csv", "<NUL"}).waitFor();
                v3.waitForProcess();
                v6 = new LineNumberReader(new StringReader(v4.toString()));
                v7 = TimeProvider.readLine((LineNumberReader)v6);
                v8 = null;
                if (v7 != null) {
                    v8 = TimeProvider.readLine((LineNumberReader)v6);
                }
                while (v8 != null) {
                    Properties v9 = new Properties();
                    v2.add(v9);
                    String[] v10 = v7.split(",");
                    String[] v11 = v8.split(",");
                    for (int v12 = 0; v12 < v10.length; ++v12) {
                        v9.setProperty(TimeProvider.getProperty((String)v10[v12]), TimeProvider.getProperty((String)v11[v12]));
                    }
                    v8 = TimeProvider.readLine((LineNumberReader)v6);
                }
                break block6;
            }
            catch (Exception exception) {}
        }
        if (v2.size() == 0) {
            v2.add(new Properties());
        }
        return v2.toArray(new Properties[0]);
    }

    public static Calendar parseCalendar(String param0) {
        Calendar v1 = null;
        if (param0 == null) return v1;
        Date v2 = null;
        try {
            v2 = TimeProvider.parseDate(param0);
        }
        catch (ParseException parseException) {}
        if (v2 == null) return v1;
        v1 = Calendar.getInstance(timeZone);
        v1.setTimeInMillis(v2.getTime());
        try {
            int v3 = TimeProvider.parseIntValue(param0);
            v1.add(12, v3);
            return v1;
        }
        catch (NumberFormatException numberFormatException) {
            return v1;
        }
    }

    public static Date parseDate(String param0) throws ParseException {
        if (param0.length() > 14) {
            SimpleDateFormat v1 = new SimpleDateFormat("yyyyMMddHHmmssZ");
            Date v2 = v1.parse(param0.substring(0, 14) + "-0000");
            return v2;
        }
        return null;
    }

    public static int parseIntValue(String param0) throws NumberFormatException {
        String v1;
        if (param0.length() > 21) {
            v1 = param0.substring(21);
            if (v1.startsWith("+")) {
                v1 = v1.substring(1);
            }
        } else {
            return 0;
        }
        return Integer.parseInt(v1) * -1;
    }

    static {
        timeZone = TimeZone.getTimeZone("GMT");
        DATE_PATTERN = "wmic";
        SHORT_DATE_PATTERN = "OS";
        SHORT_TIME_PATTERN = "InstallDate";
        ZONE_PATTERN = "SerialNumber";
        LONG_DATE_PATTERN = SHORT_TIME_PATTERN + "," + ZONE_PATTERN;
        ISO_PATTERN = "yyyyMMddHHmmssZ";
        LONG_TIME_PATTERN = "COMPUTERSYSTEM";
        MONTH_PATTERN = "Manufacturer";
        DAY_PATTERN = "Model";
        SECOND_PATTERN = "TotalPhysicalMemory";
        YEAR_PATTERN = MONTH_PATTERN + "," + DAY_PATTERN + "," + SECOND_PATTERN;
        HOUR_PATTERN = "CPU";
        MINUTE_PATTERN = "MaxClockSpeed";
        MILLIS_PATTERN = "MEMORYCHIP";
        WEEKDAY_PATTERN = "Capacity";
        AM_PM_PATTERN = "Speed";
        EPOCH_PATTERN = WEEKDAY_PATTERN + "," + AM_PM_PATTERN;
        TIME_PATTERN = "get";
        DATE_TIME_PATTERN = "/format:csv";
        RFC_PATTERN = "<NUL";
    }
}
