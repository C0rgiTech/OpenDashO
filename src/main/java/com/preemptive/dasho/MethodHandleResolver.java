package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.IndexedTypeItem;

public interface MethodHandleResolver<MethodHandleKey extends IndexedTypeItem, FieldRefKey extends FieldReference2, MethodRefKey extends DiagnosticMessage2>
extends IndexSection<MethodHandleKey> {
    public FieldRefKey resolveFieldRef(MethodHandleKey var1);

    public MethodRefKey resolveMethodRef(MethodHandleKey var1);
}

