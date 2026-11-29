package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationElements;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import javax.annotation.Nullable;

public final class ConstantPoolTagReader {
    private int tag;
    private Object value;
    private ConstantPoolItem typeDescriptor;
    private ClassInfo buffer;

    public ConstantPoolTagReader(DataInput param1, ConstantPool param2) throws IOException {
        this.readTag(param1, param2);
    }

    public void readTag(DataInput param1, ConstantPool param2) throws IOException {
        this.tag = param1.readByte();
        switch (this.tag) {
            case 66: 
            case 67: 
            case 68: 
            case 70: 
            case 73: 
            case 74: 
            case 83: 
            case 90: 
            case 99: 
            case 115: {
                int v3 = param1.readUnsignedShort();
                this.typeDescriptor = param2.getEntry(v3);
                return;
            }
            case 91: {
                ConstantPoolTagReader[] v5;
                int v4 = param1.readUnsignedShort();
                this.value = v5 = new ConstantPoolTagReader[v4];
                int v6 = 0;
                while (v6 < v4) {
                    v5[v6] = new ConstantPoolTagReader(param1, param2);
                    ++v6;
                }
                return;
            }
            case 64: {
                this.value = new AnnotationElements(param1, param2);
                return;
            }
            default: {
                throw new IllegalArgumentException("tag=" + this.tag);
            }
            case 101: 
        }
        this.value = new TagValue(param1, param2);
    }

   public void readAnnotation(ClassRepository param1, CompactMap param2) {
      switch (this.tag) {
         case 64:
            ((AnnotationElements)this.value).accept(param1, param2);
            break;
         case 65:
         case 69:
         case 71:
         case 72:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 92:
         case 93:
         case 94:
         case 95:
         case 96:
         case 97:
         case 98:
         case 100:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 114:
         default:
            throw new IllegalArgumentException("tag=" + this.tag);
         case 66:
         case 67:
         case 68:
         case 70:
         case 73:
         case 74:
         case 83:
         case 90:
         case 115:
            this.typeDescriptor.accept(param1, param2);
            break;
         case 91:
            for (ConstantPoolTagReader v6 : (ConstantPoolTagReader[])this.value) {
               v6.readAnnotation(param1, param2);
            }
            break;
         case 99:
            if (this.buffer != null) {
               this.typeDescriptor = Utf8Constant2.intern("L" + this.buffer.getBinaryName() + ";");
               this.buffer.getConstantPool().accept(param1, param2);
            }

            this.typeDescriptor.accept(param1, param2);
            break;
         case 101:
            ((ConstantPoolTagReader.TagValue)this.value).readTagValue(param1, param2);
      }
   }

    public void readTypeAnnotation(ClassRepository param1) throws DashOException {
        switch (this.tag) {
            case 64: {
                ((AnnotationElements)this.value).resolve(param1);
                return;
            }
            case 101: {
                return;
            }
            case 66: 
            case 67: 
            case 68: 
            case 70: 
            case 73: 
            case 74: 
            case 83: 
            case 90: 
            case 115: {
                return;
            }
            default: {
                throw new IllegalArgumentException("tag=" + this.tag);
            }
            case 99: {
                if (this.buffer != null) {
                    return;
                }
                String v2 = null;
                if (this.typeDescriptor instanceof ClassConstant2) {
                    v2 = ((ClassConstant2)this.typeDescriptor).getClassName();
                } else {
                    v2 = ((Utf8Constant2)this.typeDescriptor).getValue();
                    if ("V".equalsIgnoreCase(v2)) {
                        v2 = "java/lang/Void";
                    } else {
                        if (v2.length() <= 2) return;
                        v2 = v2.substring(1, v2.length() - 1);
                    }
                }
                if (!param1.hasClass(v2)) return;
                this.buffer = param1.findClass(v2);
                if (this.buffer == null) return;
                this.buffer.incrementReferenceCount();
                return;
            }
            case 91: {
                ConstantPoolTagReader[] v3 = (ConstantPoolTagReader[])this.value;
                int v4 = v3.length;
                int v5 = 0;
                while (v5 < v4) {
                    ConstantPoolTagReader v6 = v3[v5];
                    v6.readTypeAnnotation(param1);
                    ++v5;
                }
                return;
            }
        }
    }

   public void readTypeAnnotationTarget(ClassRepository param1) throws com.preemptive.exception.DashOException {
      switch (this.tag) {
         case 64:
            ((AnnotationElements)this.value).denormalize(param1);
            break;
         case 65:
         case 69:
         case 71:
         case 72:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 92:
         case 93:
         case 94:
         case 95:
         case 96:
         case 97:
         case 98:
         case 100:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 114:
         default:
            throw new IllegalArgumentException("tag=" + this.tag);
         case 66:
         case 67:
         case 68:
         case 70:
         case 73:
         case 74:
         case 83:
         case 90:
         case 115:
            break;
         case 91:
            for (ConstantPoolTagReader v6 : (ConstantPoolTagReader[])this.value) {
               v6.readTypeAnnotationTarget(param1);
            }
            break;
         case 99:
            if (this.buffer != null) {
               return;
            }

            String v2 = null;
            if (this.typeDescriptor instanceof ClassConstant2) {
               v2 = ((ClassConstant2)this.typeDescriptor).getClassName();
            } else {
               v2 = ((Utf8Constant2)this.typeDescriptor).getValue();
               if ("V".equalsIgnoreCase(v2)) {
                  v2 = "java/lang/Void";
               } else {
                  if (v2.length() <= 2) {
                     break;
                  }

                  v2 = v2.substring(1, v2.length() - 1);
               }
            }

            if (param1.hasClass((String)v2)) {
               this.buffer = param1.findClass((String)v2);
               this.buffer.resolve(param1);
            }
            break;
         case 101:
            ((ConstantPoolTagReader.TagValue)this.value).readTypeDescriptor(param1);
      }
   }

    public void writeTag(DataOutput param1, ConstantPool param2) throws IOException {
        param1.writeByte((byte)this.tag);
        switch (this.tag) {
            default: {
                throw new IllegalArgumentException("tag=" + this.tag);
            }
            case 66: 
            case 67: 
            case 68: 
            case 70: 
            case 73: 
            case 74: 
            case 83: 
            case 90: 
            case 115: {
                param1.writeShort(this.typeDescriptor.getIndex());
                return;
            }
            case 101: {
                ((TagValue)this.value).writeDescriptor(param1);
                return;
            }
            case 99: {
                param1.writeShort(this.typeDescriptor.getIndex());
                return;
            }
            case 64: {
                ((AnnotationElements)this.value).write(param1, param2);
                return;
            }
            case 91: 
        }
        ConstantPoolTagReader[] v3 = (ConstantPoolTagReader[])this.value;
        param1.writeShort(v3.length);
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            ConstantPoolTagReader v6 = v3[v5];
            v6.writeTag(param1, param2);
            ++v5;
        }
    }

    @Nullable
    public String resolveClassName() {
        ConstantPoolTagReader[] v1;
        if (this.value instanceof ConstantPoolTagReader[] && (v1 = (ConstantPoolTagReader[])this.value).length > 0 && v1[0].value instanceof AnnotationElements) {
            return ((AnnotationElements)v1[0].value).getTypeName();
        }
        return null;
    }

    private static final class TagValue {
        private ConstantPoolItem typeName;
        private final ConstantPoolItem descriptor;
        private ClassInfo buffer;

        public TagValue(DataInput param1, ConstantPool param2) throws IOException {
            this.typeName = param2.getEntry(param1.readUnsignedShort());
            this.descriptor = param2.getEntry(param1.readUnsignedShort());
        }

        public void readTypeDescriptor(ClassRepository param1) throws DashOException {
            String v2 = null;
            if (this.typeName instanceof ClassConstant2) {
                v2 = ((ClassConstant2)this.typeName).getClassName();
            } else {
                v2 = ((Utf8Constant2)this.typeName).getValue();
                if (v2.length() > 2) {
                    v2 = v2.substring(1, v2.length() - 1);
                }
            }
            if (!param1.hasClass(v2)) return;
            this.buffer = param1.findClass(v2);
            this.buffer.resolve(param1);
        }

        public final void writeDescriptor(DataOutput param1) throws IOException {
            param1.writeShort(this.typeName.getIndex());
            param1.writeShort(this.descriptor.getIndex());
        }

        public final void readTagValue(ClassRepository param1, CompactMap param2) {
            if (this.buffer != null) {
                this.typeName = Utf8Constant2.intern("L" + this.buffer.getBinaryName() + ";");
                this.buffer.getConstantPool().accept(param1, param2);
            }
            this.typeName.accept(param1, param2);
            this.descriptor.accept(param1, param2);
        }
    }
}

