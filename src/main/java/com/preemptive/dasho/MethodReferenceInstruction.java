package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationDirectory;
import com.preemptive.dasho.AnnotationInfo;
import com.preemptive.dasho.BaseFieldReference;
import com.preemptive.dasho.ClassMetadata;
import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.LazyTypeAttribute;
import com.preemptive.dasho.MethodCodeModel;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;

public class MethodReferenceInstruction
extends BaseFieldReference
implements ClassMetadata {
    @NonNull
    public final DexFileReader pool;
    @NonNull
    public final ClassTypeInfo classReference;
    public final int referenceIndex;
    @Nullable
    public final PriorityValue fieldReference;
    public final int targetReference;
    public final int address;
    private final int offset;
    private final int extra;
    private final int accessFlags;
    private int cachedTarget;

    public MethodReferenceInstruction(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, @NonNull MethodCodeModel param3, int param4, @NonNull LazyTypeAttribute param5, @NonNull AnnotationDirectory.AnnotationSetRef param6, int param7) {
        this.pool = param1;
        this.classReference = param3;
        this.offset = param2.readByte();
        int v8 = param2.readVarInt();
        this.address = v8 + param4;
        this.referenceIndex = param2.readShort();
        this.targetReference = param6.findOffset(this.address);
        this.extra = param5.getIndex();
        this.fieldReference = param5.getType();
        this.accessFlags = param7;
    }

    public MethodReferenceInstruction(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, @NonNull MethodCodeModel param3, int param4, @NonNull AnnotationDirectory.AnnotationSetRef param5, int param6) {
        this.pool = param1;
        this.classReference = param3;
        this.offset = param2.readByte();
        int v7 = param2.readVarInt();
        this.address = v7 + param4;
        this.referenceIndex = param2.readShort();
        this.targetReference = param5.findOffset(this.address);
        this.extra = 0;
        this.fieldReference = null;
        this.accessFlags = param6;
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.pool.getFieldIds().get(this.pool.getTypeIds().readSmallUint(this.getTarget() + 4));
    }

    @Override
    @NonNull
    public String getType() {
        return (String)this.pool.getMethodIds().get(this.pool.getTypeIds().readUshort(this.getTarget() + 2));
    }

    @Override
    @NonNull
    public String getDefiningClass() {
        return this.classReference.getName();
    }

    @Override
    public int getAccessFlags() {
        return this.referenceIndex;
    }

    @Override
    @Nullable
    public PriorityValue getDeclaringClass() {
        return this.fieldReference;
    }

    @NonNull
    public Set<? extends AnnotationInfo> getAnnotations() {
        return AnnotationDirectory.readAnnotationSet(this.pool, this.targetReference);
    }

    @Override
    @NonNull
    public Set<HiddenApiRestriction> getDeclaredMembers() {
        if (this.accessFlags == 7) {
            return ImmutableHashSet.emptySet();
        }
        return EnumSet.copyOf(HiddenApiRestriction.fromMask(this.accessFlags));
    }

    public static void skipParameters(@NonNull DexInstructionReader param0, int param1) {
        for (int v2 = 0; v2 < param1; ++v2) {
            param0.reset();
            param0.reset();
        }
    }

    private final int getTarget() {
        if (this.cachedTarget == 0) {
            this.cachedTarget = this.pool.getProtoIdOffsets().getOffset(this.address);
        }
        return this.cachedTarget;
    }
}

