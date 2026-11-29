package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.InjectionPlan;
import java.util.StringTokenizer;

public class FieldItem {
    private ClassName typeName;
    private String name;
    private final String descriptor;
    private final int accessFlags;
    private final int signatureFlags;
    private final int innerClassFlags;
    private final int deprecatedFlags;
    private ClassInfo owner;
    private InjectionPlan value;

    public FieldItem(String param1) {
        StringTokenizer v2 = new StringTokenizer(param1, "+");
        this.typeName = new ClassName(v2.nextElement().toString());
        this.name = v2.nextElement().toString();
        this.descriptor = v2.nextElement().toString();
        this.accessFlags = Integer.parseInt(v2.nextElement().toString());
        this.signatureFlags = Integer.parseInt(v2.nextElement().toString());
        this.innerClassFlags = Integer.parseInt(v2.nextElement().toString());
        this.deprecatedFlags = Integer.parseInt(v2.nextElement().toString());
    }

    public FieldItem(String param1, int param2, int param3, int param4, int param5, InjectionPlan param6) {
        this.descriptor = param1;
        this.accessFlags = param2;
        this.signatureFlags = param3;
        this.innerClassFlags = param4;
        this.deprecatedFlags = param5;
        this.value = param6;
    }

    public String getSignature() {
        return this.typeName.getInternalName() + "++" + this.name + "++" + this.descriptor + "++" + this.accessFlags + "++" + this.signatureFlags + "++" + this.innerClassFlags + "++" + this.deprecatedFlags + "\n";
    }

    public ClassName getTypeName() {
        return this.typeName;
    }

    public String getDescriptor() {
        return this.name;
    }

    public String getName() {
        return this.descriptor;
    }

    public int getAccessFlags() {
        return this.accessFlags;
    }

    public int getSignatureFlags() {
        return this.signatureFlags;
    }

    public int getInnerClassFlags() {
        return this.innerClassFlags;
    }

    public int getDeprecatedFlags() {
        return this.deprecatedFlags;
    }

    public ClassInfo getOwner() {
        return this.owner;
    }

    public void setOwner(ClassInfo param1) {
        this.owner = param1;
        this.typeName = new ClassName(param1.getOriginalName());
    }

    public InjectionPlan getValue() {
        return this.value;
    }

    public void setValue(InjectionPlan param1) {
        this.value = param1;
    }

    public void setTypeName(ClassName param1) {
        this.typeName = param1;
    }

    public void setName(String param1) {
        this.name = param1;
    }
}

