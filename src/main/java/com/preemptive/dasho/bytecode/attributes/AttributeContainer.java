package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class AttributeContainer
extends ClassFileAttribute
implements ClassPoolAware {
    private final ArrayList<AnnotationElements> attributes = new ArrayList();

    public AttributeContainer(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        for (int v5 = param3.readUnsignedShort(); v5 > 0; v5 += -1) {
            this.attributes.add(new AnnotationElements(param3, param4));
        }
        this.attributes.trimToSize();
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.attributes.size());
        for (AnnotationElements v4 : this.attributes) {
            v4.write(param1, param2);
        }
    }

    @Override
    public void collectClasses(ClassRepository param1) throws DashOException {
        for (AnnotationElements v3 : this.attributes) {
            v3.resolve(param1);
        }
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        for (AnnotationElements v3 : this.attributes) {
            v3.denormalize(param1);
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            for (AnnotationElements v4 : this.attributes) {
                v4.accept(param1, param2);
            }
        }
    }

    public List<String> getAttributeNames() {
        ArrayList<String> v1 = new ArrayList<String>();
        Iterator<AnnotationElements> v2 = this.attributes.iterator();
        while (v2.hasNext()) {
            AnnotationElements v3 = v2.next();
            v1.add(v3.getTypeName());
            String v4 = v3.getDescriptor();
            if (v4 == null) continue;
            v1.add(v4);
        }
        return v1;
    }

    public boolean isSynthetic() {
        AnnotationElements v2;
        Iterator<AnnotationElements> v1 = this.attributes.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!(v2 = v1.next()).isVisible());
        return true;
    }

    public boolean hasDeprecated() {
        for (AnnotationElements v2 : this.attributes) {
            if (!v2.isInvisible()) continue;
            return true;
        }
        return false;
    }

    public boolean isSignaturePresent() {
        AnnotationElements v2;
        Iterator<AnnotationElements> v1 = this.attributes.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!(v2 = v1.next()).isRuntimeVisible());
        return true;
    }

    public boolean hasRuntimeVisibleAttribute() {
        block1: {
            for (AnnotationElements v2 : this.attributes) {
                if (!v2.isRuntimeInvisible() && !v2.isSystem()) continue;
                break block1;
            }
            return false;
        }
        return true;
    }

    public boolean isRuntimeInvisible() {
        AnnotationElements v2;
        Iterator<AnnotationElements> v1 = this.attributes.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!(v2 = v1.next()).hasType());
        return true;
    }
}
