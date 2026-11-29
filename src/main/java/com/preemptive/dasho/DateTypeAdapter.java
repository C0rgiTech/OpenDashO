package com.preemptive.dasho;

import com.preemptive.dasho.DateFormatFactory;
import com.preemptive.dasho.JavaVersion2;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.Preconditions6;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeAdapters;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class DateTypeAdapter<T extends Date>
extends TypeAdapter<T> {
    private final DateAdapterFactory<T> factory;
    private final List<DateFormat> dateFormats = new ArrayList<DateFormat>();

    private DateTypeAdapter(DateAdapterFactory<T> param1, String param2) {
        this.factory = Preconditions6.checkNotNull(param1);
        this.dateFormats.add(new SimpleDateFormat(param2, Locale.US));
        if (!Locale.getDefault().equals(Locale.US)) {
            this.dateFormats.add(new SimpleDateFormat(param2));
        }
    }

    private DateTypeAdapter(DateAdapterFactory<T> param1, int param2, int param3) {
        this.factory = Preconditions6.checkNotNull(param1);
        this.dateFormats.add(DateFormat.getDateTimeInstance(param2, param3, Locale.US));
        if (!Locale.getDefault().equals(Locale.US)) {
            this.dateFormats.add(DateFormat.getDateTimeInstance(param2, param3));
        }
        if (JavaVersion2.isSupported()) {
            this.dateFormats.add(DateFormatFactory.createDateTimeFormat(param2, param3));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void write(JsonWriter2 param1, Date param2) throws IOException {
        if (param2 == null) {
            param1.nullValue();
            return;
        }
        List<DateFormat> v3 = this.dateFormats;
        synchronized (v3) {
            String v4 = this.dateFormats.get(0).format(param2);
            param1.valueString(v4);
            return;
        }
    }

    @Override
    public T read(JsonReader param1) throws IOException {
        if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
        }
        Date v2 = this.parse(param1.nextString());
        return this.factory.normalize(v2);
    }

    /*
     * Exception decompiling
     */
    private final Date parse(String param1) {
        // 依字节码 com/preemptive/dasho/m0.t(Ljava/lang/String;)Ljava/util/Date; 重建：
        // 逐个 DateFormat.parse，全失败后用 Iso8601Utils.parseIso8601(pp(0))，仍失败抛 HttpParserStub(date, cause)
        for (DateFormat v3 : this.dateFormats) {
            try {
                return v3.parse(param1);
            }
            catch (java.text.ParseException parseException) {
                // 换下一个格式
            }
        }
        try {
            return Iso8601Utils.parseIso8601(param1, new java.text.ParsePosition(0));
        }
        catch (java.text.ParseException v2) {
            throw new HttpParserStub(param1, v2);
        }
    }

    public String toString() {
        DateFormat v1 = this.dateFormats.get(0);
        if (v1 instanceof SimpleDateFormat) {
            return "DefaultDateTypeAdapter(" + ((SimpleDateFormat)v1).toPattern() + ')';
        }
        return "DefaultDateTypeAdapter(" + v1.getClass().getSimpleName() + ')';
    }

    public static abstract class DateAdapterFactory<T extends Date> {
        public static final DateAdapterFactory<Date> INSTANCE = new DateAdapterFactory<Date>(Date.class){

            @Override
            public Date normalize(Date param1) {
                return param1;
            }
        };
        private final Class<T> dateType;

        public DateAdapterFactory(Class<T> param1) {
            this.dateType = param1;
        }

        public abstract T normalize(Date var1);

        private final TypeAdapterFactory2 create(DateTypeAdapter<T> param1) {
            return TypeAdapters.newClassFactory(this.dateType, param1);
        }

        public final TypeAdapterFactory2 createForPattern(String param1) {
            return this.create(new DateTypeAdapter(this, param1));
        }

        public final TypeAdapterFactory2 createForStyle(int param1, int param2) {
            return this.create(new DateTypeAdapter(this, param1, param2));
        }
    }
}

