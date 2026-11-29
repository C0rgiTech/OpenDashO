package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeAdapterFactory;
import com.preemptive.dasho.CollectionTypeAdapterFactory;
import com.preemptive.dasho.DateTypeAdapter2;
import com.preemptive.dasho.DelegatingTypeAdapter;
import com.preemptive.dasho.FieldNamingStrategy;
import com.preemptive.dasho.FileProcessingException;
import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.InstanceCreator;
import com.preemptive.dasho.JsonAdapterFactory;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonElementTypeAdapter;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonSerializationSupport;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonTreeReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.NameTransformMode;
import com.preemptive.dasho.NumberPolicy;
import com.preemptive.dasho.NumberTypeAdapter;
import com.preemptive.dasho.NumberTypeAdapter2;
import com.preemptive.dasho.Primitives;
import com.preemptive.dasho.ReflectiveTypeAdapterFactory;
import com.preemptive.dasho.ReflectiveTypeFactory;
import com.preemptive.dasho.SqlDateTypeAdapterFactory;
import com.preemptive.dasho.ToNumberPolicy;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapters;
import com.preemptive.dasho.TypeFactory;
import com.preemptive.dasho.TypeToken3;
import com.preemptive.dasho.UnitValue;
import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;

public final class Gson {
    private static final TypeToken3<?> excluder = TypeToken3.createo(Object.class);
    private final ThreadLocal<Map<TypeToken3<?>, ObjectTypeAdapter<?>>> typeTokenCache = new ThreadLocal();
    private final Map<TypeToken3<?>, TypeAdapter<?>> instanceCreators = new ConcurrentHashMap();
    private final TypeFactory constructorConstructor;
    private final JsonAdapterFactory boundFields;
    public final List<TypeAdapterFactory2> factories;
    public final ReflectiveTypeFactory typeAdapterCache;
    public final FieldNamingStrategy fieldNamingStrategy;
    public final Map<Type, InstanceCreator<?>> complexMapKeySerializationCache;
    public final boolean serializeNulls;
    public final boolean complexMapKeySerialization;
    public final boolean generateNonExecutableJson;
    public final boolean prettyPrinting;
    public final boolean lenient;
    public final boolean escapeHtmlChars;
    public final boolean serializeSpecialFloatingPointValues;
    public final String datePattern;
    public final int version;
    public final int objectCount;
    public final NumberPolicy deserializationAdapter;
    public final List<TypeAdapterFactory2> reflectionFilters;
    public final List<TypeAdapterFactory2> exclusionStrategies;
    public final NumberTypeAdapter2 longSerializationPolicy;
    public final NumberTypeAdapter2 fieldNamingPolicy;

    public Gson() {
        this(ReflectiveTypeFactory.sharedContext, NameTransformMode.NONE, Collections.emptyMap(), false, false, false, true, false, false, false, NumberPolicy.DEFAULT, null, 2, 2, Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), ToNumberPolicy.DOUBLE, ToNumberPolicy.LAZILY_PARSED_NUMBER);
    }

    public Gson(ReflectiveTypeFactory param1, FieldNamingStrategy param2, Map<Type, InstanceCreator<?>> param3, boolean param4, boolean param5, boolean param6, boolean param7, boolean param8, boolean param9, boolean param10, NumberPolicy param11, String param12, int param13, int param14, List<TypeAdapterFactory2> param15, List<TypeAdapterFactory2> param16, List<TypeAdapterFactory2> param17, NumberTypeAdapter2 param18, NumberTypeAdapter2 param19) {
        this.typeAdapterCache = param1;
        this.fieldNamingStrategy = param2;
        this.complexMapKeySerializationCache = param3;
        this.constructorConstructor = new TypeFactory(param3);
        this.serializeNulls = param4;
        this.complexMapKeySerialization = param5;
        this.generateNonExecutableJson = param6;
        this.prettyPrinting = param7;
        this.lenient = param8;
        this.escapeHtmlChars = param9;
        this.serializeSpecialFloatingPointValues = param10;
        this.deserializationAdapter = param11;
        this.datePattern = param12;
        this.version = param13;
        this.objectCount = param14;
        this.reflectionFilters = param15;
        this.exclusionStrategies = param16;
        this.longSerializationPolicy = param18;
        this.fieldNamingPolicy = param19;
        ArrayList<TypeAdapterFactory2> v20 = new ArrayList<TypeAdapterFactory2>();
        v20.add(TypeAdapters.JSON_ELEMENT_FACTORY);
        v20.add(JsonElementTypeAdapter.createSerializerFactory(param18));
        v20.add(param1);
        v20.addAll(param17);
        v20.add(TypeAdapters.BIG_INTEGER_FACTORY);
        v20.add(TypeAdapters.INTEGER_FACTORY);
        v20.add(TypeAdapters.BOOLEAN_FACTORY);
        v20.add(TypeAdapters.BYTE_FACTORY);
        v20.add(TypeAdapters.SHORT_FACTORY);
        TypeAdapter<Number> v21 = Gson.getAdapterForTypeToken(param11);
        v20.add(TypeAdapters.newPrimitiveFactory(Long.TYPE, Long.class, v21));
        v20.add(TypeAdapters.newPrimitiveFactory(Double.TYPE, Double.class, this.getAdapterForSerializeNulls(param10)));
        v20.add(TypeAdapters.newPrimitiveFactory(Float.TYPE, Float.class, this.getAdapterForDeserializeNulls(param10)));
        v20.add(NumberTypeAdapter.getFactory(param19));
        v20.add(TypeAdapters.ATOMIC_INTEGER_FACTORY);
        v20.add(TypeAdapters.ATOMIC_BOOLEAN_FACTORY);
        v20.add(TypeAdapters.newClassFactory(AtomicLong.class, Gson.checkAdapter(v21)));
        v20.add(TypeAdapters.newClassFactory(AtomicLongArray.class, Gson.wrapAdapter(v21)));
        v20.add(TypeAdapters.ATOMIC_INTEGER_ARRAY_FACTORY);
        v20.add(TypeAdapters.CHARACTER_FACTORY);
        v20.add(TypeAdapters.STRING_BUILDER_FACTORY);
        v20.add(TypeAdapters.STRING_BUFFER_FACTORY);
        v20.add(TypeAdapters.newClassFactory(BigDecimal.class, TypeAdapters.BIG_DECIMAL_ADAPTER));
        v20.add(TypeAdapters.newClassFactory(BigInteger.class, TypeAdapters.BIG_INTEGER_ADAPTER));
        v20.add(TypeAdapters.URL_FACTORY);
        v20.add(TypeAdapters.URI_FACTORY);
        v20.add(TypeAdapters.UUID_FACTORY);
        v20.add(TypeAdapters.CURRENCY_FACTORY);
        v20.add(TypeAdapters.LOCALE_FACTORY);
        v20.add(TypeAdapters.INET_ADDRESS_FACTORY);
        v20.add(TypeAdapters.BIT_SET_FACTORY);
        v20.add(DateTypeAdapter2.dateFormat);
        v20.add(TypeAdapters.CALENDAR_FACTORY);
        if (SqlDateTypeAdapterFactory.sqlDateFirst) {
            v20.add(SqlDateTypeAdapterFactory.timestampAdapter);
            v20.add(SqlDateTypeAdapterFactory.dateAdapter);
            v20.add(SqlDateTypeAdapterFactory.utilDateAdapter);
        }
        v20.add(DelegatingTypeAdapter.factory);
        v20.add(TypeAdapters.CLASS_FACTORY);
        v20.add(new CollectionTypeAdapterFactory(this.constructorConstructor));
        v20.add(new AnnotatedTypeAdapterFactory(this.constructorConstructor, param5));
        this.boundFields = new JsonAdapterFactory(this.constructorConstructor);
        v20.add(this.boundFields);
        v20.add(TypeAdapters.NEW_FACTORY);
        v20.add(new ReflectiveTypeAdapterFactory(this.constructorConstructor, param2, param1, this.boundFields));
        this.factories = Collections.unmodifiableList(v20);
    }

    private final TypeAdapter<Number> getAdapterForSerializeNulls(boolean param1) {
        if (param1) {
            return TypeAdapters.DOUBLE_ADAPTER;
        }
        return new TypeAdapter<Number>(){

            @Override
            public Double read(JsonReader param1) throws IOException {
                if (param1.peek() == JsonToken.NULL) {
                    param1.nextNull();
                    return null;
                }
                return param1.nextDouble();
            }

            @Override
            public void write(JsonWriter2 param1, Number param2) throws IOException {
                if (param2 == null) {
                    param1.nullValue();
                    return;
                }
                double v3 = param2.doubleValue();
                Gson.checkValidFloatingPoint(v3);
                param1.valueNumber(param2);
            }
        };
    }

    private final TypeAdapter<Number> getAdapterForDeserializeNulls(boolean param1) {
        if (param1) {
            return TypeAdapters.FLOAT_ADAPTER;
        }
        return new TypeAdapter<Number>(){

            @Override
            public Float read(JsonReader param1) throws IOException {
                if (param1.peek() == JsonToken.NULL) {
                    param1.nextNull();
                    return null;
                }
                return Float.valueOf((float)param1.nextDouble());
            }

            @Override
            public void write(JsonWriter2 param1, Number param2) throws IOException {
                if (param2 == null) {
                    param1.nullValue();
                    return;
                }
                float v3 = param2.floatValue();
                Gson.checkValidFloatingPoint(v3);
                param1.valueNumber(param2);
            }
        };
    }

    public static void checkValidFloatingPoint(double param0) {
        if (Double.isNaN(param0) || Double.isInfinite(param0)) {
            throw new IllegalArgumentException(param0 + " is not a valid double value as per JSON specification. To override this behavior, use GsonBuilder.serializeSpecialFloatingPointValues() method.");
        }
    }

    private static TypeAdapter<Number> getAdapterForTypeToken(NumberPolicy param0) {
        if (param0 == NumberPolicy.DEFAULT) {
            return TypeAdapters.LONG_ADAPTER;
        }
        return new TypeAdapter<Number>(){

            @Override
            public Number read(JsonReader param1) throws IOException {
                if (param1.peek() == JsonToken.NULL) {
                    param1.nextNull();
                    return null;
                }
                return param1.nextLong();
            }

            @Override
            public void write(JsonWriter2 param1, Number param2) throws IOException {
                if (param2 == null) {
                    param1.nullValue();
                    return;
                }
                param1.valueString(param2.toString());
            }
        };
    }

    private static TypeAdapter<AtomicLong> checkAdapter(final TypeAdapter<Number> param0) {
        return new TypeAdapter<AtomicLong>(){

            @Override
            public void write(JsonWriter2 param1, AtomicLong param2) throws IOException {
                param0.write(param1, param2.get());
            }

            @Override
            public AtomicLong read(JsonReader param1) throws IOException {
                Number v2 = (Number)param0.read(param1);
                return new AtomicLong(v2.longValue());
            }
        };
    }

    private static TypeAdapter<AtomicLongArray> wrapAdapter(final TypeAdapter<Number> param0) {
        return new TypeAdapter<AtomicLongArray>(){

            @Override
            public void write(JsonWriter2 param1, AtomicLongArray param2) throws IOException {
                param1.beginArray();
                int v4 = param2.length();
                for (int v3 = 0; v3 < v4; ++v3) {
                    param0.write(param1, param2.get(v3));
                }
                param1.endArray();
            }

            @Override
            public AtomicLongArray read(JsonReader param1) throws IOException {
                ArrayList<Long> v2 = new ArrayList<Long>();
                param1.beginArray();
                while (param1.hasNext()) {
                    long v3 = ((Number)param0.read(param1)).longValue();
                    v2.add(v3);
                }
                param1.endArray();
                int v5 = v2.size();
                AtomicLongArray v6 = new AtomicLongArray(v5);
                int v7 = 0;
                while (v7 < v5) {
                    v6.set(v7, (Long)v2.get(v7));
                    ++v7;
                }
                return v6;
            }
        };
    }

    public <T> TypeAdapter<T> getAdapterForExcluder(TypeToken3<T> param1) {
        Throwable v102 = null;
        boolean v4;
        Map<TypeToken3<?>, ObjectTypeAdapter<?>> v3;
        block6: {
            TypeAdapter<T> v9;
            ObjectTypeAdapter<?> v5;
            TypeAdapter<?> v2 = this.instanceCreators.get(param1 == null ? excluder : param1);
            if (v2 != null) {
                return (TypeAdapter<T>)(TypeAdapter)v2;
            }
            v3 = this.typeTokenCache.get();
            v4 = false;
            if (v3 == null) {
                v3 = new HashMap();
                this.typeTokenCache.set(v3);
                v4 = true;
            }
            if ((v5 = v3.get(param1)) != null) {
                return (TypeAdapter<T>)(TypeAdapter)v5;
            }
            try {
                TypeAdapterFactory2 v8;
                ObjectTypeAdapter<T> v6 = new ObjectTypeAdapter<T>();
                v3.put(param1, v6);
                Iterator<TypeAdapterFactory2> v7 = this.factories.iterator();
                do {
                    if (!v7.hasNext()) throw new IllegalArgumentException("GSON (2.8.9) cannot handle " + param1);
                } while ((v9 = (v8 = v7.next()).create(this, param1)) == null);
                v6.setDelegate(v9);
                this.instanceCreators.put(param1, v9);
            }
            catch (Throwable v202) {
                v102 = v202;
                break block6;
            }
            v3.remove(param1);
            if (!v4) return v9;
            this.typeTokenCache.remove();
            return v9;
        }
        v3.remove(param1);
        if (!v4) throw (RuntimeException)v102;
        this.typeTokenCache.remove();
        throw (RuntimeException)v102;
    }

    public <T> TypeAdapter<T> getDelegateAdapter(TypeAdapterFactory2 param1, TypeToken3<T> param2) {
        if (!this.factories.contains(param1)) {
            param1 = this.boundFields;
        }
        boolean v3 = false;
        for (TypeAdapterFactory2 v5 : this.factories) {
            if (v3) {
                TypeAdapter<T> v6 = v5.create(this, param2);
                if (v6 != null) {
                    return v6;
                }
                continue;
            }
            if (v5 == param1) {
                v3 = true;
            }
        }
        throw new IllegalArgumentException("GSON cannot serialize " + param2);
    }

    public <T> TypeAdapter<T> getAdapterForClass(Class<T> param1) {
        return this.getAdapterForExcluder(TypeToken3.createo(param1));
    }

    public String toJson(Object param1) {
        if (param1 == null) {
            return this.toJsonTreeAsString(UnitValue.INSTANCE);
        }
        return this.toJsonWithType(param1, param1.getClass());
    }

    public String toJsonWithType(Object param1, Type param2) {
        StringWriter v3 = new StringWriter();
        this.toJsonWithTypeToAppendable(param1, param2, v3);
        return v3.toString();
    }

    public void toJsonToAppendable(Object param1, Appendable param2) throws HttpGeneratorStub {
        if (param1 != null) {
            this.toJsonWithTypeToAppendable(param1, param1.getClass(), param2);
            return;
        }
        this.toJsonTreeToAppendable(UnitValue.INSTANCE, param2);
    }

    public void toJsonWithTypeToAppendable(Object param1, Type param2, Appendable param3) throws HttpGeneratorStub {
        try {
            JsonWriter2 v4 = this.newJsonWriter(JsonSerializationSupport.createWriter(param3));
            this.toJsonToWriter(param1, param2, v4);
            return;
        }
        catch (IOException v4) {
            throw new HttpGeneratorStub(v4);
        }
    }

    public void toJsonToWriter(Object param1, Type param2, JsonWriter2 param3) throws HttpGeneratorStub {
        Throwable v102 = null;
        boolean v7;
        boolean v6;
        boolean v5;
        block5: {
            TypeAdapter<?> v4 = this.getAdapterForExcluder(TypeToken3.createo2(param2));
            v5 = param3.isLenient();
            param3.setLenient(true);
            v6 = param3.isHtmlSafe();
            param3.setHtmlSafe(this.prettyPrinting);
            v7 = param3.getSerializeNulls();
            param3.setSerializeNulls(this.serializeNulls);
            try {
                ((TypeAdapter<Object>)(TypeAdapter)v4).write(param3, param1);
            }
            catch (IOException v8) {
                try {
                    throw new HttpGeneratorStub(v8);
                }
                catch (Throwable v202) {
                    v102 = v202;
                    break block5;
                }
            }
            catch (AssertionError v8) {
                AssertionError v9 = new AssertionError((Object)("AssertionError (GSON 2.8.9): " + ((Throwable)((Object)v8)).getMessage()));
                ((Throwable)((Object)v9)).initCause((Throwable)((Object)v8));
                throw v9;
            }
            param3.setLenient(v5);
            param3.setHtmlSafe(v6);
            param3.setSerializeNulls(v7);
            return;
        }
        param3.setLenient(v5);
        param3.setHtmlSafe(v6);
        param3.setSerializeNulls(v7);
        throw (RuntimeException)v102;
    }

    public String toJsonTreeAsString(JsonElement param1) {
        StringWriter v2 = new StringWriter();
        this.toJsonTreeToAppendable(param1, v2);
        return v2.toString();
    }

    public void toJsonTreeToAppendable(JsonElement param1, Appendable param2) throws HttpGeneratorStub {
        try {
            JsonWriter2 v3 = this.newJsonWriter(JsonSerializationSupport.createWriter(param2));
            this.toJsonTreeToWriter(param1, v3);
        }
        catch (IOException v3) {
            throw new HttpGeneratorStub(v3);
        }
    }

    public JsonWriter2 newJsonWriter(Writer param1) throws IOException {
        if (this.generateNonExecutableJson) {
            param1.write(")]}'\n");
        }
        JsonWriter2 v2 = new JsonWriter2(param1);
        if (this.lenient) {
            v2.setIndent("  ");
        }
        v2.setSerializeNulls(this.serializeNulls);
        return v2;
    }

    public JsonReader newJsonReader(Reader param1) {
        JsonReader v2 = new JsonReader(param1);
        v2.setLenient(this.escapeHtmlChars);
        return v2;
    }

    public void toJsonTreeToWriter(JsonElement param1, JsonWriter2 param2) throws HttpGeneratorStub {
        boolean v3 = param2.isLenient();
        param2.setLenient(true);
        boolean v4 = param2.isHtmlSafe();
        param2.setHtmlSafe(this.prettyPrinting);
        boolean v5 = param2.getSerializeNulls();
        param2.setSerializeNulls(this.serializeNulls);
        try {
            JsonSerializationSupport.writeObject(param1, param2);
        }
        catch (IOException v6) {
            throw new HttpGeneratorStub(v6);
        }
        catch (AssertionError v6) {
            AssertionError v7 = new AssertionError((Object)("AssertionError (GSON 2.8.9): " + ((Throwable)((Object)v6)).getMessage()));
            ((Throwable)((Object)v7)).initCause((Throwable)((Object)v6));
            throw v7;
        }
        finally {
            param2.setLenient(v3);
            param2.setHtmlSafe(v4);
            param2.setSerializeNulls(v5);
        }
    }

    public <T> T fromJson(String param1, Class<T> param2) throws HttpParserStub {
        T v3 = this.fromJsonWithType(param1, param2);
        return Primitives.wrap(param2).cast(v3);
    }

    public <T> T fromJsonWithType(String param1, Type param2) throws HttpParserStub {
        if (param1 == null) {
            return null;
        }
        StringReader v3 = new StringReader(param1);
        T v4 = this.fromJsonFromReader(v3, param2);
        return v4;
    }

    public <T> T fromJsonFromReader(Reader param1, Type param2) throws HttpGeneratorStub, HttpParserStub {
        JsonReader v3 = this.newJsonReader(param1);
        T v4 = this.fromJsonFromReaderInternal(v3, param2);
        Gson.assertFullConsumption(v4, v3);
        return v4;
    }

    private static void assertFullConsumption(Object param0, JsonReader param1) {
        try {
            if (param0 == null) return;
            if (param1.peek() == JsonToken.END_DOCUMENT) return;
            throw new HttpGeneratorStub("JSON document was not fully consumed.");
        }
        catch (FileProcessingException v2) {
            throw new HttpParserStub(v2);
        }
        catch (IOException v2) {
            throw new HttpGeneratorStub(v2);
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public <T> T fromJsonFromReaderInternal(JsonReader param1, Type param2) throws HttpGeneratorStub, HttpParserStub {
        boolean v3 = true;
        boolean v4 = param1.isLenient();
        param1.setLenient(true);
        try {
            param1.peek();
            v3 = false;
            TypeToken3<?> v5 = TypeToken3.createo2(param2);
            TypeAdapter<?> v6 = this.getAdapterForExcluder(v5);
            var v7 = v6.read(param1);
            return (T)v7;
        }
        catch (EOFException v5) {
            if (v3) {
                return null;
            }
            throw new HttpParserStub(v5);
        }
        catch (IllegalStateException v5) {
            throw new HttpParserStub(v5);
        }
        catch (IOException v5) {
            throw new HttpParserStub(v5);
        }
        catch (AssertionError v5) {
            AssertionError v8 = new AssertionError((Object)("AssertionError (GSON 2.8.9): " + ((Throwable)((Object)v5)).getMessage()));
            ((Throwable)((Object)v8)).initCause((Throwable)((Object)v5));
            throw v8;
        }
        finally {
            param1.setLenient(v4);
        }
    }

    public <T> T fromJsonTree(JsonElement param1, Class<T> param2) throws HttpParserStub {
        T v3 = this.fromJsonTreeWithType(param1, param2);
        return Primitives.wrap(param2).cast(v3);
    }

    public <T> T fromJsonTreeWithType(JsonElement param1, Type param2) throws HttpParserStub {
        if (param1 == null) {
            return null;
        }
        return this.fromJsonFromReaderInternal(new JsonTreeReader(param1), param2);
    }

    public String toString() {
        return "{serializeNulls:" + this.serializeNulls + ",factories:" + this.factories + ",instanceCreators:" + this.constructorConstructor + "}";
    }

    public static class ObjectTypeAdapter<T>
    extends TypeAdapter<T> {
        private TypeAdapter<T> delegate;

        public void setDelegate(TypeAdapter<T> param1) {
            if (this.delegate != null) {
                throw new AssertionError();
            }
            this.delegate = param1;
        }

        @Override
        public T read(JsonReader param1) throws IOException {
            if (this.delegate == null) {
                throw new IllegalStateException();
            }
            return this.delegate.read(param1);
        }

        @Override
        public void write(JsonWriter2 param1, T param2) throws IOException {
            if (this.delegate == null) {
                throw new IllegalStateException();
            }
            this.delegate.write(param1, param2);
        }
    }
}

