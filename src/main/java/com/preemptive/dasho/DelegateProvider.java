package com.preemptive.dasho;

import com.preemptive.dasho.AbstractChoiceElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.MethodHandleReference;
import com.preemptive.dasho.MethodHandleValue;
import com.preemptive.dasho.NonNull;

public class DelegateProvider
extends AbstractChoiceElement
implements EncodedValue {
    @NonNull
    public final MethodHandleReference delegate;

    public DelegateProvider(@NonNull MethodHandleReference param1) {
        this.delegate = param1;
    }

    @NonNull
    public static DelegateProvider createlx6(@NonNull MethodHandleValue param0) {
        if (param0 instanceof DelegateProvider) {
            return (DelegateProvider)param0;
        }
        return new DelegateProvider(MethodHandleReference.createw1m(param0.getMethodHandle()));
    }

    @NonNull
    public MethodHandleReference getDelegate() {
        return this.delegate;
    }

   public IndexedTypeItem getMethodHandle() {
      return this.delegate;
   }
}

