package com.preemptive.dasho;

import com.preemptive.dasho.BooleanOption;
import com.preemptive.dasho.SupertypeClassesEditor;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.RemovalExcludeClassesType;

public class RemovalExcludeClassesOption
extends SupertypeClassesEditor<RemovalExcludeClassesType> {
    private final RemovalExcludeClassesType excludeClassesType;

    public RemovalExcludeClassesOption(RemovalExcludeClassesType param1, ObjectFactory param2) {
        super(param1, param2);
        this.excludeClassesType = param1;
    }

    @Override
    public boolean isClassExcluded() {
        return this.excludeClassesType.isSelectsClass();
    }

    @Override
    public void setEnabled(boolean param1) {
        super.setEnabled(param1);
        boolean v2 = this.excludeClassesType.isSelectsClass();
        if (v2 != param1) {
            this.excludeClassesType.setSelectsClass(Boolean.valueOf(param1));
        }
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public BooleanOption asBooleanOption() {
        return new BooleanOption(){

            @Override
            public boolean isOptionEnabled() {
                return RemovalExcludeClassesOption.this.isClassExcluded();
            }

            @Override
            public void setOptionEnabled(boolean param1) {
                RemovalExcludeClassesOption.this.setEnabled(param1);
            }
        };
    }
}

