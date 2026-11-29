package com.preemptive.dasho;

import com.preemptive.dasho.DateTypeAdapter;
import com.preemptive.dasho.SqlDateTypeAdapter;
import com.preemptive.dasho.SqlTimeTypeAdapter;
import com.preemptive.dasho.TimestampTypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import java.sql.Timestamp;
import java.util.Date;

public final class SqlDateTypeAdapterFactory {
    public static final boolean sqlDateFirst;
    public static final DateTypeAdapter.DateAdapterFactory<? extends Date> sqlDateFactory;
    public static final DateTypeAdapter.DateAdapterFactory<? extends Date> sqlTimestampFactory;
    public static final TypeAdapterFactory2 dateAdapter;
    public static final TypeAdapterFactory2 timestampAdapter;
    public static final TypeAdapterFactory2 utilDateAdapter;

    static {
        boolean v0;
        try {
            Class.forName("java.sql.Date");
            v0 = true;
        }
        catch (ClassNotFoundException classNotFoundException) {
            v0 = false;
        }
        if (sqlDateFirst = v0) {
            sqlDateFactory = new DateTypeAdapter.DateAdapterFactory<java.sql.Date>(java.sql.Date.class){

                public java.sql.Date normalize(Date param1) {
                    return new java.sql.Date(param1.getTime());
                }
            };
            sqlTimestampFactory = new DateTypeAdapter.DateAdapterFactory<Timestamp>(Timestamp.class){

                public Timestamp normalize(Date param1) {
                    return new Timestamp(param1.getTime());
                }
            };
            dateAdapter = SqlDateTypeAdapter.DATE_FORMATS;
            timestampAdapter = SqlTimeTypeAdapter.DATE_FORMATS;
            utilDateAdapter = TimestampTypeAdapter.FACTORY;
        }
        else {
            sqlDateFactory = null;
            sqlTimestampFactory = null;
            dateAdapter = null;
            timestampAdapter = null;
            utilDateAdapter = null;
        }
    }
}

