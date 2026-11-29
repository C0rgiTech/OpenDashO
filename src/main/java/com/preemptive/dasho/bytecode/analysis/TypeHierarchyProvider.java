package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.annotations.NonNull;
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
