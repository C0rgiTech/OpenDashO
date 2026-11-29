package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.android.dex.EncodedValueReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public abstract class LazyTypeAttribute {
    public static final LazyTypeAttribute EMPTY = new LazyTypeAttribute(){

        @Override
        @Nullable
        public PriorityValue getType() {
            return null;
        }

        @Override
        public void resolve() {
        }

        @Override
        public int getIndex() {
            return 0;
        }

        @Override
        public int getTag() {
            return 0;
        }
    };

    @Nullable
    public abstract PriorityValue getType();

    public abstract void resolve();

    public abstract int getIndex();

    public abstract int getTag();

    @NonNull
    public static LazyTypeAttribute create(@NonNull DexFileReader param0, int param1) {
        if (param1 == 0) {
            return EMPTY;
        }
        return new ConstantTypeAttribute(param0, param1);
    }

    private static class ConstantTypeAttribute
    extends LazyTypeAttribute {
        @NonNull
        private final DexInstructionReader reader;
        @NonNull
        private final DexFileReader constantPool;
        private final int index;
        private int resolvedType = 0;

        public ConstantTypeAttribute(@NonNull DexFileReader param1, int param2) {
            this.constantPool = param1;
            this.reader = param1.getProtoIds().sliceAt(param2);
            this.index = this.reader.readShort();
        }

        @Override
        @Nullable
        public PriorityValue getType() {
            if (this.resolvedType < this.index) {
                ++this.resolvedType;
                return EncodedValueReader.readEncodedValue(this.constantPool, this.reader);
            }
            return null;
        }

        @Override
        public void resolve() {
            if (this.resolvedType < this.index) {
                ++this.resolvedType;
                EncodedValueReader.skipEncodedValue(this.reader);
            }
        }

        @Override
        public int getIndex() {
            return this.reader.readByte();
        }

        @Override
        public int getTag() {
            return this.index;
        }
    }
}
