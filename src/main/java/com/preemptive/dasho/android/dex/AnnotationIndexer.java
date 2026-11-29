package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.NamedTypedItem;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import java.util.Collection;
import java.util.Iterator;

public class AnnotationIndexer
extends MemberLookupMap<AnnotatedMember>
implements KeyedMultimap<CharSequence, CharSequence, AnnotatedMember, NamedTypedItem, PriorityValue> {
    public AnnotationIndexer(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void addAnnotation(@NonNull AnnotatedMember param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 != null) return;
        ((MutableStringIndex)this.owner.typePool).add(param1.getTypeDescriptor());
        Iterator<? extends NamedTypedItem> v3 = param1.getElementValues().iterator();
        while (v3.hasNext()) {
            NamedTypedItem v4 = v3.next();
            ((StringKeyWriter)this.owner.stringPool).writeChars(v4.getName());
            this.owner.visitValue(v4.getType());
        }
        return;
    }

    @Override
    public int getTypeIndex(@NonNull AnnotatedMember param1) {
        return param1.getAnnotationIndex();
    }

    @Override
    @NonNull
    public CharSequence getTypeName(@NonNull AnnotatedMember param1) {
        return param1.getTypeDescriptor();
    }

    @Override
    @NonNull
    public Collection<? extends NamedTypedItem> getElements(@NonNull AnnotatedMember param1) {
        return param1.getElementValues();
    }

    @Override
    @NonNull
    public CharSequence getElementName(@NonNull NamedTypedItem param1) {
        return param1.getName();
    }

    @Override
    @NonNull
    public PriorityValue getElementValue(@NonNull NamedTypedItem param1) {
        return param1.getType();
    }
}
