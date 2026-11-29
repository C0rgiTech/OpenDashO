package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeProperty;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.MemberSource;
import com.preemptive.dasho.NamedCheckable;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.FieldType;
import com.preemptive.dasho.dox.model.GlobalExcludeClassesType;
import com.preemptive.dasho.dox.model.MethodType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.Collections;
import java.util.List;

public class ExcludeClass
extends AnnotatedTypeProperty<GlobalExcludeClassesType> {
    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public boolean isExcludedFromOptimization() {
        return false;
    }

    public ExcludeClass(GlobalExcludeClassesType param1, ObjectFactory param2) {
        super(param1, param2);
    }

    public void writeToXml(GlobalExcludeClassesType param1, ObjectFactory param2) {
    }

    @Override
    public List<PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return Collections.emptyList();
    }

    @Override
    public boolean isInterface() {
        return ((GlobalExcludeClassesType)this.javaType).isRegex();
    }

    public void setInterface(boolean param1) {
        ((GlobalExcludeClassesType)this.javaType).setRegex(Boolean.valueOf(param1));
    }

    @Override
    public void reset() {
    }

    @Override
    public boolean isMethodExcluded(NamedCheckable param1) {
        return this.matchesType(param1.getClassDefinition());
    }

    @Override
    public boolean matchesFieldRule(MemberSource param1) {
        return this.matchesType(param1.getClassDefinition());
    }

    public boolean isExcludedFromRenaming() {
        return ((GlobalExcludeClassesType)this.javaType).isUpdateReferences();
    }

    public void setExcludedFromRenaming(boolean param1) {
        ((GlobalExcludeClassesType)this.javaType).setUpdateReferences(param1 ? Boolean.valueOf(true) : null);
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return null;
    }

    @Override
    public JavaTypeProperty<? extends MethodType> createMethod(String param1, String param2, String param3, String param4) {
        return null;
    }

    @Override
    public FieldTypeProperty<? extends FieldType> createField(String param1, String param2, String param3) {
        return null;
    }

    @Override
    public void applyJavaType(GlobalExcludeClassesType param1, ObjectFactory param2) {
        this.writeToXml(param1, param2);
    }
}

