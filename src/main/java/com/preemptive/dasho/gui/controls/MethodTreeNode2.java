package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.bytecode.analysis.TypeMatcher;
import java.lang.reflect.Modifier;
import javax.swing.tree.DefaultTreeModel;

public final class MethodTreeNode2
extends RuleTreeNode<InfoFieldTransferable> {
    private String signature;

    public MethodTreeNode2(DefaultTreeModel param1, InfoFieldTransferable param2) {
        super(param1, param2, true, ClassIconRegistry.getFieldIcon(param2.getOriginalFlags()));
    }

    @Override
    public String toString() {
        return ((InfoFieldTransferable)this.userObject).getName();
    }

    @Override
    public String getDisplayText() {
        return ((InfoFieldTransferable)this.userObject).getName();
    }

    @Override
    public boolean matches(String param1) {
        return TypeMatcher.matchesSimpleName((AbstractModelType)this.userObject, param1);
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return TypeMatcher.matchesName((AbstractModelType)this.userObject, param1, param2);
    }

    @Override
    public String getSignature() {
        if (this.signature == null) {
            StringBuilder v1 = new StringBuilder(Modifier.toString(((InfoFieldTransferable)this.userObject).getSize()));
            if (v1.length() > 0) {
                v1.append(' ');
            }
            v1.append(((InfoFieldTransferable)this.userObject).getText()).append(' ').append(((InfoFieldTransferable)this.userObject).getName());
            this.signature = v1.toString();
        }
        return this.signature;
    }
}
