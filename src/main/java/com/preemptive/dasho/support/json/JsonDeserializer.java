package com.preemptive.dasho.support.json;

import com.preemptive.dasho.support.logging.DashORuntimeException2;
import com.preemptive.dasho.android.dex.InnerKey;
import java.lang.reflect.Type;

public interface JsonDeserializer<T> {
    public T deserialize(JsonElement var1, Type var2, InnerKey var3) throws DashORuntimeException2;
}
