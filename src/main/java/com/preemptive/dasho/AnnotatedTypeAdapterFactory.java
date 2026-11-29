package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonReaderHelper;
import com.preemptive.dasho.JsonSerializationSupport;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.LazySupplier;
import com.preemptive.dasho.ScalarValueNode;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapterRuntimeTypeWrapper;
import com.preemptive.dasho.TypeAdapters;
import com.preemptive.dasho.TypeFactory;
import com.preemptive.dasho.TypeToken2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map;

public final class AnnotatedTypeAdapterFactory
implements TypeAdapterFactory2 {
    private final TypeFactory annotationClass;
    public final boolean skipNulls;

    public AnnotatedTypeAdapterFactory(TypeFactory param1, boolean param2) {
        this.annotationClass = param1;
        this.skipNulls = param2;
    }

    @Override
    public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
        Type v3 = param2.getType();
        Class<?> v4 = param2.getRawType();
        if (!Map.class.isAssignableFrom(v4)) {
            return null;
        }
        Class<?> v5 = TypeToken2.getRawType(v3);
        Type[] v6 = TypeToken2.getGenericInterfaces(v3, v5);
        TypeAdapter<?> v7 = this.createTypeAdapter(param1, v6[0]);
        TypeAdapter<?> v8 = param1.getAdapterForExcluder(TypeToken3.createo2(v6[1]));
        LazySupplier<T> v9 = this.annotationClass.createFromAnnotation(param2);
        DelegatingTypeAdapter2 v10 = new DelegatingTypeAdapter2(param1, v6[0], v7, v6[1], v8, v9);
        return v10;
    }

    private final TypeAdapter<?> createTypeAdapter(Gson param1, Type param2) {
        return param2 != Boolean.TYPE && param2 != Boolean.class ? param1.getAdapterForExcluder(TypeToken3.createo2(param2)) : TypeAdapters.BOOLEAN_AS_STRING_ADAPTER;
    }

    private final class DelegatingTypeAdapter2<K, V>
    extends TypeAdapter<Map<K, V>> {
        private final TypeAdapter<K> mapAdapter;
        private final TypeAdapter<V> valueAdapter;
        private final LazySupplier<? extends Map<K, V>> typeToken;

        public DelegatingTypeAdapter2(Gson param2, Type param3, TypeAdapter<K> param4, Type param5, TypeAdapter<V> param6, LazySupplier<? extends Map<K, V>> param7) {
            this.mapAdapter = new TypeAdapterRuntimeTypeWrapper<K>(param2, param4, param3);
            this.valueAdapter = new TypeAdapterRuntimeTypeWrapper<V>(param2, param6, param5);
            this.typeToken = param7;
        }

        public Map<K, V> readMap(JsonReader param1) throws IOException {
            JsonToken v2 = param1.peek();
            if (v2 == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            Map<K, V> v3 = this.typeToken.get();
            if (v2 != JsonToken.BEGIN_ARRAY) {
                V v5;
                K v4;
                V v6;
                param1.beginObject();
                do {
                    if (!param1.hasNext()) {
                        param1.endObject();
                        return v3;
                    }
                    JsonReaderHelper.INSTANCE.promoteNameToValue(param1);
                } while ((v6 = v3.put(v4 = this.mapAdapter.read(param1), v5 = this.valueAdapter.read(param1))) == null);
                throw new HttpParserStub("duplicate key: " + v4);
            }
            param1.beginArray();
            while (true) {
                if (!param1.hasNext()) {
                    param1.endArray();
                    return v3;
                }
                param1.beginArray();
                K v4 = this.mapAdapter.read(param1);
                V v5 = this.valueAdapter.read(param1);
                V v6 = v3.put(v4, v5);
                if (v6 != null) {
                    throw new HttpParserStub("duplicate key: " + v4);
                }
                param1.endArray();
            }
        }

        @Override
        public void write(JsonWriter2 param1, Map<K, V> param2) throws IOException {
            this.writeMap(param1, param2);
        }

        @Override
        public Map<K, V> read(JsonReader param1) throws IOException {
            return this.readMap(param1);
        }

      public void writeMap(JsonWriter2 param1, Map<K, V> param2) throws IOException {
         if (param2 == null) {
            param1.nullValue();
         } else if (!AnnotatedTypeAdapterFactory.this.skipNulls) {
            param1.beginObject();

            for (Map.Entry<K, V> var10 : param2.entrySet()) {
               param1.name(String.valueOf(var10.getKey()));
               this.valueAdapter.write(param1, (V)var10.getValue());
            }

            param1.endObject();
         } else {
            boolean v3 = false;
            var v4 = new ArrayList(param2.size());
            var v5 = new ArrayList(param2.size());

            for (Map.Entry<K, V> v7 : param2.entrySet()) {
               JsonElement v8 = this.mapAdapter.toTree(v7.getKey());
               v4.add(v8);
               v5.add(v7.getValue());
               v3 |= v8.isJsonArray() || v8.isJsonObject();
            }

            if (v3) {
               param1.beginArray();
               int var11 = 0;

               for (int var13 = v4.size(); var11 < var13; var11++) {
                  param1.beginArray();
                  JsonSerializationSupport.writeObject((JsonElement)v4.get(var11), param1);
                  this.valueAdapter.write(param1, (V)v5.get(var11));
                  param1.endArray();
               }

               param1.endArray();
            } else {
               param1.beginObject();
               int var12 = 0;

               for (int var14 = v4.size(); var12 < var14; var12++) {
                  var var15 = (JsonElement)v4.get(var12);
                  param1.name(this.describe(var15));
                  this.valueAdapter.write(param1, (V)v5.get(var12));
               }

               param1.endObject();
            }
         }
      }

        private final String describe(JsonElement param1) {
            if (param1.isJsonPrimitive()) {
                ScalarValueNode v2 = param1.getAsJsonPrimitive();
                if (v2.isNumber()) {
                    return String.valueOf(v2.asNumber());
                }
                if (v2.isBoolean()) {
                    return Boolean.toString(v2.asBoolean());
                }
                if (v2.isString()) {
                    return v2.getAsString();
                }
                throw new AssertionError();
            }
            if (!param1.isJsonNull()) {
                throw new AssertionError();
            }
            return "null";
        }
    }
}

