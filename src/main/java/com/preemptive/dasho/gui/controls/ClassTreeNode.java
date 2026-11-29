package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.bytecode.analysis.SupertypeResolver;
import com.preemptive.dasho.bytecode.analysis.TypeMatcher;
import java.util.Set;
import javax.swing.tree.DefaultTreeModel;

public final class ClassTreeNode
extends RuleTreeNode<ClassModelInfo> {
    public ClassTreeNode(DefaultTreeModel param1, ClassModelInfo param2) {
        super(param1, param2, true, ClassIconRegistry.getMethodIcon(param2.getOriginalFlags() & 0xFFFFFFDF, param2.isProcessed()));
    }

    @Override
    public String toString() {
        return ((ClassModelInfo)this.userObject).getShortName();
    }

    @Override
    public String getDisplayText() {
        return ((ClassModelInfo)this.userObject).getName();
    }

    @Override
    public boolean matches(String param1) {
        return TypeMatcher.matchesSimpleName((AbstractModelType)this.userObject, param1);
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return TypeMatcher.matchesName((AbstractModelType)this.userObject, param1, param2);
    }

    public boolean isReferencedBy(Set<PatternSpec> param1, SupertypeResolver.SupertypeQuery param2) {
        return param2.matches(((ClassModelInfo)this.userObject).toClassRef(), param1);
    }

    @Override
    public String getSignature() {
        if (this.label == null) {
            int v1 = ((ClassModelInfo)this.userObject).getSize() & 0xFFFFFFDF;
            this.label = TypeMatcher.describeModifiers(v1, ((ClassModelInfo)this.userObject).getName());
        }
        return this.label;
    }
}
