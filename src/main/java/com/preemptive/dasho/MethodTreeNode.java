package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.TypeMatcher;
import java.lang.reflect.Modifier;
import java.util.regex.Pattern;
import javax.swing.tree.DefaultTreeModel;

public final class MethodTreeNode
extends RuleTreeNode<RuleCheckDescriptor> {
    private String label;

    public MethodTreeNode(DefaultTreeModel param1, RuleCheckDescriptor param2) {
        super(param1, param2, true, param2.isDefault() ? ClassIconRegistry.getConstructorModifierIcon(param2.getOriginalFlags()) : ClassIconRegistry.getConstructorIcon(param2.getOriginalFlags(), param2.getTransferData().isInterface()));
        StringBuilder v3 = new StringBuilder();
        if (param2.isDefault()) {
            v3.append(param2.getTransferData().getShortName()).append('(').append(this.getParameterTypes()).append(')');
        } else if (param2.isEnabled()) {
            v3.append("static { }");
        } else {
            v3.append(param2.getName());
            v3.append('(').append(this.getParameterTypes()).append(')');
        }
        this.label = v3.toString();
    }

    @Override
    public String toString() {
        return this.label;
    }

    @Override
    public String getDisplayText() {
        return ((RuleCheckDescriptor)this.userObject).getName();
    }

    @Override
    public String getSignature() {
        if (this.label == null) {
            StringBuilder v1 = new StringBuilder();
            if (!((RuleCheckDescriptor)this.userObject).isEnabled()) {
                v1.append(Modifier.toString(((RuleCheckDescriptor)this.userObject).getSize()));
                if (v1.length() > 0) {
                    v1.append(' ');
                }
            }
            if (!((RuleCheckDescriptor)this.userObject).isDefault() && !((RuleCheckDescriptor)this.userObject).isEnabled()) {
                v1.append(((RuleCheckDescriptor)this.userObject).getDetailText()).append(' ');
            }
            v1.append(this.label);
            this.label = v1.toString();
        }
        return this.label;
    }

    public String getParameterTypes() {
        return ((RuleCheckDescriptor)this.userObject).getDisplayName();
    }

    public boolean matchesPattern(Pattern param1, String param2) {
        if (param1 == null) {
            return this.getParameterTypes().equals(param2);
        }
        return param1.matcher(this.getParameterTypes()).matches();
    }

    @Override
    public boolean matches(String param1) {
        return TypeMatcher.matchesSimpleName((AbstractModelType)this.userObject, param1);
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return TypeMatcher.matchesName((AbstractModelType)this.userObject, param1, param2);
    }
}

