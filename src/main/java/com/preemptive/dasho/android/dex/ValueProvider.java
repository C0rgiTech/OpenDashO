package com.preemptive.dasho.android.dex;


import com.preemptive.dasho.annotations.NonNull;

public class ValueProvider
extends AbstractRegexElement
implements EncodedValue {
    @NonNull
    public final NamePatternSpec value;

    public ValueProvider(@NonNull NamePatternSpec param1) {
        this.value = param1;
    }

    @NonNull
    public static ValueProvider createhf9(@NonNull PrototypeValue param0) {
        if (param0 instanceof ValueProvider) {
            return (ValueProvider)param0;
        }
        return new ValueProvider(NamePatternSpec.from(param0.getPrototype()));
    }

    @NonNull
   public QualifiedName getPrototype() {
      return (QualifiedName)(Object)this.getValue();
   }

    public NamePatternSpec getValue() {
        return this.value;
    }
}
