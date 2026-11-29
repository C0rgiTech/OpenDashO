package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.InnerKey;
import com.preemptive.dasho.InnerValue;
import com.preemptive.dasho.JsonDeserializer;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonSerializationSupport;
import com.preemptive.dasho.JsonSerializer;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.Preconditions6;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;

public final class ObjectSerializer<T>
extends TypeAdapter<T> {
    private final JsonSerializer<T> classResolver;
    private final JsonDeserializer<T> fieldList;
    public final Gson typeRegistry;
    private final TypeToken3<T> typeToken;
    private final TypeAdapterFactory2 typePolicy;
    private final FieldAccessor literalValue = new FieldAccessor();
    private TypeAdapter<T> delegateSerializer;

    public ObjectSerializer(JsonSerializer<T> param1, JsonDeserializer<T> param2, Gson param3, TypeToken3<T> param4, TypeAdapterFactory2 param5) {
        this.classResolver = param1;
        this.fieldList = param2;
        this.typeRegistry = param3;
        this.typeToken = param4;
        this.typePolicy = param5;
    }

    @Override
    public T read(JsonReader param1) throws IOException {
        if (this.fieldList == null) {
            return this.getSerializer().read(param1);
        }
        JsonElement v2 = JsonSerializationSupport.readObject(param1);
        if (!v2.isJsonNull()) {
            return this.fieldList.deserialize(v2, this.typeToken.getType(), this.literalValue);
        }
        return null;
    }

    @Override
    public void write(JsonWriter2 param1, T param2) throws IOException {
        if (this.classResolver == null) {
            this.getSerializer().write(param1, param2);
            return;
        }
        if (param2 != null) {
            JsonElement v3 = this.classResolver.serialize(param2, this.typeToken.getType(), this.literalValue);
            JsonSerializationSupport.writeObject(v3, param1);
            return;
        }
        param1.nullValue();
    }

    private final TypeAdapter<T> getSerializer() {
        TypeAdapter<T> v1 = this.delegateSerializer;
        return v1 != null ? v1 : (this.delegateSerializer = this.typeRegistry.getDelegateAdapter(this.typePolicy, this.typeToken));
    }

    public static TypeAdapterFactory2 resolveSerializer(TypeToken3<?> param0, Object param1) {
        boolean v2 = param0.getType() == param0.getRawType();
        return new LazySerializer(param1, param0, v2, null);
    }

    private final class FieldAccessor
    implements InnerValue,
    InnerKey {
        private FieldAccessor() {
        }

    }

    private static final class LazySerializer
    implements TypeAdapterFactory2 {
        private final TypeToken3<?> typeToken;
        private final boolean resolved;
        private final Class<?> rawType;
        private final JsonSerializer<?> classResolver;
        private final JsonDeserializer<?> fieldList;

        public LazySerializer(Object param1, TypeToken3<?> param2, boolean param3, Class<?> param4) {
            this.classResolver = param1 instanceof JsonSerializer ? (JsonSerializer)param1 : null;
            JsonDeserializer jsonDeserializer = this.fieldList = param1 instanceof JsonDeserializer ? (JsonDeserializer)param1 : null;
            Preconditions6.checkArgument(this.classResolver != null || this.fieldList != null);
            this.typeToken = param2;
            this.resolved = param3;
            this.rawType = param4;
        }

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            boolean v3;
            boolean bl;
            if (this.typeToken != null) {
                if (!this.typeToken.equals(param2)) {
                    if (!this.resolved) return null;
                    if (this.typeToken.getType() != param2.getRawType()) return null;
                }
                bl = true;
            } else {
                bl = this.rawType.isAssignableFrom(param2.getRawType());
            }
            if (!(v3 = bl)) {
                return null;
            }
            ObjectSerializer objectSerializer = new ObjectSerializer(this.classResolver, this.fieldList, param1, param2, this);
            return objectSerializer;
        }
    }
}

