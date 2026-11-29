package com.preemptive.dasho;

import com.preemptive.dasho.AnalyticsEventSender;
import com.preemptive.dasho.DefaultUncaughtExceptionReporter;
import com.preemptive.dasho.LabeledValue;
import com.preemptive.dasho.RuntimeContext;
import com.preemptive.dasho.SignatureInfo;
import com.preemptive.dasho.SupportKitLoader;
import java.util.Properties;

public final class ExceptionReporter {
    private static final RuntimeContext reporterConfig = SupportKitLoader.getSupportKit();

    public static void report(Throwable param0, int param1, Object param2) {
        ExceptionReporter.submitReport(param2, param0, param1, null, null);
    }

    public static void installHandler() {
        new DefaultUncaughtExceptionReporter(true, null);
    }

    private static void submitReport(Object param0, final Throwable param1, final int param2, final SignatureInfo param3, final Properties param4) {
        final LabeledValue v5 = new LabeledValue(AnalyticsEventSender.getCompanyId(), AnalyticsEventSender.getApplicationId());
        if (reporterConfig.reportError(param0, param1, v5) && v5.overridden && AnalyticsEventSender.isQueueEmpty()) {
            new Thread(){

                public void run() {
                    Thread.currentThread().setPriority(6);
                    Thread.currentThread().setName("PA-ExceptionReport@" + this.hashCode());
                    AnalyticsEventSender.trackFailureDetailed(param1, param2, v5.key, v5.displayName, param3, param4, true);
                    AnalyticsEventSender.reset();
                    if (param2 == 2) {
                        ExceptionReporter.reportThrowable(param1);
                    }
                }
            }.start();
        }
    }

    private static void reportThrowable(Throwable param0) {
        if (param0 instanceof Error && !(param0 instanceof ThreadDeath)) {
            System.exit(-1);
        }
    }
}

