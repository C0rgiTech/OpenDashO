package com.preemptive.dasho.support.collections;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.TimeZone;

public class DateCache {
    private final String pattern;
    private final String resolvedPattern;
    private final DateTimeFormatter formatter;
    private final Locale locale;
    private final ZoneId zone;
    private volatile CachedTimestamp cachedTimestamp;

    public DateCache() {
        this("EEE MMM dd HH:mm:ss zzz yyyy");
    }

    public DateCache(String param1) {
        this(param1, null, TimeZone.getDefault());
    }

    public DateCache(String param1, Locale param2, TimeZone param3) {
        block5: {
            StringBuilder v8;
            int v7;
            String v6;
            block4: {
                block3: {
                    block2: {
                        this.pattern = param1;
                        this.locale = param2;
                        int v4 = this.pattern.indexOf("ZZZ");
                        if (v4 < 0) break block2;
                        String v5 = this.pattern.substring(0, v4);
                        v6 = this.pattern.substring(v4 + 3);
                        v7 = param3.getRawOffset();
                        v8 = new StringBuilder(this.pattern.length() + 10);
                        v8.append(v5);
                        v8.append("'");
                        if (v7 < 0) break block3;
                        v8.append('+');
                        break block4;
                    }
                    this.resolvedPattern = this.pattern;
                    break block5;
                }
                v7 = -v7;
                v8.append('-');
            }
            int v9 = v7 / 60000;
            int v10 = v9 / 60;
            int v11 = v9 % 60;
            if (v10 < 10) {
                v8.append('0');
            }
            v8.append(v10);
            if (v11 < 10) {
                v8.append('0');
            }
            v8.append(v11);
            v8.append('\'');
            v8.append(v6);
            this.resolvedPattern = v8.toString();
        }
        this.formatter = this.locale != null ? DateTimeFormatter.ofPattern(this.resolvedPattern, this.locale) : DateTimeFormatter.ofPattern(this.resolvedPattern);
        this.zone = param3.toZoneId();
        this.formatter.withZone(this.zone);
        this.cachedTimestamp = null;
    }

    public String format(long param1) {
        long v3 = param1 / 1000L;
        CachedTimestamp v5 = this.cachedTimestamp;
        if (v5 != null && v5.millis == v3) {
            return v5.formatted;
        }
        return this.getCachedEntry((long)param1).formatted;
    }

    public CachedTimestamp getCachedEntry(long param1) {
        long v3 = param1 / 1000L;
        CachedTimestamp v5 = this.cachedTimestamp;
        if (v5 != null) {
            if (v5.millis == v3) return v5;
        }
        String v6 = ZonedDateTime.ofInstant(Instant.ofEpochMilli(param1), this.zone).format(this.formatter);
        this.cachedTimestamp = new CachedTimestamp(v3, v6);
        return this.cachedTimestamp;
    }

    public static class CachedTimestamp {
        public final long millis;
        public final String formatted;

        public CachedTimestamp(long param1, String param3) {
            this.millis = param1;
            this.formatted = param3;
        }
    }
}
