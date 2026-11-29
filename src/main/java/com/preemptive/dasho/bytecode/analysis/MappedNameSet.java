package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.attributes.AttributeSelection2;
import com.preemptive.dasho.bytecode.attributes.AttributeVisitor;
import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.bytecode.attributes.DebugInfoConfig;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.util.HashSet;
import java.util.Set;

public final class MappedNameSet
implements AttributeVisitor {
    private final Set<String> names = new HashSet<String>();

    public Set<String> getNames() {
        return this.names;
    }

    public MappedNameSet(ProjectConfig param1) {
        DebugInfoConfig v2 = param1.getMappingConfig();
        this.names.addAll(v2.getSelectedValues());
        AttributeSelection2 v3 = param1.getNamingConfig();
        this.names.addAll(v3.getSelectedValues());
    }

    public final boolean contains(ClassFileAttribute param1) {
        return !this.names.contains(param1.getName());
    }

    @Override
    public void visitMemberAttribute(AbstractMemberInfo param1, ClassFileAttribute param2) {
        this.add(param2);
    }

    @Override
    public void visitAttributeChange(ClassFileAttribute param1, ClassFileAttribute param2) {
        this.add(param2);
    }

    private final void add(ClassFileAttribute param1) {
        if (!this.names.contains(param1.getName())) {
            param1.resolve();
        }
    }
}
