package com.preemptive.dasho.support.time;

import com.preemptive.dasho.app.analytics.RuntimeContext;
import com.preemptive.dasho.app.SupportKitLoader;
import java.util.Calendar;
import java.util.Date;

public final class Iso8601Date {
    private static final RuntimeContext UTC_CALENDAR = SupportKitLoader.getSupportKit();
    private final String value;

    public Iso8601Date() {
        this(UTC_CALENDAR.getStartTime());
    }

    public Iso8601Date(long param1) {
        this(Iso8601Date.toCalendar(param1));
    }

    public Iso8601Date(Calendar param1) {
        StringBuffer v2 = new StringBuffer().append(param1.get(1)).append('-');
        Iso8601Date.appendTwoDigits(v2, param1.get(2) + 1).append('-');
        Iso8601Date.appendTwoDigits(v2, param1.get(5)).append('T');
        Iso8601Date.appendTwoDigits(v2, param1.get(11)).append(':');
        Iso8601Date.appendTwoDigits(v2, param1.get(12)).append(':');
        Iso8601Date.appendTwoDigits(v2, param1.get(13)).append('.');
        this.value = Iso8601Date.appendPadded(v2, param1.get(14)).append('Z').toString();
    }

    public String toString() {
        return this.value;
    }

    private static StringBuffer appendPadded(StringBuffer param0, int param1) {
        block0: {
            if (param1 >= 100) break block0;
            param0.append('0');
        }
        return Iso8601Date.appendTwoDigits(param0, param1);
    }

    private static StringBuffer appendTwoDigits(StringBuffer param0, int param1) {
        block0: {
            if (param1 >= 10) break block0;
            param0.append('0');
        }
        return param0.append(param1);
    }

    private static Calendar toCalendar(long param0) {
        Calendar v2 = UTC_CALENDAR.getStartTime();
        v2.setTime(new Date(param0));
        return v2;
    }
}
