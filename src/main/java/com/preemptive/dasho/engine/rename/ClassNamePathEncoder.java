package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import java.util.HashSet;
import java.util.Set;

public class ClassNamePathEncoder {
    private final Set<String> cachedNames = new HashSet<String>();

    private static String toPath(String param0) {
        int v1 = param0.lastIndexOf(47);
        if (!param0.contains("/")) return "";
        String string = param0.substring(0, v1 + 1);
        return string;
    }

    public String toFileName(ClassInfo param1) {
        String v2 = param1.getBinaryName();
        String v3 = ClassNamePathEncoder.toPath(v2);
        String v4 = param1.getClassId() + ":" + v2.toLowerCase();
        if (this.cachedNames.contains(v4)) {
            return v3 + param1.hashCode();
        }
        this.cachedNames.add(v4);
        return v2;
    }

    public static String stripClassSuffix(ClassReferenceImpl param0) {
        if (param0 == null) {
            return null;
        }
        String v1 = param0.getClassReference().toString();
        return v1 + ".class";
    }
}
