package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.ModuleTreeNode;
import com.preemptive.dasho.PackageTreeNode2;
import com.preemptive.dasho.RuleTreeNode;
import javax.swing.tree.DefaultTreeModel;

public class TreeNodeFactory
extends RuleTreeNode<String> {
    private String packageName;
    private String moduleName;
    private String className;
    private String methodName;

    public static TreeNodeFactory createPackageNode(DefaultTreeModel param0, String param1) {
        if (param1.isEmpty()) {
            param1 = PackageTreeNode2.DEFAULT_PACKAGE_LABEL;
        }
        return new TreeNodeFactory(param0, "package", param1, null, param1, true);
    }

    public static TreeNodeFactory createModuleNode(DefaultTreeModel param0, String param1) {
        if (param1.isEmpty()) {
            param1 = ModuleTreeNode.DEFAULT_MODULE_LABEL;
        }
        return new TreeNodeFactory(param0, "module", param1, null, param1, true);
    }

    public static TreeNodeFactory createClassNode(DefaultTreeModel param0, String param1, String param2) {
        String v3 = param1.isEmpty() ? param2 : param1 + "." + param2;
        return new TreeNodeFactory(param0, "class", v3, null, param2, true);
    }

    public static TreeNodeFactory createMethodNode(DefaultTreeModel param0, String param1, String param2) {
        return new TreeNodeFactory(param0, "method", param1, param2, param1 + "(" + param2 + ")", false);
    }

    private TreeNodeFactory(DefaultTreeModel param1, String param2, String param3, String param4, String param5, boolean param6) {
        super(param1, param5, param6, ClassIconRegistry.MISSING_NODE_ICON);
        this.methodName = param2;
        this.packageName = param3;
        this.moduleName = param5;
        this.className = param4;
    }

    public String getClassName() {
        return this.packageName;
    }

    public String getPackageName() {
        return this.className;
    }

    @Override
    public String toString() {
        return this.moduleName;
    }

    @Override
    public String getDisplayText() {
        return this.moduleName;
    }

    @Override
    public boolean matches(String param1) {
        return false;
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return false;
    }

    @Override
    public String getSignature() {
        return String.format("This %s is in the configuration but was not found in the inputs.", this.methodName);
    }

    public String getMethodDescriptor() {
        return this.methodName;
    }
}

