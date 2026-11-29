package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapterRuntimeTypeWrapper;
import com.preemptive.dasho.TypeToken2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import java.util.ArrayList;

public final class DelegatingTypeAdapter<E>
extends TypeAdapter<Object> {
    public static final TypeAdapterFactory2 factory = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            Type v3 = param2.getType();
            if (!(v3 instanceof GenericArrayType || v3 instanceof Class && ((Class)v3).isArray())) {
                return null;
            }
            Type v4 = TypeToken2.canonicalize(v3);
            TypeAdapter<?> v5 = param1.getAdapterForExcluder(TypeToken3.createo2(v4));
            return new DelegatingTypeAdapter(param1, v5, TypeToken2.getRawType(v4));
        }
    };
    private final Class<E> type;
    private final TypeAdapter<E> delegate;

    public DelegatingTypeAdapter(Gson param1, TypeAdapter<E> param2, Class<E> param3) {
        this.delegate = new TypeAdapterRuntimeTypeWrapper<E>(param1, param2, param3);
        this.type = param3;
    }

    @Override
    public Object read(JsonReader param1) throws IOException {
        if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
        }
        ArrayList<E> v2 = new ArrayList<E>();
        param1.beginArray();
        while (param1.hasNext()) {
            E v3 = this.delegate.read(param1);
            v2.add(v3);
        }
        param1.endArray();
        int v3 = v2.size();
        var v4 = Array.newInstance(this.type, v3);
        int v5 = 0;
        while (v5 < v3) {
            Array.set(v4, v5, v2.get(v5));
            ++v5;
        }
        return v4;
    }

    @Override
    public void write(JsonWriter2 param1, Object param2) throws IOException {
        if (param2 == null) {
            param1.nullValue();
            return;
        }
        param1.beginArray();
        int v3 = 0;
        int v4 = Array.getLength(param2);
        while (true) {
            if (v3 >= v4) {
                param1.endArray();
                return;
            }
            E v5 = (E)Array.get(param2, v3);
            this.delegate.write(param1, v5);
            ++v3;
        }
    }
}

