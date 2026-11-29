package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.ReflectiveTypeAdapterFactory;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

public final class TypeAdapterRuntimeTypeWrapper<T>
extends TypeAdapter<T> {
    private final Gson context;
    private final TypeAdapter<T> delegate;
    private final Type targetType;

    public TypeAdapterRuntimeTypeWrapper(Gson param1, TypeAdapter<T> param2, Type param3) {
        this.context = param1;
        this.delegate = param2;
        this.targetType = param3;
    }

    @Override
    public T read(JsonReader param1) throws IOException {
        return this.delegate.read(param1);
    }

    @Override
    public void write(JsonWriter2 param1, T param2) throws IOException {
        TypeAdapter<T> v3 = this.delegate;
        Type v4 = this.getRuntimeType(this.targetType, param2);
        if (v4 != this.targetType) {
            TypeAdapter<?> v5 = this.context.getAdapterForExcluder(TypeToken3.createo2(v4));
            v3 = !(v5 instanceof ReflectiveTypeAdapterFactory.ReflectiveTypeAdapter) ? (TypeAdapter<T>)v5 : (!(this.delegate instanceof ReflectiveTypeAdapterFactory.ReflectiveTypeAdapter) ? this.delegate : (TypeAdapter<T>)v5);
        }
        v3.write(param1, param2);
    }

    private final Type getRuntimeType(Type param1, Object param2) {
        if (param2 != null && (param1 == Object.class || param1 instanceof TypeVariable || param1 instanceof Class)) {
            param1 = param2.getClass();
        }
        return param1;
    }
}

