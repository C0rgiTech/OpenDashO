package com.preemptive.dasho.support.json;

import com.preemptive.dasho.support.collections.InnerValue;
import java.lang.reflect.Type;

public interface JsonSerializer<T> {
    public JsonElement serialize(T var1, Type var2, InnerValue var3);
}
