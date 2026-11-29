package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.IconTreeNode;
import com.preemptive.dasho.StringUtils;
import javax.swing.Icon;

public final class PackageTreeNode
extends IconTreeNode {
    public static final String DEFAULT_PACKAGE_LABEL = "(default package)";
    private final String packageName;

    public PackageTreeNode(String param1) {
        this.packageName = StringUtils.isNumeric(param1) ? "(default package)" : param1;
    }

    @Override
    public final Icon getIcon() {
        return ClassIconRegistry.PACKAGE_ICON;
    }

    @Override
    public final String getAnnotationLabel() {
        return null;
    }

    @Override
    public final void appendLabel(StringBuilder param1) {
        param1.append(this.packageName);
    }

    @Override
    public final String getTooltipText() {
        return this.packageName == "(default package)" ? "(default package)" : "package " + this.packageName;
    }
}

