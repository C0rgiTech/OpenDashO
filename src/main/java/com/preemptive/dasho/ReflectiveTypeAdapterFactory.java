package com.preemptive.dasho;

import com.preemptive.dasho.ExternalTypeAnnotation;
import com.preemptive.dasho.FieldNamingStrategy;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonAdapterFactory;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.LazySupplier;
import com.preemptive.dasho.Primitives;
import com.preemptive.dasho.ReflectionAccessor;
import com.preemptive.dasho.ReflectiveTypeFactory;
import com.preemptive.dasho.SerializedName;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapterRuntimeTypeWrapper;
import com.preemptive.dasho.TypeFactory;
import com.preemptive.dasho.TypeToken2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReflectiveTypeAdapterFactory
implements TypeAdapterFactory2 {
    private final TypeFactory constructorConstructor;
    private final FieldNamingStrategy fieldNamingStrategy;
    private final ReflectiveTypeFactory excluder;
    private final JsonAdapterFactory jsonAdapterFactory;
    private final ReflectionAccessor reflectionAccessFilter = ReflectionAccessor.getInstance();

    public ReflectiveTypeAdapterFactory(TypeFactory param1, FieldNamingStrategy param2, ReflectiveTypeFactory param3, JsonAdapterFactory param4) {
        this.constructorConstructor = param1;
        this.fieldNamingStrategy = param2;
        this.excluder = param3;
        this.jsonAdapterFactory = param4;
    }

    public boolean includeField(Field param1, boolean param2) {
        return ReflectiveTypeAdapterFactory.excludeField(param1, param2, this.excluder);
    }

    public static boolean excludeField(Field param0, boolean param1, ReflectiveTypeFactory param2) {
        if (param2.isClassAssignable(param0.getType(), param1)) return false;
        if (param2.isFieldIncluded(param0, param1)) return false;
        return true;
    }

    private final List<String> getFieldNames(Field param1) {
        SerializedName v2 = param1.getAnnotation(SerializedName.class);
        if (v2 == null) {
            String v3 = this.fieldNamingStrategy.transform(param1);
            return Collections.singletonList(v3);
        }
        String v3 = v2.name();
        String[] v4 = v2.alternateNames();
        if (v4.length == 0) {
            return Collections.singletonList(v3);
        }
        ArrayList<String> v5 = new ArrayList<String>(v4.length + 1);
        v5.add(v3);
        String[] v6 = v4;
        int v7 = v6.length;
        int v8 = 0;
        while (v8 < v7) {
            String v9 = v6[v8];
            v5.add(v9);
            ++v8;
        }
        return v5;
    }

    @Override
    public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
        Class<T> v3 = (Class<T>)param2.getRawType();
        if (!Object.class.isAssignableFrom(v3)) {
            return null;
        }
        LazySupplier<T> v4 = this.constructorConstructor.createFromAnnotation(param2);
        return new ReflectiveTypeAdapter<T>(v4, this.getBoundFields(param1, param2, v3));
    }

    private final BoundField createBoundField(final Gson param1, final Field param2, String param3, final TypeToken3<?> param4, boolean param5, boolean param6) {
        final boolean v7 = Primitives.isPrimitive(param4.getRawType());
        ExternalTypeAnnotation v8 = param2.getAnnotation(ExternalTypeAnnotation.class);
        TypeAdapter<?> v8x = null;
        if (v8 != null) {
            v8x = this.jsonAdapterFactory.createAdapter(this.constructorConstructor, param1, param4, v8);
        }
        boolean v10 = v8x != null;
        final TypeAdapter<?> v9 = v8x != null ? v8x : param1.getAdapterForExcluder(param4);
        return new BoundField(param3, param5, param6){

            @Override
            public final void write(JsonWriter2 param12, Object param22) throws IOException, IllegalAccessException {
                var v3 = param2.get(param22);
                TypeAdapter v4 = v10 ? v9 : new TypeAdapterRuntimeTypeWrapper(param1, v9, param4.getType());
                v4.write(param12, v3);
            }

            @Override
            public final void read(JsonReader param12, Object param22) throws IOException, IllegalAccessException {
                var v3 = v9.read(param12);
                if (v3 == null && v7) {
                    return;
                }
                param2.set(param22, v3);
            }

            @Override
            public boolean writeField(Object param12) throws IOException, IllegalAccessException {
                if (!this.serialized) {
                    return false;
                }
                var v2 = param2.get(param12);
                if (v2 == param12) return false;
                return true;
            }
        };
    }

    private final Map<String, BoundField> getBoundFields(Gson param1, TypeToken3<?> param2, Class<?> param3) {
        LinkedHashMap<String, BoundField> v4 = new LinkedHashMap<String, BoundField>();
        if (param3.isInterface()) {
            return v4;
        }
        Type v5 = param2.getType();
        while (param3 != Object.class) {
            Field[] v6 = param3.getDeclaredFields();
            for (int v8 = 0; v8 < v6.length; ++v8) {
                Field v9 = v6[v8];
                boolean v10 = this.includeField(v9, true);
                boolean v11 = this.includeField(v9, false);
                if (!v10 && !v11) continue;
                this.reflectionAccessFilter.makeAccessible(v9);
                Type v12 = TypeToken2.resolveType(param2.getType(), param3, v9.getGenericType());
                List<String> v13 = this.getFieldNames(v9);
                BoundField v14 = null;
                int v16 = v13.size();
                for (int v15 = 0; v15 < v16; ++v15) {
                    String v17 = (String)v13.get(v15);
                    boolean v10x = v15 == 0 ? v10 : false;
                    BoundField v18 = this.createBoundField(param1, v9, v17, TypeToken3.createo2(v12), v10x, v11);
                    BoundField v19 = v4.put(v17, v18);
                    if (v14 != null) continue;
                    v14 = v19;
                }
                if (v14 == null) continue;
                throw new IllegalArgumentException(v5 + " declares multiple JSON fields named " + v14.name);
            }
            param2 = TypeToken3.createo2(TypeToken2.resolveType(param2.getType(), param3, param3.getGenericSuperclass()));
            param3 = param2.getRawType();
        }
        return v4;
    }

    public static final class ReflectiveTypeAdapter<T>
    extends TypeAdapter<T> {
        private final LazySupplier<T> constructor;
        private final Map<String, BoundField> boundFields;

        public ReflectiveTypeAdapter(LazySupplier<T> param1, Map<String, BoundField> param2) {
            this.constructor = param1;
            this.boundFields = param2;
        }

        @Override
        public T read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            T v2 = this.constructor.get();
            try {
                param1.beginObject();
                while (param1.hasNext()) {
                    String v3 = param1.nextName();
                    BoundField v4 = this.boundFields.get(v3);
                    if (v4 != null && v4.deserialized) {
                        v4.read(param1, v2);
                        continue;
                    }
                    param1.skipValue();
                }
            }
            catch (IllegalStateException v5) {
                throw new HttpParserStub(v5);
            }
            catch (IllegalAccessException v6) {
                throw new AssertionError((Object)v6);
            }
            param1.endObject();
            return v2;
        }

        @Override
        public void write(JsonWriter2 param1, T param2) throws IOException {
            if (param2 == null) {
                param1.nullValue();
                return;
            }
            param1.beginObject();
            try {
                for (BoundField v4 : this.boundFields.values()) {
                    if (!v4.writeField(param2)) continue;
                    param1.name(v4.name);
                    v4.write(param1, param2);
                }
            }
            catch (IllegalAccessException v5) {
                throw new AssertionError((Object)v5);
            }
            param1.endObject();
        }
    }

    public static abstract class BoundField {
        public final String name;
        public final boolean serialized;
        public final boolean deserialized;

        public BoundField(String param1, boolean param2, boolean param3) {
            this.name = param1;
            this.serialized = param2;
            this.deserialized = param3;
        }

        public abstract boolean writeField(Object var1) throws IOException, IllegalAccessException;

        public abstract void write(JsonWriter2 var1, Object var2) throws IOException, IllegalAccessException;

        public abstract void read(JsonReader var1, Object var2) throws IOException, IllegalAccessException;
    }
}

