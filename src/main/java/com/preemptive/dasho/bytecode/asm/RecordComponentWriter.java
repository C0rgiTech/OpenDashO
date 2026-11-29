package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.AnnotationWriter;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.AttributeSet;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.TypePath;

public final class RecordComponentWriter
extends RecordComponentVisitor {
    private final SymbolTable symbolTable;
    private final int nameIndex;
    private final int descriptorIndex;
    private int signatureIndex;
    private AnnotationWriter visibleAnnotations;
    private AnnotationWriter invisibleAnnotations;
    private AnnotationWriter visibleTypeAnnotations;
    private AnnotationWriter invisibleTypeAnnotations;
    private Attribute attributes;

    public RecordComponentWriter(SymbolTable param1, String param2, String param3, String param4) {
        super(589824);
        this.symbolTable = param1;
        this.nameIndex = param1.addUtf8Constant(param2);
        this.descriptorIndex = param1.addUtf8Constant(param3);
        if (param4 != null) {
            this.signatureIndex = param1.addUtf8Constant(param4);
        }
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (param2) {
            this.visibleAnnotations = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.visibleAnnotations);
            return this.visibleAnnotations;
        }
        this.invisibleAnnotations = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.invisibleAnnotations);
        return this.invisibleAnnotations;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.visibleTypeAnnotations = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.visibleTypeAnnotations);
            return this.visibleTypeAnnotations;
        }
        this.invisibleTypeAnnotations = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.invisibleTypeAnnotations);
        return this.invisibleTypeAnnotations;
    }

    public void visitAttribute(Attribute param1) {
        param1.nextAttribute = this.attributes;
        this.attributes = param1;
    }

    public void visitEnd() {
    }

    public final int computeSize() {
        int v1 = 6;
        v1 = 6 + Attribute.computeCommonAttributesSize(this.symbolTable, 0, this.signatureIndex);
        v1 += AnnotationWriter.computeTypeAnnotationsSize(this.visibleAnnotations, this.invisibleAnnotations, this.visibleTypeAnnotations, this.invisibleTypeAnnotations);
        if (this.attributes != null) {
            v1 += this.attributes.getSize(this.symbolTable);
        }
        return v1;
    }

    public final void putRecordComponentInfo(ByteVector param1) {
        param1.putShort(this.nameIndex).putShort(this.descriptorIndex);
        int v2 = 0;
        if (this.signatureIndex != 0) {
            v2 = 1;
        }
        if (this.visibleAnnotations != null) {
            ++v2;
        }
        if (this.invisibleAnnotations != null) {
            ++v2;
        }
        if (this.visibleTypeAnnotations != null) {
            ++v2;
        }
        if (this.invisibleTypeAnnotations != null) {
            ++v2;
        }
        if (this.attributes != null) {
            v2 += this.attributes.getCount();
        }
        param1.putShort(v2);
        Attribute.putCommonAttributes(this.symbolTable, 0, this.signatureIndex, param1);
        AnnotationWriter.putTypeAnnotations(this.symbolTable, this.visibleAnnotations, this.invisibleAnnotations, this.visibleTypeAnnotations, this.invisibleTypeAnnotations, param1);
        if (this.attributes == null) return;
        this.attributes.putAttributes(this.symbolTable, param1);
    }

    public final void putAttributes(AttributeSet param1) {
        param1.add(this.attributes);
    }
}
