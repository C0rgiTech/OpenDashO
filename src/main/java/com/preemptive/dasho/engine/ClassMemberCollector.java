package com.preemptive.dasho.engine;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.attributes.LocalVariableRebuilder;
import com.preemptive.dasho.bytecode.model.MethodTransformer;
import com.preemptive.dasho.bytecode.model.ProgramMember;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class ClassMemberCollector {
    private ClassInfo classModel;
    private final ArrayList<LocalVariableRebuilder> collectedItems = new ArrayList();
    private final Set<ProgramMember> visitedTypes = new HashSet<ProgramMember>();

    public ClassMemberCollector(ClassInfo param1) {
        this.classModel = param1;
        for (BytecodeMethodModel v3 : param1.getFields()) {
            this.createItem(v3);
        }
        this.collectedItems.trimToSize();
    }

    public LocalVariableRebuilder createItem(BytecodeMethodModel param1) {
        LocalVariableRebuilder v2 = new LocalVariableRebuilder(this, param1);
        this.collectedItems.add(v2);
        return v2;
    }

    public boolean matchesAny(List<MethodTransformer> param1) {
        boolean v2 = false;
        int v3 = 0;
        while (v3 < this.collectedItems.size()) {
            LocalVariableRebuilder v4 = this.collectedItems.get(v3);
            v2 |= v4.applyLocalVariableTable(param1);
            ++v3;
        }
        return v2;
    }

    public void collect(ClassRepository param1) {
        CompactMap v2 = new CompactMap(true);
        for (LocalVariableRebuilder v4 : this.collectedItems) {
            v4.applyOffsets(param1, v2);
        }
        this.classModel.writeTo(param1, v2);
        Iterator<LocalVariableRebuilder> v3 = this.collectedItems.iterator();
        while (v3.hasNext()) {
            LocalVariableRebuilder v4;
            v4 = v3.next();
            v4.rebuildBlocks();
        }
        return;
    }

    // NOTE(deobf): the class model this collector feeds - the pool every emitted
    // constant must live in, even when the method model was adopted from elsewhere.
    public ClassInfo getClassModel() {
        return this.classModel;
    }

    public Set<ProgramMember> getVisitedTypes() {
        return this.visitedTypes;
    }
}
