package com.preemptive.dasho;

import com.preemptive.dasho.InnerValue;
import com.preemptive.dasho.JsonElement;
import java.lang.reflect.Type;

public interface JsonSerializer<T> {
    public JsonElement serialize(T var1, Type var2, InnerValue var3);
}

