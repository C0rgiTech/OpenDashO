package com.preemptive.dasho.support.concurrent;

public class AvailableProcessors {
    private static int AVAILABLE_PROCESSORS = AvailableProcessors.detectAvailableProcessors();

    public static int detectAvailableProcessors() {
        String v0 = System.getProperty("JETTY_AVAILABLE_PROCESSORS", System.getenv("JETTY_AVAILABLE_PROCESSORS"));
        if (v0 == null) {
            return Runtime.getRuntime().availableProcessors();
        }
        try {
            int n = Integer.parseInt(v0);
            return n;
        }
        catch (NumberFormatException numberFormatException) {
            return Runtime.getRuntime().availableProcessors();
        }
    }

    public static int getAvailableProcessors() {
        return AVAILABLE_PROCESSORS;
    }
}
