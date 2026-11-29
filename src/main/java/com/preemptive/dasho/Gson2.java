package com.preemptive.dasho;

import com.preemptive.dasho.DateTypeAdapter;
import com.preemptive.dasho.FieldNamingStrategy;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.InstanceCreator;
import com.preemptive.dasho.JsonDeserializer;
import com.preemptive.dasho.JsonSerializer;
import com.preemptive.dasho.NameTransformMode;
import com.preemptive.dasho.NumberPolicy;
import com.preemptive.dasho.NumberTypeAdapter2;
import com.preemptive.dasho.ObjectSerializer;
import com.preemptive.dasho.Preconditions6;
import com.preemptive.dasho.ReflectiveTypeFactory;
import com.preemptive.dasho.SqlDateTypeAdapterFactory;
import com.preemptive.dasho.ToNumberPolicy;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapters;
import com.preemptive.dasho.TypeToken3;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Gson2 {
    private ReflectiveTypeFactory constructorConstructor = ReflectiveTypeFactory.sharedContext;
    private NumberPolicy fieldNamingStrategy = NumberPolicy.DEFAULT;
    private FieldNamingStrategy excluder = NameTransformMode.NONE;
    private final Map<Type, InstanceCreator<?>> typeTokenCache = new HashMap();
    private final List<TypeAdapterFactory2> factories = new ArrayList<TypeAdapterFactory2>();
    private final List<TypeAdapterFactory2> hierarchyFactories = new ArrayList<TypeAdapterFactory2>();
    private boolean serializeNulls = false;
    private String datePattern;
    private int dateStyle = 2;
    private int timeStyle = 2;
    private boolean complexMapKeySerialization = false;
    private boolean generateNonExecutableJson = false;
    private boolean prettyPrinting = true;
    private boolean escapeHtmlChars = false;
    private boolean lenient = false;
    private boolean serializeSpecialFloatingPointValues = false;
    private NumberTypeAdapter2 longSerializationPolicy = ToNumberPolicy.DOUBLE;
    private NumberTypeAdapter2 objectToNumberStrategy = ToNumberPolicy.LAZILY_PARSED_NUMBER;

    public Gson2 newBuilder() {
        this.escapeHtmlChars = true;
        return this;
    }

    public Gson2 copyBuilder() {
        this.serializeSpecialFloatingPointValues = true;
        return this;
    }

    public Gson2 toJsonTree(Type param1, Object param2) {
        Preconditions6.checkArgument(param2 instanceof JsonSerializer || param2 instanceof JsonDeserializer || param2 instanceof InstanceCreator || param2 instanceof TypeAdapter);
        if (param2 instanceof InstanceCreator) {
            this.typeTokenCache.put(param1, (InstanceCreator)param2);
        }
        if (param2 instanceof JsonSerializer || param2 instanceof JsonDeserializer) {
            TypeToken3<?> v3 = TypeToken3.createo2(param1);
            this.factories.add(ObjectSerializer.resolveSerializer(v3, param2));
        }
        if (param2 instanceof TypeAdapter) {
            this.factories.add(TypeAdapters.newTypeTokenFactory(TypeToken3.createo2(param1), (TypeAdapter)param2));
        }
        return this;
    }

    public Gson newJsonWriter() {
        ArrayList<TypeAdapterFactory2> v1 = new ArrayList<TypeAdapterFactory2>(this.factories.size() + this.hierarchyFactories.size() + 3);
        v1.addAll(this.factories);
        Collections.reverse(v1);
        ArrayList<TypeAdapterFactory2> v2 = new ArrayList<TypeAdapterFactory2>(this.hierarchyFactories);
        Collections.reverse(v2);
        v1.addAll(v2);
        this.assertFullConsumption(this.datePattern, this.dateStyle, this.timeStyle, v1);
        return new Gson(this.constructorConstructor, this.excluder, this.typeTokenCache, this.serializeNulls, this.complexMapKeySerialization, this.lenient, this.prettyPrinting, this.escapeHtmlChars, this.serializeSpecialFloatingPointValues, this.generateNonExecutableJson, this.fieldNamingStrategy, this.datePattern, this.dateStyle, this.timeStyle, this.factories, this.hierarchyFactories, v1, this.longSerializationPolicy, this.objectToNumberStrategy);
    }

    private final void assertFullConsumption(String param1, int param2, int param3, List<TypeAdapterFactory2> param4) {
        TypeAdapterFactory2 v8;
        boolean v5 = SqlDateTypeAdapterFactory.sqlDateFirst;
        TypeAdapterFactory2 v6 = null;
        TypeAdapterFactory2 v7 = null;
        if (param1 != null && !param1.trim().isEmpty()) {
            v8 = DateTypeAdapter.DateAdapterFactory.INSTANCE.createForPattern(param1);
            if (v5) {
                v6 = SqlDateTypeAdapterFactory.sqlTimestampFactory.createForPattern(param1);
                v7 = SqlDateTypeAdapterFactory.sqlDateFactory.createForPattern(param1);
            }
        } else {
            if (param2 == 2) return;
            if (param3 == 2) return;
            v8 = DateTypeAdapter.DateAdapterFactory.INSTANCE.createForStyle(param2, param3);
            if (v5) {
                v6 = SqlDateTypeAdapterFactory.sqlTimestampFactory.createForStyle(param2, param3);
                v7 = SqlDateTypeAdapterFactory.sqlDateFactory.createForStyle(param2, param3);
            }
        }
        param4.add(v8);
        if (!v5) return;
        param4.add(v6);
        param4.add(v7);
    }
}

