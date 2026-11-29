package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.IconTreeNode;
import com.preemptive.dasho.TypeMatcher;
import javax.swing.Icon;

public final class ClassTreeNode2
extends IconTreeNode {
    private final Icon icon;
    private final String className;
    private final String annotationLabel;
    private final int modifiers;
    private String tooltipText;

    public ClassTreeNode2(ClassInfo param1) {
        this.modifiers = param1.getOriginalFlags() & 0xFFFFFFDF;
        this.icon = ClassIconRegistry.getMethodIcon(this.modifiers, param1.isSerializable());
        this.className = param1.getSourceFile();
        String v2 = param1.getPackageName();
        this.annotationLabel = v2 != null && v2.equals(param1.getSimpleName()) ? null : v2;
    }

    @Override
    public final Icon getIcon() {
        return this.icon;
    }

    @Override
    public final String getAnnotationLabel() {
        return this.annotationLabel;
    }

    @Override
    public final void appendLabel(StringBuilder param1) {
        param1.append(this.className);
    }

    @Override
    public final String getTooltipText() {
        if (this.tooltipText == null) {
            this.tooltipText = TypeMatcher.describeModifiers(this.modifiers, this.className);
        }
        return this.tooltipText;
    }
}

