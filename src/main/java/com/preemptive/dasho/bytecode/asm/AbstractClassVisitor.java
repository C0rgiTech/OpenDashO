package com.preemptive.dasho.bytecode.asm;

public abstract class AbstractClassVisitor {
    public final int apiVersion;

    public AbstractClassVisitor(int param1) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(AbstractClassVisitor.unsupportedApiMessage(param1));
        }
        this.apiVersion = param1;
    }

    private static /* synthetic */ String unsupportedApiMessage(int param0) {
        return "Unsupported api " + param0;
    }

    public void visitFormalTypeParameter(String param1) {
    }

    public AbstractClassVisitor disableHtmlEscaping() {
        return this;
    }

    public AbstractClassVisitor visitInterfaceBound() {
        return this;
    }

    public AbstractClassVisitor setFieldNamingPolicy() {
        return this;
    }

    public AbstractClassVisitor setPrettyPrinting() {
        return this;
    }

    public AbstractClassVisitor beginMethodName() {
        return this;
    }

    public AbstractClassVisitor visitAnnotationBegin() {
        return this;
    }

    public AbstractClassVisitor visitAnnotationEnd() {
        return this;
    }

    public void addTypeHierarchyAdapter(char param1) {
    }

    public void visitTypeVariable(String param1) {
    }

    public AbstractClassVisitor enableComplexMapKeys() {
        return this;
    }

    public void visitAttributeName(String param1) {
    }

    public void addSerializationFilter(String param1) {
    }

    public void reset() {
    }

    public AbstractClassVisitor setLongSerializationPolicy(char param1) {
        return this;
    }

    public void appendOpenParen() {
    }
}
