package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.MemberCollectionMap;
import com.preemptive.dasho.MemberReferenceVisitor;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleResolver;
import com.preemptive.dasho.MethodReferenceCache;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;

public class MethodHandleOperandReader
extends MemberCollectionMap<IndexedTypeItem>
implements MethodHandleResolver<IndexedTypeItem, FieldReference2, DiagnosticMessage2> {
    public MethodHandleOperandReader(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void readInvokeDynamic(IndexedTypeItem param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 != null) return;
        switch (param1.getMethodHandleType()) {
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 8: {
                ((MethodReferenceCache)this.owner.methodPool).add((DiagnosticMessage2)param1.getMemberReference());
                return;
            }
            case 0: 
            case 1: 
            case 2: 
            case 3: {
                ((MemberReferenceVisitor)this.owner.fieldPool).visitMemberReference((FieldReference2)param1.getMemberReference());
                return;
            }
        }
        throw new MessageException("Invalid method handle type: %d", param1.getMethodHandleType());
    }

    @Override
    public FieldReference2 resolveFieldRef(IndexedTypeItem param1) {
        return (FieldReference2)param1.getMemberReference();
    }

    @Override
    public DiagnosticMessage2 resolveMethodRef(IndexedTypeItem param1) {
        return (DiagnosticMessage2)param1.getMemberReference();
    }
}

