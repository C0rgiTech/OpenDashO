package com.preemptive.dasho.bytecode.model;

import com.preemptive.exception.DashOException;

public interface ClassResourceResolver {
    public ParsedClass resolveClass(ClassName var1) throws DashOException;
}
