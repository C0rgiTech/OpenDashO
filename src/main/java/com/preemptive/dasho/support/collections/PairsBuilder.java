package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.http.ChannelVisitor;
import com.preemptive.dasho.support.http.CombinedHttpProcessor;
import com.preemptive.dasho.support.http.ElementVisitor;
import com.preemptive.dasho.support.http.HttpProcessor;
import com.preemptive.dasho.bytecode.model.TypeKeyedList;
import java.util.LinkedList;

public class PairsBuilder {
    private TypeKeyedList<ChannelVisitor> primaryList;
    private TypeKeyedList<ElementVisitor> secondaryList;

    public static PairsBuilder builder() {
        return new PairsBuilder();
    }

    private final TypeKeyedList<ChannelVisitor> primaryList() {
        if (this.primaryList == null) {
            this.primaryList = new TypeKeyedList();
        }
        return this.primaryList;
    }

    private final TypeKeyedList<ElementVisitor> secondaryList() {
        if (this.secondaryList == null) {
            this.secondaryList = new TypeKeyedList();
        }
        return this.secondaryList;
    }

    public PairsBuilder addPrimary(ChannelVisitor param1) {
        if (param1 == null) {
            return this;
        }
        this.primaryList().addFirst(param1);
        return this;
    }

    public PairsBuilder removePrimary(ChannelVisitor param1) {
        if (param1 == null) {
            return this;
        }
        this.primaryList().addLast(param1);
        return this;
    }

    public PairsBuilder removePrimary2(ChannelVisitor param1) {
        return this.removePrimary(param1);
    }

    public PairsBuilder addAllPrimary(ChannelVisitor ... param1) {
        if (param1 == null) {
            return this;
        }
        this.primaryList().addAll((ChannelVisitor[])param1);
        return this;
    }

    public PairsBuilder addAllPrimary2(ChannelVisitor ... param1) {
        return this.addAllPrimary(param1);
    }

    public PairsBuilder addSecondary(ElementVisitor param1) {
        if (param1 == null) {
            return this;
        }
        this.secondaryList().addFirst(param1);
        return this;
    }

    public PairsBuilder removeSecondary(ElementVisitor param1) {
        if (param1 == null) {
            return this;
        }
        this.secondaryList().addLast(param1);
        return this;
    }

    public PairsBuilder removeSecondary2(ElementVisitor param1) {
        return this.removeSecondary(param1);
    }

    public HttpProcessor build() {
        LinkedList<ElementVisitor> linkedList;
        LinkedList<ChannelVisitor> linkedList2 = this.primaryList != null ? this.primaryList.snapshot() : null;
        if (this.secondaryList != null) {
            linkedList = this.secondaryList.snapshot();
            return new CombinedHttpProcessor(linkedList2, linkedList);
        }
        linkedList = null;
        return new CombinedHttpProcessor(linkedList2, linkedList);
    }
}
