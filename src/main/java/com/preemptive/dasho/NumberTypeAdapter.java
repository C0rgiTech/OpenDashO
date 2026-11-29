package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.NumberTypeAdapter2;
import com.preemptive.dasho.ToNumberPolicy;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;

public final class NumberTypeAdapter
extends TypeAdapter<Number> {
    private static final TypeAdapterFactory2 DEFAULT = NumberTypeAdapter.createFactory(ToNumberPolicy.LAZILY_PARSED_NUMBER);
    private final NumberTypeAdapter2 deserializer;

    private NumberTypeAdapter(NumberTypeAdapter2 param1) {
        this.deserializer = param1;
    }

    private static TypeAdapterFactory2 createFactory(NumberTypeAdapter2 param0) {
        NumberTypeAdapter v1 = new NumberTypeAdapter(param0);
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
                return param2.getRawType() == Number.class ? (TypeAdapter<T>)(TypeAdapter)v1 : null;
            }
        };
    }

    public static TypeAdapterFactory2 getFactory(NumberTypeAdapter2 param0) {
        if (param0 == ToNumberPolicy.LAZILY_PARSED_NUMBER) {
            return DEFAULT;
        }
        return NumberTypeAdapter.createFactory(param0);
    }

    @Override
   public Number read(JsonReader param1) throws IOException {
      var v2 = param1.peek();
      switch (v2) {
         case NULL:
            param1.nextNull();
            return null;
         case NUMBER:
         case STRING:
            return this.deserializer.readNumber(param1);
         default:
            throw new HttpParserStub("Expecting number, got: " + v2);
      }
   }

    @Override
    public void write(JsonWriter2 param1, Number param2) throws IOException {
        param1.valueNumber(param2);
    }
}

