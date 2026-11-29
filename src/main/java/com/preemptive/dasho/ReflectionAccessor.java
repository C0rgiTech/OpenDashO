package com.preemptive.dasho;

import com.preemptive.dasho.JavaVersion2;
import com.preemptive.dasho.UnrestrictedReflectionAccessor;
import com.preemptive.dasho.UnsafeAccessor;
import java.lang.reflect.AccessibleObject;

public abstract class ReflectionAccessor {
    private static final ReflectionAccessor INSTANCE = JavaVersion2.getFeatureVersion() < 9 ? new UnrestrictedReflectionAccessor() : new UnsafeAccessor();

    public abstract void makeAccessible(AccessibleObject var1);

    public static ReflectionAccessor getInstance() {
        return INSTANCE;
    }
}

