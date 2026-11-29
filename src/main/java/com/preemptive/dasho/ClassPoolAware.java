package com.preemptive.dasho;

import com.preemptive.dasho.ClassRepository;
import com.preemptive.exception.DashOException;

public interface ClassPoolAware {
    public void collectClasses(ClassRepository var1) throws DashOException;
}

