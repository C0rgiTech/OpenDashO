package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyModel;
import com.preemptive.dasho.project.rules.RuleRowKind;

public abstract class PropertyEditorBase<T>
implements PropertyModel<T> {
    public final RuleRowKind propertyKind;

    public PropertyEditorBase(RuleRowKind param1) {
        this.propertyKind = param1;
    }

    @Override
    public int getPropertyType() {
        return this.propertyKind.getPriority();
    }

    @Override
    public boolean isEditable() {
        return this.propertyKind.isBooleanField();
    }

    @Override
    public boolean isMultiValued() {
        return this.propertyKind.isShown();
    }

    @Override
    public boolean isExclusive() {
        return this.propertyKind == RuleRowKind.SUPERTYPE;
    }

    @Override
    public boolean isExtensible() {
        return this.propertyKind.isTextInput();
    }
}
