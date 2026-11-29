package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRegexElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.NamePatternSpec;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PrototypeValue;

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

