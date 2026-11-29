package org.objectweb.asm;

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.AnnotationWriter;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.AttributeSet;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.TypePath;

public final class FieldWriter
extends FieldVisitor {
    private final SymbolTable symbolTable;
    private final int accessFlags;
    private final int nameIndex;
    private final int descriptorIndex;
    private int signatureIndex;
    private int constantValueIndex;
    private AnnotationWriter lastVisibleAnnotation;
    private AnnotationWriter lastInvisibleAnnotation;
    private AnnotationWriter lastVisibleTypeAnnotation;
    private AnnotationWriter lastInvisibleTypeAnnotation;
    private Attribute firstAttribute;

    public FieldWriter(SymbolTable param1, int param2, String param3, String param4, String param5, Object param6) {
        super(589824);
        this.symbolTable = param1;
        this.accessFlags = param2;
        this.nameIndex = param1.addUtf8Constant(param3);
        this.descriptorIndex = param1.addUtf8Constant(param4);
        if (param5 != null) {
            this.signatureIndex = param1.addUtf8Constant(param5);
        }
        if (param6 == null) {
            return;
        }
        this.constantValueIndex = param1.addConstantValue((Object)param6).index;
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (param2) {
            this.lastVisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastVisibleAnnotation);
            return this.lastVisibleAnnotation;
        }
        this.lastInvisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastInvisibleAnnotation);
        return this.lastInvisibleAnnotation;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.lastVisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastVisibleTypeAnnotation);
            return this.lastVisibleTypeAnnotation;
        }
        this.lastInvisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastInvisibleTypeAnnotation);
        return this.lastInvisibleTypeAnnotation;
    }

    public void visitAttribute(Attribute param1) {
        param1.nextAttribute = this.firstAttribute;
        this.firstAttribute = param1;
    }

    public void visitEnd() {
    }

    public final int getSize() {
        int v1 = 8;
        if (this.constantValueIndex != 0) {
            this.symbolTable.addUtf8Constant("ConstantValue");
            v1 = 16;
        }
        v1 += Attribute.computeCommonAttributesSize(this.symbolTable, this.accessFlags, this.signatureIndex);
        v1 += AnnotationWriter.computeTypeAnnotationsSize(this.lastVisibleAnnotation, this.lastInvisibleAnnotation, this.lastVisibleTypeAnnotation, this.lastInvisibleTypeAnnotation);
        if (this.firstAttribute != null) {
            v1 += this.firstAttribute.getSize(this.symbolTable);
        }
        return v1;
    }

    public final void putFieldInfo(ByteVector param1) {
        boolean v2 = this.symbolTable.getMajorVersion() < 49;
        int v3 = v2 ? 4096 : 0;
        param1.putShort(this.accessFlags & ~v3).putShort(this.nameIndex).putShort(this.descriptorIndex);
        int v4 = 0;
        if (this.constantValueIndex != 0) {
            v4 = 1;
        }
        if ((this.accessFlags & 0x1000) != 0 && v2) {
            ++v4;
        }
        if (this.signatureIndex != 0) {
            ++v4;
        }
        if ((this.accessFlags & 0x20000) != 0) {
            ++v4;
        }
        if (this.lastVisibleAnnotation != null) {
            ++v4;
        }
        if (this.lastInvisibleAnnotation != null) {
            ++v4;
        }
        if (this.lastVisibleTypeAnnotation != null) {
            ++v4;
        }
        if (this.lastInvisibleTypeAnnotation != null) {
            ++v4;
        }
        if (this.firstAttribute != null) {
            v4 += this.firstAttribute.getCount();
        }
        param1.putShort(v4);
        if (this.constantValueIndex != 0) {
            param1.putShort(this.symbolTable.addUtf8Constant("ConstantValue")).putInt(2).putShort(this.constantValueIndex);
        }
        Attribute.putCommonAttributes(this.symbolTable, this.accessFlags, this.signatureIndex, param1);
        AnnotationWriter.putTypeAnnotations(this.symbolTable, this.lastVisibleAnnotation, this.lastInvisibleAnnotation, this.lastVisibleTypeAnnotation, this.lastInvisibleTypeAnnotation, param1);
        if (this.firstAttribute == null) return;
        this.firstAttribute.putAttributes(this.symbolTable, param1);
    }

    public final void collectAttributes(AttributeSet param1) {
        param1.add(this.firstAttribute);
    }
}

