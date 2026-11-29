package com.preemptive.dasho;

import com.preemptive.dasho.DashORuntimeException2;
import com.preemptive.dasho.InnerKey;
import com.preemptive.dasho.JsonElement;
import java.lang.reflect.Type;

public interface JsonDeserializer<T> {
    public T deserialize(JsonElement var1, Type var2, InnerKey var3) throws DashORuntimeException2;
}

