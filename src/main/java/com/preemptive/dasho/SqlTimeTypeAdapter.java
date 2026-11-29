package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.sql.Time;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class SqlTimeTypeAdapter
extends TypeAdapter<Time> {
    public static final TypeAdapterFactory2 DATE_FORMATS = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            if (param2.getRawType() != Time.class) return null;
            SqlTimeTypeAdapter sqlTimeTypeAdapter = new SqlTimeTypeAdapter();
            return (TypeAdapter<T>)(TypeAdapter)sqlTimeTypeAdapter;
        }
    };
    private final DateFormat dateFormat = new SimpleDateFormat("hh:mm:ss a");

    @Override
    public Time read(JsonReader param1) throws IOException {
        return this.readTime(param1);
    }

    @Override
    public void write(JsonWriter2 param1, Time param2) throws IOException {
        this.writeTime(param1, param2);
    }

    private SqlTimeTypeAdapter() {
    }

    public synchronized Time readTime(JsonReader param1) throws IOException {
        if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
        }
        try {
            Date v2 = this.dateFormat.parse(param1.nextString());
            return new Time(v2.getTime());
        }
        catch (ParseException v2) {
            throw new HttpParserStub(v2);
        }
    }

    public synchronized void writeTime(JsonWriter2 param1, Time param2) throws IOException {
        param1.valueString(param2 == null ? null : this.dateFormat.format(param2));
    }

}

