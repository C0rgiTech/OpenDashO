package com.preemptive.dasho.support.reflect;

import com.preemptive.dasho.app.JavaVersion2;
import java.lang.reflect.AccessibleObject;

public abstract class ReflectionAccessor {
    private static final ReflectionAccessor INSTANCE = JavaVersion2.getFeatureVersion() < 9 ? new UnrestrictedReflectionAccessor() : new UnsafeAccessor();

    public abstract void makeAccessible(AccessibleObject var1);

    public static ReflectionAccessor getInstance() {
        return INSTANCE;
    }
}
