package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.LazySupplier;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapterRuntimeTypeWrapper;
import com.preemptive.dasho.TypeFactory;
import com.preemptive.dasho.TypeToken2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Iterator;

public final class CollectionTypeAdapterFactory
implements TypeAdapterFactory2 {
    private final TypeFactory constructorConstructor;

    public CollectionTypeAdapterFactory(TypeFactory param1) {
        this.constructorConstructor = param1;
    }

    @Override
    public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
        Type v3 = param2.getType();
        Class v4 = param2.getRawType();
        if (!Collection.class.isAssignableFrom(v4)) {
            return null;
        }
        Type v5 = TypeToken2.getComponentType(v3, v4);
        TypeAdapter<?> v6 = param1.getAdapterForExcluder(TypeToken3.createo2(v5));
        LazySupplier<T> v7 = this.constructorConstructor.createFromAnnotation(param2);
        CollectionTypeAdapter v8 = new CollectionTypeAdapter(param1, v5, v6, v7);
        return v8;
    }

    private static final class CollectionTypeAdapter<E>
    extends TypeAdapter<Collection<E>> {
        private final TypeAdapter<E> elementAdapter;
        private final LazySupplier<? extends Collection<E>> collectionConstructor;

        public CollectionTypeAdapter(Gson param1, Type param2, TypeAdapter<E> param3, LazySupplier<? extends Collection<E>> param4) {
            this.elementAdapter = new TypeAdapterRuntimeTypeWrapper<E>(param1, param3, param2);
            this.collectionConstructor = param4;
        }

        @Override
        public Collection<E> read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            Collection<E> v2 = this.collectionConstructor.get();
            param1.beginArray();
            while (true) {
                if (!param1.hasNext()) {
                    param1.endArray();
                    return v2;
                }
                E v3 = this.elementAdapter.read(param1);
                v2.add(v3);
            }
        }

        @Override
        public void write(JsonWriter2 param1, Collection<E> param2) throws IOException {
            if (param2 == null) {
                param1.nullValue();
                return;
            }
            param1.beginArray();
            Iterator<E> v3 = param2.iterator();
            while (true) {
                if (!v3.hasNext()) {
                    param1.endArray();
                    return;
                }
                E v4 = v3.next();
                this.elementAdapter.write(param1, v4);
            }
        }
    }
}

