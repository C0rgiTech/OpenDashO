package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.model.MemberDeclaration2;

public class MethodSignatureRef
extends MemberDeclaration2 {
    private String methodName;
    private String descriptor;

    public MethodSignatureRef(String param1, int param2, String param3) {
        super(param1, param2);
        this.parseSignature(param3);
    }

    private final void parseSignature(String param1) {
        int v2 = param1.indexOf(41);
        if (v2 < 1) {
            this.descriptor = "";
            this.methodName = "";
            return;
        }
        this.methodName = param1.substring(1, v2);
        this.descriptor = param1.substring(v2 + 1);
    }

    public String toString() {
        return "Method: " + this.name + "(" + this.methodName + ")" + this.descriptor;
    }

    public String getMethodName() {
        return this.methodName;
    }

    public String getDescriptor() {
        return this.descriptor;
    }
}
