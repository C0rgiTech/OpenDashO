package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.attributes.AttributeVisitor;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.bytecode.attributes.CodeAttribute2;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.attributes.ExceptionsAttribute;
import com.preemptive.dasho.bytecode.attributes.GroupedResourceEntry;
import com.preemptive.dasho.bytecode.instructions.InstructionWidener;
import com.preemptive.dasho.bytecode.constantpool.InterfaceMethodrefConstant;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.bytecode.attributes.LocalVariableTableAttribute;
import com.preemptive.dasho.bytecode.attributes.LocalVariableTableAttribute3;
import com.preemptive.dasho.bytecode.instructions.ConstantOperandScanner;
import com.preemptive.dasho.bytecode.constantpool.MethodrefConstant;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.constantpool.PoolItemProvider;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class BytecodeMethodModel
extends AbstractMemberInfo
implements Comparable<BytecodeMethodModel>,
NamedCheckable {
    private CodeAttribute2 methodAttributes;
    private ExceptionsAttribute exceptionTable;
    private GroupedResourceEntry stackMapTable;
    private ClassDataProvider[] instructions;
    private ClassDataProvider[] rewrittenInstructions;
    private final List<PoolItemProvider> localVariables = new ArrayList<PoolItemProvider>();
    private boolean hasFrames;
    private boolean framesComputed = false;
    private Set<ClassInfo> referencedClasses;
    private ConstantOperandScanner methodSignature;
    private String methodName;
    private String methodDescriptor;
    private String ownerInternalName;
    private final String declaringClassName;
    private final boolean isConstructor;
    private final boolean isStaticInitializer;
    // NOTE(deobf): set when this model is adopted by another class (see ClassInfo.addField); the
    // instruction operands still carry the constant-pool slot numbers of the class that made it.
    public transient ConstantPool __sourcePool;
    public transient ConstantPoolItem[] __sourceSlots;
    public transient String __sourcePoolOwner;

    public BytecodeMethodModel(int param1, Utf8Constant2 param2, Utf8Constant2 param3) {
        super(param1, param2);
        this.descriptor = param3;
        this.declaringClassName = param3.getValue();
        String v4 = this.computeOriginalName();
        this.isConstructor = JvmNameConstants.isConstructorName(v4);
        this.isStaticInitializer = JvmNameConstants.isStaticInitializerName(v4);
        if (this.isConstructor || this.isStaticInitializer) {
            this.clearRenames();
        }
    }

    public BytecodeMethodModel(DataInput param1, ConstantPool param2) throws IOException, DashOException {
        // NOTE(deobf): the code attribute operands are constant-pool slot numbers of THIS pool. A model
        // can later be adopted by another class (ClassInfo.addField), but the raw operands keep pointing
        // here, so remember it before anything can move the model.
        this.__sourcePool = param2;
        // NOTE(deobf): snapshot the slot-indexed array while it still uses the ORIGINAL slot numbers;
        // ConstantPool.clear() renumbers everything 1..n before the class is written back out.
        this.__sourceSlots = param2 == null ? null : param2.toArray();
        this.read(param1, param2);
        this.declaringClassName = this.getDescriptor().getValue();
        String v3 = this.computeOriginalName();
        this.isConstructor = JvmNameConstants.isConstructorName(v3);
        this.isStaticInitializer = JvmNameConstants.isStaticInitializerName(v3);
        if (this.isConstructor || this.isStaticInitializer) {
            this.clearRenames();
        }
    }

    public boolean isPrefixOf(BytecodeMethodModel param1) {
        char v6;
        String v2 = this.getDescriptorText();
        String v3 = param1.getDescriptorText();
        int v4 = Math.min(v2.length(), v3.length());
        int v5 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v5;
            }
            if (v5 >= v4) {
                return false;
            }
            v6 = v2.charAt(v5);
            if (v6 == v3.charAt(v5)) continue;
            return false;
        } while (v6 != ')');
        return true;
    }

    public Set<ClassInfo> getReferencedClasses() {
        return this.referencedClasses;
    }

    public void addReferencedClass(ClassInfo param1) {
        if (this.referencedClasses == null) {
            this.referencedClasses = new HashSet<ClassInfo>();
        }
        this.referencedClasses.add(param1);
    }

    @Override
    public final void incrementReferenceCount() {
        super.incrementReferenceCount();
        this.propagateRename();
    }

    public void setFramesComputed(boolean param1) {
        this.hasFrames = param1;
    }

    public boolean hasFrames() {
        return this.hasFrames;
    }

    public int getSize() {
        return this.getFlags();
    }

    public boolean isSameSignature(BytecodeMethodModel param1) {
        return this.computeOriginalName().equals(param1.computeOriginalName()) && this.getDescriptorText().equals(param1.getDescriptorText());
    }

    public boolean matchesNameAndDescriptor(String param1, String param2) {
        if (!this.computeOriginalName().equals(param1)) return false;
        if (!this.getDescriptorText().equals(param2)) return false;
        return true;
    }

    public boolean hasSameSignature(BytecodeMethodModel param1) {
        if (param1.isPrivate()) return false;
        if (param1.isFinal()) return false;
        if (this.isPrivate()) return false;
        if (!this.isSameSignature(param1)) {
            return false;
        }
        boolean v2 = this.isSameSignature(param1);
        if (this.isPackagePrivate()) {
            if (!param1.isPackagePrivate()) return false;
            if (v2) return true;
            return false;
        }
        if (this.isProtected()) {
            if (param1.isProtected()) return true;
            if (!param1.isPackagePrivate()) return false;
            if (!v2) return false;
            return true;
        }
        if (!param1.isPackagePrivate()) return true;
        if (v2) return true;
        return false;
    }

    @Override
    public String getMethodDescriptor() {
        return this.getOwnerName();
    }

    @Override
    public SupertypeAware getClassDefinition() {
        return this.ownerClass;
    }

    public ConstantOperandScanner getMethodRef() throws DashOException {
        if (this.methodSignature == null) {
            this.methodSignature = new ConstantOperandScanner(this.getAttributes());
            this.instructions = new ClassDataProvider[this.methodSignature.buffer.size()];
            this.rewrittenInstructions = new ClassDataProvider[this.methodSignature.writeBuffer.size()];
        }
        return this.methodSignature;
    }

    public void setInstruction(int param1, ClassDataProvider param2) {
        this.instructions[param1] = param2;
    }

    public void setRewrittenInstruction(int param1, ClassDataProvider param2) {
        this.rewrittenInstructions[param1] = param2;
    }

    public CodeAttribute2 getAttributes() {
        return this.methodAttributes;
    }

    public GroupedResourceEntry getStackMapTable() {
        return this.stackMapTable;
    }

    public void setStackMapTable(GroupedResourceEntry param1) {
        this.stackMapTable = param1;
        this.addParameter(param1);
    }

    public ExceptionsAttribute getExceptionTable() {
        return this.exceptionTable;
    }

    public void setExceptionTable(ExceptionsAttribute param1) {
        this.exceptionTable = param1;
        this.addParameter(param1);
    }

    /** Removes local-variable metadata; querying access flags must never mutate code. */
    public boolean removeLocalVariables() {
        if (this.methodAttributes == null) {
            return false;
        }
        Iterator<ClassFileAttribute> v1 = this.methodAttributes.getAttributes().iterator();
        while (v1.hasNext()) {
            ClassFileAttribute v2 = v1.next();
            if (!(v2 instanceof LocalVariableTableAttribute)) continue;
            v1.remove();
            return true;
        }
        return false;
    }

    public void clearFrames() {
        if (this.methodAttributes == null) {
            return;
        }
        LocalVariableTableAttribute v1 = this.methodAttributes.getLineNumbers();
        if (v1 == null) {
            return;
        }
        boolean v2 = false;
        Iterator<LocalVariableTableAttribute.LocalVariable> v3 = v1.iterator();
        while (true) {
            if (!v3.hasNext()) {
                if (!v2) break;
                v1.refresh();
                break;
            }
            LocalVariableTableAttribute.LocalVariable v4 = v3.next();
            if (v4.getStartPc() == 0) continue;
            v3.remove();
            v2 = true;
        }
    }

    public boolean removeLocalVariableTypes() {
        if (this.methodAttributes == null) {
            return false;
        }
        Iterator<ClassFileAttribute> v1 = this.methodAttributes.getAttributes().iterator();
        while (v1.hasNext()) {
            ClassFileAttribute v2 = v1.next();
            if (!(v2 instanceof LocalVariableTableAttribute3)) continue;
            v1.remove();
            return true;
        }
        return false;
    }

    public final void resetFrames() {
        if (!this.isEmpty() && !this.isStaticInitializer()) {
            this.addFlags(64);
        }
    }

    @Override
    public void readAttributes(ClassRepository param1, CompactMap param2) {
        assert (this.methodSignature != null) : this.ownerClass.getSimpleName() + "." + this.getOriginalName();
        super.readAttributes(param1, param2);
        if (this.methodAttributes != null) {
            for (ClassDataProvider v6 : this.instructions) {
                v6.getClassData().accept(param1, param2);
            }
            for (ClassDataProvider v6 : this.rewrittenInstructions) {
                v6.getClassData().accept(param1, param2);
            }
        }
        Iterator<PoolItemProvider> v3 = this.localVariables.iterator();
        while (true) {
            if (!v3.hasNext()) {
                this.writeAttributes(param1, param2);
                return;
            }
            PoolItemProvider v4 = (PoolItemProvider)v3.next();
            v4.getCodeRange().accept(param1, param2);
        }
    }

    public void writeAttributes(ClassRepository param1, CompactMap param2) {
        Iterator v3 = this.modifiers.iterator();
        while (v3.hasNext()) {
            ClassFileAttribute v4 = (ClassFileAttribute)v3.next();
            if (!v4.isResolved()) continue;
            v4.accept(param1, param2);
        }
        return;
    }

    @Override
    public void refreshDescriptorReference(NameMapper param1) throws DashOException {
        super.refreshDescriptorReference(param1);
        ClassConstant2 v2 = this.ownerClass.getConstantPool();
        NameAndTypeConstant v3 = (NameAndTypeConstant)new NameAndTypeConstant(this.returnType, this.descriptor).canonicalize();
        this.classInfo = this.ownerClass.isInterface() ? (InterfaceMethodrefConstant)new InterfaceMethodrefConstant(v2, v3).canonicalize() : (MethodrefConstant)new MethodrefConstant(v2, v3).canonicalize();
        Iterator v4 = this.modifiers.iterator();
        while (v4.hasNext()) {
            ClassFileAttribute v5 = (ClassFileAttribute)v4.next();
            if (!v5.isResolved()) continue;
            v5.accept(param1);
        }
        return;
    }

    public void ensureFrames() {
        this.modifiers.clear();
    }

   public void read(DataInput param1, ConstantPool param2) throws IOException, DashOException {
      this.setFlags(param1.readShort());
      this.returnType = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
      this.descriptor = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
      int v3 = param1.readUnsignedShort();

      for (int v4 = 0; v4 < v3; v4++) {
         var v5 = ClassFileAttribute.read(param1, param2);
         if (v5 instanceof CodeAttribute2) {
            this.methodAttributes = (CodeAttribute2)v5;
            InstructionWidener.widenMethod(this.methodAttributes);
         } else if (v5 instanceof ExceptionsAttribute) {
            this.exceptionTable = (ExceptionsAttribute)v5;
         } else if (v5 instanceof GroupedResourceEntry) {
            this.stackMapTable = (GroupedResourceEntry)v5;
         }

         this.addParameter(v5);
      }

      this.modifiers.trimToSize();
   }

    public void clear() {
        if (this.methodAttributes != null && this.methodSignature != null) {
            this.methodAttributes.setCode(this.methodSignature.toByteArray());
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        param1.writeShort(this.getSize());
        param1.writeShort(this.returnType.getIndex());
        param1.writeShort(this.descriptor.getIndex());
        super.write(param1, param2);
    }

   public void computeFrames() {
      if (this.methodAttributes != null) {
         assert this.methodSignature != null : this.ownerClass.getSimpleName() + "." + this.getOriginalName();

         int v1 = this.instructions == null ? 0 : this.instructions.length;
         var v2 = this.methodSignature.buffer;

         for (int v3 = 0; v3 < v1; v3++) {
            var v4 = this.instructions[v3];
            var v5 = v2.get(v3);
            if (v4 instanceof BytecodeMethodModel) {
               var v6 = (BytecodeMethodModel)v4;
               int v7 = this.methodSignature.readInt(v5);
               switch (v7) {
                  case 182:
                     if (v6.ownerClass.isInterface()) {
                        DashoCommandRuntime.logger
                           .printMessage(
                              new UnsupportedFormatException(
                                 "Method " + this + " invokes interface method " + v6 + " with invokevirtual on interface " + v6.ownerClass.getBinaryName()
                              )
                           );
                     }
                     break;
                  case 185:
                     if (!v6.ownerClass.isInterface()) {
                        this.methodSignature.writeInt(v5, 182);
                        this.methodSignature.writeInt(v5 + 3, 0);
                     }
               }
            }

            // NOTE(deobf): slotFor - findEntry() can hand back a canonical constant that was never
            // stamped into this class pool (index -1). Writing that index put 0xFFFF into the code
            // bytes, so make sure every operand resolves to a real slot first.
            this.setCodeLength(this.slotFor(v4.getClassData()), v5);
         }

         v1 = this.rewrittenInstructions.length;
         v2 = this.methodSignature.writeBuffer;

         for (int var11 = 0; var11 < v1; var11++) {
            // NOTE(deobf): rewrittenInstructions is sparse; slots without a rewrite stay null.
            if (this.rewrittenInstructions[var11] == null) continue;
            this.setCodeLength(this.slotFor(this.rewrittenInstructions[var11].getClassData()), v2.get(var11));
         }

         v2 = this.methodSignature.readBuffer;

         for (int var12 = 0; var12 < this.localVariables.size(); var12++) {
            var var14 = this.localVariables.get(var12).getCodeRange();
            this.setCodeLength(this.slotFor(var14), v2.get(var12));
         }
      }
   }

    /*
     * NOTE(deobf): slotFor - the official build always resolves an operand through a pool that
     * already holds the constant, so findEntry().getIndex() is a real slot. In this rebuild the
     * constant can live only in the global CACHE (index -1), which used to be encoded as 0xFFFF.
     * Look the item up by slot, then append it so the code bytes stay verifiable.
     */
    private final int slotFor(ConstantPoolItem param1) {
        if (param1 == null) {
            return -1;
        }
        ConstantPool v2 = this.ownerClass.getInnerClassTable();
        if (v2 == null) {
            return param1.getIndex();
        }
        ConstantPoolItem v3 = v2.findEntry(param1);
        int v4 = v3 == null ? -1 : v2.indexOf(v3);
        if (v4 <= 0) {
            v4 = v2.indexOf(param1);
        }
        if (v4 <= 0) {
            v4 = ConstantPool.appendConstant(v2, param1);
        }
        return v4 > 0 ? v4 : param1.getIndex();
    }

    private final void setCodeLength(int param1, int param2) {
        int v3 = this.methodSignature.readInt(param2);
        if (v3 == 18) {
            assert (param1 > 255) : "LDC Error " + this.ownerClass.getSimpleName() + "." + this.getOriginalName() + "(): " + param1;
            this.methodSignature.writeInt(param2 + 1, param1 & 0xFF);
            return;
        }
        if (v3 == 19 && param1 <= 255) {
            this.methodSignature.writeInt(param2, 18);
            this.methodSignature.writeInt(param2 + 1, param1 & 0xFF);
            this.methodSignature.writeInt(param2 + 2, 0);
            return;
        }
        this.methodSignature.writeInt(param2 + 1, param1 >> 8 & 0xFF);
        this.methodSignature.writeInt(param2 + 2, param1 & 0xFF);
    }

    public String getName() {
        return this.getNameWithPrefix(true);
    }

    public String getNameWithPrefix(boolean param1) {
        StringBuilder v2 = new StringBuilder();
        if (this.isStaticInitializer()) {
            if (param1) {
                v2.append(this.ownerClass.getSimpleName()).append(' ');
            }
            v2.append(this.getOriginalName());
            return v2.toString();
        }
        v2.append(this.getGenericSignature());
        if (v2.length() > 0) {
            v2.append(' ');
        }
        v2.append(this.getInternalName()).append(' ');
        if (param1) {
            v2.append(this.ownerClass.getSimpleName()).append('.');
        }
        v2.append(this.isEmpty() ? this.ownerClass.getSourceFile() : this.getOriginalName()).append('(').append(this.getOwnerName()).append(')');
        return v2.toString();
    }

    @Override
    public void captureOriginalName() {
        super.captureOriginalName();
        if (this.methodName == null) {
            this.methodName = this.getDescriptorText();
        }
    }

    public String getDescriptorString() {
        if (this.methodName == null) {
            this.captureOriginalName();
        }
        return this.methodName;
    }

    public String getOwnerName() {
        if (this.methodDescriptor == null) {
            this.methodDescriptor = TypeSignatureFormatter.getParameterTypes(this.getDescriptorString());
        }
        return this.methodDescriptor;
    }

    public String getInternalName() {
        if (this.ownerInternalName == null) {
            this.ownerInternalName = TypeSignatureFormatter.getReturnType(this.getDescriptorString());
        }
        return this.ownerInternalName;
    }

    public String getSimpleName() {
        return this.getRenamedName() == null ? this.getOwnerName() : TypeSignatureFormatter.getParameterTypes(this.getDescriptorText());
    }

    public String getKey() {
        return this.getRenamedName() == null ? this.getInternalName() : TypeSignatureFormatter.getReturnType(this.getDescriptorText());
    }

    @Override
    public int compareTo(@NonNull BytecodeMethodModel param1) {
        int v2 = this.getOriginalName().compareTo(param1.getOriginalName());
        if (v2 == 0) {
            v2 = this.getSimpleName().compareTo(param1.getSimpleName());
        }
        return v2;
    }

    public boolean isEmpty() {
        return this.isConstructor;
    }

    public boolean isStaticInitializer() {
        return this.isStaticInitializer;
    }

    @Override
    public void collectReferences(AttributeVisitor param1) {
        super.collectReferences(param1);
        if (this.methodAttributes != null) {
            this.methodAttributes.visitAttributes(param1);
        }
    }

    public boolean isSyntheticImplementation() {
        return this.framesComputed;
    }

    public void setSyntheticImplementation(boolean param1) {
        this.framesComputed = param1;
    }

    public void setSourcePosition(ClassConstant2 param1) {
        this.localVariables.add(param1);
    }

    public void setOwnerClass(ClassInfo param1) {
        this.localVariables.add(new MethodReference(param1));
    }

    public void setSourcePositionWithClass(ClassConstant2 param1, ClassInfo param2) {
        this.localVariables.add(new LocalVariable(param2, param1));
    }

    public void setLineNumber(ConstantPoolItem param1) {
        this.localVariables.add(param1);
    }

    public String getDisplayName() {
        return this.ownerClass.getOriginalName() + "." + this.originalName + this.declaringClassName;
    }

    private static class MethodReference
    implements PoolItemProvider {
        private final ClassInfo ownerClass;

        public MethodReference(ClassInfo param1) {
            this.ownerClass = param1;
        }

        @Override
        public ConstantPoolItem getCodeRange() {
            return this.ownerClass.getConstantPool();
        }
    }

    private static class LocalVariable
    implements PoolItemProvider {
        private final ClassInfo ownerClass;
        private final int slotIndex;

        public LocalVariable(ClassInfo param1, ClassConstant2 param2) {
            this.ownerClass = param1;
            this.slotIndex = param2.getClassName().lastIndexOf(91) + 1;
        }

        @Override
        public ConstantPoolItem getCodeRange() {
            Utf8Constant2 v1 = Utf8Constant2.intern(LocalVariable.getVariableName(this.ownerClass.getResolvedRef(), this.slotIndex));
            return new ClassConstant2(v1).canonicalize();
        }

        private static String getVariableName(ClassName param0, int param1) {
            return StringUtils.repeat('[', param1) + param0.getTypeDescriptor();
        }
    }
}
