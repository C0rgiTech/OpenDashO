package com.preemptive.dasho.support.io;

import com.preemptive.exception.DashOException;

public interface ArchiveEntryVisitor {
    public void visitEntry(ClassFileSource var1) throws DashOException;
}
