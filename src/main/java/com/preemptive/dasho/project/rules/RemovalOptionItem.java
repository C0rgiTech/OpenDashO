package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;

public final class RemovalOptionItem {
    private final String label;
    private final UnusedMemberMode removalOption;
    public static RemovalOptionItem none = new RemovalOptionItem(ResourceBundleHelper.getString("RemovalOption.None"), UnusedMemberMode.NONE);
    public static RemovalOptionItem nonPublics = new RemovalOptionItem(ResourceBundleHelper.getString("RemovalOption.NonPublics"), UnusedMemberMode.UNUSED_NON_PUBLIC);
    public static RemovalOptionItem all = new RemovalOptionItem(ResourceBundleHelper.getString("RemovalOption.All"), UnusedMemberMode.UNUSED);

    public static RemovalOptionItem fromOption(UnusedMemberMode param0) {
        if (param0 == null || param0 == RemovalOptionItem.none.removalOption) {
            return none;
        }
        if (param0 == RemovalOptionItem.all.removalOption) {
            return all;
        }
        if (param0 == RemovalOptionItem.nonPublics.removalOption) {
            return nonPublics;
        }
        throw new IllegalStateException(param0.toString());
    }

    private RemovalOptionItem(String param1, UnusedMemberMode param2) {
        this.label = param1;
        this.removalOption = param2;
    }

    public String toString() {
        return this.label;
    }

    public final UnusedMemberMode getRemovalOption() {
        return this.removalOption;
    }
}
