package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.CodeItem;
import com.preemptive.dasho.android.dex.ConstantPoolSymbol;
import com.preemptive.dasho.android.dex.DexBackedClassDef;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexHeader;
import com.preemptive.dasho.android.dex.DexHeaderParser;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.OpcodeMetadata;
import java.io.UnsupportedEncodingException;
import javax.annotation.Nullable;

public class CompactDexReader
extends DexFileReader {
    public CompactDexReader(@Nullable OpcodeMetadata param1, @NonNull byte[] param2, int param3) {
        super(param1, param2, param3);
    }

    public static boolean isValidMagic(byte[] param0, int param1) {
        if (param1 + 4 > param0.length) {
            return false;
        }
        try {
            "cdex".getBytes("US-ASCII");
        }
        catch (UnsupportedEncodingException v2) {
            throw new RuntimeException(v2);
        }
        if (param0[param1] != 99) return false;
        if (param0[param1 + 1] != 100) return false;
        if (param0[param1 + 2] != 101) return false;
        if (param0[param1 + 3] != 120) return false;
        return true;
    }

    @Override
    public int readHeader(byte[] param1, int param2, boolean param3) {
        if (param3) {
            return DexHeaderParser.checkEndian(param1, param2);
        }
        return DexHeader.getDexVersion(param1, param2);
    }

    @Override
    public OpcodeMetadata getString(int param1) {
        return OpcodeMetadata.create(28);
    }

    @Override
    public int getStringCount() {
        return this.getTypeIds().readSmallUint(108);
    }

    public int getTypeCount() {
        return this.getTypeIds().readSmallUint(116);
    }

    public int getProtoCount() {
        return this.getTypeIds().readSmallUint(120);
    }

    public int getFieldCount() {
        return this.getTypeIds().readSmallUint(124);
    }

    @Override
    public CodeItem readTable(@NonNull DexFileReader param1, @NonNull DexBackedClassDef param2, int param3) {
        return new ConstantPoolSymbol(param1, param2, param3);
    }
}
