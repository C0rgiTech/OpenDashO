package com.preemptive.dasho;

import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.ReflectionAccessor;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class UnsafeAccessor
extends ReflectionAccessor {
    private static Class unsafeClass;
    private final Object unsafe = UnsafeAccessor.createUnsafe();
    private final Field theUnsafeField = UnsafeAccessor.findTheUnsafeField();

    @Override
    public void makeAccessible(AccessibleObject param1) {
        boolean v2 = this.setAccessibleViaUnsafe(param1);
        if (v2) return;
        try {
            param1.setAccessible(true);
            return;
        }
        catch (SecurityException v3) {
            throw new HttpGeneratorStub("Gson couldn't modify fields for " + param1 + "\nand sun.misc.Unsafe not found.\nEither write a custom type adapter, or make fields accessible, or include sun.misc.Unsafe.", v3);
        }
    }

    public final boolean setAccessibleViaUnsafe(AccessibleObject param1) {
        if (this.unsafe == null) return false;
        if (this.theUnsafeField == null) return false;
        try {
            Method v2 = unsafeClass.getMethod("objectFieldOffset", Field.class);
            long v3 = (Long)v2.invoke(this.unsafe, this.theUnsafeField);
            Method v5 = unsafeClass.getMethod("putBoolean", Object.class, Long.TYPE, Boolean.TYPE);
            v5.invoke(this.unsafe, param1, v3, true);
            return true;
        }
        catch (Exception exception) {
            return false;
        }
    }

    private static Object createUnsafe() {
        try {
            unsafeClass = Class.forName("sun.misc.Unsafe");
            Field v0 = unsafeClass.getDeclaredField("theUnsafe");
            v0.setAccessible(true);
            return v0.get(null);
        }
        catch (Exception exception) {
            return null;
        }
    }

    private static Field findTheUnsafeField() {
        Field field;
        try {
            field = AccessibleObject.class.getDeclaredField("override");
        }
        catch (Exception exception) {
            return null;
        }
        return field;
    }
}

