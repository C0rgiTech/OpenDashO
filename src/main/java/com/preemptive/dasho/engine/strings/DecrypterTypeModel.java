package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.AttributeContainer3;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.project.model.FieldTypeProperty;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.project.model.SimpleSupertypeClassesType;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.DecrypterType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;

public final class DecrypterTypeModel
extends ClassModel<SimpleSupertypeClassesType> {
    private boolean regex;
    private String excludedPackages;
    private List<String> excludedPackagePrefixes;

    public DecrypterTypeModel(DecrypterType param1) {
        super(new SimpleSupertypeClassesType(param1.getName(), param1.getModifiers(), true));
        this.setName(param1.getName());
        this.setModifierText(param1.getModifiers());
        this.setRegex(param1.isRegex());
        this.setExcludedPackages(param1.getExcludedPackages());
    }

    @Override
    public FieldTypeProperty createField(String param1, String param2, String param3) {
        return null;
    }

    @Override
    public JavaTypeProperty createMethod(String param1, String param2, String param3, String param4) {
        return null;
    }

    public void setRegex(boolean param1) {
        this.regex = param1;
        this.invalidateIgnoredCache();
    }

    @Override
    public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
        return Collections.emptyList();
    }

    @Override
    public AttributeContainer3 getRuleKind() {
        return null;
    }

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public boolean isInterface() {
        return this.regex;
    }

    public boolean isExcludedPackage(String param1) {
        boolean v2 = false;
        for (String v4 : this.excludedPackagePrefixes) {
            if (!param1.startsWith(v4)) continue;
            v2 = true;
            break;
        }
        return v2;
    }

    public String getExcludedPackages() {
        return this.excludedPackages;
    }

    public void setExcludedPackages(String param1) {
        this.parseExcludedPackages(param1);
    }

    private final void parseExcludedPackages(String param1) {
        ArrayList<String> v2 = new ArrayList<String>();
        if (param1 != null) {
            if ((param1 = param1.trim()).length() == 0) {
                param1 = " ";
            }
            StringTokenizer v3 = new StringTokenizer(param1, ",");
            while (v3.hasMoreElements()) {
                String v4 = ((String)v3.nextElement()).trim();
                if (v4.length() <= 0) continue;
                if (!v4.endsWith(".")) {
                    v4 = v4 + ".";
                }
                v2.add(v4);
            }
        }
        this.excludedPackages = param1;
        this.excludedPackagePrefixes = v2;
    }

    public String getDescription() {
        StringBuilder v1 = new StringBuilder(this.toString());
        if (this.excludedPackages != null && this.excludedPackages.trim().length() > 0) {
            v1.append(" (Excluding classes in packages: ").append(this.excludedPackages.trim()).append(")");
        }
        return v1.toString().trim();
    }

    @Override
    public AnnotationExpression getJavaType() {
        return null;
    }
}
