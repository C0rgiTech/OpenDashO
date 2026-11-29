package com.preemptive.dasho;

import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.InfoModule;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.StringUtils;
import javax.swing.tree.DefaultTreeModel;

public final class ModuleTreeNode
extends RuleTreeNode<InfoModule> {
    public static final String DEFAULT_MODULE_LABEL = "(default module)";
    private final String moduleName;

    public ModuleTreeNode(DefaultTreeModel param1, InfoModule param2, String param3) {
        super(param1, param2, true, ClassIconRegistry.PACKAGE_ICON);
        this.moduleName = param3;
    }

    public ModuleTreeNode(DefaultTreeModel param1, String param2, String param3) {
        this(param1, new InfoModule(param3), param2);
    }

    @Override
    public String toString() {
        return StringUtils.isNumeric(this.moduleName) ? "(default module)" : this.moduleName;
    }

    @Override
    public String getDisplayText() {
        return ((InfoModule)this.userObject).getName();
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
        String v1 = ((InfoModule)this.userObject).getName();
        return StringUtils.isNumeric(v1) ? "(default module)" : "module " + v1;
    }

    public boolean isDefaultModule() {
        return StringUtils.isNumeric(((InfoModule)this.userObject).getName());
    }
}

