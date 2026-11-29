package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.ClassNameSetParser;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.SupertypeAware;
import java.util.Set;

public abstract class AttributeSetElement<T>
implements AttributeContainer3 {
    private static final ClassNameSetParser ATTRIBUTE_PARSER = new ClassNameSetParser();
    public T element;

    public AttributeSetElement(T param1) {
        this.element = param1;
    }

    @Override
    public Set<PatternSpec> getAttributeNames() {
        return ATTRIBUTE_PARSER.parse(this.getSupertype(), this.isRegex());
    }

    @Override
    public boolean containsAttribute(SupertypeAware param1) {
        return param1.containsAllTypes(this.getAttributeNames());
    }
}

