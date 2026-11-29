package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.ClassModelInfo;
import com.preemptive.dasho.gui.controls.GroupNodeRef;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;

public class RuleFilter {
    private final boolean showGlobalRules;
    private final boolean showLocalRules;
    private final boolean showInheritedRules;
    private final boolean showHiddenRules;
    public static final RuleFilter NONE = new RuleFilter(false, false, false, false);
    public static final RuleFilter INHERITED_ONLY = new RuleFilter(false, false, true, false);

    public RuleFilter(boolean param1, boolean param2) {
        this(param1, param2, true, true);
    }

    public RuleFilter(boolean param1, boolean param2, boolean param3, boolean param4) {
        this.showGlobalRules = param1;
        this.showLocalRules = param2;
        this.showInheritedRules = param3;
        this.showHiddenRules = param4;
    }

    public final boolean isShowGlobalRules() {
        return this.showGlobalRules;
    }

    public final boolean isShowLocalRules() {
        return this.showLocalRules;
    }

    public final boolean isShowInheritedRules() {
        return this.showInheritedRules;
    }

    public boolean acceptResource(GroupNodeRef param1) {
        return true;
    }

    public boolean includeClass(ClassModelInfo param1) {
        return true;
    }

    public boolean accept(RuleCheckDescriptor param1) {
        return true;
    }
}
