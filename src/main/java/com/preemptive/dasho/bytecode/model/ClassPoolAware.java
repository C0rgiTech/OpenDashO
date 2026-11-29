package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.exception.DashOException;

public interface ClassPoolAware {
    public void collectClasses(ClassRepository var1) throws DashOException;
}
