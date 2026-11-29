package com.preemptive.dasho;

import com.preemptive.dasho.KeyIndexTable;
import com.preemptive.dasho.NonNull;
import java.util.Collection;

public interface KeyedMultimap<StringKey, TypeKey, AnnotationKey, AnnotationElement, EncodedValue>
extends KeyIndexTable<AnnotationKey> {
    public int getTypeIndex(@NonNull AnnotationKey var1);

    @NonNull
    public TypeKey getTypeName(@NonNull AnnotationKey var1);

    @NonNull
    public Collection<? extends AnnotationElement> getElements(@NonNull AnnotationKey var1);

    @NonNull
    public StringKey getElementName(@NonNull AnnotationElement var1);

    @NonNull
    public EncodedValue getElementValue(@NonNull AnnotationElement var1);
}

