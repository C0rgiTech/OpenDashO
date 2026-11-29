package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.PrimitiveTypeReference;
import com.preemptive.dasho.SimpleSupertypeClassesType;
import com.preemptive.dasho.SupertypeConstraint;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.FieldType;
import com.preemptive.dasho.dox.model.MethodType;
import com.preemptive.dasho.dox.model.SupertypeClassesType;
import java.util.ArrayList;
import java.util.List;

public class ProjectClass
extends ClassModel<SimpleSupertypeClassesType> {
    private final AttributeContainer3 supertypes;
    private final AnnotationExpression annotatedType;
    private List<PrimitiveTypeReference> methods = new ArrayList<PrimitiveTypeReference>();

    public ProjectClass(String param1) {
        super(new SimpleSupertypeClassesType(param1, null){

            @Override
            public void setModifiers(String param1) {
            }
        });
        this.supertypes = new SupertypeConstraint((SupertypeClassesType)this.javaType);
        this.annotatedType = new AnnotatedTypeMatchRule((AnnotatedJavaType)this.javaType);
    }

    @Override
    public JavaTypeProperty<? extends MethodType> createMethod(String param1, String param2, String param3, String param4) {
        PrimitiveTypeReference v5 = new PrimitiveTypeReference(this.getName(), param3, param4);
        this.methods.add(v5);
        return v5;
    }

    public void addMethod(PrimitiveTypeReference param1) {
        this.methods.add(param1);
    }

    @Override
    public FieldTypeProperty<? extends FieldType> createField(String param1, String param2, String param3) {
        throw new IllegalArgumentException("createField() No supported");
    }

    @Override
    public boolean isInterface() {
        return false;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return this.methods;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return this.supertypes;
    }

    public List<PrimitiveTypeReference> getMethods() {
        return this.methods;
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.annotatedType;
    }
}

