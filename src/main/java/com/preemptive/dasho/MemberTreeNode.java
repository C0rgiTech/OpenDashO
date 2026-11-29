package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.IconTreeNode;
import com.preemptive.dasho.ObfuscationRule;
import java.lang.reflect.Modifier;
import javax.swing.Icon;

public final class MemberTreeNode
extends IconTreeNode {
    private final Icon icon;
    private final int modifiers;
    private final String annotationValue;
    private final String displayText;
    private String tooltipText;

    public MemberTreeNode(ObfuscationRule param1) {
        this.icon = ClassIconRegistry.getFieldIcon(param1.getOriginalFlags());
        this.modifiers = param1.getOriginalFlags();
        String v2 = param1.getRenamedName();
        this.annotationValue = v2 != null && v2.equals(param1.getOriginalName()) ? null : v2;
        this.displayText = param1.getPrefix() + " " + param1.getOriginalName();
    }

    @Override
    public final Icon getIcon() {
        return this.icon;
    }

    @Override
    public final String getAnnotationLabel() {
        return this.annotationValue;
    }

    @Override
    public final void appendLabel(StringBuilder param1) {
        param1.append(this.displayText);
    }

    @Override
    public final String getTooltipText() {
        if (this.tooltipText == null) {
            StringBuilder v1 = new StringBuilder(Modifier.toString(this.modifiers));
            if (v1.length() > 0) {
                v1.append(' ');
            }
            this.tooltipText = v1.append(this.displayText).toString();
        }
        return this.tooltipText;
    }
}

