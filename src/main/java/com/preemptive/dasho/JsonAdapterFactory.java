package com.preemptive.dasho;

import com.preemptive.dasho.ExternalTypeAnnotation;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonDeserializer;
import com.preemptive.dasho.JsonSerializer;
import com.preemptive.dasho.ObjectSerializer;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeFactory;
import com.preemptive.dasho.TypeToken3;

public final class JsonAdapterFactory
implements TypeAdapterFactory2 {
    private final TypeFactory constructorConstructor;

    public JsonAdapterFactory(TypeFactory param1) {
        this.constructorConstructor = param1;
    }

    @Override
    public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
        Class<?> v3 = param2.getRawType();
        ExternalTypeAnnotation v4 = v3.getAnnotation(ExternalTypeAnnotation.class);
        if (v4 == null) {
            return null;
        }
        return (TypeAdapter<T>)(TypeAdapter<?>)this.createAdapter(this.constructorConstructor, param1, param2, v4);
    }

    public final TypeAdapter<?> createAdapter(TypeFactory param1, Gson param2, TypeToken3<?> param3, ExternalTypeAnnotation param4) {
        TypeAdapter<?> v6;
        var v5 = param1.createFromAnnotation(TypeToken3.createo(param4.type())).get();
        if (v5 instanceof TypeAdapter) {
            v6 = (TypeAdapter<?>)v5;
        } else if (v5 instanceof TypeAdapterFactory2) {
            v6 = ((TypeAdapterFactory2)v5).create(param2, param3);
        } else {
            if (!(v5 instanceof JsonSerializer)) {
                if (!(v5 instanceof JsonDeserializer)) throw new IllegalArgumentException("Invalid attempt to bind an instance of " + v5.getClass().getName() + " as a @JsonAdapter for " + param3.toString() + ". @JsonAdapter value must be a TypeAdapter, TypeAdapterFactory, JsonSerializer or JsonDeserializer.");
            }
            JsonSerializer v7 = v5 instanceof JsonSerializer ? (JsonSerializer)v5 : null;
            JsonDeserializer v8 = v5 instanceof JsonDeserializer ? (JsonDeserializer)v5 : null;
            v6 = new ObjectSerializer(v7, v8, param2, param3, null);
        }
        if (v6 == null) return v6;
        if (!param4.isRequired()) return v6;
        return v6.nullSafe();
    }
}

