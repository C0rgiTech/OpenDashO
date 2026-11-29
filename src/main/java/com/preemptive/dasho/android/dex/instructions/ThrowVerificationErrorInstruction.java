package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;
import com.preemptive.dasho.bytecode.analysis.ReferenceKindClassifier;

public class ThrowVerificationErrorInstruction
extends AbstractInstruction
implements IndexedItem {
    public static final Format OPCODE = Format.Format20bc;
    public final int verificationErrorType;
    @NonNull
    public final DexReference reference;

    public ThrowVerificationErrorInstruction(@NonNull Opcode param1, int param2, @NonNull DexReference param3) {
        super(param1);
        this.verificationErrorType = Preconditions2.checkVerificationError(param2);
        this.reference = param3;
    }

    @Override
    public int getVerificationErrorType() {
        return this.verificationErrorType;
    }

    @Override
    @NonNull
    public DexReference getReference() {
        return this.reference;
    }

    @Override
    public int getReferenceType() {
        return ReferenceKindClassifier.classifyReference(this.reference);
    }

    public Format getFormat() {
        return OPCODE;
    }
}
