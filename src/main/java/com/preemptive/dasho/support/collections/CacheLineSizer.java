package com.preemptive.dasho.support.collections;

import java.security.AccessController;
import java.security.PrivilegedAction;

public class CacheLineSizer {
    private static final int cacheLineBytes;

    public static int getCacheLineSize() {
        return cacheLineBytes;
    }

    public static int detectCacheLineSize() {
        return CacheLineSizer.getCacheLineSize() >> 2;
    }

    static {
        int v0 = 64;
        try {
            v0 = Integer.parseInt(AccessController.doPrivileged(new PrivilegedAction<String>(){

                public String run() {
                    return System.getProperty("org.eclipse.jetty.util.cacheLineBytes", "64");
                }
            }));
        }
        catch (Exception exception) {}
        cacheLineBytes = v0;
    }
}
