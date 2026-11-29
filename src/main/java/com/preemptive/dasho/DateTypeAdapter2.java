package com.preemptive.dasho;

import com.preemptive.dasho.DateFormatFactory;
import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.Iso8601Utils;
import com.preemptive.dasho.JavaVersion2;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class DateTypeAdapter2
extends TypeAdapter<Date> {
    public static final TypeAdapterFactory2 dateFormat = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            if (param2.getRawType() != Date.class) return null;
            DateTypeAdapter2 dateTypeAdapter2 = new DateTypeAdapter2();
            return (TypeAdapter<T>)(TypeAdapter)dateTypeAdapter2;
        }
    };
    private final List<DateFormat> parseFormats = new ArrayList<DateFormat>();

    public DateTypeAdapter2() {
        this.parseFormats.add(DateFormat.getDateTimeInstance(2, 2, Locale.US));
        if (!Locale.getDefault().equals(Locale.US)) {
            this.parseFormats.add(DateFormat.getDateTimeInstance(2, 2));
        }
        if (!JavaVersion2.isSupported()) {
            return;
        }
        this.parseFormats.add(DateFormatFactory.createDateTimeFormat(2, 2));
    }

    @Override
    public Date read(JsonReader param1) throws IOException {
        if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
        }
        return this.parse(param1.nextString());
    }

    private final synchronized Date parse(String param1) {
        Iterator<DateFormat> v42 = this.parseFormats.iterator();
        while (v42.hasNext()) {
            DateFormat v3 = v42.next();
            try {
                return v3.parse(param1);
            }
            catch (ParseException parseException) {
                continue;
            }
        }
        try {
            return Iso8601Utils.parseIso8601(param1, new ParsePosition(0));
        }
        catch (ParseException v42x) {
            throw new HttpParserStub(param1, v42x);
        }
    }

    @Override
    public synchronized void write(JsonWriter2 param1, Date param2) throws IOException {
        if (param2 == null) {
            param1.nullValue();
            return;
        }
        String v3 = this.parseFormats.get(0).format(param2);
        param1.valueString(v3);
    }
}

