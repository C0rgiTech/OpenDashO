package com.preemptive.dasho;

import com.preemptive.dasho.BaseMethodHandleReference;
import com.preemptive.dasho.ConnectionTarget;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.ImmutableFieldReference;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ReferenceKey;

public class MethodHandleReference
extends BaseMethodHandleReference
implements ReferenceKey {
    public final int kind;
    @NonNull
    public final ReferenceKey reference;

    public MethodHandleReference(int param1, @NonNull ReferenceKey param2) {
        this.kind = param1;
        this.reference = param2;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
    @NonNull
   public static MethodHandleReference createw1m(@NonNull IndexedTypeItem param0) {
      if (param0 instanceof MethodHandleReference) {
         return (MethodHandleReference)param0;
      } else {
         int v1 = param0.getMethodHandleType();
         Object v2;
         switch (v1) {
            case 0:
            case 1:
            case 2:
            case 3:
               v2 = ImmutableFieldReference.creater5((FieldReference2)param0.getMemberReference());
               break;
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
               v2 = ConnectionTarget.createFrom((DiagnosticMessage2)param0.getMemberReference());
               break;
            default:
               throw new MessageException("Invalid method handle type: %d", v1);
         }

         return new MethodHandleReference(v1, (ReferenceKey)v2);
      }
   }

    @Override
    public int getMethodHandleType() {
        return this.kind;
    }

    @Override
    @NonNull
    public DexReference getMemberReference() {
        return this.reference;
    }
}

