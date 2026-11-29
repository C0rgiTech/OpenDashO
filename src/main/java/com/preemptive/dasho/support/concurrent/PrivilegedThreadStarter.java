package com.preemptive.dasho.support.concurrent;

import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.function.Supplier;

public class PrivilegedThreadStarter {
    public static <T extends Thread> T startThread(final Supplier<T> param0) {
        return (T)((Thread)AccessController.doPrivileged(new PrivilegedAction<T>(){

            @Override
            public T run() {
                return param0.get();
            }
        }));
    }
}
