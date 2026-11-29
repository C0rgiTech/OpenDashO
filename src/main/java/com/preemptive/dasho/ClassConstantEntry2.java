package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.SerializedEntry;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class ClassConstantEntry2
extends SerializedEntry {
    private ConstantPoolItem classRef;
    private ClassInfo classInfo;
    private String arrayPrefix = "";
    private String arraySuffix = "";

    public ClassConstantEntry2(DataInput param1, ConstantPool param2, int param3) throws IOException {
        super(param3);
        this.classRef = param2.getEntry(param1.readUnsignedShort());
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        super.write(param1);
        param1.writeShort(this.classRef.getIndex());
    }

    @Override
    public void resolve(ClassRepository param1, CompactMap param2) {
        if (this.classInfo != null) {
            Utf8Constant2 v3 = Utf8Constant2.intern(this.arrayPrefix + this.classInfo.getBinaryName() + this.arraySuffix);
            this.classRef = new ClassConstant2(v3).canonicalize();
        }
        this.classRef.accept(param1, param2);
    }

    @Override
    public void register(ClassRepository param1) throws DashOException {
        block7: {
            String v2;
            block6: {
                if (this.classInfo != null) {
                    return;
                }
                if (!(this.classRef instanceof ClassConstant2)) throw new DashOException("Unknown CPE : " + this.classRef);
                v2 = ((ClassConstant2)this.classRef).getClassName();
                while (v2.startsWith("[")) {
                    v2 = v2.substring(1, v2.length());
                    this.arrayPrefix = this.arrayPrefix + "[";
                }
                if (v2.startsWith("L") && v2.endsWith(";")) {
                    v2 = v2.substring(1, v2.length() - 1);
                    this.arrayPrefix = this.arrayPrefix + "L";
                    this.arraySuffix = ";";
                }
                if (v2.length() != 1) break block6;
                char v3 = v2.charAt(0);
                if (v3 == 'B') return;
                if (v3 == 'C') return;
                if (v3 == 'D') return;
                if (v3 == 'F') return;
                if (v3 == 'I') return;
                if (v3 == 'J') return;
                if (v3 == 'S') return;
                if (v3 == 'Z') break block7;
            }
            if (!param1.hasClass(v2)) return;
            this.classInfo = param1.findClass(v2);
            return;
        }
    }
}

