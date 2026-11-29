package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.model.MemberDeclaration2;

public class FieldInfo
extends MemberDeclaration2 {
    private String fieldName;

    public FieldInfo(String param1, int param2, String param3) {
        super(param1, param2);
        this.fieldName = param3;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String toString() {
        return "Field: " + this.fieldName + " " + this.name;
    }
}
