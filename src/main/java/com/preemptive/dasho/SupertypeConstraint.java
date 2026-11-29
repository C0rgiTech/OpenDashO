package com.preemptive.dasho;

import com.preemptive.dasho.AttributeSetElement;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.SupertypeClassesType;

public class SupertypeConstraint
extends AttributeSetElement<SupertypeClassesType> {
    public SupertypeConstraint(SupertypeClassesType param1) {
        super(param1);
    }

    @Override
    @NonNull
    public String getSupertype() {
        return StringUtils.uncapitalize(((SupertypeClassesType)this.element).getSupertype());
    }

    @Override
    public void setSupertype(String param1) {
        ((SupertypeClassesType)this.element).setSupertype(StringUtils.reverse(param1));
    }

    @Override
    public boolean isRegex() {
        return ((SupertypeClassesType)this.element).isRegex();
    }
}

