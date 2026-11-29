package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.DoubleConstant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public abstract class ConstantPoolItem
implements PoolItemProvider {
    private static final CompactMap CACHE = new CompactMap(false);
    private int index;

    public ConstantPoolItem canonicalize() {
        return (ConstantPoolItem)CACHE.get(this);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static CompactMap getCache() {
        return CACHE;
    }

    public final int getIndex() {
        // NOTE(deobf): pooled items are shared by every class that interned them, so the
        // stored slot only belongs to the pool the item was read from.  While a class is
        // being serialised the active pool decides the real slot.
        ConstantPool v1 = ConstantPool.CURRENT;
        if (v1 != null) {
            int v2 = v1.indexOf(this);
            if (v2 > 0) {
                return v2;
            }
            // NOTE(deobf): a constant that never made it into the pool being written is
            // appended on demand, unless the pool is already streaming its own bytes.
            if (!ConstantPool.SERIALIZING) {
                int v3 = ConstantPool.appendConstant(v1, this);
                if (v3 > 0) {
                    this.index = v3;
                    return v3;
                }
            }
        }
        return this.index;
    }

    public final void setIndex(int param1) {
        this.index = param1;
    }

    public static ConstantPoolItem read(DataInput param0) throws IOException {
        byte v1 = param0.readByte();
        switch (v1) {
            case 3: {
                return new IntegerConstant(param0);
            }
            case 16: {
                return new MethodTypeConstant(param0);
            }
            case 9: {
                return new fieldrefconstant_0(param0);
            }
            case 4: {
                return new FloatConstant(param0);
            }
            case 11: {
                return new InterfaceMethodrefConstant(param0);
            }
            case 7: {
                return new ClassConstant2(param0);
            }
            case 10: {
                return new MethodrefConstant(param0);
            }
            case 17: {
                return new DynamicConstantEntry(param0);
            }
            default: {
                throw new ClassFormatError("Bad constant pool entry: " + v1);
            }
            case 8: {
                return new StringConstant(param0);
            }
            case 1: {
                return new Utf8Constant2(param0);
            }
            case 5: {
                return new LongConstant(param0);
            }
            case 12: {
                return new NameAndTypeConstant(param0);
            }
            case 6: {
                return new DoubleConstant2(param0);
            }
            case 15: {
                return new MemberRefItem(param0);
            }
            case 18:
        }
        return new InvokeDynamicEntry2(param0);
    }

    public abstract void write(DataOutput var1) throws IOException;

    public void resolve(ConstantPool param1) {
    }

    public void accept(ClassRepository param1, CompactMap param2) {
        param2.add(this);
    }

    @Override
    public ConstantPoolItem getCodeRange() {
        return this;
    }

    public abstract byte getTag();

    public abstract String getConstantTypeName2();

    public abstract String getSuffix();

    public abstract String formatValue();

    public String toString() {
        String v1 = this.getSuffix();
        String v2 = this.formatValue();
        return String.format("#%d = %s  %s%s", this.getIndex(), this.getConstantTypeName2(), v1 == null ? "" : v1 + "  ", v2);
    }
}
