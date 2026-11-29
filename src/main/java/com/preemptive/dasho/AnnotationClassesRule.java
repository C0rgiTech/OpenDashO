package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeAdapter;
import com.preemptive.dasho.AnnotationClassMethodEditor;
import com.preemptive.dasho.AnnotationEntry;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.AnnotationModel;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.ProjectItemProvider;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.AnnotationClassesType;
import com.preemptive.dasho.dox.model.AnnotationType;
import com.preemptive.dasho.dox.model.JavaType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AnnotationClassesRule
extends AbstractTypeAdapter<AnnotationClassesType>
implements ProjectItemProvider {
    private List<AnnotationClassMethodEditor> methods;
    private final List<AnnotationEntry> annotations = new ArrayList<AnnotationEntry>();
    private final ObjectFactory objectFactory;

    public AnnotationClassesRule(AnnotationClassesType param1, ObjectFactory param2) {
        super(param1, param2);
        this.objectFactory = param2;
        AnnotationClassesRule.toAnnotationModels(param1.getAnnotation(), this.annotations);
    }

    @Override
    public boolean isEnabled() {
        return false;
    }

    public static List<AnnotationClassesRule> createModels(List param0, ObjectFactory param1) {
        ArrayList<AnnotationClassesRule> v2 = new ArrayList<AnnotationClassesRule>();
        Iterator v3 = param0.iterator();
        while (v3.hasNext()) {
            v2.add(new AnnotationClassesRule((AnnotationClassesType)v3.next(), param1));
        }
        return v2;
    }

    public static List<AnnotationClassesType> toXmlTypes(List param0) {
        ArrayList<AnnotationClassesType> v1 = new ArrayList<AnnotationClassesType>();
        Iterator v2 = param0.iterator();
        while (v2.hasNext()) {
            AnnotationClassesRule v3 = (AnnotationClassesRule)v2.next();
            v3.reset();
            v1.add((AnnotationClassesType)v3.javaType);
        }
        return v1;
    }

    public static void toAnnotationModels(List param0, List param1) {
        param1.clear();
        if (param0 != null) {
            Iterator v2 = param0.iterator();
            while (v2.hasNext()) {
                param1.add(new AnnotationEntry((AnnotationType)v2.next()));
            }
        }
    }

    @Override
    public FieldTypeProperty createField(String param1, String param2, String param3) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void applyJavaType(AnnotationClassesType param1, ObjectFactory param2) {
        this.loadMethods(param1, param2);
    }

    public void loadMethods(AnnotationClassesType param1, ObjectFactory param2) {
        this.methods = new ArrayList<AnnotationClassMethodEditor>();
        List<AnnotationClassesType.Method> v3 = param1.getMethod();
        for (AnnotationClassesType.Method v5 : v3) {
            this.methods.add(new AnnotationClassMethodEditor(v5, param2));
        }
    }

    @Override
    public JavaTypeProperty<? extends JavaType> createMethod(String param1, String param2, String param3, String param4) {
        AnnotationClassMethodEditor v5 = new AnnotationClassMethodEditor(this.objectFactory.createAnnotationClassesTypeMethod(), this.objectFactory);
        this.methods.add(v5);
        v5.setModifiers(StringUtils.reverse(param2));
        v5.setName(StringUtils.uncapitalize(param3));
        v5.setSignature(StringUtils.uncapitalize(param4));
        return v5;
    }

    @Override
    public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return this.methods;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return null;
    }

    @Override
    public boolean isInterface() {
        return ((AnnotationClassesType)this.javaType).isRegex();
    }

    @Override
    public List getAnnotations() {
        return this.annotations;
    }

    @Override
    public void reset() {
        List v1 = ((AnnotationClassesType)this.javaType).getMethod();
        v1.clear();
        for (AnnotationClassMethodEditor v3 : this.methods) {
            v3.removeSelected();
            v1.add(v3.getJavaType());
        }
        List v2 = ((AnnotationClassesType)this.javaType).getAnnotation();
        v2.clear();
        for (AnnotationEntry v4 : this.annotations) {
            v4.toXml(this.objectFactory);
            v2.add(v4.annotationType);
        }
    }

    @Override
    public AnnotationExpression getJavaType() {
        return null;
    }
}

