package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.LinkedTreeMap;
import com.preemptive.dasho.NumberTypeAdapter2;
import com.preemptive.dasho.ToNumberPolicy;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.util.ArrayList;

public final class JsonElementTypeAdapter
extends TypeAdapter<Object> {
    private static final TypeAdapterFactory2 elementTypeAdapter = JsonElementTypeAdapter.createDeserializerFactory(ToNumberPolicy.DOUBLE);
    private final Gson serializer;
    private final NumberTypeAdapter2 deserializer;

    private JsonElementTypeAdapter(Gson param1, NumberTypeAdapter2 param2) {
        this.serializer = param1;
        this.deserializer = param2;
    }

    private static TypeAdapterFactory2 createDeserializerFactory(final NumberTypeAdapter2 param0) {
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
                if (param2.getRawType() == Object.class) {
                    return (TypeAdapter<T>)(TypeAdapter<?>)new JsonElementTypeAdapter(param1, param0);
                }
                return null;
            }
        };
    }

    public static TypeAdapterFactory2 createSerializerFactory(NumberTypeAdapter2 param0) {
        if (param0 == ToNumberPolicy.DOUBLE) {
            return elementTypeAdapter;
        }
        return JsonElementTypeAdapter.createDeserializerFactory(param0);
    }

    @Override
   public Object read(JsonReader param1) throws IOException {
      var v2 = param1.peek();
      switch (v2) {
         case BEGIN_ARRAY:
            ArrayList v3 = new ArrayList();
            param1.beginArray();

            while (param1.hasNext()) {
               v3.add(this.read(param1));
            }

            param1.endArray();
            return v3;
         case BEGIN_OBJECT:
            LinkedTreeMap v4 = new LinkedTreeMap();
            param1.beginObject();

            while (param1.hasNext()) {
               v4.put(param1.nextName(), this.read(param1));
            }

            param1.endObject();
            return v4;
         case STRING:
            return param1.nextString();
         case NUMBER:
            return this.deserializer.readNumber(param1);
         case BOOLEAN:
            return param1.nextBoolean();
         case NULL:
            param1.nextNull();
            return null;
         default:
            throw new IllegalStateException();
      }
   }

    @Override
    public void write(JsonWriter2 param1, Object param2) throws IOException {
        if (param2 == null) {
            param1.nullValue();
            return;
        }
        TypeAdapter<Object> v3 = (TypeAdapter<Object>)this.serializer.getAdapterForClass(param2.getClass());
        if (!(v3 instanceof JsonElementTypeAdapter)) {
            v3.write(param1, param2);
            return;
        }
        param1.beginObject();
        param1.endObject();
    }

}

