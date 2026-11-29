package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.collections.AbstractKeyComparator;
import com.preemptive.dasho.bytecode.model.ClassTypeInfo2;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.android.dex.EncodedValueReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.PooledTypeEntry;
import java.util.Set;

public class ClassDefinition
extends AbstractKeyComparator
implements ClassTypeInfo2 {
    @NonNull
    public final DexFileReader dex;
    @NonNull
    public final String name;
    private final int typeIndex;
    private final int memberCount;

    public ClassDefinition(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2) {
        this.dex = param1;
        this.name = (String)param1.getMethodIds().get(param2.readShort());
        this.typeIndex = param2.readShort();
        this.memberCount = param2.readByte();
        ClassDefinition.skipMembers(param2, this.typeIndex);
    }

    public static void read(@NonNull DexInstructionReader param0) {
        param0.reset();
        int v1 = param0.readShort();
        ClassDefinition.skipMembers(param0, v1);
    }

    private static void skipMembers(@NonNull DexInstructionReader param0, int param1) {
        int v2 = 0;
        while (v2 < param1) {
            param0.reset();
            EncodedValueReader.skipEncodedValue(param0);
            ++v2;
        }
        return;
    }

    @Override
    @NonNull
    public String getName() {
        return this.name;
    }

    @NonNull
    public Set<? extends PooledTypeEntry> getMemberSet() {
        return new AbstractIntSet<PooledTypeEntry>(this.dex.getProtoIds(), this.memberCount, this.typeIndex){

            @NonNull
            public PooledTypeEntry getElementAt(@NonNull DexInstructionReader param1, int param2) {
                return new PooledTypeEntry(ClassDefinition.this.dex, param1);
            }
        };
    }
}
