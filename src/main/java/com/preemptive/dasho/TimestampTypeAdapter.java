package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.Date;

public class TimestampTypeAdapter
extends TypeAdapter<Timestamp> {
    public static final TypeAdapterFactory2 FACTORY = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            if (param2.getRawType() == Timestamp.class) {
                TypeAdapter<Date> v3 = param1.getAdapterForClass(Date.class);
                return (TypeAdapter<T>)(TypeAdapter<?>)new TimestampTypeAdapter(v3);
            }
            return null;
        }
    };
    private final TypeAdapter<Date> dateAdapter;

    private TimestampTypeAdapter(TypeAdapter<Date> param1) {
        this.dateAdapter = param1;
    }

    @Override
    public Timestamp read(JsonReader param1) throws IOException {
        Date v2 = this.dateAdapter.read(param1);
        if (v2 == null) return null;
        Timestamp timestamp = new Timestamp(v2.getTime());
        return timestamp;
    }

    @Override
    public void write(JsonWriter2 param1, Timestamp param2) throws IOException {
        this.dateAdapter.write(param1, param2);
    }

}

