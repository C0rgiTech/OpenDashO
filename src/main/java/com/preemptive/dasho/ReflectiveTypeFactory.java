package com.preemptive.dasho;

import com.preemptive.dasho.DoubleFieldValueAnnotation;
import com.preemptive.dasho.DoubleTypeValueAnnotation;
import com.preemptive.dasho.ExclusionStrategy;
import com.preemptive.dasho.FieldHandle;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.KeepField;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public final class ReflectiveTypeFactory
implements TypeAdapterFactory2,
Cloneable {
    public static final ReflectiveTypeFactory sharedContext = new ReflectiveTypeFactory();
    private double fieldCache = -1.0;
    private int classCache = 136;
    private boolean modifierCache = true;
    private boolean typeCache;
    private List<ExclusionStrategy> annotationCache = Collections.emptyList();
    private List<ExclusionStrategy> methodCache = Collections.emptyList();

    public ReflectiveTypeFactory clone() {
        ReflectiveTypeFactory reflectiveTypeFactory;
        try {
            reflectiveTypeFactory = (ReflectiveTypeFactory)super.clone();
        }
        catch (CloneNotSupportedException v1) {
            throw new AssertionError((Object)v1);
        }
        return reflectiveTypeFactory;
    }

    @Override
    public <T> TypeAdapter<T> create(final Gson param1, final TypeToken3<T> param2) {
        boolean v6;
        Class<T> v3 = (Class<T>)param2.getRawType();
        boolean v4 = this.isClassSupported(v3);
        final boolean v5 = v4 || this.isClassExcluded(v3, true);
        boolean bl = v6 = v4 || this.isClassExcluded(v3, false);
        if (!v5 && !v6) {
            return null;
        }
        return new TypeAdapter<T>(){
            private TypeAdapter<T> capturedIndex;

            @Override
            public T read(JsonReader param12) throws IOException {
                if (v6) {
                    param12.skipValue();
                    return null;
                }
                return this.copySerializer().read(param12);
            }

            @Override
            public void write(JsonWriter2 param12, T param22) throws IOException {
                if (v5) {
                    param12.nullValue();
                    return;
                }
                this.copySerializer().write(param12, param22);
            }

            private final TypeAdapter<T> copySerializer() {
                TypeAdapter typeAdapter;
                TypeAdapter v1 = this.capturedIndex;
                if (v1 != null) {
                    typeAdapter = v1;
                    return typeAdapter;
                }
                typeAdapter = this.capturedIndex = param1.getDelegateAdapter(ReflectiveTypeFactory.this, param2);
                return typeAdapter;
            }
        };
    }

    public boolean isFieldIncluded(Field param1, boolean param2) {
        ExclusionStrategy v6;
        Object v3;
        if ((this.classCache & param1.getModifiers()) != 0) {
            return true;
        }
        if (this.fieldCache != -1.0 && !this.matchesMemberPair(param1.getAnnotation(DoubleTypeValueAnnotation.class), param1.getAnnotation(DoubleFieldValueAnnotation.class))) {
            return true;
        }
        if (param1.isSynthetic()) {
            return true;
        }
        if (this.typeCache) {
            KeepField v7 = param1.getAnnotation(KeepField.class);
            if (v7 == null) return true;
            if (param2 ? !v7.shouldKeepName() : !v7.shouldKeepType()) {
                return true;
            }
        }
        if (!this.modifierCache && this.isClassPrimitive(param1.getType())) {
            return true;
        }
        if (this.isClassFinal(param1.getType())) {
            return true;
        }
        List<ExclusionStrategy> v8 = param2 ? this.annotationCache : this.methodCache;
        if (v8.isEmpty()) return false;
        FieldHandle v4 = new FieldHandle(param1);
        Iterator<ExclusionStrategy> v5 = v8.iterator();
        do {
            if (!v5.hasNext()) return false;
        } while (!(v6 = (ExclusionStrategy)v5.next()).shouldSkipField(v4));
        return true;
    }

    private final boolean isClassSupported(Class<?> param1) {
        if (this.fieldCache != -1.0 && !this.matchesMemberPair(param1.getAnnotation(DoubleTypeValueAnnotation.class), param1.getAnnotation(DoubleFieldValueAnnotation.class))) {
            return true;
        }
        if (!this.modifierCache && this.isClassPrimitive(param1)) {
            return true;
        }
        return this.isClassFinal(param1);
    }

    public boolean isClassAssignable(Class<?> param1, boolean param2) {
        if (this.isClassSupported(param1)) return true;
        if (!this.isClassExcluded(param1, param2)) return false;
        return true;
    }

    private final boolean isClassExcluded(Class<?> param1, boolean param2) {
        ExclusionStrategy v5;
        List<ExclusionStrategy> v3 = param2 ? this.annotationCache : this.methodCache;
        Iterator<ExclusionStrategy> v4 = v3.iterator();
        do {
            if (v4.hasNext()) continue;
            return false;
        } while (!(v5 = v4.next()).shouldSkipClass(param1));
        return true;
    }

    private final boolean isClassFinal(Class<?> param1) {
        if (Enum.class.isAssignableFrom(param1)) return false;
        if (this.isClassInterface(param1)) return false;
        if (param1.isAnonymousClass()) return true;
        if (!param1.isLocalClass()) return false;
        return true;
    }

    private final boolean isClassPrimitive(Class<?> param1) {
        if (!param1.isMemberClass()) return false;
        if (this.isClassInterface(param1)) return false;
        return true;
    }

    private final boolean isClassInterface(Class<?> param1) {
        if ((param1.getModifiers() & 8) == 0) return false;
        return true;
    }

    private final boolean matchesMemberPair(DoubleTypeValueAnnotation param1, DoubleFieldValueAnnotation param2) {
        if (!this.matchesFieldSpec(param1)) return false;
        if (!this.matchesMethodSpec(param2)) return false;
        return true;
    }

    private final boolean matchesFieldSpec(DoubleTypeValueAnnotation param1) {
        double v2;
        return param1 == null || !((v2 = param1.doubleValue()) > this.fieldCache);
    }

    private final boolean matchesMethodSpec(DoubleFieldValueAnnotation param1) {
        double v2;
        return param1 == null || !((v2 = param1.doubleValue()) <= this.fieldCache);
    }
}

