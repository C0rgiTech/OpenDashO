package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.android.dex.instructions.LazyTypeAttribute;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.support.text.TextValue;
import java.util.ArrayList;
import java.util.List;

public class CallSiteItem
extends AbstractTuple {
    @NonNull
    public final DexFileReader classInfo;
    public final int index;
    public final int nameIndex;
    private int resolvedIndex = -1;

    public CallSiteItem(DexFileReader param1, int param2) {
        this.classInfo = param1;
        this.index = param2;
        this.nameIndex = param1.getStringDataOffsets().getOffset(param2);
    }

    @Override
    @NonNull
    public String getCode() {
        return String.format("call_site_%d", this.index);
    }

    @Override
    @NonNull
    public IndexedTypeItem getSeverity() {
        LazyTypeAttribute v1 = this.getEntries();
        if (v1.getTag() < 3) {
            throw new MessageException("Invalid call site item: must contain at least 3 entries.", new Object[0]);
        }
        PriorityValue v2 = this.getEntries().getType();
        assert (v2 != null);
        if (v2.getTypeId() == 22) {
            return ((MethodHandleValue)v2).getMethodHandle();
        }
        throw new MessageException("Invalid encoded value type (%d) for the first item in call site %d", v2.getTypeId(), this.index);
    }

    @Override
    @NonNull
    public String getDescriptor() {
        LazyTypeAttribute v1 = this.getEntries();
        if (v1.getTag() < 3) {
            throw new MessageException("Invalid call site item: must contain at least 3 entries.", new Object[0]);
        }
        v1.resolve();
        PriorityValue v2 = v1.getType();
        assert (v2 != null);
        if (v2.getTypeId() == 23) {
            return ((TextValue)v2).getString();
        }
        throw new MessageException("Invalid encoded value type (%d) for the second item in call site %d", v2.getTypeId(), this.index);
    }

    @Override
    @NonNull
    public QualifiedName getLocation() {
        LazyTypeAttribute v1 = this.getEntries();
        if (v1.getTag() < 3) {
            throw new MessageException("Invalid call site item: must contain at least 3 entries.", new Object[0]);
        }
        v1.resolve();
        v1.resolve();
        PriorityValue v2 = v1.getType();
        assert (v2 != null);
        if (v2.getTypeId() != 21) {
            throw new MessageException("Invalid encoded value type (%d) for the second item in call site %d", v2.getTypeId(), this.index);
        }
        return ((PrototypeValue)v2).getPrototype();
    }

    @Override
    @NonNull
    public List<? extends PriorityValue> getEntryList() {
        ArrayList<PriorityValue> v1 = Lists.newArrayList();
        LazyTypeAttribute v2 = this.getEntries();
        if (v2.getTag() < 3) {
            throw new MessageException("Invalid call site item: must contain at least 3 entries.", new Object[0]);
        }
        if (v2.getTag() == 3) {
            return v1;
        }
        v2.resolve();
        v2.resolve();
        v2.resolve();
        PriorityValue v3 = v2.getType();
        while (v3 != null) {
            v1.add(v3);
            v3 = v2.getType();
        }
        return v1;
    }

    private final LazyTypeAttribute getEntries() {
        return LazyTypeAttribute.create(this.classInfo, this.getIndex());
    }

    private final int getIndex() {
        if (this.resolvedIndex < 0) {
            this.resolvedIndex = this.classInfo.getTypeIds().readSmallUint(this.nameIndex);
        }
        return this.resolvedIndex;
    }
}
