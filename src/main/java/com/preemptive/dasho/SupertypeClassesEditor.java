package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotatedTypeProperty;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.EntryFieldWrapper;
import com.preemptive.dasho.FieldMemberEditor;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.SupertypeConstraint;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.FieldType;
import com.preemptive.dasho.dox.model.MethodType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.SupertypeClassesType;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class SupertypeClassesEditor<T extends SupertypeClassesType>
extends AnnotatedTypeProperty<T> {
    private AttributeContainer3 classReferenceFactory;
    private AnnotationExpression typeHierarchy;
    public final ObjectFactory objectFactory;
    public List<PatternMatcher<? extends AnnotatedJavaType>> supertypeEntries;

    public SupertypeClassesEditor(T param1, ObjectFactory param2) {
        super(param1, param2);
        this.objectFactory = param2;
        this.classReferenceFactory = new SupertypeConstraint((SupertypeClassesType)param1);
        this.typeHierarchy = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public void applyJavaType(SupertypeClassesType param1, ObjectFactory param2) {
        this.initialize(param1, param2);
    }

    public final void initialize(SupertypeClassesType param1, ObjectFactory param2) {
        this.supertypeEntries = new ArrayList<PatternMatcher<? extends AnnotatedJavaType>>();
        List v3 = param1.getMethodOrField();
        Iterator v4 = v3.iterator();
        boolean bl = true;
        AnnotatedJavaType v5 = null;
        block0: while (true) {
            if (!bl) {
                this.supertypeEntries.add(new FieldMemberEditor((FieldType)v5));
            }
            else {
                bl = false;
            }
            while (true) {
                if (!v4.hasNext()) {
                    return;
                }
                v5 = (AnnotatedJavaType)v4.next();
                if (v5 instanceof FieldType) continue block0;
                if (!(v5 instanceof MethodType)) {
                    throw new IllegalStateException(v5.getClass().getName());
                }
                this.supertypeEntries.add(new EntryFieldWrapper((MethodType)v5));
            }
        }
    }

    @Override
    public JavaTypeProperty<? extends MethodType> createMethod(String param1, String param2, String param3, String param4) {
        EntryFieldWrapper v5 = new EntryFieldWrapper(this.objectFactory.createMethodType());
        this.supertypeEntries.add(v5);
        v5.setSignature2(StringUtils.reverse(param1));
        v5.setModifiers(StringUtils.reverse(param2));
        v5.setName(StringUtils.uncapitalize(param3));
        v5.setSignature(StringUtils.uncapitalize(param4));
        return v5;
    }

    @Override
    public FieldTypeProperty<? extends FieldType> createField(String param1, String param2, String param3) {
        FieldMemberEditor v4 = new FieldMemberEditor(this.objectFactory.createFieldType());
        this.supertypeEntries.add(v4);
        v4.setAnnotations(StringUtils.reverse(param1));
        v4.setModifiers(StringUtils.reverse(param2));
        v4.setName(StringUtils.uncapitalize(param3));
        return v4;
    }

    @Override
    public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return this.supertypeEntries;
    }

    @Override
    public void reset() {
        PatternMatcher<? extends AnnotatedJavaType> v3;
        List v1 = ((SupertypeClassesType)this.javaType).getMethodOrField();
        v1.clear();
        Iterator<PatternMatcher<? extends AnnotatedJavaType>> v2 = this.supertypeEntries.iterator();
        while (true) {
            if (!v2.hasNext()) {
                return;
            }
            v3 = v2.next();
            if (v3 instanceof FieldMemberEditor) {
                v1.add(((FieldMemberEditor)v3).getJavaType());
                continue;
            }
            if (!(v3 instanceof EntryFieldWrapper)) break;
            v1.add(((EntryFieldWrapper)v3).getJavaType());
        }
        throw new IllegalStateException(v3.getClass().getName());
    }

    @Override
    public boolean isInterface() {
        return ((SupertypeClassesType)this.javaType).isRegex();
    }

    @Override
    public void setEnabled(boolean param1) {
        boolean v2 = ((SupertypeClassesType)this.javaType).isRegex();
        if (v2 != param1) {
            ((SupertypeClassesType)this.javaType).setRegex(Boolean.valueOf(param1));
            this.invalidateIgnoredCache();
        }
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.typeHierarchy;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return this.classReferenceFactory;
    }
}

