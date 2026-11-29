package com.preemptive.dasho;

import com.preemptive.dasho.ClassMetadata;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FieldReferenceIndex;
import com.preemptive.dasho.MemberCollectionMap;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringKeyWriter;

public class MemberReferenceVisitor
extends MemberCollectionMap<FieldReference2>
implements FieldReferenceIndex<CharSequence, CharSequence, FieldReference2, ClassMetadata> {
    public MemberReferenceVisitor(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void visitMemberReference(@NonNull FieldReference2 param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 == null) {
            ((MutableStringIndex)this.owner.typePool).add(param1.getDefiningClass());
            ((StringKeyWriter)this.owner.stringPool).writeChars(param1.getName());
            ((MutableStringIndex)this.owner.typePool).add(param1.getType());
        }
    }

    @NonNull
    public CharSequence getOwnerName(@NonNull FieldReference2 param1) {
        return param1.getDefiningClass();
    }

    @Override
    @NonNull
   public CharSequence getDeclaringType(@NonNull FieldReference2 param1) {
      return this.getOwnerName(param1);
   }

   public CharSequence getMemberName(@NonNull FieldReference2 param1) {
        return param1.getType();
    }

    @Override
    @NonNull
    public CharSequence getDescriptor(@NonNull FieldReference2 param1) {
        return param1.getName();
    }

    @Override
    public int visitInstruction(@NonNull ClassMetadata param1) {
        return this.indexOf(param1);
    }
}

