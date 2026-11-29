package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;
import com.preemptive.dasho.bytecode.asm.AbstractNameRemapper;
import java.util.ArrayList;

public class InnerClassNameBuilder
extends AbstractClassVisitor {
    private final AbstractClassVisitor className;
    private final AbstractNameRemapper nameBuilder;
    private ArrayList<String> innerNames = new ArrayList();

    public InnerClassNameBuilder(AbstractClassVisitor param1, AbstractNameRemapper param2) {
        this(589824, param1, param2);
    }

    public InnerClassNameBuilder(int param1, AbstractClassVisitor param2, AbstractNameRemapper param3) {
        super(param1);
        this.className = param2;
        this.nameBuilder = param3;
    }

    public void visitAttributeName(String param1) {
        this.innerNames.add(param1);
        this.className.visitAttributeName(this.nameBuilder.remapMethodName(param1));
    }

    public void addSerializationFilter(String param1) {
        ArrayList<String> arrayList = this.innerNames;
        String v2 = arrayList.remove(arrayList.size() - 1);
        String v3 = InnerClassNameBuilder.joinClassNames(v2, param1);
        this.innerNames.add(v3);
        String v4 = InnerClassNameBuilder.setName(this.nameBuilder.remapMethodName(v2));
        String v5 = this.nameBuilder.remapMethodName(v3);
        int v6 = v5.startsWith(v4) ? v4.length() : v5.lastIndexOf(36) + 1;
        this.className.addSerializationFilter(v5.substring(v6));
    }

    private static /* synthetic */ String joinClassNames(String param0, String param1) {
        return param0 + "$" + param1;
    }

    private static /* synthetic */ String setName(String param0) {
        return param0 + "$";
    }

    public void visitFormalTypeParameter(String param1) {
        this.className.visitFormalTypeParameter(param1);
    }

    public void visitTypeVariable(String param1) {
        this.className.visitTypeVariable(param1);
    }

    public AbstractClassVisitor enableComplexMapKeys() {
        this.className.enableComplexMapKeys();
        return this;
    }

    public void addTypeHierarchyAdapter(char param1) {
        this.className.addTypeHierarchyAdapter(param1);
    }

    public AbstractClassVisitor disableHtmlEscaping() {
        this.className.disableHtmlEscaping();
        return this;
    }

    public AbstractClassVisitor visitAnnotationEnd() {
        this.className.visitAnnotationEnd();
        return this;
    }

    public AbstractClassVisitor setPrettyPrinting() {
        this.className.setPrettyPrinting();
        return this;
    }

    public AbstractClassVisitor visitInterfaceBound() {
        this.className.visitInterfaceBound();
        return this;
    }

    public AbstractClassVisitor beginMethodName() {
        this.className.beginMethodName();
        return this;
    }

    public AbstractClassVisitor visitAnnotationBegin() {
        this.className.visitAnnotationBegin();
        return this;
    }

    public AbstractClassVisitor setFieldNamingPolicy() {
        this.className.setFieldNamingPolicy();
        return this;
    }

    public void reset() {
        this.className.reset();
    }

    public AbstractClassVisitor setLongSerializationPolicy(char param1) {
        this.className.setLongSerializationPolicy(param1);
        return this;
    }

    public void appendOpenParen() {
        this.className.appendOpenParen();
        ArrayList<String> arrayList = this.innerNames;
        arrayList.remove(arrayList.size() - 1);
    }
}
