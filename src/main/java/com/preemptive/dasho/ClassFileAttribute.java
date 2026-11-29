package com.preemptive.dasho;

import com.preemptive.dasho.AttributeWithPayload;
import com.preemptive.dasho.BootstrapMethodsAttribute;
import com.preemptive.dasho.ByteArrayEntry;
import com.preemptive.dasho.ClassConstant;
import com.preemptive.dasho.ClassEntryGroup;
import com.preemptive.dasho.ClassReferenceTable;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.ClassTransformer;
import com.preemptive.dasho.CodeAttribute2;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.CompositeEntry;
import com.preemptive.dasho.ConstantIndexTable;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.DashoEntity;
import com.preemptive.dasho.DashoLogger;
import com.preemptive.dasho.DiscardedByteArrayEntry;
import com.preemptive.dasho.ExceptionsAttribute;
import com.preemptive.dasho.GroupedResourceEntry;
import com.preemptive.dasho.InvisibleParameterAnnotationsAttribute;
import com.preemptive.dasho.JdkLibraryEntry;
import com.preemptive.dasho.LineNumberTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute3;
import com.preemptive.dasho.MemberRefConstant;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.RawAttributeBytes;
import com.preemptive.dasho.RawByteArrayEntry;
import com.preemptive.dasho.SourceDirAttribute;
import com.preemptive.dasho.SourceFileAttribute;
import com.preemptive.dasho.StackMapTableAttribute;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.Utf8Constant;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.dasho.Utf8IndexTableEntry;
import com.preemptive.dasho.VisibleAnnotationsAttribute;
import com.preemptive.dasho.VisibleParameterAnnotationsAttribute;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public abstract class ClassFileAttribute
implements DashoEntity {
    private static boolean modified = false;
    public Utf8Constant2 constantPool;
    public int attributeLength;
    private boolean standard;
    private static final Set<String> referencedConstants;

    public ClassFileAttribute(Utf8Constant2 param1, int param2) {
        this.constantPool = param1;
        this.attributeLength = param2;
    }

    public int getLength() {
        return this.attributeLength;
    }

    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            this.constantPool.accept(param1, param2);
        }
    }

    public Utf8Constant2 getConstantPool() {
        return this.constantPool;
    }

    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        param1.writeShort(this.constantPool.getIndex());
        param1.writeInt(this.attributeLength);
    }

    public void resolve() {
        this.standard = true;
    }

    public boolean isResolved() {
        return this.standard;
    }

    public String getName() {
        return this.constantPool.getValue();
    }

    public static void updateLength() {
        modified = false;
    }

    public static void clearModified() {
        if (!modified) {
            modified = true;
            DashoCommandRuntime.logger.printMessage(new UnsupportedFormatException("DashO has removed all Type Annotations."));
        }
    }

    public static ClassFileAttribute read(DataInput param0, ConstantPool param1) throws IOException, DashOException {
        Utf8Constant2 v2 = (Utf8Constant2)param1.getEntry(param0.readUnsignedShort());
        String v4 = v2.getValue();
        int v3 = param0.readInt();
        switch (v2.getValue()) {
            case "StackMapTable": {
                return new StackMapTableAttribute(v2, v3, param0, param1);
            }
            case "PermittedSubclasses": {
                return new Utf8IndexTableEntry(v2, v3, param0, param1);
            }
            case "Code": {
                return new CodeAttribute2(v2, v3, param0, param1);
            }
            case "Record": {
                return new CompositeEntry(v2, v3, param0, param1);
            }
            case "LocalVariableTypeTable": {
                return new LocalVariableTableAttribute3(v2, v3, param0, param1);
            }
            case "SourceDir": 
            case "AbsoluteSourcePath": {
                return new SourceDirAttribute(v2, v3, param0, param1);
            }
            case "SourceFile": {
                return new SourceFileAttribute(v2, v3, param0, param1);
            }
            case "NestMembers": {
                return new ClassEntryGroup(v2, v3, param0, param1);
            }
            case "LocalVariableTable": 
            case "LocalVariables": {
                return new LocalVariableTableAttribute(v2, v3, param0, param1);
            }
            case "Deprecated": {
                return new ByteArrayEntry(v2, v3, param0);
            }
            case "SourceDebugExtension": {
                return new RawByteArrayEntry(v2, v3, param0);
            }
            case "StackMap": {
                return new DiscardedByteArrayEntry(v2, v3, param0);
            }
            case "AnnotationDefault": {
                return new AttributeWithPayload(v2, v3, param0, param1);
            }
            case "EnclosingMethod": {
                return new JdkLibraryEntry(v2, v3, param0, param1);
            }
            case "RuntimeVisibleParameterAnnotations": {
                return new InvisibleParameterAnnotationsAttribute(v2, v3, param0, param1);
            }
            case "MethodParameters": {
                return new ConstantIndexTable(v2, v3, param0, param1);
            }
            case "BootstrapMethods": {
                return new ClassReferenceTable(v2, v3, param0, param1);
            }
            case "RuntimeVisibleAnnotations": {
                return new VisibleAnnotationsAttribute(v2, v3, param0, param1);
            }
            case "NestHost": {
                return new ClassConstant(v2, v3, param0, param1);
            }
            case "Exceptions": {
                return new ExceptionsAttribute(v2, v3, param0, param1);
            }
            case "RuntimeInvisibleAnnotations": {
                return new ClassTransformer(v2, v3, param0, param1);
            }
            case "ConstantValue": {
                return new MemberRefConstant(v2, v3, param0, param1);
            }
            case "Synthetic": {
                return new RawAttributeBytes(v2, v3, param0);
            }
            case "RuntimeInvisibleTypeAnnotations": 
            case "RuntimeVisibleTypeAnnotations": {
                ClassFileAttribute.clearModified();
            }
            case "Protected by SourceGuard(TM) Evaluation": 
            case "Protected by SourceGuard(TM)": 
            case "COM_MAPSTO": 
            case "COM_METHODPOOL": 
            case "COM_CUSTDATA": 
            case "COM_REGISTER": 
            case "CONDITIONAL": 
            case "DELEGATE": 
            case "NAT_L": {
                new Utf8Constant(v2, v3, param0);
                return null;
            }
            case "RuntimeInvisibleParameterAnnotations": {
                return new VisibleParameterAnnotationsAttribute(v2, v3, param0, param1);
            }
            case "LineNumberTable": {
                return new LineNumberTableAttribute(v2, v3, param0);
            }
            case "Signature": {
                return new GroupedResourceEntry(v2, v3, param0, param1);
            }
            case "InnerClasses": {
                return new BootstrapMethodsAttribute(v2, v3, param0, param1);
            }
        }
        v4 = v2.getValue();
        if (referencedConstants.contains(v4)) return new Utf8Constant(v2, v3, param0);
        DashoLogger v6 = DashoLogger.getInstance();
        if (!v6.isVerbose()) return new Utf8Constant(v2, v3, param0);
        v6.info(String.format("Unknown attribute encountered - %s, %d bytes", v4, v3));
        return new Utf8Constant(v2, v3, param0);
    }

    public void resolve(ClassRepository param1) throws DashOException {
    }

    public void accept(NameMapper param1) throws DashOException {
    }

    static {
        HashSet<String> v0 = new HashSet<String>();
        v0.add("ConstantValue");
        v0.add("Code");
        v0.add("Exceptions");
        v0.add("SourceFile");
        v0.add("LineNumberTable");
        v0.add("LocalVariableTable");
        v0.add("LocalVariables");
        v0.add("InnerClasses");
        v0.add("Synthetic");
        v0.add("Deprecated");
        v0.add("NativeLibraryName");
        v0.add("ActualAccessFlags");
        v0.add("COM_Class_Type");
        v0.add("COM_ExposedAs_Group");
        v0.add("COM_GuidPool");
        v0.add("COM_ProxiesTo");
        v0.add("COM_Safety");
        v0.add("Hidden");
        v0.add("JITMeNot");
        v0.add("LinkSafe");
        v0.add("LinkUnsafe");
        v0.add("MulticastDelegate");
        v0.add("SecurityAPI");
        v0.add("NAT_L_DCTS");
        v0.add("SourceDir");
        v0.add("AbsoluteSourcePath");
        v0.add("StackMap");
        v0.add("AnnotationDefault");
        v0.add("EnclosingMethod");
        v0.add("LocalVariableTypeTable");
        v0.add("Signature");
        v0.add("SourceDebugExtension");
        v0.add("RuntimeInvisibleAnnotations");
        v0.add("RuntimeInvisibleParameterAnnotations");
        v0.add("RuntimeVisibleAnnotations");
        v0.add("RuntimeVisibleParameterAnnotations");
        v0.add("StackMapTable");
        v0.add("BootstrapMethods");
        v0.add("RuntimeInvisibleTypeAnnotations");
        v0.add("RuntimeVisibleTypeAnnotations");
        v0.add("MethodParameters");
        v0.add("NestHost");
        v0.add("NestMembers");
        v0.add("Record");
        v0.add("PermittedSubclasses");
        v0.add("Protected by SourceGuard(TM) Evaluation");
        v0.add("Protected by SourceGuard(TM)");
        v0.add("COM_MAPSTO");
        v0.add("COM_METHODPOOL");
        v0.add("COM_CUSTDATA");
        v0.add("COM_REGISTER");
        v0.add("CONDITIONAL");
        v0.add("DELEGATE");
        v0.add("NAT_L");
        referencedConstants = Collections.unmodifiableSet(v0);
    }
}

