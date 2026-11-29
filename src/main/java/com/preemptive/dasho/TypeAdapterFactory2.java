package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeToken3;

public interface TypeAdapterFactory2 {
    public <T> TypeAdapter<T> create(Gson var1, TypeToken3<T> var2);
}

