package com.preemptive.dasho;

import com.preemptive.dasho.AccessFlags;
import com.preemptive.dasho.AttributeContainer;
import com.preemptive.dasho.AttributeVisitor;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassDataProvider;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.DashoEntity;
import com.preemptive.dasho.JvmNameConstants;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObfuscationRule;
import com.preemptive.dasho.RefConstant;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractMemberInfo
extends AccessFlags
implements ClassDataProvider,
DashoEntity,
NamedFeature {
    public static final String MODIFIER_PRIVATE = "private";
    public static final String MODIFIER_PROTECTED = "protected";
    public static final String MODIFIER_PUBLIC = "public";
    public static final String MODIFIER_ABSTRACT = "abstract";
    public static final String MODIFIER_STATIC = "static";
    public static final String MODIFIER_FINAL = "final";
    public static final String MODIFIER_NATIVE = "native";
    public static final String MODIFIER_TRANSIENT = "transient";
    public static final String MODIFIER_VOLATILE = "volatile";
    public static final String MODIFIER_SYNCHRONIZED = "synchronized";
    public final ArrayList<ClassFileAttribute> modifiers = new ArrayList(2);
    public Utf8Constant2 descriptor;
    public RefConstant classInfo;
    private int referenceCount;
    public String renamedName;
    public String originalName;
    public Utf8Constant2 returnType;
    private boolean synthetic = true;
    public ClassInfo ownerClass;

    public ClassInfo getNestMember() {
        return this.ownerClass;
    }

    public AbstractMemberInfo() {
        super(0);
    }

    public AbstractMemberInfo(int param1, Utf8Constant2 param2) {
        super(param1);
        this.returnType = param2;
    }

    public void setInternalName(String param1) throws DashOException {
        if (param1 == null) {
            this.renamedName = null;
            return;
        }
        if (this.renamedName != null) {
            if (this.renamedName.equals(param1)) {
                return;
            }
            throw new DashOException("Rename collision " + this.ownerClass.getSimpleName() + "." + this.getOriginalName() + " : " + this.renamedName + "->" + param1);
        }
        if (this.isRenamed()) {
            this.captureOriginalName();
            this.renamedName = param1;
            return;
        }
        if (param1.equals(this.computeOriginalName())) {
            return;
        }
        throw new DashOException("Rename collision " + this.ownerClass.getSimpleName() + "." + this.getOriginalName() + " : " + this.renamedName + "->" + param1);
    }

    public String getRenamedName() {
        return this.renamedName;
    }

    public String getEffectiveName() {
        String string;
        if (this.renamedName == null) {
            string = this.computeOriginalName();
            return string;
        }
        string = this.renamedName;
        return string;
    }

    public void captureOriginalName() {
        if (this.originalName == null) {
            this.originalName = this.computeOriginalName();
        }
    }

    public String getOriginalName() {
        if (this.originalName == null) {
            this.captureOriginalName();
        }
        return this.originalName;
    }

    public Utf8Constant2 getDescriptor() {
        return this.descriptor;
    }

    public String getDescriptorText() {
        return this.descriptor.getValue();
    }

    @Override
    public RefConstant getClassData() {
        return this.classInfo;
    }

    public void refreshDescriptorReference(NameMapper param1) throws DashOException {
        if (this.getRenamedName() != null) {
            this.returnType = Utf8Constant2.intern(this.getRenamedName());
        }
        String v2 = this.descriptor.getValue();
        try {
            v2 = param1.expandName(v2);
        }
        catch (DashOException v3) {
            throw new DashOException("refreshRef() failed\nClass:" + this.ownerClass.getOriginalName() + " Info:" + this.computeOriginalName() + " Descriptor: " + v2, v3);
        }
        this.descriptor = Utf8Constant2.intern(v2);
    }

    public void incrementReferenceCount() {
        ++this.referenceCount;
    }

    public boolean isReferenced() {
        if (this.referenceCount <= 0) return false;
        return true;
    }

    public void propagateRename() {
        if (this.ownerClass != null) {
            this.ownerClass.incrementReferenceCount();
        }
    }

    public final Utf8Constant2 getReturnType() {
        return this.returnType;
    }

    public boolean isSameMember(ClassRepository param1, ClassInfo param2, MemberKind param3) throws DashOException {
        String v5;
        if (this.isPublic()) {
            return true;
        }
        if (this.isPrivate() && (this.ownerClass == param2 || this.ownerClass.supportsNestmates(param2))) {
            return true;
        }
        String v4 = param3 == MemberKind.ORIGINAL ? this.ownerClass.getSignature() : this.ownerClass.getResolvedRef().getPackageName();
        String string = v5 = param3 == MemberKind.ORIGINAL ? param2.getSignature() : param2.getResolvedRef().getPackageName();
        if ((this.isProtected() || this.isPackagePrivate()) && v4.equals(v5)) {
            return true;
        }
        if (this.isProtected()) {
            if (this.ownerClass == param2) {
                return true;
            }
            ClassInfo v6 = param2;
            boolean bl = true;
            ClassInfo v7 = null;
            while (true) {
                if (!bl) {
                    if (v7 == this.ownerClass) {
                        return true;
                    }
                    v6 = v7;
                }
                else {
                    bl = false;
                }
                if (JvmNameConstants.isJavaLangObject(v6.getBinaryName())) break;
                v7 = v6.getSuperClass(param1);
                if (v7 != null) continue;
                v7 = param1.loadClassByType(v6.getSuperClassRef());
            }
        }
        return false;
    }

    public String getSignatureText() {
        if (this.isPrivate()) {
            return "private";
        }
        if (this.isProtected()) {
            return "protected";
        }
        if (!this.isPublic()) {
            return "package-private";
        }
        return "public";
    }

    public final String getGenericSignature() {
        StringBuilder v1 = new StringBuilder();
        if (this.isPrivate()) {
            v1.append("private");
        } else if (this.isProtected()) {
            v1.append("protected");
        } else if (this.isPublic()) {
            v1.append("public");
        }
        if (this.isAbstract() && !this.isInterface()) {
            if (v1.length() > 0) {
                v1.append(' ');
            }
            v1.append("abstract");
        }
        if (this.isStatic()) {
            if (v1.length() > 0) {
                v1.append(' ');
            }
            v1.append("static");
        }
        if (this.isFinal()) {
            if (v1.length() > 0) {
                v1.append(' ');
            }
            v1.append("final");
        }
        if (this instanceof ObfuscationRule) {
            if (this.isTransient()) {
                if (v1.length() > 0) {
                    v1.append(' ');
                }
                v1.append("transient");
            }
            if (this.isVolatile()) {
                if (v1.length() > 0) {
                    v1.append(' ');
                }
                v1.append("volatile");
            }
        }
        if (this instanceof BytecodeMethodModel && this.isSynchronized()) {
            if (v1.length() > 0) {
                v1.append(' ');
            }
            v1.append("synchronized");
        }
        if (!this.isNative()) return v1.toString();
        if (v1.length() > 0) {
            v1.append(' ');
        }
        v1.append("native");
        return v1.toString();
    }

    public void addParameter(ClassFileAttribute param1) {
        if (param1 != null) {
            this.modifiers.add(param1);
        }
    }

    public List<ClassFileAttribute> getParameters() {
        return this.modifiers;
    }

    public ClassFileAttribute findParameter(String param1) {
        ClassFileAttribute v3;
        Iterator<ClassFileAttribute> v2 = this.modifiers.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (!(v3 = v2.next()).getConstantPool().getValue().equals(param1));
        return v3;
    }

    public List<AttributeContainer> getParameterTypes() {
        return this.modifiers.stream().filter(param0 -> param0 instanceof AttributeContainer).map(param0 -> (AttributeContainer)param0).collect(Collectors.toList());
    }

    public boolean isRenamed() {
        return this.synthetic;
    }

    public void clearRenames() {
        this.synthetic = false;
    }

    public void readAttributes(ClassRepository param1, CompactMap param2) {
        this.writeTo(param1, param2);
    }

    public void writeTo(ClassRepository param1, CompactMap param2) {
        this.returnType.accept(param1, param2);
        this.descriptor.accept(param1, param2);
    }

    public String computeOriginalName() {
        return this.getReturnType().getValue();
    }

    public String toString() {
        return this.buildDisplayName(null, this.computeOriginalName(), this.originalName);
    }

    public String buildDisplayName(String param1, @NonNull String param2, String param3) {
        StringBuilder v4 = new StringBuilder();
        if (param1 != null) {
            v4.append(param1);
        }
        v4.append(param2);
        if (param3 != null && !param2.equals(param3)) {
            v4.append(" (was ").append(param3).append(")");
        }
        return v4.toString();
    }

    public void collectReferences(AttributeVisitor param1) {
        for (ClassFileAttribute v3 : this.modifiers) {
            param1.visitMemberAttribute(this, v3);
        }
    }

    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        int v3 = 0;
        for (ClassFileAttribute v5 : this.modifiers) {
            if (!v5.isResolved()) continue;
            ++v3;
        }
        param1.writeShort(v3);
        if (v3 > 0) {
            for (ClassFileAttribute v5 : this.modifiers) {
                if (!v5.isResolved()) continue;
                v5.write(param1, param2);
            }
        }
    }

    public boolean isSameSignature(AbstractMemberInfo param1) {
        ClassInfo v2 = this.getNestMember();
        ClassInfo v3 = param1.getNestMember();
        if (v2 != null && v3 != null) {
            return v2.getSignature().equals(v3.getSignature());
        }
        return false;
    }

    @Override
    public String getName2() {
        return this.getOriginalName();
    }

    @Override
    @NonNull
    public Set<String> getClassNames() {
        HashSet<String> v1 = new HashSet<String>();
        Iterator<AttributeContainer> v2 = this.getParameterTypes().iterator();
        while (v2.hasNext()) {
            AttributeContainer v3 = v2.next();
            v1.addAll(v3.getAttributeNames());
        }
        return v1;
    }

    public static enum MemberKind {
        ORIGINAL,
        RENAMED;

    }
}

