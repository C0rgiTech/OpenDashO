package com.preemptive.dasho.android.dex;


public interface MethodHandleResolver<MethodHandleKey extends IndexedTypeItem, FieldRefKey extends FieldReference2, MethodRefKey extends DiagnosticMessage2>
extends IndexSection<MethodHandleKey> {
    public FieldRefKey resolveFieldRef(MethodHandleKey var1);

    public MethodRefKey resolveMethodRef(MethodHandleKey var1);
}
