package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeConstant;
import com.preemptive.dasho.EncodedValue;

public class DefaultPriority
extends AbstractTypeConstant
implements EncodedValue {
    public static final DefaultPriority INSTANCE = new DefaultPriority();

    private DefaultPriority() {
    }
}

