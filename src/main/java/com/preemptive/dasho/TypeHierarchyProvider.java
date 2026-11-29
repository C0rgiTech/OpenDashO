package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.NonNull;
import com.preemptive.exception.DashOException;
import java.util.Set;

public interface TypeHierarchyProvider {
    @NonNull
    public TypeHierarchy resolveHierarchy(ClassName var1) throws DashOException;

    public static interface TypeHierarchy {
        @NonNull
        public Set<ClassName> getSuperTypes();

        public ClassName getPrimaryType();
    }
}

