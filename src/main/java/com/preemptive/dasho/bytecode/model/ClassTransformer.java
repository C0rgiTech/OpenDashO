package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.attributes.AttributeContainer;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataInput;
import java.io.IOException;

public final class ClassTransformer
extends AttributeContainer {
    public ClassTransformer(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2, param3, param4);
    }
}
