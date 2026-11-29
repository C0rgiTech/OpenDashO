package org.objectweb.asm;

import com.preemptive.dasho.InvokeDynamicEntry;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.LabelEntry;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolEntry;
import org.objectweb.asm.Type;

public final class SymbolTable {
    public final ClassWriter classWriter;
    private final ClassReader classReader;
    private int majorVersion;
    private String className;
    private int entryCount;
    private SymbolEntry[] entries;
    private int constantPoolCount;
    private ByteVector constantPool;
    private int bootstrapMethodCount;
    private ByteVector bootstrapMethods;
    private int extendedSymbolCount;
    private SymbolEntry[] extendedSymbols;
    private int labelCount;
    private LabelEntry[] labels;
    private LabelEntry[] labelBuckets;

    public SymbolTable(ClassWriter param1) {
        this.classWriter = param1;
        this.classReader = null;
        this.entries = new SymbolEntry[256];
        this.constantPoolCount = 1;
        this.constantPool = new ByteVector();
    }

   public SymbolTable(ClassWriter param1, ClassReader param2) {
      this.classWriter = param1;
      this.classReader = param2;
      var v3 = param2.classFileBuffer;
      int v4 = param2.getItem(1) - 1;
      int v5 = param2.header - v4;
      this.constantPoolCount = param2.getItemCount();
      this.constantPool = new ByteVector(v5);
      this.constantPool.putByteArray(v3, v4, v5);
      this.entries = new SymbolEntry[this.constantPoolCount << 1];
      var v6 = new char[param2.getMaxStringLength()];
      boolean v7 = false;
      int v8 = 1;

      while (v8 < this.constantPoolCount) {
         int v9 = param2.getItem(v8);
         int v10 = v3[v9 - 1];
         switch (v10) {
            case 1:
               this.putUtf8Entry(v8, param2.readUtf(v8, v6));
               break;
            case 2:
            case 13:
            case 14:
            default:
               throw new IllegalArgumentException();
            case 3:
            case 4:
               this.putIntValuedConstantEntry(v8, v10, param2.readInt(v9));
               break;
            case 5:
            case 6:
               this.putWideConstantEntry(v8, v10, param2.readLong(v9));
               break;
            case 7:
            case 8:
            case 16:
            case 19:
            case 20:
               this.putTaggedStringEntry(v8, v10, param2.readUTF8(v9, v6));
               break;
            case 9:
            case 10:
            case 11:
               int var14 = param2.getItem(param2.readUnsignedShort(v9 + 2));
               this.putMemberReferenceEntry(v8, v10, param2.readClass(v9, v6), param2.readUTF8(var14, v6), param2.readUTF8(var14 + 2, v6));
               break;
            case 12:
               this.putNameAndTypeEntry(v8, param2.readUTF8(v9, v6), param2.readUTF8(v9 + 2, v6));
               break;
            case 15:
               int v12 = param2.getItem(param2.readUnsignedShort(v9 + 1));
               int var13 = param2.getItem(param2.readUnsignedShort(v12 + 2));
               this.putMethodHandleEntry(
                  v8,
                  param2.readByte(v9),
                  param2.readClass(v12, v6),
                  param2.readUTF8(var13, v6),
                  param2.readUTF8(var13 + 2, v6),
                  param2.readByte(v12 - 1) == 11
               );
               break;
            case 17:
            case 18:
               v7 = true;
               int v11 = param2.getItem(param2.readUnsignedShort(v9 + 2));
               this.putDynamicConstantEntry(v10, v8, param2.readUTF8(v11, v6), param2.readUTF8(v11 + 2, v6), param2.readUnsignedShort(v9));
         }

         v8 += v10 != 5 && v10 != 6 ? 1 : 2;
      }

      if (v7) {
         this.readBootstrapMethods(param2, v6);
      }
   }

    private final void readBootstrapMethods(ClassReader param1, char[] param2) {
        int v5;
        byte[] v3 = param1.classFileBuffer;
        int v4 = param1.getFirstAttributeOffset();
        for (v5 = param1.readUnsignedShort(v4 - 2); v5 > 0; v4 += 6 + param1.readInt(v4 + 2), v5 += -1) {
            String v6 = param1.readUTF8(v4, param2);
            if (!"BootstrapMethods".equals(v6)) continue;
            this.bootstrapMethodCount = param1.readUnsignedShort(v4 + 6);
            break;
        }
        if (this.bootstrapMethodCount > 0) {
            v5 = v4 + 8;
            int v6 = param1.readInt(v4 + 2) - 2;
            this.bootstrapMethods = new ByteVector(v6);
            this.bootstrapMethods.putByteArray(v3, v5, v6);
            int v7 = v5;

            int v8 = 0;

            while (v8 < this.bootstrapMethodCount) {

                int v9 = v7 - v5;

                int v10 = param1.readUnsignedShort(v7);

                int v11 = param1.readUnsignedShort(v7 += 2);

                v7 += 2;

                int v12 = param1.readConst(v10, param2).hashCode();

                while (v11 > 0) {

                    int v13 = param1.readUnsignedShort(v7);

                    v7 += 2;

                    v12 ^= param1.readConst(v13, param2).hashCode();

                    v11 += -1;

                }

                this.putEntry(new SymbolEntry(v8, 64, v9, v12 & Integer.MAX_VALUE));

                ++v8;

            }

        }
    }

    public final ClassReader getClassReader() {
        return this.classReader;
    }

    public final int getMajorVersion() {
        return this.majorVersion;
    }

    public final String getClassName() {
        return this.className;
    }

    public final int setMajorVersionAndClassName(int param1, String param2) {
        this.majorVersion = param1;
        this.className = param2;
        return this.addClassConstant((String)param2).index;
    }

    public final int getConstantPoolCount() {
        return this.constantPoolCount;
    }

    public final int getConstantPoolLength() {
        return this.constantPool.length;
    }

    public final void putConstantPool(ByteVector param1) {
        param1.putShort(this.constantPoolCount).putByteArray(this.constantPool.data, 0, this.constantPool.length);
    }

    public final int computeBootstrapMethodsSize() {
        if (this.bootstrapMethods != null) {
            this.addUtf8Constant("BootstrapMethods");
            return 8 + this.bootstrapMethods.length;
        }
        return 0;
    }

    public final void putBootstrapMethods(ByteVector param1) {
        if (this.bootstrapMethods != null) {
            param1.putShort(this.addUtf8Constant("BootstrapMethods")).putInt(this.bootstrapMethods.length + 2).putShort(this.bootstrapMethodCount).putByteArray(this.bootstrapMethods.data, 0, this.bootstrapMethods.length);
        }
    }

    private final SymbolEntry getSymbolBucket(int param1) {
        return this.entries[param1 % this.entries.length];
    }

   private final SymbolEntry addEntry(SymbolEntry param1) {
      if (this.entryCount > this.entries.length * 3 / 4) {
         int v2 = this.entries.length;
         int v3 = (v2 << 1) + 1;
         var v4 = new SymbolEntry[v3];

         for (int v5 = v2 - 1; v5 >= 0; v5 += -1) {
            var v6 = this.entries[v5];

            while (v6 != null) {
               int v7 = v6.hashCode % v3;
               var v8 = v6.next;
               v6.next = v4[v7];
               v4[v7] = v6;
               v6 = v8;
            }
         }

         this.entries = v4;
      }

      this.entryCount++;
      int var9 = param1.hashCode % this.entries.length;
      param1.next = this.entries[var9];
      return this.entries[var9] = param1;
   }

    private final void putEntry(SymbolEntry param1) {
        ++this.entryCount;
        int v2 = param1.hashCode % this.entries.length;
        param1.next = this.entries[v2];
        this.entries[v2] = param1;
    }

    public final Symbol addConstantValue(Object param1) {
        if (param1 instanceof Integer) {
            return this.addIntegerConstant((Integer)param1);
        }
        if (param1 instanceof Byte) {
            return this.addIntegerConstant(((Byte)param1).intValue());
        }
        if (param1 instanceof Character) {
            return this.addIntegerConstant(((Character)param1).charValue());
        }
        if (param1 instanceof Short) {
            return this.addIntegerConstant(((Short)param1).intValue());
        }
        if (param1 instanceof Boolean) {
            int n;
            if (((Boolean)param1).booleanValue()) {
                n = 1;
                return this.addIntegerConstant(n);
            }
            n = 0;
            return this.addIntegerConstant(n);
        }
        if (param1 instanceof Float) {
            return this.addFloatConstant(((Float)param1).floatValue());
        }
        if (param1 instanceof Long) {
            return this.addLongConstant((Long)param1);
        }
        if (param1 instanceof Double) {
            return this.addDoubleConstant((Double)param1);
        }
        if (param1 instanceof String) {
            return this.addStringConstant((String)param1);
        }
        if (param1 instanceof Type) {
            Type v2 = (Type)param1;
            int v3 = v2.getEffectiveSort();
            if (v3 != 10) {
                if (v3 != 11) return this.addClassConstant(v2.getDescriptor());
                return this.addMethodTypeConstant(v2.getDescriptor());
            }
            return this.addClassConstant(v2.getInternalName());
        }
        if (param1 instanceof Handle) {
            Handle v2 = (Handle)param1;
            return this.addMethodHandleConstant(v2.getTag(), v2.getOwner(), v2.getName(), v2.getDescriptor(), v2.isInterface());
        }
        if (!(param1 instanceof InvokeDynamicEntry)) throw new IllegalArgumentException(SymbolTable.formatUnsupportedValue(String.valueOf(param1)));
        InvokeDynamicEntry v2 = (InvokeDynamicEntry)param1;
        return this.addConstantDynamic(v2.getName(), v2.getDescriptor(), v2.getBootstrapMethod(), v2.getBootstrapArguments());
    }

    private static /* synthetic */ String formatUnsupportedValue(String param0) {
        return "value " + param0;
    }

    public final Symbol addClassConstant(String param1) {
        return this.addTaggedStringConstant(7, param1);
    }

    public final Symbol addFieldrefConstant(String param1, String param2, String param3) {
        return this.addMemberReferenceEntry(9, param1, param2, param3);
    }

    public final Symbol addMethodrefConstant(String param1, String param2, String param3, boolean param4) {
        int v5 = param4 ? 11 : 10;
        return this.addMemberReferenceEntry(v5, param1, param2, param3);
    }

    private final SymbolEntry addMemberReferenceEntry(int param1, String param2, String param3, String param4) {
        int v5 = SymbolTable.computeMemberHash(param1, param2, param3, param4);
        SymbolEntry v6 = this.getSymbolBucket(v5);
        while (true) {
            if (v6 != null) {
                if (v6.tag == param1 && v6.hashCode == v5 && v6.owner.equals(param2) && v6.name.equals(param3) && v6.descriptor.equals(param4)) {
                    return v6;
                }
            } else {
                this.constantPool.putByteShortShort(param1, this.addClassConstant((String)param2).index, this.addNameAndTypeConstant(param3, param4));
                return this.addEntry(new SymbolEntry(this.constantPoolCount++, param1, param2, param3, param4, 0L, v5));
            }
            v6 = v6.next;
        }
    }

    private final void putMemberReferenceEntry(int param1, int param2, String param3, String param4, String param5) {
        this.putEntry(new SymbolEntry(param1, param2, param3, param4, param5, 0L, SymbolTable.computeMemberHash(param2, param3, param4, param5)));
    }

    public final Symbol addStringConstant(String param1) {
        return this.addTaggedStringConstant(8, param1);
    }

    public final Symbol addIntegerConstant(int param1) {
        return this.addIntValuedConstant(3, param1);
    }

    public final Symbol addFloatConstant(float param1) {
        return this.addIntValuedConstant(4, Float.floatToRawIntBits(param1));
    }

    private final Symbol addIntValuedConstant(int param1, int param2) {
        int v3 = SymbolTable.computeIntHash(param1, param2);
        SymbolEntry v4 = this.getSymbolBucket(v3);
        while (true) {
            if (v4 == null) {
                this.constantPool.putByte(param1).putInt(param2);
                return this.addEntry(new SymbolEntry(this.constantPoolCount++, param1, param2, v3));
            }
            if (v4.tag == param1 && v4.hashCode == v3 && v4.data == (long)param2) {
                return v4;
            }
            v4 = v4.next;
        }
    }

    private final void putIntValuedConstantEntry(int param1, int param2, int param3) {
        this.putEntry(new SymbolEntry(param1, param2, param3, SymbolTable.computeIntHash(param2, param3)));
    }

    public final Symbol addLongConstant(long param1) {
        return this.addWideConstant(5, param1);
    }

    public final Symbol addDoubleConstant(double param1) {
        return this.addWideConstant(6, Double.doubleToRawLongBits(param1));
    }

    private final Symbol addWideConstant(int param1, long param2) {
        int v4 = SymbolTable.computeLongHash(param1, param2);
        SymbolEntry v5 = this.getSymbolBucket(v4);
        while (v5 != null) {
            if (v5.tag == param1 && v5.hashCode == v4 && v5.data == param2) {
                return v5;
            }
            v5 = v5.next;
        }
        int v6 = this.constantPoolCount;
        this.constantPool.putByte(param1).putLong(param2);
        this.constantPoolCount += 2;
        return this.addEntry(new SymbolEntry(v6, param1, param2, v4));
    }

    private final void putWideConstantEntry(int param1, int param2, long param3) {
        this.putEntry(new SymbolEntry(param1, param2, param3, SymbolTable.computeLongHash(param2, param3)));
    }

    public final int addNameAndTypeConstant(String param1, String param2) {
        int v3 = SymbolTable.computeStringPairHash(12, param1, param2);
        SymbolEntry v4 = this.getSymbolBucket(v3);
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v4 = v4.next;
            }
            if (v4 != null) continue;
            this.constantPool.putByteShortShort(12, this.addUtf8Constant(param1), this.addUtf8Constant(param2));
            return this.addEntry((SymbolEntry)new SymbolEntry((int)this.constantPoolCount++, (int)12, (String)param1, (String)param2, (int)v3)).index;
        } while (v4.tag != 12 || v4.hashCode != v3 || !v4.name.equals(param1) || !v4.descriptor.equals(param2));
        return v4.index;
    }

    private final void putNameAndTypeEntry(int param1, String param2, String param3) {
        this.putEntry(new SymbolEntry(param1, 12, param2, param3, SymbolTable.computeStringPairHash(12, param2, param3)));
    }

    public final int addUtf8Constant(String param1) {
        int v2 = SymbolTable.computeStringHash(1, param1);
        SymbolEntry v3 = this.getSymbolBucket(v2);
        while (true) {
            if (v3 == null) {
                this.constantPool.putByte(1).putUTF8(param1);
                return this.addEntry((SymbolEntry)new SymbolEntry((int)this.constantPoolCount++, (int)1, (String)param1, (int)v2)).index;
            }
            if (v3.tag == 1 && v3.hashCode == v2 && v3.descriptor.equals(param1)) {
                return v3.index;
            }
            v3 = v3.next;
        }
    }

    private final void putUtf8Entry(int param1, String param2) {
        this.putEntry(new SymbolEntry(param1, 1, param2, SymbolTable.computeStringHash(1, param2)));
    }

    public final Symbol addMethodHandleConstant(int param1, String param2, String param3, String param4, boolean param5) {
        int v7;
        int v6;
        block3: {
            v6 = SymbolTable.encodeMethodHandleTag(param1, param5);
            v7 = SymbolTable.computeMethodHandleHash(15, param2, param3, param4, v6);
            SymbolEntry v8 = this.getSymbolBucket(v7);
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    v8 = v8.next;
                }
                if (v8 == null) break block3;
            } while (v8.tag != 15 || v8.hashCode != v7 || v8.data != (long)v6 || !v8.owner.equals(param2) || !v8.name.equals(param3) || !v8.descriptor.equals(param4));
            return v8;
        }
        if (param1 > 4) {
            this.constantPool.putByteByteShort(15, param1, this.addMethodrefConstant((String)param2, (String)param3, (String)param4, (boolean)param5).index);
            return this.addEntry(new SymbolEntry(this.constantPoolCount++, 15, param2, param3, param4, v6, v7));
        }
        this.constantPool.putByteByteShort(15, param1, this.addFieldrefConstant((String)param2, (String)param3, (String)param4).index);
        return this.addEntry(new SymbolEntry(this.constantPoolCount++, 15, param2, param3, param4, v6, v7));
    }

    private final void putMethodHandleEntry(int param1, int param2, String param3, String param4, String param5, boolean param6) {
        int v7 = SymbolTable.encodeMethodHandleTag(param2, param6);
        int v8 = SymbolTable.computeMethodHandleHash(15, param3, param4, param5, v7);
        this.putEntry(new SymbolEntry(param1, 15, param3, param4, param5, v7, v8));
    }

    private static int encodeMethodHandleTag(int param0, boolean param1) {
        if (param0 > 4 && param1) {
            return param0 << 8;
        }
        return param0;
    }

    public final Symbol addMethodTypeConstant(String param1) {
        return this.addTaggedStringConstant(16, param1);
    }

    public final Symbol addConstantDynamic(String param1, String param2, Handle param3, Object ... param4) {
        Symbol v5 = this.addBootstrapMethod(param3, param4);
        return this.addDynamicConstantEntry(17, param1, param2, v5.index);
    }

    public final Symbol addInvokeDynamic(String param1, String param2, Handle param3, Object ... param4) {
        Symbol v5 = this.addBootstrapMethod(param3, param4);
        return this.addDynamicConstantEntry(18, param1, param2, v5.index);
    }

    private final Symbol addDynamicConstantEntry(int param1, String param2, String param3, int param4) {
        int v5 = SymbolTable.computeStringPairIntHash(param1, param2, param3, param4);
        SymbolEntry v6 = this.getSymbolBucket(v5);
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v6 = v6.next;
            }
            if (v6 != null) continue;
            this.constantPool.putByteShortShort(param1, param4, this.addNameAndTypeConstant(param2, param3));
            return this.addEntry(new SymbolEntry(this.constantPoolCount++, param1, null, param2, param3, param4, v5));
        } while (v6.tag != param1 || v6.hashCode != v5 || v6.data != (long)param4 || !v6.name.equals(param2) || !v6.descriptor.equals(param3));
        return v6;
    }

    private final void putDynamicConstantEntry(int param1, int param2, String param3, String param4, int param5) {
        int v6 = SymbolTable.computeStringPairIntHash(param1, param3, param4, param5);
        this.putEntry(new SymbolEntry(param2, param1, null, param3, param4, param5, v6));
    }

    public final Symbol addModuleConstant(String param1) {
        return this.addTaggedStringConstant(19, param1);
    }

    public final Symbol addPackageConstant(String param1) {
        return this.addTaggedStringConstant(20, param1);
    }

    private final Symbol addTaggedStringConstant(int param1, String param2) {
        int v3 = SymbolTable.computeStringHash(param1, param2);
        SymbolEntry v4 = this.getSymbolBucket(v3);
        while (v4 != null) {
            if (v4.tag == param1 && v4.hashCode == v3 && v4.descriptor.equals(param2)) {
                return v4;
            }
            v4 = v4.next;
        }
        this.constantPool.putByteShort(param1, this.addUtf8Constant(param2));
        return this.addEntry(new SymbolEntry(this.constantPoolCount++, param1, param2, v3));
    }

    private final void putTaggedStringEntry(int param1, int param2, String param3) {
        this.putEntry(new SymbolEntry(param1, param2, param3, SymbolTable.computeStringHash(param2, param3)));
    }

    public final Symbol addBootstrapMethod(Handle param1, Object ... param2) {
        int v7;
        int v6;
        ByteVector v3 = this.bootstrapMethods;
        if (v3 == null) {
            v3 = this.bootstrapMethods = new ByteVector();
        }
        int v4 = param2.length;
        int[] v5 = new int[v4];
        for (v6 = 0; v6 < v4; ++v6) {
            v5[v6] = this.addConstantValue((Object)param2[v6]).index;
        }
        v6 = v3.length;
        v3.putShort(this.addMethodHandleConstant((int)param1.getTag(), (String)param1.getOwner(), (String)param1.getName(), (String)param1.getDescriptor(), (boolean)param1.isInterface()).index);
        v3.putShort(v4);
        for (v7 = 0; v7 < v4; ++v7) {
            v3.putShort(v5[v7]);
        }
        v7 = v3.length - v6;
        int v8 = param1.hashCode();
        int v9 = param2.length;
        int v10 = 0;
        while (v10 < v9) {
            var v11 = param2[v10];
            v8 ^= v11.hashCode();
            ++v10;
        }
        return this.addBootstrapMethodEntry(v6, v7, v8 &= Integer.MAX_VALUE);
    }

    private final Symbol addBootstrapMethodEntry(int param1, int param2, int param3) {
        byte[] v4 = this.bootstrapMethods.data;
        SymbolEntry v5 = this.getSymbolBucket(param3);
        while (v5 != null) {
            if (v5.tag == 64 && v5.hashCode == param3) {
                boolean v7;
                block6: {
                    int v6 = (int)v5.data;
                    v7 = true;
                    int v8 = 0;
                    boolean bl = true;
                    do {
                        if (!bl || (bl = false) || !true) {
                            ++v8;
                        }
                        if (v8 >= param2) break block6;
                    } while (v4[param1 + v8] == v4[v6 + v8]);
                    v7 = false;
                }
                if (v7) {
                    this.bootstrapMethods.length = param1;
                    return v5;
                }
            }
            v5 = v5.next;
        }
        return this.addEntry(new SymbolEntry(this.bootstrapMethodCount++, 64, param1, param3));
    }

    public final Symbol getExtendedSymbol(int param1) {
        return this.extendedSymbols[param1];
    }

    public final Label getLabelForSymbol(int param1) {
        return this.labels[(int)this.extendedSymbols[param1].data].label;
    }

    public final int addTypeConstant(String param1) {
        int v2 = SymbolTable.computeStringHash(128, param1);
        SymbolEntry v3 = this.getSymbolBucket(v2);
        while (v3 != null) {
            if (v3.tag == 128 && v3.hashCode == v2 && v3.descriptor.equals(param1)) {
                return v3.index;
            }
            v3 = v3.next;
        }
        return this.addExtendedSymbol(new SymbolEntry(this.extendedSymbolCount, 128, param1, v2));
    }

    public final int addUninitializedType(String param1, int param2) {
        int v3 = SymbolTable.computeStringIntHash(129, param1, param2);
        SymbolEntry v4 = this.getSymbolBucket(v3);
        while (true) {
            if (v4 != null) {
                if (v4.tag == 129 && v4.hashCode == v3 && v4.data == (long)param2 && v4.descriptor.equals(param1)) {
                    return v4.index;
                }
            } else {
                return this.addExtendedSymbol(new SymbolEntry(this.extendedSymbolCount, 129, param1, param2, v3));
            }
            v4 = v4.next;
        }
    }

    public final int addLabelType(String param1, Label param2) {
        int v3 = this.getLabelEntry((Label)param2).tag;
        int v4 = SymbolTable.computeStringIntHash(130, param1, v3);
        SymbolEntry v5 = this.getSymbolBucket(v4);
        while (true) {
            if (v5 != null) {
                if (v5.tag == 130 && v5.hashCode == v4 && v5.data == (long)v3 && v5.descriptor.equals(param1)) {
                    return v5.index;
                }
            } else {
                return this.addExtendedSymbol(new SymbolEntry(this.extendedSymbolCount, 130, param1, v3, v4));
            }
            v5 = v5.next;
        }
    }

    public final int addMergedType(int param1, int param2) {
        long v3 = param1 < param2 ? (long)param1 | (long)param2 << 32 : (long)param2 | (long)param1 << 32;
        int v5 = SymbolTable.computeIntHash(131, param1 + param2);
        SymbolEntry v6 = this.getSymbolBucket(v5);
        while (true) {
            if (v6 == null) {
                int v9;
                String v7 = this.extendedSymbols[param1].descriptor;
                String v8 = this.extendedSymbols[param2].descriptor;
                this.addEntry(new SymbolEntry(this.extendedSymbolCount, 131, v3, v5)).cachedArgumentsAndReturnSizes = v9 = this.addTypeConstant(this.classWriter.getCommonSuperClass(v7, v8));
                return v9;
            }
            if (v6.tag == 131 && v6.hashCode == v5 && v6.data == v3) {
                return v6.cachedArgumentsAndReturnSizes;
            }
            v6 = v6.next;
        }
    }

    private final int addExtendedSymbol(SymbolEntry param1) {
        if (this.extendedSymbols == null) {
            this.extendedSymbols = new SymbolEntry[16];
        }
        if (this.extendedSymbolCount == this.extendedSymbols.length) {
            SymbolEntry[] v2 = new SymbolEntry[2 * this.extendedSymbols.length];
            System.arraycopy(this.extendedSymbols, 0, v2, 0, this.extendedSymbols.length);
            this.extendedSymbols = v2;
        }
        this.extendedSymbols[this.extendedSymbolCount++] = param1;
        return this.addEntry((SymbolEntry)param1).index;
    }

    private final LabelEntry getLabelEntry(Label param1) {
        if (this.labelBuckets == null) {
            this.labelBuckets = new LabelEntry[16];
            this.labels = new LabelEntry[16];
        }
        int v2 = System.identityHashCode(param1);
        LabelEntry v3 = this.labelBuckets[v2 % this.labelBuckets.length];
        while (v3 != null && v3.label != param1) {
            v3 = v3.next;
        }
        if (v3 != null) {
            return v3;
        }
        if (this.labelCount > this.labelBuckets.length * 3 / 4) {
            int v4 = this.labelBuckets.length;
            int v5 = (v4 << 1) + 1;
            LabelEntry[] v6 = new LabelEntry[v5];
            int v7 = v4 - 1;

            while (v7 >= 0) {

                LabelEntry v8 = this.labelBuckets[v7];

                while (v8 != null) {

                    int v9 = System.identityHashCode(v8.label) % v5;

                    LabelEntry v10 = v8.next;

                    v8.next = v6[v9];

                    v6[v9] = v8;

                    v8 = v10;

                }

                v7 += -1;

            }

            this.labelBuckets = v6;
        }
        if (this.labelCount == this.labels.length) {
            LabelEntry[] v4 = new LabelEntry[2 * this.labels.length];
            System.arraycopy(this.labels, 0, v4, 0, this.labels.length);
            this.labels = v4;
        }
        v3 = new LabelEntry(this.labelCount, param1);
        int v4 = v2 % this.labelBuckets.length;
        v3.next = this.labelBuckets[v4];
        this.labelBuckets[v4] = v3;
        this.labels[this.labelCount++] = v3;
        return v3;
    }

    private static int computeIntHash(int param0, int param1) {
        return Integer.MAX_VALUE & param0 + param1;
    }

    private static int computeLongHash(int param0, long param1) {
        return Integer.MAX_VALUE & param0 + (int)param1 + (int)(param1 >>> 32);
    }

    private static int computeStringHash(int param0, String param1) {
        return Integer.MAX_VALUE & param0 + param1.hashCode();
    }

    private static int computeStringIntHash(int param0, String param1, int param2) {
        return Integer.MAX_VALUE & param0 + param1.hashCode() + param2;
    }

    private static int computeStringPairHash(int param0, String param1, String param2) {
        return Integer.MAX_VALUE & param0 + param1.hashCode() * param2.hashCode();
    }

    private static int computeStringPairIntHash(int param0, String param1, String param2, int param3) {
        return Integer.MAX_VALUE & param0 + param1.hashCode() * param2.hashCode() * (param3 + 1);
    }

    private static int computeMemberHash(int param0, String param1, String param2, String param3) {
        return Integer.MAX_VALUE & param0 + param1.hashCode() * param2.hashCode() * param3.hashCode();
    }

    private static int computeMethodHandleHash(int param0, String param1, String param2, String param3, int param4) {
        return Integer.MAX_VALUE & param0 + param1.hashCode() * param2.hashCode() * param3.hashCode() * param4;
    }
}

