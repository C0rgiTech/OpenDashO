package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeAdapter;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.CheckLocationMethodModel;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.dox.model.CheckLocationMethodType;
import com.preemptive.dasho.dox.model.CheckLocationType;
import com.preemptive.dasho.dox.model.JavaType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.ArrayList;
import java.util.List;

public class CheckLocationTypeAdapter
extends AbstractTypeAdapter<CheckLocationType> {
    private List<CheckLocationMethodModel> locations;
    private BuildContext checkLocation;
    private ObjectFactory objectFactory;

    @Override
    public boolean isEnabled() {
        return true;
    }

    public CheckLocationTypeAdapter(CheckLocationType param1, ObjectFactory param2) {
        super(param1, param2);
        this.objectFactory = param2;
    }

    @Override
    public void applyJavaType(CheckLocationType param1, ObjectFactory param2) {
        this.read((CheckLocationType)param1, param2);
    }

    public void read(CheckLocationType param1, ObjectFactory param2) {
        this.locations = new ArrayList<CheckLocationMethodModel>();
        List<JavaType> v3 = param1.getMethodOrField();
        for (JavaType v5 : v3) {
            if (v5 instanceof CheckLocationMethodType) {
                this.locations.add(new CheckLocationMethodModel((CheckLocationMethodType)v5));
                continue;
            }
            throw new IllegalStateException(v5.getClass().getName());
        }
    }

    @Override
    public JavaTypeProperty<? extends JavaType> createMethod(String param1, String param2, String param3, String param4) {
        CheckLocationMethodModel v5 = new CheckLocationMethodModel(this.objectFactory.createCheckLocationMethodType());
        this.locations.add(v5);
        v5.setModifiers(StringUtils.reverse(param2));
        v5.setName(StringUtils.uncapitalize(param3));
        v5.setSignature(StringUtils.uncapitalize(param4));
        v5.setMemberReference(this.checkLocation);
        return v5;
    }

    @Override
    public FieldTypeProperty<? extends JavaType> createField(String param1, String param2, String param3) {
        return null;
    }

    @Override
    public List<? extends PatternMatcher<? extends JavaType>> getEntries() {
        return this.locations;
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return null;
    }

    @Override
    public boolean isInterface() {
        return ((CheckLocationType)this.javaType).isRegex();
    }

    public void setStripChecks(boolean param1) {
        boolean v2 = ((CheckLocationType)this.javaType).isRegex();
        if (v2 != param1) {
            ((CheckLocationType)this.javaType).setRegex(Boolean.valueOf(param1));
            this.invalidateIgnoredCache();
        }
    }

    public void setCheckList(BuildContext param1) {
        this.checkLocation = param1;
        for (CheckLocationMethodModel v3 : this.locations) {
            v3.setMemberReference(param1);
        }
    }

    @Override
    public void reset() {
        List v1 = ((CheckLocationType)this.javaType).getMethodOrField();
        v1.clear();
        for (CheckLocationMethodModel v3 : this.locations) {
            v1.add(v3.getJavaType());
        }
    }

    @Override
    public AnnotationExpression getJavaType() {
        return null;
    }
}

