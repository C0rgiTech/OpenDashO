package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.attributes.AttributeContainer;
import com.preemptive.dasho.bytecode.attributes.AttributeVisitor;
import com.preemptive.dasho.bytecode.constantpool.BootstrapMethodsAttribute;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.attributes.ClassEntryGroup;
import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.bytecode.constantpool.ClassReferenceTable;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.attributes.CompositeEntry;
import com.preemptive.dasho.bytecode.constantpool.ConstantEntry;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.bytecode.attributes.EmptyByteArrayEntry;
import com.preemptive.dasho.bytecode.attributes.GroupedResourceEntry;
import com.preemptive.dasho.bytecode.attributes.JdkLibraryEntry;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.bytecode.analysis.MappedNameSet;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.attributes.SourceFileAttribute;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.dasho.bytecode.attributes.VisibleAnnotationsAttribute;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.Externalizable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class ClassInfo
extends AbstractMemberInfo
implements Comparable<ClassInfo>,
SupertypeAware {
    private static final ClassName SERIALIZABLE_CLASS = new ClassName(Serializable.class.getName());
    private static final ClassName EXTERNALIZABLE_CLASS = new ClassName(Externalizable.class.getName());
    private short majorVersion;
    private short minorVersion;
    private String className;
    private String sourceFile;
    private String packageName;
    private String shortName;
    private boolean verified = true;
    private boolean serializable = false;
    private ClassConstant2 constantPool;
    private ClassConstant2 superClassRef;
    private ClassInfo superClass;
    private GroupedResourceEntry classFileData;
    private boolean superClassResolved;
    private boolean superClassResolvable;
    private ConstantPool innerClassTable;
    private String binaryName;
    private final List<ClassReference> attributes = new ArrayList<ClassReference>();
    private final List<BytecodeFieldModel> methods = new ArrayList<BytecodeFieldModel>();
    private final List<BytecodeMethodModel> fields = new ArrayList<BytecodeMethodModel>();
    private final List<BytecodeMethodModel> unusedMembers = new ArrayList<BytecodeMethodModel>();
    private String signature;
    private boolean analyzed = false;
    private boolean modified = false;
    private Set<ClassName> referencedClasses = new HashSet<ClassName>();
    // NOTE(deobf): collect once - analyzeReportFile runs once per output stage (OutputArchiveBuilder,
    // JarOutputTask, DirectoryOutputTask, WarOutputStage).  The member rebuild rewrites the code
    // bytes with the slot numbers of the rebuilt pool, so a second pass would read those
    // slots back as if they were the source pool and corrupt every operand.
    public transient boolean deobfMembersCollected;
    private int classId = 0;
    private boolean library = false;

    public boolean isBeforeJava5() {
        if (this.majorVersion >= 49) return false;
        return true;
    }

    public boolean isJava6OrLater() {
        return this.majorVersion >= 50;
    }

    public boolean isJava7OrLater() {
        if (this.majorVersion < 51) return false;
        return true;
    }

    public boolean isJava9OrLater() {
        return this.majorVersion >= 53;
    }

    public boolean isJava11OrLater() {
        if (this.majorVersion < 55) return false;
        return true;
    }

    public boolean hasMethodHandles() {
        return this.isJava6OrLater();
    }

    @Override
    public final void incrementReferenceCount() {
        super.incrementReferenceCount();
    }

    public boolean isVerified() {
        return this.verified;
    }

    public boolean isSerializable() {
        return this.serializable;
    }

    public void invalidate() {
        this.verified = false;
    }

    public boolean equals(Object param1) {
        return param1 == this;
    }

    public int hashCode() {
        return System.identityHashCode(this);
    }

    @Override
    public int getSize() {
        return this.getFlags();
    }

    public ClassReferenceTable getBootstrapMethods() {
        ClassFileAttribute v1 = this.findParameter("BootstrapMethods");
        if (v1 == null) {
            return null;
        }
        if (!(v1 instanceof ClassReferenceTable)) {
            throw new DashOError("Inconsistent class attributes, expected BootstrapMethods, but found: " + v1);
        }
        return (ClassReferenceTable)v1;
    }

    @Override
    public String getName2() {
        return this.getSimpleName();
    }

    public String getSignature() {
        if (this.signature == null) {
            this.signature = new ClassName(this.getOriginalName()).getPackagePath();
        }
        return this.signature;
    }

    public ClassConstant2 getConstantPool() {
        return this.constantPool;
    }

   public void resolve(ClassRepository param1) throws DashOException {
      this.analyze(param1);
      if (!this.modified) {
         this.modified = true;

         try {
            for (ClassFileAttribute v3 : this.modifiers) {
               if (v3.isResolved()) {
                  if (v3 instanceof JdkLibraryEntry) {
                     ((JdkLibraryEntry)v3).addClass(param1, this);
                  } else if (v3 instanceof ClassReferenceTable) {
                     ((ClassReferenceTable)v3).addMethodEntry(param1, this);
                  } else {
                     v3.resolve(param1);
                  }
               }
            }

            for (BytecodeMethodModel var9 : this.fields) {
               if (var9.isReferenced()) {
                  for (ClassFileAttribute v5 : var9.modifiers) {
                     if (v5.isResolved()) {
                        v5.resolve(param1);
                     }
                  }
               }
            }

            for (BytecodeFieldModel var10 : this.methods) {
               if (var10.isReferenced()) {
                  for (ClassFileAttribute var12 : var10.modifiers) {
                     if (var12.isResolved()) {
                        var12.resolve(param1);
                     }
                  }
               }
            }
         } catch (DashOClassNotFoundException var6) {
            throw new DashOException("Error while processing " + this.getSimpleName() + ": " + var6.getMessage(), var6);
         }
      }
   }

    public void analyze(ClassRepository param1) throws DashOException {
        if (this.analyzed) {
            return;
        }
        Iterator<ClassReference> v2;
        try {
            this.analyzed = true;
            this.superClass = param1.parseRuleName(this.superClassRef.getClassName());
            v2 = this.attributes.iterator();
        }
        catch (DashOClassNotFoundException v5) {
            throw new DashOException("Error while processing " + this.getSimpleName() + ": " + v5.getMessage(), v5);
        }
        while (true) {
            if (!v2.hasNext()) {
                if (this.superClassResolvable) return;
                this.testAccess(param1);
                return;
            }
            ClassReference v3 = v2.next();
            ClassInfo v4 = param1.createRuleFromModel(v3.getOwnerClass());
            if (v4 != null) {
                v4.incrementReferenceCount();
            }
            v3.setResolvedClass(v4);
        }
    }

    public boolean isAnalyzed() {
        return this.analyzed;
    }

    public ConstantPool getInnerClassTable() {
        return this.innerClassTable;
    }

    public ConstantPoolItem getInnerClass(int param1) {
        return this.innerClassTable.toArray()[param1];
    }

    public int getInnerClassCount() {
        return this.innerClassTable.size();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public boolean testAccess(ClassRepository param1) throws DashOException {
      if (!this.superClassResolvable) {
         this.superClassResolvable = true;
         if (this.superClass != null) {
            this.superClassResolved = this.superClass.testAccess(param1);
         }

         for (ClassReference v3 : this.attributes) {
            if (this.superClassResolved) {
               break;
            }

            try {
               ClassInfo v4 = v3.getResolvedClass();
               if (v4 == null) {
                  v4 = param1.loadClassByType(v3.getOwnerClass());
               }

               ClassName v5 = v4.getClassRef();
               this.superClassResolved = v5.equals(SERIALIZABLE_CLASS) || v5.equals(EXTERNALIZABLE_CLASS);
            } catch (DashOClassNotFoundException var6) {
            }
         }
      }

      return this.superClassResolved;
   }

    public int getMajorVersion() {
        return this.majorVersion;
    }

    private final void addAttribute(ClassConstant2 param1) {
        this.attributes.add(new ClassReference(param1));
    }

    public List<ClassReference> getAttributes(Predicate<ClassReference> param1) {
        ArrayList<ClassReference> v2 = new ArrayList<ClassReference>();
        Iterator<ClassReference> v3 = this.attributes.iterator();
        while (v3.hasNext()) {
            ClassReference v4 = v3.next();
            if (!param1.test(v4)) continue;
            v2.add(v4);
            v3.remove();
        }
        return v2;
    }

    public List<ClassReference> getAttributeList() {
        return Collections.unmodifiableList(this.attributes);
    }

    public final void addMethod(BytecodeFieldModel param1) {
        this.methods.add(param1);
    }

    public BytecodeFieldModel findMethodByName(String param1) {
        BytecodeFieldModel v3;
        Iterator<BytecodeFieldModel> v2 = this.methods.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (!(v3 = v2.next()).getOriginalName().equals(param1));
        return v3;
    }

    public BytecodeFieldModel findMethod(String param1, String param2, boolean param3) {
        for (BytecodeFieldModel v5 : this.methods) {
            if (!v5.getOriginalName().equals(param1) || !v5.getDescriptorText().equals(param2) || v5.isStatic() != param3) continue;
            return v5;
        }
        return null;
    }

    public void removeMethod(BytecodeFieldModel param1) {
        this.methods.remove(param1);
    }

    public List<BytecodeFieldModel> getMethods() {
        return Collections.unmodifiableList(new ArrayList<BytecodeFieldModel>(this.methods));
    }

    public void addField(BytecodeMethodModel param1) {
        ClassInfo v2 = param1.ownerClass;
        // NOTE(deobf): keep the pool of the class the model was ORIGINALLY parsed from. A model can be
        // adopted twice (plain class -> synthetic holder -> synthetic holder), and the instruction
        // operands always address slot numbers of the original pool, never of an intermediate holder.
        if (v2 != null && param1.__sourcePool == null) {
            param1.__sourcePool = v2.getInnerClassTable();
            param1.__sourcePoolOwner = v2.getBinaryName();
        }
        param1.ownerClass = this;
        this.fields.add(param1);
        if (v2 != null) {
            v2.removeField(param1);
        }
    }

    public BytecodeMethodModel findField(String param1, String param2) {
        for (BytecodeMethodModel v4 : this.fields) {
            if (!v4.getOriginalName().equals(param1) || !v4.getDescriptorText().equals(param2)) continue;
            return v4;
        }
        return null;
    }

    public BytecodeMethodModel findFieldByDescriptor(String param1, String param2, String param3) {
        for (BytecodeMethodModel v5 : this.fields) {
            if (!v5.getOriginalName().equals(param1) || !v5.getOwnerName().equals(param2) || !v5.getInternalName().equals(param3)) continue;
            return v5;
        }
        return null;
    }

    public List<BytecodeMethodModel> findFields(String param1, String param2) {
        ArrayList<BytecodeMethodModel> v3 = new ArrayList<BytecodeMethodModel>();
        Iterator<BytecodeMethodModel> v4 = this.fields.iterator();
        while (v4.hasNext()) {
            BytecodeMethodModel v5 = v4.next();
            if (!v5.getOriginalName().equals(param1) || !v5.getOwnerName().equals(param2)) continue;
            v3.add(v5);
        }
        return v3;
    }

    public List<BytecodeMethodModel> findFieldsByName(String param1) {
        ArrayList<BytecodeMethodModel> v2 = new ArrayList<BytecodeMethodModel>();
        Iterator<BytecodeMethodModel> v3 = this.fields.iterator();
        while (v3.hasNext()) {
            BytecodeMethodModel v4 = v3.next();
            if (!v4.getOriginalName().equals(param1)) continue;
            v2.add(v4);
        }
        return v2;
    }

    public BytecodeMethodModel findMethodEntry(String param1, String param2) {
        for (BytecodeMethodModel v4 : this.getFields()) {
            if (!v4.computeOriginalName().equals(param1) || !v4.getDescriptor().getValue().equals(param2)) continue;
            return v4;
        }
        return null;
    }

    public String getMemberDescriptor(String param1, String param2) {
        BytecodeMethodModel v3 = this.findMethodEntry(param1, param2);
        if (v3 == null) {
            return "(unable to find original method name) " + this.getInternalName() + "." + param1 + param2;
        }
        return v3.getName();
    }

    public BytecodeMethodModel findStaticInitializer() {
        for (BytecodeMethodModel v2 : this.fields) {
            if (!v2.isStaticInitializer()) continue;
            return v2;
        }
        return null;
    }

    public List<BytecodeMethodModel> getFields() {
        return Collections.unmodifiableList(new ArrayList<BytecodeMethodModel>(this.fields));
    }

    public void removeField(BytecodeMethodModel param1) {
        if (!this.fields.remove(param1)) {
            throw new RuntimeException(param1.getName());
        }
    }

    public void clearAttributes() {
        this.modifiers.clear();
        for (BytecodeMethodModel v2 : this.fields) {
            v2.ensureFrames();
        }
    }

    public void clearFields() {
        Iterator<BytecodeMethodModel> v1 = this.fields.iterator();
        while (v1.hasNext()) {
            BytecodeMethodModel v2 = v1.next();
            v2.computeFrames();
        }
        return;
    }

    private final void readFields(DataInput param1, String param2) throws IOException {
        int v3 = param1.readInt();
        if (v3 != -889275714) {
            throw new IOException("Invalid Class, Bad Magic : " + Integer.toHexString(v3));
        }
        this.minorVersion = param1.readShort();
        this.majorVersion = param1.readShort();
        if (this.majorVersion <= 70) {
            this.innerClassTable = new ConstantPool();
            this.innerClassTable.readPool(param1);
            this.setFlags(param1.readShort());
            this.constantPool = (ClassConstant2)this.innerClassTable.getEntry(param1.readUnsignedShort());
            int v4 = param1.readUnsignedShort();
            if (JvmNameConstants.isJavaLangObject(this.constantPool.getClassName())) return;
            this.superClassRef = (ClassConstant2)this.innerClassTable.getEntry(v4);
            return;
        }
        throw new IOException("Invalid Class (" + this.majorVersion + "." + this.minorVersion + ") in class " + param2 + ".  Please recompile with a supported JDK or check for an update to DashO which supports the new version.");
    }

   private final void readMethods(DataInput param1, String param2) throws IOException, DashOException {
      this.readFields(param1, param2);
      int v3 = param1.readUnsignedShort();

      for (int v4 = 0; v4 < v3; v4++) {
         var v5 = this.innerClassTable.getEntry(param1.readUnsignedShort());
         if (!(v5 instanceof ClassConstant2)) {
            throw new DashOError("Malformed class file: Interface points to non-class constant pool entry.");
         }

         this.addAttribute((ClassConstant2)v5);
      }

      v3 = param1.readUnsignedShort();

      for (int var9 = 0; var9 < v3; var9++) {
         this.addMethod(new BytecodeFieldModel(param1, this.innerClassTable));
      }

      v3 = param1.readUnsignedShort();

      for (int var10 = 0; var10 < v3; var10++) {
         this.addField(new BytecodeMethodModel(param1, this.innerClassTable));
      }

      v3 = param1.readUnsignedShort();

      for (int var11 = 0; var11 < v3; var11++) {
         ClassFileAttribute var12 = ClassFileAttribute.read(param1, this.innerClassTable);
         if (var12 instanceof GroupedResourceEntry) {
            this.classFileData = (GroupedResourceEntry)var12;
         } else if (var12 instanceof CompositeEntry) {
            this.serializable = true;
         }

         this.addParameter(var12);
      }
   }

   public void clearMethods() {
      for (BytecodeMethodModel v2 : this.fields) {
         v2.clear();
      }
   }

   public void refreshSignatureFields() {
      var v1 = this.getRenamedName();
      if (v1 != null) {
         this.constantPool = (ClassConstant2)new ClassConstant2(Utf8Constant2.intern(v1)).canonicalize();
         this.binaryName = null;
      }
   }

   @Override
   public void refreshDescriptorReference(NameMapper param1) throws DashOException {
      for (BytecodeMethodModel v3 : this.fields) {
         if (v3.isReferenced()) {
            v3.refreshDescriptorReference(param1);
         }
      }

      for (BytecodeFieldModel var6 : this.methods) {
         if (var6.isReferenced()) {
            var6.refreshDescriptorReference(param1);
         }
      }

      for (ClassFileAttribute var7 : this.modifiers) {
         if (var7.isResolved()) {
            var7.accept(param1);
         }
      }
   }

    public void addReferencedName(String param1) {
        if (!StringUtils.isNumeric(param1)) {
            SourceFileAttribute v2 = this.getEnclosingMethod();
            if (v2 == null) {
                v2 = new SourceFileAttribute(param1);
                this.modifiers.add(v2);
            } else {
                v2.setSourceFile(param1);
            }
            v2.resolve();
        }
    }

    public void addDependency(String param1) {
        if (!StringUtils.isNumeric(param1)) {
            EmptyByteArrayEntry v2 = new EmptyByteArrayEntry(param1);
            this.modifiers.add(v2);
            v2.resolve();
        }
    }

    public void resolveInnerClasses(ClassRepository param1) {
        CompactMap v2 = new CompactMap(false);
        for (BytecodeMethodModel v4 : this.fields) {
            if (v4.isSyntheticImplementation()) continue;
            v4.readAttributes(param1, v2);
        }
        this.writeTo(param1, v2);
    }

    @Override
    public void writeTo(ClassRepository param1, CompactMap param2) {
        this.getConstantPool().accept(param1, param2);
        if (this.superClass != null) {
            this.superClass.getConstantPool().accept(param1, param2);
        } else if (this.superClassRef != null) {
            this.superClassRef.accept(param1, param2);
        }
        for (ClassFileAttribute v4 : this.modifiers) {
            if (!v4.isResolved()) continue;
            v4.accept(param1, param2);
        }
        for (ClassReference v4 : this.attributes) {
            v4.getReference().accept(param1, param2);
        }
        Iterator<BytecodeFieldModel> v3 = this.methods.iterator();
        while (true) {
            BytecodeFieldModel v4;
            if (!v3.hasNext()) {
                // NOTE(deobf): pool layout is fixed once - the slot numbers that the rewritten
                // method bodies carry are produced against exactly this array (ConstantPool.CURRENT
                // / appendConstant), so the array must not be renumbered afterwards.  The original
                // a/g9 write path never rebuilds the table at this point either; compacting it here
                // (adoptSlots / clear + restoreOriginalPool) renumbered every entry and every operand
                // written earlier then pointed at the wrong constant - e.g. invokespecial ended up
                // on a Utf8 entry, which the verifier reports as "Illegal type in constant pool".
                this.innerClassTable.setIndex(param2);
                return;
            }
            v4 = v3.next();
            v4.readAttributes(param1, param2);
        }
    }

    public void computeSignatures() {
        for (BytecodeMethodModel bytecodeMethodModel : this.fields) {
            bytecodeMethodModel.ownerClass = this;
        }
        Iterator<BytecodeFieldModel> v1 = this.methods.iterator();
        while (v1.hasNext()) {
            BytecodeFieldModel obfuscationRule = v1.next();
            obfuscationRule.ownerClass = this;
        }
        return;
    }

    public int write(OutputStream param1) throws IOException {
        int v3;
        DataOutputStream v2 = new DataOutputStream(param1);
        // NOTE(deobf): publish the pool being serialised so shared constants resolve here
        ConstantPool v99 = ConstantPool.CURRENT;
        ConstantPool.CURRENT = this.innerClassTable;
        v2.writeInt(-889275714);
        v2.writeShort(this.minorVersion);
        v2.writeShort(this.majorVersion);
        this.innerClassTable.writePool(v2);
        v2.writeShort(this.getSize());
        v2.writeShort(this.constantPool.getIndex());
        // NOTE(deobf): official a.g9.c writes the real super_class index
        // (L16 -> L18 / L14 / L10: superClass != null -> its ClassConstant index,
        //  else superClassRef index, else 0 for java/lang/Object).
        if (this.superClassRef != null) {
            v3 = this.superClass != null ? this.superClass.getConstantPool().getIndex() : this.superClassRef.getIndex();
        } else {
            v3 = 0;
        }
        v2.writeShort(v3);
        v2.writeShort(this.attributes.size());
        for (ClassReference v52 : this.attributes) {
            v2.writeShort(v52.getReference().getIndex());
        }
        v2.writeShort(this.methods.size());
        for (BytecodeFieldModel v52 : this.methods) {
            v52.write(v2, this.innerClassTable);
        }
        ArrayList v4 = new ArrayList();
        for (BytecodeMethodModel v6 : this.fields) {
            if (v6.isSyntheticImplementation()) continue;
            v4.add(v6);
        }
        v2.writeShort(v4.size());
        Iterator v5 = v4.iterator();
        while (true) {
            BytecodeMethodModel v6;
            if (!v5.hasNext()) {
                this.write(v2, this.innerClassTable);
                int v98 = v2.size();
                ConstantPool.CURRENT = v99;
                return v98;
            }
            v6 = (BytecodeMethodModel)v5.next();
            v6.write(v2, this.innerClassTable);
        }
    }

    @NonNull
    public static ClassInfo fromBytes(String param0, byte[] param1) throws DashOException {
        return ClassInfo.fromBytes(new ClassName(param0), param1);
    }

    /*
     * Exception decompiling
     */
    @NonNull
   public static ClassInfo fromBytes(ClassName param0, byte[] param1) throws com.preemptive.exception.DashOException {
      try {
         ClassInfo v6;
         try (ByteArrayInputStream v2 = new ByteArrayInputStream(param1);
              DataInputStream v4 = new DataInputStream(v2)) {
            v6 = new ClassInfo();
            v6.readMethods(v4, param0.getInternalName());
         }

         return v6;
      } catch (ClassFormatError var35) {
         throw new com.preemptive.exception.DashOException("IllegalClass " + param0.getName() + ": " + var35.getLocalizedMessage(), var35);
      } catch (IOException var36) {
         throw new com.preemptive.exception.DashOException("Error reading " + param0.getName() + ": " + var36.getLocalizedMessage(), var36);
      }
   }

    @Override
    public String toString() {
        return this.buildDisplayName("CLASS: ", this.getBinaryName(), this.originalName);
    }

    public ClassName getSuperClassRef() {
        if (this.superClassRef == null) {
            return null;
        }
        ClassName className = this.superClassRef.toClassRef();
        return className;
    }

    public String getBinaryName() {
        if (this.binaryName == null) {
            this.binaryName = this.constantPool.getClassName();
        }
        return this.binaryName;
    }

    public ClassInfo getSuperClass(ClassRepository param1) {
        if (this.superClass != null) return this.superClass;
        ClassName v2 = this.getSuperClassRef();
        if (v2 == null) return this.superClass;
        try {
            this.superClass = param1.loadClassByType(v2);
            return this.superClass;
        }
        catch (DashOException v3) {
            throw new RuntimeException(v3);
        }
    }

    public List<ConstantEntry> getInterfaces() {
        for (ClassFileAttribute v2 : this.modifiers) {
            if (!(v2 instanceof BootstrapMethodsAttribute)) continue;
            return ((BootstrapMethodsAttribute)v2).getEntries();
        }
        return null;
    }

    public ConstantEntry getPrimaryInterface() {
        ConstantEntry v3;
        ClassConstant2 v5;
        List<ConstantEntry> v1 = this.getInterfaces();
        if (v1 == null) return null;
        Iterator<ConstantEntry> v2 = v1.iterator();
        do {
            if (!v2.hasNext()) return null;
            v3 = v2.next();
            var v4 = v3.getFirstReference();
            v5 = null;
            if (!(v4 instanceof ClassInfo)) {
                if (!(v4 instanceof ClassConstant2)) continue;
                v5 = (ClassConstant2)v4;
                continue;
            }
            v5 = ((ClassInfo)v4).getConstantPool();
        } while (v5 == null || !v5.getClassName().equals(this.getBinaryName()));
        return v3;
    }

    public static String normalizeName(String param0) {
        if (param0 == null) {
            return null;
        }
        StringBuilder v1 = new StringBuilder(param0);
        if (param0.endsWith(".class")) {
            v1.setLength(v1.length() - 6);
        }
        int v2 = 0;
        while (true) {
            if (v2 >= v1.length()) {
                if (v1.charAt(0) != '.') return v1.toString();
                v1.deleteCharAt(0);
                return v1.toString();
            }
            char v3 = v1.charAt(v2);
            if (v3 == '/' || v3 == '\\') {
                v1.setCharAt(v2, '.');
            }
            ++v2;
        }
    }

    private static String replaceDots(String param0) {
        String string;
        if (param0 == null) {
            return null;
        }
        int v1 = param0.lastIndexOf(46);
        if (v1 < 0) {
            string = param0;
            return string;
        }
        string = param0.substring(v1 + 1);
        return string;
    }

    @Override
    public void captureOriginalName() {
        if (this.originalName == null) {
            this.originalName = this.getBinaryName();
        }
    }

    public String getModifiersText() {
        return Modifier.toString(this.getOriginalFlags() & 0x61F);
    }

    public String getSimpleName() {
        if (this.className == null) {
            this.className = ClassInfo.normalizeName(this.getOriginalName());
        }
        return this.className;
    }

    public String getInternalName() {
        return ClassInfo.normalizeName(this.getOriginalName());
    }

    public SourceFileAttribute getEnclosingMethod() {
        for (ClassFileAttribute v2 : this.getParameters()) {
            if (!(v2 instanceof SourceFileAttribute)) continue;
            return (SourceFileAttribute)v2;
        }
        return null;
    }

    @Override
    public void setInternalName(String param1) throws DashOException {
        super.setInternalName(param1);
        this.packageName = null;
        this.shortName = null;
        SourceFileAttribute v2 = this.getEnclosingMethod();
        if (v2 != null && v2.isResolved()) {
            String v3 = this.getShortName();
            v2.setSourceFile(v3 + ".java");
        }
    }

    public String getPackageName() {
        if (this.packageName == null) {
            this.packageName = ClassInfo.normalizeName(this.getRenamedName());
        }
        return this.packageName;
    }

    @Override
    public int compareTo(ClassInfo param1) {
        return this.getSimpleName().compareTo(param1.getSimpleName());
    }

    public String getSourceFile() {
        if (this.sourceFile == null) {
            this.sourceFile = ClassInfo.replaceDots(this.getSimpleName());
        }
        return this.sourceFile;
    }

    public String getShortName() {
        if (this.shortName == null) {
            this.shortName = ClassInfo.replaceDots(this.getPackageName());
        }
        return this.shortName;
    }

    public boolean isInstrumentationClass() {
        return ClassInfo.isInstrumentationName(this.getOriginalName());
    }

    public static boolean isInstrumentationName(String param0) {
        return param0.startsWith("com/preemptive/instrumentation/");
    }

    public void writeAttributes(AttributeVisitor param1, ProjectConfig param2) {
        AttributeVisitor v3 = null;
        if (this.hasFields() || this.hasMethods() || this.hasInterfaces()) {
            v3 = new MappedNameSet(param2);
            ((MappedNameSet)v3).getNames().remove("RuntimeVisibleAnnotations");
        }
        if (this.hasSuperClass()) {
            v3 = new MappedNameSet(param2);
            ((MappedNameSet)v3).getNames().remove("Signature");
        }
        if (this.hasEnclosingMethod()) {
            v3 = new MappedNameSet(param2);
            ((MappedNameSet)v3).getNames().remove("RuntimeVisibleAnnotations");
            ((MappedNameSet)v3).getNames().remove("MethodParameters");
            ((MappedNameSet)v3).getNames().remove("RuntimeVisibleParameterAnnotations");
        }
        if (v3 == null) {
            v3 = param1;
        }
        this.collectReferences(v3);
        for (BytecodeMethodModel bytecodeMethodModel : this.fields) {
            bytecodeMethodModel.collectReferences(v3);
        }
        Iterator<BytecodeFieldModel> v4 = this.methods.iterator();
        while (v4.hasNext()) {
            BytecodeFieldModel obfuscationRule = v4.next();
            obfuscationRule.collectReferences(v3);
        }
        return;
    }

    public boolean referencesClass(ClassInfo param1) {
        boolean v2 = false;
        if (param1 != null) {
            while (param1.superClass != null) {
                if (this.equals(param1.superClass)) {
                    v2 = true;
                    break;
                }
                param1 = param1.superClass;
            }
        }
        return v2;
    }

    public boolean canMerge(ClassInfo param1, ClassRepository param2) throws DashOException {
        HashSet<ClassName> v3 = new HashSet<ClassName>();
        return this.addMemberRefs(param1.getResolvedRef(), v3, param2);
    }

    private final boolean addMemberRefs(ClassName param1, Set<ClassName> param2, ClassRepository param3) throws DashOException {
        for (ClassReference v5 : this.getAttributeList()) {
            ClassName v6 = v5.getTargetClass();
            ClassInfo v7 = v5.getResolvedClass();
            if (param2.contains(v6)) continue;
            if (v6.equals(param1)) {
                return true;
            }
            param2.add(v6);
            if (v7 == null) {
                v7 = param3.resolveClass(v6.getInternalName());
            }
            v7.incrementReferenceCount();
            if (v7.addMemberRefs(param1, param2, param3)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasSameMembers(ClassInfo param1) {
        ClassReference v3;
        Iterator<ClassReference> v2 = this.attributes.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!param1.equals((v3 = v2.next()).getResolvedClass()));
        return true;
    }

    public ClassInfo getSuperclass() {
        return this.superClass;
    }

    public ClassName getClassRef() {
        return new ClassName(this.getOriginalName());
    }

    public ClassName getResolvedRef() {
        return new ClassName(this.renamedName == null ? this.getOriginalName() : this.renamedName);
    }

    public List<BytecodeMethodModel> getUnusedMembers() {
        return this.unusedMembers;
    }

   public boolean isCompatible(@NonNull ClassInfo param1, @NonNull ClassRepository param2) throws DashOException {
      var v3 = this.getResolvedRef();
      if (v3.equals(param1.getResolvedRef())) {
         return true;
      } else if (v3.equals(ClassName.OBJECT)) {
         return true;
      } else {
         if (this.isInterface()) {
            HashSet v4 = new HashSet();
            var v5 = param1;

            while (v5 != null) {
               if (v5.addMemberRefs(v3, v4, param2)) {
                  return true;
               }

               v5 = v5.getSuperClass(param2);
            }
         } else {
            if (param1.isInterface()) {
               return false;
            }

            var var6 = param1;

            while (var6 != null) {
               var var7 = var6.getResolvedRef();
               if (v3.equals(var7)) {
                  return true;
               }

               var6 = var6.getSuperClass(param2);
            }
         }

         return false;
      }
   }

   public ClassInfo findCommonSuperclass(@NonNull ClassInfo param1, @NonNull ClassRepository param2, boolean param3) throws DashOException {
      if (this.isCompatible(param1, param2)) {
         return this;
      } else if (param1.isCompatible(this, param2)) {
         return param1;
      } else {
         if (!this.isInterface() && !param1.isInterface()) {
            var v4 = new HashSet();

            for (ClassInfo v5 = this; v5 != null; v5 = v5.getSuperClass(param2)) {
               v4.add(v5.getResolvedRef());
            }

            for (ClassInfo var7 = param1; var7 != null; var7 = var7.getSuperClass(param2)) {
               ClassName v6 = var7.getResolvedRef();
               if (v4.contains(v6)) {
                  if (param3 && !param2.containsClassForType(v6)) {
                     return param2.findClassByType(ClassName.OBJECT);
                  }

                  return var7;
               }
            }
         }

         return param2.findClassByType(ClassName.OBJECT);
      }
   }
    public boolean supportsNestmates(@NonNull ClassInfo param1) {
        if (this.majorVersion < 55) return false;
        if (param1.majorVersion < 55) {
            return false;
        }
        if (this == param1) {
            return true;
        }
        ClassInfo v2 = this.getNestHost();
        ClassInfo v3 = param1.getNestHost();
        if (v2 == null) return false;
        if (!v2.equals(v3)) return false;
        return true;
    }

    private final ClassInfo getNestHost() {
        ClassConstant v1 = (ClassConstant)this.findParameter("NestHost");
        if (v1 == null) {
            return this;
        }
        ClassInfo v2 = v1.getClassModel();
        if (v2 == null) {
            return null;
        }
        if (!this.getResolvedRef().getPackageName().equals(v2.getResolvedRef().getPackageName())) {
            return null;
        }
        ClassEntryGroup v3 = (ClassEntryGroup)v2.findParameter("NestMembers");
        if (v3 == null) {
            return null;
        }
        if (v3.getClassInfos().contains(this)) {
            return v2;
        }
        return null;
    }

    @Override
    public ClassInfo getNestMember() {
        return this;
    }

    @Override
    public boolean containsAllTypes(Collection<PatternSpec> param1) {
        return PatternSpec.matchesAnyOf(param1, this.referencedClasses);
    }

    @Override
    public boolean hasResolvedSupertypes() {
        return true;
    }

    public void addAnnotation(ClassName param1) {
        this.referencedClasses.add(param1);
    }

    public void addAnnotations(Collection<ClassName> param1) {
        this.referencedClasses.addAll(param1);
    }

    public Set<ClassName> getReferencedClasses() {
        return this.referencedClasses;
    }

    public boolean hasFields() {
        if (this.modifiers.isEmpty()) {
            return false;
        }
        for (ClassFileAttribute v2 : this.modifiers) {
            AttributeContainer v3;
            if (!(v2 instanceof AttributeContainer) || !(v3 = (AttributeContainer)v2).isSynthetic()) continue;
            return true;
        }
        return false;
    }

    public boolean hasMethods() {
        if (this.modifiers.isEmpty()) {
            return false;
        }
        for (ClassFileAttribute v2 : this.modifiers) {
            AttributeContainer v3;
            if (!(v2 instanceof AttributeContainer) || !(v3 = (AttributeContainer)v2).hasDeprecated()) continue;
            return true;
        }
        return false;
    }

    public boolean hasSuperClass() {
        AttributeContainer v3;
        ClassFileAttribute v2;
        if (this.modifiers.isEmpty()) {
            return false;
        }
        Iterator v1 = this.modifiers.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!((v2 = (ClassFileAttribute)v1.next()) instanceof AttributeContainer) || !(v3 = (AttributeContainer)v2).isSignaturePresent());
        return true;
    }

    public boolean hasInterfaces() {
        if (this.modifiers.isEmpty()) {
            return false;
        }
        for (ClassFileAttribute v2 : this.modifiers) {
            AttributeContainer v3;
            if (!(v2 instanceof AttributeContainer) || !(v3 = (AttributeContainer)v2).isRuntimeInvisible()) continue;
            return true;
        }
        return false;
    }

    public boolean hasEnclosingMethod() {
        VisibleAnnotationsAttribute v3;
        ClassFileAttribute v2;
        if (this.modifiers.isEmpty()) {
            return false;
        }
        Iterator v1 = this.modifiers.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!((v2 = (ClassFileAttribute)v1.next()) instanceof VisibleAnnotationsAttribute) || !(v3 = (VisibleAnnotationsAttribute)v2).hasRuntimeVisibleAttribute());
        return true;
    }

    public int getClassId() {
        return this.classId;
    }

    public void setClassId(int param1) {
        this.classId = param1;
    }

    public boolean isLibrary() {
        return this.library;
    }
}
