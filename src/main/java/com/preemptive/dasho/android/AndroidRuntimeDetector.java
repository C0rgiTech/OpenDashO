package com.preemptive.dasho.android;

public class AndroidRuntimeDetector {
    private Boolean androidRuntime = null;

    public boolean isAndroidRuntime() {
        if (this.androidRuntime == null) {
            String v1 = System.getProperty("java.runtime.name");
            this.androidRuntime = v1 != null && v1.startsWith("Android Runtime");
        }
        return this.androidRuntime;
    }
}
