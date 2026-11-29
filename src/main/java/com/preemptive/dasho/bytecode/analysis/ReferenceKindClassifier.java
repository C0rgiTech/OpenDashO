package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.android.dex.DiagnosticLocation;
import com.preemptive.dasho.android.dex.DiagnosticMessage2;
import com.preemptive.dasho.android.dex.FieldReference2;
import com.preemptive.dasho.android.dex.IndexedTypeItem;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.android.dex.PackageName;
import com.preemptive.dasho.android.dex.QualifiedName;
import com.preemptive.dasho.android.dex.TypeName;

public final class ReferenceKindClassifier {
    public static int classifyReference(DexReference param0) {
        if (param0 instanceof TypeName) {
            return 0;
        }
        if (param0 instanceof PackageName) {
            return 1;
        }
        if (param0 instanceof FieldReference2) {
            return 2;
        }
        if (param0 instanceof DiagnosticMessage2) {
            return 3;
        }
        if (param0 instanceof QualifiedName) {
            return 4;
        }
        if (param0 instanceof DiagnosticLocation) {
            return 5;
        }
        if (param0 instanceof IndexedTypeItem) {
            return 6;
        }
        throw new IllegalStateException("Invalid reference");
    }

    public static void checkReferenceKind(int param0) {
        if (param0 >= 0 && param0 <= 4) {
            return;
        }
        throw new InvalidReferenceKindException(param0);
    }

    public static class InvalidReferenceKindException
    extends MessageException {
        private final int referenceKind;

        public InvalidReferenceKindException(int param1) {
            super("Invalid reference type: %d", param1);
            this.referenceKind = param1;
        }
    }
}
