package com.preemptive.dasho;

import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonTreeWriter;
import com.preemptive.dasho.JsonWriter2;
import java.io.IOException;

public abstract class TypeAdapter<T> {
    public abstract void write(JsonWriter2 var1, T var2) throws IOException;

    public final TypeAdapter<T> nullSafe() {
        return new TypeAdapter<T>(){

            @Override
            public void write(JsonWriter2 param1, T param2) throws IOException {
                if (param2 == null) {
                    param1.nullValue();
                } else {
                    TypeAdapter.this.write(param1, param2);
                }
            }

            @Override
            public T read(JsonReader param1) throws IOException {
                if (param1.peek() == JsonToken.NULL) {
                    param1.nextNull();
                    return null;
                }
                return TypeAdapter.this.read(param1);
            }
        };
    }

    public final JsonElement toTree(T param1) {
        JsonElement jsonElement;
        try {
            JsonTreeWriter v2 = new JsonTreeWriter();
            this.write(v2, param1);
            jsonElement = v2.getValue();
        }
        catch (IOException v2) {
            throw new HttpGeneratorStub(v2);
        }
        return jsonElement;
    }

    public abstract T read(JsonReader var1) throws IOException;
}

