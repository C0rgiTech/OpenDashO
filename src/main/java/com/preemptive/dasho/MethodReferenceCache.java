package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.ItemColumnBinding;
import com.preemptive.dasho.MemberCollectionMap;
import com.preemptive.dasho.MethodReferenceResolver;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.QualifiedNameAdapter;
import com.preemptive.dasho.RenamingWrapper;
import com.preemptive.dasho.StringKeyWriter;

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

