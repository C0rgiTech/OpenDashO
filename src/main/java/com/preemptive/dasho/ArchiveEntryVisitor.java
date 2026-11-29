package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileSource;
import com.preemptive.exception.DashOException;

public interface ArchiveEntryVisitor {
    public void visitEntry(ClassFileSource var1) throws DashOException;
}

