package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberInfo;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.FieldRefConstant;
import com.preemptive.dasho.MemberSource;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SupertypeAware;
import com.preemptive.dasho.TypeSignatureFormatter;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.dasho.fieldrefconstant_0;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ObfuscationRule
extends AbstractMemberInfo
implements Comparable<ObfuscationRule>,
MemberSource {
    private String name;
    private String pattern;
    private List<FieldRefConstant> types;

    public ObfuscationRule(DataInput param1, ConstantPool param2) throws IOException, DashOException {
        this.read(param1, param2);
        if (ObfuscationRule.matches(this.computeOriginalName(), this.getPattern())) {
            this.clearRenames();
        }
    }

    private static boolean matches(String param0, String param1) {
        if (!param0.equals("CREATOR")) return false;
        if (!param1.startsWith("Landroid/os/Parcelable")) return false;
        return true;
    }

    @Override
    public String toString() {
        return this.buildDisplayName("FIELD: ", this.getPattern() + " " + this.computeOriginalName(), this.getPattern() + " " + this.getOriginalName());
    }

    @Override
    public void captureOriginalName() {
        super.captureOriginalName();
        if (this.name == null) {
            this.name = this.getDescriptorText();
        }
    }

    @Override
    public final void incrementReferenceCount() {
        super.incrementReferenceCount();
        this.propagateRename();
    }

    public String getPattern() {
        if (this.name == null) {
            this.captureOriginalName();
        }
        return this.name;
    }

    public String getPrefix() {
        if (this.pattern == null) {
            this.pattern = TypeSignatureFormatter.getTypeName(this.getPattern());
        }
        return this.pattern;
    }

    public String getSuffix() {
        return this.getName(true);
    }

    public String getName(boolean param1) {
        StringBuilder v2 = new StringBuilder(this.getGenericSignature());
        if (v2.length() > 0) {
            v2.append(' ');
        }
        v2.append(this.getPrefix()).append(' ');
        if (param1) {
            v2.append(this.ownerClass.getSimpleName()).append('.');
        }
        return v2.append(this.getOriginalName()).toString();
    }

    private final void read(DataInput param1, ConstantPool param2) throws IOException, DashOException {
        this.setFlags(param1.readShort());
        this.returnType = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
        this.descriptor = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
        int v3 = param1.readUnsignedShort();
        int v4 = 0;
        while (true) {
            if (v4 >= v3) {
                this.modifiers.trimToSize();
                return;
            }
            this.modifiers.add(ClassFileAttribute.read(param1, param2));
            ++v4;
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        param1.writeShort(this.getSize());
        param1.writeShort(this.returnType.getIndex());
        param1.writeShort(this.descriptor.getIndex());
        super.write(param1, param2);
    }

    @Override
    public void readAttributes(ClassRepository param1, CompactMap param2) {
        super.readAttributes(param1, param2);
        for (ClassFileAttribute v4 : this.modifiers) {
            if (!v4.isResolved()) continue;
            v4.accept(param1, param2);
        }
    }

    @Override
    public void refreshDescriptorReference(NameMapper param1) throws DashOException {
        super.refreshDescriptorReference(param1);
        ClassConstant2 v2 = this.ownerClass.getConstantPool();
        NameAndTypeConstant v3 = (NameAndTypeConstant)new NameAndTypeConstant(this.returnType, this.descriptor).canonicalize();
        this.classInfo = (fieldrefconstant_0)new fieldrefconstant_0(v2, v3).canonicalize();
        Iterator v4 = this.modifiers.iterator();
        while (v4.hasNext()) {
            ClassFileAttribute v5 = (ClassFileAttribute)v4.next();
            if (!v5.isResolved()) continue;
            v5.accept(param1);
        }
        return;
    }

    @Override
    public SupertypeAware getClassDefinition() {
        return this.ownerClass;
    }

    @Override
    public int compareTo(@NonNull ObfuscationRule param1) {
        return this.getOriginalName().compareTo(param1.getOriginalName());
    }

    @Override
    public int getSize() {
        return this.getFlags();
    }

    public void addType(FieldRefConstant param1) {
        if (this.types == null) {
            this.types = new ArrayList<FieldRefConstant>();
        }
        this.types.add(param1);
    }

    public List<FieldRefConstant> getTypes() {
        return this.types;
    }
}

