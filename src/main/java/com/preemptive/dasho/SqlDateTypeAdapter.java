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
import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public final class SqlDateTypeAdapter
extends TypeAdapter<Date> {
    public static final TypeAdapterFactory2 DATE_FORMATS = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            if (param2.getRawType() != Date.class) return null;
            SqlDateTypeAdapter sqlDateTypeAdapter = new SqlDateTypeAdapter();
            return (TypeAdapter<T>)(TypeAdapter<?>)sqlDateTypeAdapter;
        }
    };
    private final DateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy");

    private SqlDateTypeAdapter() {
    }

    public synchronized Date readDate(JsonReader param1) throws IOException {
        if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
        }
        try {
            long v2 = this.dateFormat.parse(param1.nextString()).getTime();
            return new Date(v2);
        }
        catch (ParseException v4) {
            throw new HttpParserStub(v4);
        }
    }

    @Override
   public Date read(JsonReader param1) throws IOException {
      return this.readDate(param1);
   }

   @Override
   public void write(JsonWriter2 param1, Date param2) throws IOException {
      this.writeDate(param1, param2);
   }
   public synchronized void writeDate(JsonWriter2 param1, Date param2) throws IOException {
        param1.valueString(param2 == null ? null : this.dateFormat.format(param2));
    }

}

