package com.preemptive.dasho.bytecode.model;

public final class ClassAndMethodKey {
    public final String className;
    public final String methodName;
    public final String descriptor;

    public ClassAndMethodKey(String param1, String param2, String param3) {
        if (param1 == null || param1.length() == 0) {
            throw new IllegalArgumentException("Illegal class");
        }
        if (param2 == null) {
            throw new IllegalArgumentException("Illegal method");
        }
        if (param3 != null) {
            param3 = param3.trim();
        }
        this.className = param1;
        this.methodName = param2;
        this.descriptor = param3 == null ? "" : param3;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof ClassAndMethodKey)) {
            return false;
        }
        ClassAndMethodKey v2 = (ClassAndMethodKey)param1;
        if (!this.className.equals(v2.className)) return false;
        if (!this.methodName.equals(v2.methodName)) return false;
        if (!this.descriptor.equals(v2.descriptor)) return false;
        return true;
    }

    public int hashCode() {
        return this.className.hashCode() + this.methodName.hashCode() + this.descriptor.hashCode();
    }

    public String toString() {
        return this.className.replace('/', '.') + "." + this.methodName + "(" + this.descriptor + ")";
    }
}
