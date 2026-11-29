package com.preemptive.dasho;

import com.preemptive.dasho.AttributeSetElement;
import com.preemptive.dasho.BooleanOption;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.EntryClassesType;

public class SupertypeProperty
extends AttributeSetElement<EntryClassesType>
implements BooleanOption {
    public SupertypeProperty(EntryClassesType param1) {
        super(param1);
    }

    @Override
    @NonNull
    public String getSupertype() {
        return StringUtils.uncapitalize(((EntryClassesType)this.element).getSupertype());
    }

    @Override
    public void setSupertype(String param1) {
        ((EntryClassesType)this.element).setSupertype(StringUtils.reverse(param1));
    }

    @Override
    public boolean isRegex() {
        return ((EntryClassesType)this.element).isRegex();
    }

    @Override
    public boolean isOptionEnabled() {
        return ((EntryClassesType)this.element).isSelectsClass();
    }

    @Override
    public void setOptionEnabled(boolean param1) {
        ((EntryClassesType)this.element).setSelectsClass(Boolean.valueOf(param1));
    }
}

