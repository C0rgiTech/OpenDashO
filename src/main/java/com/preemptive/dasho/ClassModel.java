package com.preemptive.dasho;

import com.preemptive.dasho.AbstractPatternRule;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.dox.model.JavaType;
import java.util.ArrayList;
import java.util.List;

public abstract class ClassModel<T extends JavaType>
extends AbstractPatternRule<T> {
    public ClassModel(T param1) {
        super(param1);
    }

    public void setName(String param1) {
        this.javaType.setName(param1);
        this.invalidateIgnoredCache();
    }

    public String getSimpleName() {
        String v1 = this.getName();
        if (v1 == null) {
            return "";
        }
        int v2 = this.getNameIndex(v1);
        if (v2 != -1) {
            return v1.substring(v2 + 1);
        }
        return v1;
    }

    public String getSignatureName() {
        String v1 = this.getName();
        if (v1 == null) {
            return "";
        }
        int v2 = this.getNameIndex(v1);
        if (v2 != -1) {
            return v1.substring(0, v2);
        }
        return "";
    }

    private final int getNameIndex(String param1) {
        int v2 = param1.lastIndexOf(46);
        if (v2 == -1) {
            v2 = param1.lastIndexOf(47);
        }
        return v2;
    }

    public void setModifierText(String param1) {
        this.javaType.setModifiers(param1);
    }

    public abstract JavaTypeProperty<? extends JavaType> createMethod(String var1, String var2, String var3, String var4);

    public abstract FieldTypeProperty<? extends JavaType> createField(String var1, String var2, String var3);

    public List<JavaTypeProperty<?>> getAnnotations() {
        ArrayList v1 = new ArrayList();
        List<? extends PatternMatcher<? extends JavaType>> v2 = this.getEntries();
        if (v2 != null) {
            for (PatternMatcher<? extends JavaType> v4 : v2) {
                if (!(v4 instanceof JavaTypeProperty)) continue;
                v1.add((JavaTypeProperty)v4);
            }
        }
        return v1;
    }

    public List<FieldTypeProperty<?>> getAttributes() {
        ArrayList v1 = new ArrayList();
        List<? extends PatternMatcher<? extends JavaType>> v2 = this.getEntries();
        if (v2 != null) {
            for (PatternMatcher<? extends JavaType> v4 : v2) {
                if (!(v4 instanceof FieldTypeProperty)) continue;
                v1.add((FieldTypeProperty)v4);
            }
        }
        return v1;
    }
}

