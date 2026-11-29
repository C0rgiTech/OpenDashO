package org.objectweb.asm;

import com.preemptive.dasho.RecordComponentWriter;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.AnnotationWriter;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.AttributeSet;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassTooLargeException;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.FieldWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.MethodWriter;
import org.objectweb.asm.ModuleVisitor;
import org.objectweb.asm.ModuleWriter;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.TypePath;

public class ClassWriter
extends ClassVisitor {
    private final int flags;
    private int version;
    private final SymbolTable symbolTable;
    private int accessFlags;
    private int thisName;
    private int superName;
    private int interfaceCount;
    private int[] interfaces;
    private FieldWriter firstField;
    private FieldWriter lastField;
    private MethodWriter firstMethod;
    private MethodWriter lastMethod;
    private int innerClassCount;
    private ByteVector innerClasses;
    private int enclosingClass;
    private int enclosingMethod;
    private int signature;
    private int sourceFile;
    private ByteVector sourceDebug;
    private AnnotationWriter lastVisibleAnnotation;
    private AnnotationWriter lastInvisibleAnnotation;
    private AnnotationWriter lastVisibleTypeAnnotation;
    private AnnotationWriter lastInvisibleTypeAnnotation;
    private ModuleWriter moduleWriter;
    private int nestHostClass;
    private int nestMemberCount;
    private ByteVector nestMembers;
    private int permittedSubclassCount;
    private ByteVector permittedSubclasses;
    private RecordComponentWriter firstRecordComponent;
    private RecordComponentWriter lastRecordComponent;
    private Attribute lastAttribute;
    private int computeMode;

    public ClassWriter(int param1) {
        this(null, param1);
    }

    public ClassWriter(ClassReader param1, int param2) {
        super(589824);
        this.flags = param2;
        this.symbolTable = param1 == null ? new SymbolTable(this) : new SymbolTable(this, param1);
        this.setComputeMode(param2);
    }

    public final void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
        this.version = param1;
        this.accessFlags = param2;
        this.thisName = this.symbolTable.setMajorVersionAndClassName(param1 & 0xFFFF, param3);
        if (param4 != null) {
            this.signature = this.symbolTable.addUtf8Constant(param4);
        }
        int n = this.superName = param5 == null ? 0 : this.symbolTable.addClassConstant((String)param5).index;
        if (param6 != null && param6.length > 0) {
            this.interfaceCount = param6.length;
            this.interfaces = new int[this.interfaceCount];
            for (int v7 = 0; v7 < this.interfaceCount; ++v7) {
                this.interfaces[v7] = this.symbolTable.addClassConstant((String)param6[v7]).index;
            }
        }
        if (this.computeMode != 1) return;
        if ((param1 & 0xFFFF) < 51) return;
        this.computeMode = 2;
    }

    public final void visitSource(String param1, String param2) {
        if (param1 != null) {
            this.sourceFile = this.symbolTable.addUtf8Constant(param1);
        }
        if (param2 != null) {
            this.sourceDebug = new ByteVector().putUTF8Range(param2, 0, Integer.MAX_VALUE);
        }
    }

    public final ModuleVisitor visitModule(String param1, int param2, String param3) {
        SymbolTable symbolTable = this.symbolTable;
        this.moduleWriter = new ModuleWriter(symbolTable, symbolTable.addModuleConstant((String)param1).index, param2, param3 == null ? 0 : this.symbolTable.addUtf8Constant(param3));
        return this.moduleWriter;
    }

    public final void visitInnerClass(String param1) {
        this.nestHostClass = this.symbolTable.addClassConstant((String)param1).index;
    }

    public final void visitAnnotationDefault(String param1, String param2, String param3) {
        this.enclosingClass = this.symbolTable.addClassConstant((String)param1).index;
        if (param2 != null && param3 != null) {
            this.enclosingMethod = this.symbolTable.addNameAndTypeConstant(param2, param3);
        }
    }

    public final AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (param2) {
            this.lastVisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastVisibleAnnotation);
            return this.lastVisibleAnnotation;
        }
        this.lastInvisibleAnnotation = AnnotationWriter.createAnnotation(this.symbolTable, param1, this.lastInvisibleAnnotation);
        return this.lastInvisibleAnnotation;
    }

    public final AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (param4) {
            this.lastVisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastVisibleTypeAnnotation);
            return this.lastVisibleTypeAnnotation;
        }
        this.lastInvisibleTypeAnnotation = AnnotationWriter.createTypeAnnotation(this.symbolTable, param1, param2, param3, this.lastInvisibleTypeAnnotation);
        return this.lastInvisibleTypeAnnotation;
    }

    public final void visitAttribute(Attribute param1) {
        param1.nextAttribute = this.lastAttribute;
        this.lastAttribute = param1;
    }

    public final void visitOuterClass(String param1) {
        if (this.nestMembers == null) {
            this.nestMembers = new ByteVector();
        }
        ++this.nestMemberCount;
        this.nestMembers.putShort(this.symbolTable.addClassConstant((String)param1).index);
    }

    public final void visitEnd(String param1) {
        if (this.permittedSubclasses == null) {
            this.permittedSubclasses = new ByteVector();
        }
        ++this.permittedSubclassCount;
        this.permittedSubclasses.putShort(this.symbolTable.addClassConstant((String)param1).index);
    }

    public final void visitParameter(String param1, String param2, String param3, int param4) {
        if (this.innerClasses == null) {
            this.innerClasses = new ByteVector();
        }
        Symbol v5 = this.symbolTable.addClassConstant(param1);
        if (v5.cachedArgumentsAndReturnSizes != 0) return;
        ++this.innerClassCount;
        this.innerClasses.putShort(v5.index);
        this.innerClasses.putShort(param2 == null ? 0 : this.symbolTable.addClassConstant((String)param2).index);
        this.innerClasses.putShort(param3 == null ? 0 : this.symbolTable.addUtf8Constant(param3));
        this.innerClasses.putShort(param4);
        v5.cachedArgumentsAndReturnSizes = this.innerClassCount;
    }

    public final RecordComponentVisitor visitRecordComponent(String param1, String param2, String param3) {
        RecordComponentWriter v4 = new RecordComponentWriter(this.symbolTable, param1, param2, param3);
        if (this.firstRecordComponent == null) {
            this.firstRecordComponent = v4;
        } else {
            this.lastRecordComponent.delegate = v4;
        }
        this.lastRecordComponent = v4;
        return v4;
    }

    public final FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
        FieldWriter v6 = new FieldWriter(this.symbolTable, param1, param2, param3, param4, param5);
        if (this.firstField == null) {
            this.firstField = v6;
        } else {
            this.lastField.fieldVisitor = v6;
        }
        this.lastField = v6;
        return v6;
    }

    public final MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
        MethodWriter v6 = new MethodWriter(this.symbolTable, param1, param2, param3, param4, param5, this.computeMode);
        if (this.firstMethod == null) {
            this.firstMethod = v6;
        } else {
            this.lastMethod.delegate = v6;
        }
        this.lastMethod = v6;
        return v6;
    }

    public final void visitEnd() {
    }

    public byte[] toByteArray() {
        int v12;
        int v1 = 24 + 2 * this.interfaceCount;
        int v2 = 0;
        FieldWriter v3 = this.firstField;
        while (v3 != null) {
            ++v2;
            v1 += v3.getSize();
            v3 = (FieldWriter)v3.fieldVisitor;
        }
        int v4 = 0;
        MethodWriter v5 = this.firstMethod;
        while (v5 != null) {
            ++v4;
            v1 += v5.computeMethodInfoSize();
            v5 = (MethodWriter)v5.delegate;
        }
        int v6 = 0;
        if (this.innerClasses != null) {
            v6 = 1;
            v1 += 8 + this.innerClasses.length;
            this.symbolTable.addUtf8Constant("InnerClasses");
        }
        if (this.enclosingClass != 0) {
            ++v6;
            v1 += 10;
            this.symbolTable.addUtf8Constant("EnclosingMethod");
        }
        if ((this.accessFlags & 0x1000) != 0 && (this.version & 0xFFFF) < 49) {
            ++v6;
            v1 += 6;
            this.symbolTable.addUtf8Constant("Synthetic");
        }
        if (this.signature != 0) {
            ++v6;
            v1 += 8;
            this.symbolTable.addUtf8Constant("Signature");
        }
        if (this.sourceFile != 0) {
            ++v6;
            v1 += 8;
            this.symbolTable.addUtf8Constant("SourceFile");
        }
        if (this.sourceDebug != null) {
            ++v6;
            v1 += 6 + this.sourceDebug.length;
            this.symbolTable.addUtf8Constant("SourceDebugExtension");
        }
        if ((this.accessFlags & 0x20000) != 0) {
            ++v6;
            v1 += 6;
            this.symbolTable.addUtf8Constant("Deprecated");
        }
        if (this.lastVisibleAnnotation != null) {
            ++v6;
            v1 += this.lastVisibleAnnotation.computeAnnotationSize("RuntimeVisibleAnnotations");
        }
        if (this.lastInvisibleAnnotation != null) {
            ++v6;
            v1 += this.lastInvisibleAnnotation.computeAnnotationSize("RuntimeInvisibleAnnotations");
        }
        if (this.lastVisibleTypeAnnotation != null) {
            ++v6;
            v1 += this.lastVisibleTypeAnnotation.computeAnnotationSize("RuntimeVisibleTypeAnnotations");
        }
        if (this.lastInvisibleTypeAnnotation != null) {
            ++v6;
            v1 += this.lastInvisibleTypeAnnotation.computeAnnotationSize("RuntimeInvisibleTypeAnnotations");
        }
        if (this.symbolTable.computeBootstrapMethodsSize() > 0) {
            ++v6;
            v1 += this.symbolTable.computeBootstrapMethodsSize();
        }
        if (this.moduleWriter != null) {
            v6 += this.moduleWriter.getAttributeCount();
            v1 += this.moduleWriter.computeAttributesSize();
        }
        if (this.nestHostClass != 0) {
            ++v6;
            v1 += 8;
            this.symbolTable.addUtf8Constant("NestHost");
        }
        if (this.nestMembers != null) {
            ++v6;
            v1 += 8 + this.nestMembers.length;
            this.symbolTable.addUtf8Constant("NestMembers");
        }
        if (this.permittedSubclasses != null) {
            ++v6;
            v1 += 8 + this.permittedSubclasses.length;
            this.symbolTable.addUtf8Constant("PermittedSubclasses");
        }
        int v7 = 0;
        int v8 = 0;
        if ((this.accessFlags & 0x10000) != 0 || this.firstRecordComponent != null) {
            RecordComponentWriter v9 = this.firstRecordComponent;
            while (v9 != null) {
                ++v7;
                v8 += v9.computeSize();
                v9 = (RecordComponentWriter)v9.delegate;
            }
            ++v6;
            v1 += 8 + v8;
            this.symbolTable.addUtf8Constant("Record");
        }
        if (this.lastAttribute != null) {
            v6 += this.lastAttribute.getCount();
            v1 += this.lastAttribute.getSize(this.symbolTable);
        }
        v1 += this.symbolTable.getConstantPoolLength();
        int v9 = this.symbolTable.getConstantPoolCount();
        if (v9 > 65535) {
            throw new ClassTooLargeException(this.symbolTable.getClassName(), v9);
        }
        ByteVector v10 = new ByteVector(v1);
        v10.putInt(-889275714).putInt(this.version);
        this.symbolTable.putConstantPool(v10);
        int v11 = (this.version & 0xFFFF) < 49 ? 4096 : 0;
        v10.putShort(this.accessFlags & ~v11).putShort(this.thisName).putShort(this.superName);
        v10.putShort(this.interfaceCount);
        for (v12 = 0; v12 < this.interfaceCount; v12 += 1) {
            v10.putShort(this.interfaces[v12]);
        }
        v10.putShort(v2);
        v3 = this.firstField;
        while (v3 != null) {
            v3.putFieldInfo(v10);
            v3 = (FieldWriter)v3.fieldVisitor;
        }
        v10.putShort(v4);
        boolean v16 = false;
        boolean v13 = false;
        v5 = this.firstMethod;
        while (v5 != null) {
            v16 |= v5.hasFrames();
            v13 |= v5.hasCodeChanges();
            v5.putMethodInfo(v10);
            v5 = (MethodWriter)v5.delegate;
        }
        v10.putShort(v6);
        if (this.innerClasses != null) {
            v10.putShort(this.symbolTable.addUtf8Constant("InnerClasses")).putInt(this.innerClasses.length + 2).putShort(this.innerClassCount).putByteArray(this.innerClasses.data, 0, this.innerClasses.length);
        }
        if (this.enclosingClass != 0) {
            v10.putShort(this.symbolTable.addUtf8Constant("EnclosingMethod")).putInt(4).putShort(this.enclosingClass).putShort(this.enclosingMethod);
        }
        if ((this.accessFlags & 0x1000) != 0 && (this.version & 0xFFFF) < 49) {
            v10.putShort(this.symbolTable.addUtf8Constant("Synthetic")).putInt(0);
        }
        if (this.signature != 0) {
            v10.putShort(this.symbolTable.addUtf8Constant("Signature")).putInt(2).putShort(this.signature);
        }
        if (this.sourceFile != 0) {
            v10.putShort(this.symbolTable.addUtf8Constant("SourceFile")).putInt(2).putShort(this.sourceFile);
        }
        if (this.sourceDebug != null) {
            int v14 = this.sourceDebug.length;
            v10.putShort(this.symbolTable.addUtf8Constant("SourceDebugExtension")).putInt(v14).putByteArray(this.sourceDebug.data, 0, v14);
        }
        if ((this.accessFlags & 0x20000) != 0) {
            v10.putShort(this.symbolTable.addUtf8Constant("Deprecated")).putInt(0);
        }
        AnnotationWriter.putTypeAnnotations(this.symbolTable, this.lastVisibleAnnotation, this.lastInvisibleAnnotation, this.lastVisibleTypeAnnotation, this.lastInvisibleTypeAnnotation, v10);
        this.symbolTable.putBootstrapMethods(v10);
        if (this.moduleWriter != null) {
            this.moduleWriter.putAttributes(v10);
        }
        if (this.nestHostClass != 0) {
            v10.putShort(this.symbolTable.addUtf8Constant("NestHost")).putInt(2).putShort(this.nestHostClass);
        }
        if (this.nestMembers != null) {
            v10.putShort(this.symbolTable.addUtf8Constant("NestMembers")).putInt(this.nestMembers.length + 2).putShort(this.nestMemberCount).putByteArray(this.nestMembers.data, 0, this.nestMembers.length);
        }
        if (this.permittedSubclasses != null) {
            v10.putShort(this.symbolTable.addUtf8Constant("PermittedSubclasses")).putInt(this.permittedSubclasses.length + 2).putShort(this.permittedSubclassCount).putByteArray(this.permittedSubclasses.data, 0, this.permittedSubclasses.length);
        }
        if ((this.accessFlags & 0x10000) != 0 || this.firstRecordComponent != null) {
            v10.putShort(this.symbolTable.addUtf8Constant("Record")).putInt(v8 + 2).putShort(v7);
            RecordComponentWriter v14 = this.firstRecordComponent;
            while (v14 != null) {
                v14.putRecordComponentInfo(v10);
                v14 = (RecordComponentWriter)v14.delegate;
            }
        }
        if (this.lastAttribute != null) {
            this.lastAttribute.putAttributes(this.symbolTable, v10);
        }
        if (!v13) {
            return v10.data;
        }
        return this.rebuildByteArray(v10.data, v16);
    }

    private final byte[] rebuildByteArray(byte[] param1, boolean param2) {
        Attribute[] v3 = this.getAttributePrototypes();
        this.firstField = null;
        this.lastField = null;
        this.firstMethod = null;
        this.lastMethod = null;
        this.lastVisibleAnnotation = null;
        this.lastInvisibleAnnotation = null;
        this.lastVisibleTypeAnnotation = null;
        this.lastInvisibleTypeAnnotation = null;
        this.moduleWriter = null;
        this.nestHostClass = 0;
        this.nestMemberCount = 0;
        this.nestMembers = null;
        this.permittedSubclassCount = 0;
        this.permittedSubclasses = null;
        this.firstRecordComponent = null;
        this.lastRecordComponent = null;
        this.lastAttribute = null;
        this.computeMode = param2 ? 3 : 0;
        new ClassReader(param1, 0, false).accept(this, v3, (param2 ? 8 : 0) | 0x100);
        return this.toByteArray();
    }

    private final Attribute[] getAttributePrototypes() {
        AttributeSet v1 = new AttributeSet();
        v1.add(this.lastAttribute);
        FieldWriter v2 = this.firstField;
        while (v2 != null) {
            v2.collectAttributes(v1);
            v2 = (FieldWriter)v2.fieldVisitor;
        }
        MethodWriter v3 = this.firstMethod;
        while (v3 != null) {
            v3.acceptAttributes(v1);
            v3 = (MethodWriter)v3.delegate;
        }
        RecordComponentWriter v4 = this.firstRecordComponent;
        while (v4 != null) {
            v4.putAttributes(v1);
            v4 = (RecordComponentWriter)v4.delegate;
        }
        return v1.toArray();
    }

    public int newUTF8(String param1) {
        return this.symbolTable.addUtf8Constant(param1);
    }

    public int newClass(String param1) {
        return this.symbolTable.addClassConstant((String)param1).index;
    }

    public final void setComputeMode(int param1) {
        if ((param1 & 2) != 0) {
            this.computeMode = 4;
            return;
        }
        if ((param1 & 1) != 0) {
            this.computeMode = 1;
            return;
        }
        this.computeMode = 0;
    }

    public String getCommonSuperClass(String param1, String param2) {
        Class<?> v52;
        Class<?> v4;
        ClassLoader v3 = this.getClassLoader();
        try {
            v4 = Class.forName(param1.replace('/', '.'), false, v3);
        }
        catch (ClassNotFoundException v5) {
            throw new TypeNotPresentException(param1, v5);
        }
        try {
            v52 = Class.forName(param2.replace('/', '.'), false, v3);
        }
        catch (ClassNotFoundException v6) {
            throw new TypeNotPresentException(param2, v6);
        }
        if (v4.isAssignableFrom(v52)) {
            return param1;
        }
        if (v52.isAssignableFrom(v4)) {
            return param2;
        }
        if (v4.isInterface() || v52.isInterface()) {
            return "java/lang/Object";
        }
        while (!(v4 = v4.getSuperclass()).isAssignableFrom(v52)) {
        }
        return v4.getName().replace('.', '/');
    }

    public ClassLoader getClassLoader() {
        return this.getClass().getClassLoader();
    }
}

