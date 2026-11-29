package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.exception.DashOException;

public interface ClassRefVisitor {
    public void collectEntryClass(ClassName var1, boolean var2) throws DashOException;
}

