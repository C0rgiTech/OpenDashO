package com.preemptive.dasho.engine.rename;

import com.preemptive.exception.DashOException;

public interface NameMapper {
    public String expandName(String var1) throws DashOException;
}
