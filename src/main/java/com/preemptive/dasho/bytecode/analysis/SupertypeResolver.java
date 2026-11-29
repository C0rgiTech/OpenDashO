package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class SupertypeResolver {
    private final Map<ClassName, TypeNode> nodeCache = new HashMap<ClassName, TypeNode>();
    private Map<ClassName, UnresolvableClass> unresolvableCache = new HashMap<ClassName, UnresolvableClass>();
    private TypeHierarchyProvider classRepository;

    public SupertypeResolver(TypeHierarchyProvider param1) {
        this.classRepository = param1;
    }

    public void linkSupertypes(@NonNull ClassName param1, ClassName param2, @NonNull Collection<ClassName> param3) {
        TypeNode v4 = this.getNode(param1);
        TypeNode v5 = this.getNode(param2);
        v4.link(v5, param3.stream().map(this::getNode).collect(Collectors.toSet()));
    }

    public SupertypeQuery createQuery(Set<PatternSpec> param1) {
        return new SupertypeQueryImpl(param1);
    }

    private final ResolutionResult resolveNode(TypeNode param1) {
        if (param1.linked) {
            return ResolutionResult.SUCCESS;
        }
        if (this.unresolvableCache.containsKey(param1.type)) {
            return ResolutionResult.failure(this.unresolvableCache.get(param1.type));
        }
        try {
            TypeHierarchyProvider.TypeHierarchy v2 = this.classRepository.resolveHierarchy(param1.type);
            param1.link(this.getNode(v2.getPrimaryType()), v2.getSuperTypes().stream().map(this::getNode).collect(Collectors.toList()));
            return ResolutionResult.SUCCESS;
        }
        catch (DashOException v3) {
            UnresolvableClass v4 = new UnresolvableClass(param1.type, v3);
            this.unresolvableCache.put(param1.type, v4);
            return ResolutionResult.failure(v4);
        }
    }

    private final TypeNode getNode(ClassName param1) {
        if (param1 == null) {
            return null;
        }
        if (this.nodeCache.containsKey(param1)) {
            return this.nodeCache.get(param1);
        }
        TypeNode v2 = new TypeNode(param1);
        this.nodeCache.put(param1, v2);
        return v2;
    }

    private static class ResolutionResult {
        private final boolean resolved;
        private final UnresolvableClass failure;
        public static final ResolutionResult SUCCESS = new ResolutionResult(true, null);

        public static ResolutionResult failure(@NonNull UnresolvableClass param0) {
            return new ResolutionResult(false, param0);
        }

        private ResolutionResult(boolean param1, UnresolvableClass param2) {
            this.resolved = param1;
            this.failure = param2;
        }

        public UnresolvableClass getFailure() {
            return this.failure;
        }

        public boolean isResolved() {
            return this.resolved;
        }
    }

    public static class ResolutionWarning {
        private final UnresolvableClass failure;
        private final boolean interfaceType;
        private final ClassName target;

        public ResolutionWarning(@NonNull UnresolvableClass param1, boolean param2, @NonNull ClassName param3) {
            this.failure = param1;
            this.interfaceType = param2;
            this.target = param3;
        }

        public UnsupportedFormatException toMessage() {
            String v1 = this.interfaceType ? "interface" : "class";
            return new UnsupportedFormatException(String.format("Failed to resolve %s %s when evaluating supertypes of %s. This may impact preview results.", v1, this.failure.type.getDottedName(), this.target.getDottedName()));
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null || this.getClass() != param1.getClass()) {
                return false;
            }
            ResolutionWarning v2 = (ResolutionWarning)param1;
            return this.interfaceType == v2.interfaceType && this.failure.equals(v2.failure) && this.target.equals(v2.target);
        }

        public int hashCode() {
            return Objects.hash(this.failure, this.interfaceType, this.target);
        }
    }

    public static class UnresolvableClass {
        private final ClassName type;
        private final DashOException cause;

        public UnresolvableClass(@NonNull ClassName param1, @NonNull DashOException param2) {
            this.type = param1;
            this.cause = param2;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null || this.getClass() != param1.getClass()) {
                return false;
            }
            UnresolvableClass v2 = (UnresolvableClass)param1;
            return Objects.equals(this.type, v2.type) && Objects.equals(this.cause, v2.cause);
        }

        public int hashCode() {
            return Objects.hash(this.type, this.cause);
        }

        public String toString() {
            return "UnresolvableClass{className=" + this.type + ", exception=" + this.cause + '}';
        }
    }

    private static class ResolvedSupertypes {
        private final Collection<PatternSpec> supertypes;

        public ResolvedSupertypes(Collection<PatternSpec> param1) {
            this.supertypes = param1;
        }
    }

    private class SupertypeQueryImpl
    implements SupertypeQuery {
        private final HashMap<ClassName, ResolvedSupertypes> resolvedCache;
        private final Set<PatternSpec> queryTypes;
        private final Map<UnresolvableClass, ResolutionWarning> warnings;

        public SupertypeQueryImpl(Set<PatternSpec> param2) {
            this.queryTypes = new HashSet<PatternSpec>(param2);
            this.resolvedCache = new HashMap();
            this.warnings = new HashMap<UnresolvableClass, ResolutionWarning>();
        }

        @Override
        public Collection<ResolutionWarning> getWarnings() {
            return this.warnings.values();
        }

        @Override
        public boolean matches(ClassName param1, Set<PatternSpec> param2) {
            if (!this.resolvedCache.containsKey(param1)) {
                this.collectSupertypes(new LinkedHashSet<TypeNode>(), (TypeNode)SupertypeResolver.this.nodeCache.get(param1), param1, false);
            }
            ResolvedSupertypes v3 = this.resolvedCache.get(param1);
            return v3.supertypes.containsAll(param2);
        }

        private final void collectSupertypes(LinkedHashSet<TypeNode> param1, TypeNode param2, ClassName param3, boolean param4) {
            ResolutionResult v5r = SupertypeResolver.this.resolveNode(param2);
            HashSet<PatternSpec> v5;
            if (!param2.linked && !v5r.isResolved()) {
                this.resolvedCache.put(param2.type, new ResolvedSupertypes(Collections.emptySet()));
                UnresolvableClass v6 = v5r.getFailure();
                if (!this.warnings.containsKey(v6)) {
                    ResolutionWarning resolutionWarning = new ResolutionWarning(v6, param4, param3);
                    this.warnings.put(v6, resolutionWarning);
                }
                return;
            }
            if (param1.contains(param2)) {
                StringBuilder v5s = new StringBuilder();
                for (TypeNode typeNode : param1) {
                    v5s.append(typeNode.type.getDottedName()).append(" -> ");
                }
                v5s.append(param2.type.getDottedName());
                throw new DashOError("Circular inheritance detected while trying to resolve supertypes of " + param3.getDottedName() + ": " + v5s.toString());
            }
            v5 = new HashSet<PatternSpec>();
            block1: for (PatternSpec patternSpec : this.queryTypes) {
                if (param2.superclass != null && patternSpec.matches(param2.superclass.type.getDottedName())) {
                    v5.add(patternSpec);
                    break;
                }
                for (TypeNode v9 : param2.interfaces) {
                    if (!patternSpec.matches(v9.type.getDottedName())) continue;
                    v5.add(patternSpec);
                    continue block1;
                }
            }
            if (v5.containsAll(this.queryTypes)) {
                this.resolvedCache.put(param2.type, new ResolvedSupertypes(v5));
                return;
            }
            param1.add(param2);
            if (param2.superclass != null) {
                this.mergeSupertypes(param2.superclass, param1, param3, v5, false);
            }
            for (TypeNode typeNode : param2.interfaces) {
                this.mergeSupertypes(typeNode, param1, param3, v5, true);
            }
            param1.remove(param2);
            this.resolvedCache.put(param2.type, new ResolvedSupertypes(v5));
        }

        private final void mergeSupertypes(TypeNode param1, LinkedHashSet<TypeNode> param2, ClassName param3, Set<PatternSpec> param4, boolean param5) {
            if (!this.resolvedCache.containsKey(param1.type)) {
                this.collectSupertypes(param2, param1, param3, param5);
            }
            param4.addAll(this.resolvedCache.get(param1.type).supertypes);
        }
    }

    private static class TypeNode {
        private ClassName type;
        private boolean linked;
        private TypeNode superclass;
        private Collection<TypeNode> interfaces;

        public TypeNode(ClassName param1) {
            this.type = param1;
            this.linked = false;
        }

        public void link(TypeNode param1, Collection<TypeNode> param2) {
            assert (!this.linked);
            this.interfaces = param2;
            this.superclass = param1;
            this.linked = true;
        }
    }

    public static interface SupertypeQuery {
        public boolean matches(ClassName var1, Set<PatternSpec> var2);

        public Collection<ResolutionWarning> getWarnings();
    }

    public static Map accessNodeCache(SupertypeResolver inst) {
        return inst.nodeCache;
    }
}
