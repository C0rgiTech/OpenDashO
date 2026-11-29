package com.preemptive.dasho.support.http;

@Deprecated
public interface PropertyStore {
    public Object getParameter(String var1);

    public PropertyStore setParameter(String var1, Object var2);

    public PropertyStore copy();

    public long getLong(String var1, long var2);

    public int getInt(String var1, int var2);

    public boolean getBoolean(String var1, boolean var2);
}
