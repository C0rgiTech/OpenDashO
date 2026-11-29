package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.bytecode.analysis.ReferenceKindClassifier;

public class LocalVariableInstruction2
extends BaseInstruction
implements IndexedItem {
    public LocalVariableInstruction2(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getVerificationErrorType() {
        return this.location.getProtoIds().readByte(this.offset + 1) & 0x3F;
    }

    @Override
    @NonNull
    public DexReference getReference() {
        final int v1 = this.location.getProtoIds().readUshort(this.offset + 2);
        try {
            int v2 = this.getReferenceType();
            return ReferenceFactory.create(this.location, v2, v1);
        }
        catch (ReferenceKindClassifier.InvalidReferenceKindException v2) {
            return new DexReference(){};
        }
    }

    @Override
    public int getReferenceType() {
        int v1 = (this.location.getProtoIds().readByte(this.offset + 1) >>> 6) + 1;
        ReferenceKindClassifier.checkReferenceKind(v1);
        return v1;
    }
}
