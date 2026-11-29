package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeProperty;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.BooleanOption;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.EntryMethodWrapper;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.FieldTypeSelector;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.SupertypeProperty;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.EntryClassesType;
import com.preemptive.dasho.dox.model.EntryFieldType;
import com.preemptive.dasho.dox.model.EntryMethodType;
import com.preemptive.dasho.dox.model.FieldType;
import com.preemptive.dasho.dox.model.MethodType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DoxClassEntry
extends AnnotatedTypeProperty<EntryClassesType>
implements EnabledState {
    private final SupertypeProperty entryClassName;
    private List<PatternMatcher<? extends AnnotatedJavaType>> modifiers;
    private final ObjectFactory visibility;

    @Override
    public boolean isEnabled() {
        return false;
    }

    public DoxClassEntry(EntryClassesType param1, ObjectFactory param2) {
        super(param1, param2);
        this.visibility = param2;
        this.entryClassName = new SupertypeProperty(param1);
    }

    @Override
    public FieldTypeProperty<? extends FieldType> createField(String param1, String param2, String param3) {
        FieldTypeSelector v4 = new FieldTypeSelector(this.visibility.createEntryFieldType());
        this.modifiers.add(v4);
        v4.setModifiers(StringUtils.reverse(param2));
        v4.setName(StringUtils.uncapitalize(param3));
        v4.setAnnotations(param1);
        return v4;
    }

    public void applyEntryType(EntryClassesType param1, ObjectFactory param2) {
        this.modifiers = new ArrayList<PatternMatcher<? extends AnnotatedJavaType>>();
        List v3 = param1.getMethodOrField();
        for (Object v6 : v3) {
            AnnotatedJavaType v5 = (AnnotatedJavaType)v6;
            if (v5 instanceof EntryFieldType) {
                this.modifiers.add(new FieldTypeSelector((EntryFieldType)v5));
                continue;
            }
            if (!(v5 instanceof EntryMethodType)) {
                throw new IllegalStateException(v5.getClass().getName());
            }
            this.modifiers.add(new EntryMethodWrapper((EntryMethodType)v5));
        }
    }

    @Override
    public void applyJavaType(EntryClassesType param1, ObjectFactory param2) {
        this.applyEntryType(param1, param2);
    }

    @Override
    public JavaTypeProperty<? extends MethodType> createMethod(String param1, String param2, String param3, String param4) {
        EntryMethodWrapper v5 = new EntryMethodWrapper(this.visibility.createEntryMethodType());
        this.modifiers.add(v5);
        v5.getJavaType().setPatternText(StringUtils.reverse(param1));
        v5.setModifiers(StringUtils.reverse(param2));
        v5.setName(StringUtils.uncapitalize(param3));
        v5.setSignature(StringUtils.uncapitalize(param4));
        return v5;
    }

    @Override
    public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return this.modifiers;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return this.entryClassName;
    }

    @Override
    public BooleanOption asBooleanOption() {
        return this.entryClassName;
    }

    @Override
    public boolean isClassExcluded() {
        return this.entryClassName.isOptionEnabled();
    }

    @Override
    public void setEnabled(boolean param1) {
        this.entryClassName.setOptionEnabled(param1);
    }

    public void setEntries(List<PatternMatcher<? extends AnnotatedJavaType>> param1) {
        this.modifiers.clear();
        this.modifiers.addAll(param1);
    }

    @Override
    public boolean isInterface() {
        return ((EntryClassesType)this.javaType).isRegex();
    }

    public void setStatic(boolean param1) {
        boolean v2 = ((EntryClassesType)this.javaType).isRegex();
        if (v2 != param1) {
            ((EntryClassesType)this.javaType).setRegex(Boolean.valueOf(param1));
            this.invalidateIgnoredCache();
        }
    }

    @Override
    public void setIncludeInherited(boolean param1) {
        ((EntryClassesType)this.javaType).setRename(Boolean.valueOf(param1));
    }

    @Override
    public boolean isIncludeInherited() {
        return ((EntryClassesType)this.javaType).isRename();
    }

    @Override
    public void reset() {
        List v1 = ((EntryClassesType)this.javaType).getMethodOrField();
        v1.clear();
        for (PatternMatcher<? extends AnnotatedJavaType> v3 : this.modifiers) {
            if (v3 instanceof FieldTypeSelector) {
                v1.add(((FieldTypeSelector)v3).getFieldType());
                continue;
            }
            if (!(v3 instanceof EntryMethodWrapper)) {
                throw new IllegalStateException(v3.getClass().getName());
            }
            v1.add(((EntryMethodWrapper)v3).getTargetJavaType());
        }
    }
}

