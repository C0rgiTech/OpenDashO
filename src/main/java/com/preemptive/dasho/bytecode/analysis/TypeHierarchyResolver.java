package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassResourceResolver;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.exception.DashOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class TypeHierarchyResolver
implements TypeHierarchyProvider {
    private final ClassResourceResolver typeLookup;

    public TypeHierarchyResolver(ClassResourceResolver param1) {
        this.typeLookup = param1;
    }

    @Override
    @NonNull
    public TypeHierarchyProvider.TypeHierarchy resolveHierarchy(ClassName param1) throws DashOException {
        ParsedClass v2 = this.typeLookup.resolveClass(param1);
        return new ResolvedHierarchy(v2.getSuperClass(), v2.getInterfaces());
    }

    private static class ResolvedHierarchy
    implements TypeHierarchyProvider.TypeHierarchy {
        private final ClassName primaryType;
        private final Set<ClassName> superTypes;

        public ResolvedHierarchy(ClassName param1, Collection<ClassName> param2) {
            this.primaryType = param1;
            this.superTypes = new HashSet<ClassName>(param2);
        }

        @Override
        @NonNull
        public Set<ClassName> getSuperTypes() {
            return this.superTypes;
        }

        @Override
        public ClassName getPrimaryType() {
            return this.primaryType;
        }
    }
}
