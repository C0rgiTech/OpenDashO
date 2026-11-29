package com.preemptive.dasho.support.reflect;

import java.lang.reflect.AccessibleObject;

public final class UnrestrictedReflectionAccessor
extends ReflectionAccessor {
    @Override
    public void makeAccessible(AccessibleObject param1) {
        param1.setAccessible(true);
    }
}
