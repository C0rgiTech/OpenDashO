package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ParsedClass;
import com.preemptive.exception.DashOException;

public interface ClassResourceResolver {
    public ParsedClass resolveClass(ClassName var1) throws DashOException;
}

