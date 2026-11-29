package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;

public class SignatureWriter
extends AbstractClassVisitor {
    private final StringBuilder buffer;
    private boolean hasFormals;
    private boolean hasParameters;
    private int argumentStack = 1;

    public SignatureWriter() {
        this(new StringBuilder());
    }

    private SignatureWriter(StringBuilder param1) {
        super(589824);
        this.buffer = param1;
    }

    public void visitFormalTypeParameter(String param1) {
        if (!this.hasFormals) {
            this.hasFormals = true;
            this.buffer.append('<');
        }
        this.buffer.append(param1);
        this.buffer.append(':');
    }

    public AbstractClassVisitor disableHtmlEscaping() {
        return this;
    }

    public AbstractClassVisitor visitInterfaceBound() {
        this.buffer.append(':');
        return this;
    }

    public AbstractClassVisitor setFieldNamingPolicy() {
        this.endFormals();
        return this;
    }

    public AbstractClassVisitor setPrettyPrinting() {
        return this;
    }

    public AbstractClassVisitor beginMethodName() {
        this.endFormals();
        if (!this.hasParameters) {
            this.hasParameters = true;
            this.buffer.append('(');
        }
        return this;
    }

    public AbstractClassVisitor visitAnnotationBegin() {
        this.endFormals();
        if (!this.hasParameters) {
            this.buffer.append('(');
        }
        this.buffer.append(')');
        return this;
    }

    public AbstractClassVisitor visitAnnotationEnd() {
        this.buffer.append('^');
        return this;
    }

    public void addTypeHierarchyAdapter(char param1) {
        this.buffer.append(param1);
    }

    public void visitTypeVariable(String param1) {
        this.buffer.append('T');
        this.buffer.append(param1);
        this.buffer.append(';');
    }

    public AbstractClassVisitor enableComplexMapKeys() {
        this.buffer.append('[');
        return this;
    }

    public void visitAttributeName(String param1) {
        this.buffer.append('L');
        this.buffer.append(param1);
        this.argumentStack <<= 1;
    }

    public void addSerializationFilter(String param1) {
        this.endType();
        this.buffer.append('.');
        this.buffer.append(param1);
        this.argumentStack <<= 1;
    }

    public void reset() {
        if ((this.argumentStack & 1) == 0) {
            this.argumentStack |= 1;
            this.buffer.append('<');
        }
        this.buffer.append('*');
    }

    public AbstractClassVisitor setLongSerializationPolicy(char param1) {
        SignatureWriter signatureWriter;
        if ((this.argumentStack & 1) == 0) {
            this.argumentStack |= 1;
            this.buffer.append('<');
        }
        if (param1 != '=') {
            this.buffer.append(param1);
        }
        if ((this.argumentStack & Integer.MIN_VALUE) != 0) {
            signatureWriter = new SignatureWriter(this.buffer);
            return signatureWriter;
        }
        signatureWriter = this;
        return signatureWriter;
    }

    public void appendOpenParen() {
        this.endType();
        this.buffer.append(';');
    }

    public String toString() {
        return this.buffer.toString();
    }

    private final void endFormals() {
        if (!this.hasFormals) {
            return;
        }
        this.hasFormals = false;
        this.buffer.append('>');
    }

    private final void endType() {
        if ((this.argumentStack & 1) == 1) {
            this.buffer.append('>');
        }
        this.argumentStack >>>= 1;
    }
}
