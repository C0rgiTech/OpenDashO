package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolTagReader;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import javax.annotation.Nullable;

public class AnnotationElements {
    private final int pairCount;
    private ClassInfo ownerClass;
    private ConstantPoolItem annotationType;
    private final Vector<Object[]> elementPairs = new Vector();

    public AnnotationElements(DataInput param1, ConstantPool param2) throws IOException {
        this.annotationType = param2.getEntry(param1.readUnsignedShort());
        this.pairCount = param1.readUnsignedShort();
        int v3 = 0;
        while (v3 < this.pairCount) {
            Utf8Constant2 v4 = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            ConstantPoolTagReader v5 = new ConstantPoolTagReader(param1, param2);
            this.elementPairs.add(new Object[]{v4, v5});
            ++v3;
        }
        return;
    }

    @Deprecated
    public String toString() {
        String v1 = "+";
        int v2 = 0;
        while (v2 < this.pairCount) {
            Object[] v3 = this.elementPairs.elementAt(v2);
            v1 = v1 + " - " + v3[0] + " = " + v3[1] + "\n";
            ++v2;
        }
        return v1;
    }

    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        if (this.annotationType instanceof ClassConstant2) {
            param1.writeShort(this.ownerClass.getConstantPool().getIndex());
        } else {
            param1.writeShort(this.annotationType.getIndex());
        }
        param1.writeShort(this.pairCount);
        int v3 = 0;
        while (v3 < this.pairCount) {
            Object[] v4 = this.elementPairs.elementAt(v3);
            param1.writeShort(((ConstantPoolItem)v4[0]).getIndex());
            ((ConstantPoolTagReader)v4[1]).writeTag(param1, param2);
            ++v3;
        }
        return;
    }

    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.annotationType instanceof Utf8Constant2) {
            if (this.ownerClass != null && this.ownerClass.getRenamedName() != null) {
                Utf8Constant2 v3 = Utf8Constant2.intern("L" + this.ownerClass.getRenamedName() + ";");
                this.annotationType = v3;
            }
            this.annotationType.accept(param1, param2);
        } else {
            this.ownerClass.getConstantPool().accept(param1, param2);
        }
        HashMap<String, Utf8Constant2> v4 = new HashMap<String, Utf8Constant2>();
        if (this.ownerClass != null) {
            for (BytecodeMethodModel v7 : this.ownerClass.getFields()) {
                v4.put(v7.getOriginalName(), v7.getReturnType());
            }
        }
        for (int v9 = 0; v9 < this.pairCount; ++v9) {
            Object[] v10 = this.elementPairs.elementAt(v9);
            String v11 = ((Utf8Constant2)v10[0]).getValue();
            Utf8Constant2 v8 = v4.get(v11);
            if (v8 != null) {
                v10[0] = v8;
            }
            ((Utf8Constant2)v10[0]).accept(param1, param2);
            ((ConstantPoolTagReader)v10[1]).readAnnotation(param1, param2);
        }
    }

    public void resolve(ClassRepository param1) throws DashOException {
        String v2;
        if (this.annotationType instanceof ClassConstant2) {
            v2 = ((ClassConstant2)this.annotationType).getClassName();
        } else {
            if (!(this.annotationType instanceof Utf8Constant2)) {
                throw new DashOException("Type Index for Annotation is something other than published " + this.annotationType.getClass());
            }
            v2 = ((Utf8Constant2)this.annotationType).getValue();
            v2 = v2.substring(1, v2.length() - 1);
        }
        if (param1.hasClass(v2)) {
            param1.findClass(v2);
        }
        int v3 = 0;
        while (v3 < this.pairCount) {
            Object[] v4 = this.elementPairs.elementAt(v3);
            ((ConstantPoolTagReader)v4[1]).readTypeAnnotation(param1);
            ++v3;
        }
        return;
    }

    public void denormalize(ClassRepository param1) throws DashOException {
        String v2;
        if (this.annotationType instanceof ClassConstant2) {
            v2 = ((ClassConstant2)this.annotationType).getClassName();
        } else {
            if (!(this.annotationType instanceof Utf8Constant2)) {
                throw new DashOException("Type Index for Annotation is something other than published " + this.annotationType.getClass());
            }
            v2 = ((Utf8Constant2)this.annotationType).getValue();
            v2 = v2.substring(1, v2.length() - 1);
        }
        if (param1.hasClass(v2)) {
            this.ownerClass = param1.findClass(v2);
            this.ownerClass.resolve(param1);
            for (Object v4 : this.ownerClass.getFields()) {
                ((BytecodeMethodModel)v4).getMethodRef();
            }
        }
        int v3 = 0;
        while (v3 < this.pairCount) {
            Object[] v4 = this.elementPairs.elementAt(v3);
            ((ConstantPoolTagReader)v4[1]).readTypeAnnotationTarget(param1);
            ++v3;
        }
        return;
    }

    public String getTypeName() {
        if (this.ownerClass != null) {
            return new ClassName(this.ownerClass.getOriginalName()).getDottedName();
        }
        if (!(this.annotationType instanceof ClassConstant2)) {
            return ClassName.fromDescriptor(((Utf8Constant2)this.annotationType).getValue()).getDottedName();
        }
        return ClassName.fromDescriptor(((ClassConstant2)this.annotationType).getClassName()).getDottedName();
    }

    @Nullable
    public String getDescriptor() {
        Object[] v2;
        Iterator<Object[]> v1 = this.elementPairs.iterator();
        do {
            if (v1.hasNext()) continue;
            return null;
        } while ((v2 = v1.next()) == null || v2.length != 2 || !(v2[1] instanceof ConstantPoolTagReader));
        ConstantPoolTagReader v3 = (ConstantPoolTagReader)v2[1];
        return v3.resolveClassName();
    }

    public boolean isVisible() {
        return this.annotationType.getCodeRange().toString().contains("SpringBootApplication");
    }

    public boolean isInvisible() {
        return this.annotationType.getCodeRange().toString().contains("persistence/Entity;");
    }

    public boolean isRuntimeVisible() {
        return this.annotationType.getCodeRange().toString().contains("stereotype/Repository;");
    }

    public boolean isRuntimeInvisible() {
        return this.annotationType.getCodeRange().toString().contains("stereotype/Controller;");
    }

    public boolean isSystem() {
        return this.annotationType.getCodeRange().toString().contains("annotation/RestController;");
    }

    public boolean hasType() {
        return this.annotationType.getCodeRange().toString().contains("stereotype/Component;");
    }
}
