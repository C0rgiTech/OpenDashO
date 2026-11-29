package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.TypeName;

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

