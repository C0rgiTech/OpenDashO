package com.preemptive.dasho;

import com.preemptive.dasho.Preconditions6;
import com.preemptive.dasho.TypeToken2;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class TypeToken3<T> {
    public final Class<? super T> rawType;
    public final Type type;
    public final int hash;

    public TypeToken3() {
        this.type = TypeToken3.getSuperclassTypeParameter(this.getClass());
        this.rawType = (Class<? super T>)TypeToken2.getRawType(this.type);
        this.hash = this.type.hashCode();
    }

    public TypeToken3(Type param1) {
        this.type = TypeToken2.wrap(Preconditions6.checkNotNull(param1));
        this.rawType = (Class<? super T>)TypeToken2.getRawType(this.type);
        this.hash = this.type.hashCode();
    }

    public static Type getSuperclassTypeParameter(Class<?> param0) {
        Type v1 = param0.getGenericSuperclass();
        if (v1 instanceof Class) {
            throw new RuntimeException("Missing type parameter.");
        }
        ParameterizedType v2 = (ParameterizedType)v1;
        return TypeToken2.wrap(v2.getActualTypeArguments()[0]);
    }

    public final Class<? super T> getRawType() {
        return this.rawType;
    }

    public final Type getType() {
        return this.type;
    }

    public final int hashCode() {
        return this.hash;
    }

    public final boolean equals(Object param1) {
        if (!(param1 instanceof TypeToken3)) return false;
        if (!TypeToken2.isAssignable(this.type, ((TypeToken3)param1).type)) return false;
        return true;
    }

    public final String toString() {
        return TypeToken2.typeToString(this.type);
    }

    public static TypeToken3<?> createo2(Type param0) {
        return new TypeToken3(param0);
    }

    public static <T> TypeToken3<T> createo(Class<T> param0) {
        return new TypeToken3<T>(param0);
    }
}

