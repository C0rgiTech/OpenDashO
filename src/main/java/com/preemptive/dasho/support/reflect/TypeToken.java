package com.preemptive.dasho.support.reflect;

public abstract class TypeToken
implements Comparable<TypeToken> {
    private final String typeName;
    private final Class<?> rawType;

    public TypeToken(String param1, Class<?> param2) {
        this.typeName = param1;
        this.rawType = param2;
    }

    public Class<?> getTargetClass() {
        return this.rawType;
    }

    public abstract Class<?>[] getParameterTypes();

    public String getTypeName() {
        return this.typeName;
    }

    public String toString() {
        return this.getTypeName() + " of " + this.getTargetClass();
    }

    @Override
    public int compareTo(TypeToken param1) {
        return this.getTypeName().compareTo(param1.getTypeName());
    }

    public boolean isCollectionCapable() {
        return true;
    }

    public abstract void setValue(Object var1, Object var2) throws Exception;

    public int hashCode() {
        return this.getTypeName().hashCode() + this.getTargetClass().hashCode();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof TypeToken)) return false;
        TypeToken v2 = (TypeToken)param1;
        if (!this.getTypeName().equals(v2.getTypeName())) return false;
        if (!this.getTargetClass().equals(v2.getTargetClass())) return false;
        return true;
    }
}
