package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.GroupNodeRef;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.StringUtils;
import javax.swing.tree.DefaultTreeModel;

public final class PackageTreeNode2
extends RuleTreeNode<GroupNodeRef> {
    public static final String DEFAULT_PACKAGE_LABEL = "(default package)";
    private final String packageName;

    public PackageTreeNode2(DefaultTreeModel param1, GroupNodeRef param2, String param3) {
        super(param1, param2, true, ClassIconRegistry.PACKAGE_ICON);
        this.packageName = param3;
    }

    public PackageTreeNode2(DefaultTreeModel param1, String param2, String param3) {
        this(param1, new GroupNodeRef(param3), param2);
    }

    @Override
    public String toString() {
        return StringUtils.isNumeric(this.packageName) ? "(default package)" : this.packageName;
    }

    @Override
    public String getDisplayText() {
        return ((GroupNodeRef)this.userObject).getName();
    }

    @Override
    public boolean matches(String param1) {
        return true;
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return true;
    }

    @Override
    public String getSignature() {
        String v1 = ((GroupNodeRef)this.userObject).getName();
        return StringUtils.isNumeric(v1) ? "(default package)" : "package " + v1;
    }

    public boolean isDefaultPackage() {
        return StringUtils.isNumeric(((GroupNodeRef)this.userObject).getName());
    }
}

