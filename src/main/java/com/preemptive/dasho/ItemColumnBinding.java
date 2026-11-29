package com.preemptive.dasho;

import com.preemptive.dasho.ColumnNameFormatter;
import com.preemptive.dasho.MemberCollectionMap;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ProtoKeyResolver;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.StringKeyWriter;
import com.preemptive.dasho.TypeCollectionSet;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;

public class ItemColumnBinding
extends MemberCollectionMap<QualifiedName>
implements ProtoKeyResolver<CharSequence, CharSequence, QualifiedName, TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>>> {
    public ItemColumnBinding(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void addItem(@NonNull QualifiedName param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 == null) {
            ((StringKeyWriter)this.owner.stringPool).writeChars(this.getDisplayName(param1));
            ((MutableStringIndex)this.owner.typePool).add(param1.getName());
            ((TypeCollectionSet)this.owner.classPool).addCollection(param1.getQualifiers());
        }
    }

    @NonNull
    public CharSequence createValueList(@NonNull QualifiedName param1) {
        return this.getDisplayName(param1);
    }

    @Override
    @NonNull
    public CharSequence getDisplayName(@NonNull QualifiedName param1) {
        return ColumnNameFormatter.formatColumns(param1.getQualifiers(), param1.getName());
    }

    @NonNull
    public CharSequence getKeyText(@NonNull QualifiedName param1) {
        return param1.getName();
    }

    @Override
    @Nullable
    public TypeCollectionSet.TypeCollectionKey<List<? extends CharSequence>> getTypeListKey(@NonNull QualifiedName param1) {
        return new TypeCollectionSet.TypeCollectionKey<List<? extends CharSequence>>(param1.getQualifiers());
    }
}

