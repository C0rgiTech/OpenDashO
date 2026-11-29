package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.TreeMap;

public class Utf8Constant2
extends ConstantPoolItem {
    private static final TreeMap<String, Utf8Constant2> POOL = new TreeMap();
    private final String value;
    public static final Utf8Constant2 EMPTY = new Utf8Constant2((String)null){

        @Override
        public void write(DataOutput param1) {
        }

        @Override
        public void accept(ClassRepository param1, CompactMap param2) {
        }
    };

    private Utf8Constant2(String param1) {
        this.value = param1;
    }

    public Utf8Constant2(DataInput param1) throws IOException {
        this.value = param1.readUTF();
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(1);
        param1.writeUTF(this.value);
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof Utf8Constant2)) return false;
        if (!this.value.equals(((Utf8Constant2)param1).value)) return false;
        return true;
    }

    public int hashCode() {
        return this.value.hashCode();
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public ConstantPoolItem canonicalize() {
        Utf8Constant2 v1 = POOL.get(this.value);
        if (v1 != null) {
            return v1;
        }
        POOL.put(this.value, this);
        return this;
    }

    public static Utf8Constant2 intern(String param0) {
        Utf8Constant2 v1 = POOL.get(param0);
        if (v1 != null) {
            return v1;
        }
        Utf8Constant2 v2 = new Utf8Constant2(param0);
        POOL.put(param0, v2);
        return v2;
    }

    public static void clearPool() {
        POOL.clear();
    }

    @Override
    public byte getTag() {
        return 1;
    }

    @Override
    public String getConstantTypeName2() {
        return "Utf8";
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public String formatValue() {
        return this.getValue();
    }

}
