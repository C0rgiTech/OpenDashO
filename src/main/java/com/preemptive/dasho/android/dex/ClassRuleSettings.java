package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.ClassTypeInfo2;

import com.preemptive.dasho.support.collections.AbstractKeyComparator;
import com.preemptive.dasho.bytecode.model.NamedTypedItem;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Collection;
import javax.annotation.Nullable;
import java.util.Set;

public class ClassRuleSettings
extends AbstractKeyComparator
implements EncodedValue {
    @NonNull
    public final String name;
    @NonNull
    public final ImmutableHashSet<? extends NamedTypeItem> registry;

    public ClassRuleSettings(@NonNull String param1, @Nullable Collection<? extends NamedTypedItem> param2) {
        this.name = param1;
        this.registry = NamedTypeItem.listOf(param2);
    }

    public static ClassRuleSettings copyWith(ClassTypeInfo2 param0) {
        if (param0 instanceof ClassRuleSettings) {
            return (ClassRuleSettings)param0;
        }
        return new ClassRuleSettings(param0.getName(), param0.getMemberSet());
    }

    @Override
    @NonNull
    public String getName() {
        return this.name;
    }

    @NonNull
    public ImmutableHashSet<? extends NamedTypeItem> getRegistry() {
        return this.registry;
    }

    @Override
    public Set<? extends NamedTypedItem> getMemberSet() {
        return java.util.Collections.emptySet();
    }
}
