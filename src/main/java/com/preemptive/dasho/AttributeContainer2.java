package com.preemptive.dasho;

import com.preemptive.dasho.AbstractFilteredNodeList;
import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.DuplicateDebugItemException;
import com.preemptive.dasho.DuplicateLabelException;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.NonNull;
import java.util.Set;
import javax.annotation.Nullable;

public class AttributeContainer2 {
    @Nullable
    public AbstractInstruction owner;
    public int key;
    public int subKey;
    private final AbstractFilteredNodeList<LabelInstruction> attributes;
    private final AbstractFilteredNodeList<BuilderDebugItem> debugItems = new DuplicateDebugItemException();

    public AttributeContainer2(@Nullable AbstractInstruction param1, int param2, int param3) {
        this.attributes = new DuplicateLabelException();
        this.owner = param1;
        this.key = param2;
        this.subKey = param3;
    }

    @Nullable
    public Instruction getOwner() {
        return this.owner;
    }

    public int getKey() {
        return this.key;
    }

    public final void mergeFrom(@NonNull AttributeContainer2 param1) {
        this.attributes.installHook(param1, param1.attributes);
        this.debugItems.installHook(param1, param1.debugItems);
    }

    @NonNull
    public Set<LabelInstruction> getAttributes() {
        return this.attributes.filteredSet(this);
    }

    @NonNull
    public LabelInstruction createAttribute() {
        LabelInstruction v1 = new LabelInstruction();
        this.getAttributes().add(v1);
        return v1;
    }

    @NonNull
    public Set<BuilderDebugItem> getDebugItems() {
        return this.debugItems.filteredSet(this);
    }
}

