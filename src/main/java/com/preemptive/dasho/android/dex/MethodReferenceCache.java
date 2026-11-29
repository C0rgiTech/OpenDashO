package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public class MethodReferenceCache
extends MemberCollectionMap<DiagnosticMessage2>
implements MethodReferenceResolver<CharSequence, CharSequence, QualifiedName, DiagnosticMessage2, RenamingWrapper> {
    public MethodReferenceCache(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void add(@NonNull DiagnosticMessage2 param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 == null) {
            ((MutableStringIndex)this.owner.typePool).add(param1.getDeclaringClass());
            ((ItemColumnBinding)this.owner.protoPool).addItem(new QualifiedNameAdapter(param1));
            ((StringKeyWriter)this.owner.stringPool).writeChars(param1.getArtifactId());
        }
    }

    @NonNull
    public DiagnosticMessage2 getMethodReference(@NonNull RenamingWrapper param1) {
        return param1;
    }

    @NonNull
    public CharSequence getName(@NonNull DiagnosticMessage2 param1) {
        return param1.getDeclaringClass();
    }

    @Override
    @NonNull
    public QualifiedName getPrototype(@NonNull DiagnosticMessage2 param1) {
        return new QualifiedNameAdapter(param1);
    }

    @Override
    @NonNull
    public QualifiedName toPrototypeFromReference(@NonNull RenamingWrapper param1) {
        return new QualifiedNameAdapter(param1);
    }

    @Override
    @NonNull
    public CharSequence getDescriptor(@NonNull DiagnosticMessage2 param1) {
        return param1.getArtifactId();
    }

    @Override
    public int getMethodIndex(@NonNull RenamingWrapper param1) {
        Integer v2 = (Integer)this.values.get(param1);
        return v2 == null ? -1 : v2;
    }

    @Override
    @NonNull
    public DiagnosticMessage2 resolveMethodReference(@NonNull RenamingWrapper param1) {
        return this.getMethodReference(param1);
    }

    @Override
    @NonNull
    public CharSequence getDefiningType(@NonNull DiagnosticMessage2 param1) {
        return this.getName(param1);
    }
}
