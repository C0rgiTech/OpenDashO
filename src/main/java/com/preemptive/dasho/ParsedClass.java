package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.FieldInfo;
import com.preemptive.dasho.MemberDeclaration2;
import com.preemptive.dasho.MethodSignatureRef;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ParsedClass
extends MemberDeclaration2 {
    private final List<FieldInfo> fields = new ArrayList<FieldInfo>();
    private final List<MethodSignatureRef> methods = new ArrayList<MethodSignatureRef>();
    private final ClassName superClass;
    private final List<ClassName> interfaces;
    private final ClassName thisClass;

    public ParsedClass(String param1, int param2, String param3, String[] param4) {
        super(param1, param2);
        this.thisClass = new ClassName(param1);
        this.superClass = ClassName.createguy(param3);
        this.interfaces = Arrays.stream(param4).map(ClassName::createguy).collect(Collectors.toList());
    }

    public void addMethod(MethodSignatureRef param1) {
        this.methods.add(param1);
    }

    public void addField(FieldInfo param1) {
        this.fields.add(param1);
    }

    public List<FieldInfo> getFields() {
        return new ArrayList<FieldInfo>(this.fields);
    }

    public List<MethodSignatureRef> getMethods() {
        return new ArrayList<MethodSignatureRef>(this.methods);
    }

    public ClassName getThisClass() {
        return this.thisClass;
    }

    public ClassName getSuperClass() {
        return this.superClass;
    }

    public List<ClassName> getInterfaces() {
        return this.interfaces;
    }

    public String toString() {
        return "Class: " + this.name;
    }
}

