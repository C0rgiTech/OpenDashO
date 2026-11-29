package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.project.rules.BooleanOption;
import com.preemptive.dasho.project.model.SupertypeClassesEditor;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.RenamingClassesType;

public class RenamingClassesOption
extends SupertypeClassesEditor<RenamingClassesType> {
    private RenamingClassesType excludeClassesType;

    public RenamingClassesOption(RenamingClassesType param1, ObjectFactory param2) {
        super(param1, param2);
        this.excludeClassesType = param1;
    }

    @Override
    public BooleanOption asBooleanOption() {
        return new BooleanOption(){

            @Override
            public boolean isOptionEnabled() {
                return RenamingClassesOption.this.isClassExcluded();
            }

            @Override
            public void setOptionEnabled(boolean param1) {
                RenamingClassesOption.this.setEnabled(param1);
            }
        };
    }

    @Override
    public boolean isClassExcluded() {
        return this.excludeClassesType.isExcludeclass();
    }

    @Override
    public void setEnabled(boolean param1) {
        super.setEnabled(param1);
        boolean v2 = this.excludeClassesType.isExcludeclass();
        if (v2 != param1) {
            this.excludeClassesType.setExcludeclass(Boolean.valueOf(param1));
        }
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}
