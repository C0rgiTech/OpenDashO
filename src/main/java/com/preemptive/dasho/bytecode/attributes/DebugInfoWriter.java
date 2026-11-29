package com.preemptive.dasho.bytecode.attributes;
import com.preemptive.dasho.android.dex.PackageName;
import com.preemptive.dasho.android.dex.TypeName;


import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.io.PositionedDataOutputStream;
import com.preemptive.dasho.android.dex.StringPoolIndexer;
import com.preemptive.dasho.android.dex.TypeKeyRegistry;
import java.io.IOException;
import javax.annotation.Nullable;

public class DebugInfoWriter<StringKey extends CharSequence, TypeKey extends CharSequence> {
    @NonNull
    @SuppressWarnings("rawtypes")
   private final StringPoolIndexer stringPool;
    @NonNull
    @SuppressWarnings("rawtypes")
   private final TypeKeyRegistry typePool;
    @NonNull
    private final PositionedDataOutputStream writer;
    private int currentAddress;
    private int currentLine;

    @SuppressWarnings("rawtypes")
   public DebugInfoWriter(@NonNull StringPoolIndexer param1, @NonNull TypeKeyRegistry param2, @NonNull PositionedDataOutputStream param3) {
        this.stringPool = param1;
        this.typePool = param2;
        this.writer = param3;
    }

    public final void reset(int param1) {
        this.currentAddress = 0;
        this.currentLine = param1;
    }

    public void visitStartLocal(int param1, int param2, @Nullable StringKey param3, @Nullable TypeKey param4, @Nullable StringKey param5) throws IOException {
        int v6 = this.stringPool.getStringIndex((TypeName)(CharSequence)param3);
        int v7 = this.typePool.getTypeId((PackageName)(CharSequence)param4);
        int v8 = this.stringPool.getStringIndex((TypeName)(CharSequence)param5);
        this.emitPositionAdvance(param1);
        if (v8 == -1) {
            this.writer.write(3);
            this.writer.writeSignedVarInt(param2);
            this.writer.writeSignedVarInt(v6 + 1);
            this.writer.writeSignedVarInt(v7 + 1);
        } else {
            this.writer.write(4);
            this.writer.writeSignedVarInt(param2);
            this.writer.writeSignedVarInt(v6 + 1);
            this.writer.writeSignedVarInt(v7 + 1);
            this.writer.writeSignedVarInt(v8 + 1);
        }
    }

    public void visitEndLocal(int param1, int param2) throws IOException {
        this.emitPositionAdvance(param1);
        this.writer.write(5);
        this.writer.writeSignedVarInt(param2);
    }

    public void visitRestartLocal(int param1, int param2) throws IOException {
        this.emitPositionAdvance(param1);
        this.writer.write(6);
        this.writer.writeSignedVarInt(param2);
    }

    public void visitPrologueEnd(int param1) throws IOException {
        this.emitPositionAdvance(param1);
        this.writer.write(7);
    }

    public void visitEpilogueBegin(int param1) throws IOException {
        this.emitPositionAdvance(param1);
        this.writer.write(8);
    }

    public void advance(int param1, int param2) throws IOException {
        int v3 = param2 - this.currentLine;
        int v4 = param1 - this.currentAddress;
        if (v4 < 0) {
            throw new MessageException("debug info items must have non-decreasing code addresses", new Object[0]);
        }
        if (v3 < -4 || v3 > 10) {
            this.emitLineAdvance(param2);
            v3 = 0;
        }
        if (v3 < 2 && v4 > 16 || v3 > 1 && v4 > 15) {
            this.emitPositionAdvance(param1);
            v4 = 0;
        }
        this.emitSpecialOpcode(v3, v4);
    }

    public void visitSetFile(int param1, @Nullable StringKey param2) throws IOException {
        this.emitPositionAdvance(param1);
        this.writer.write(9);
        this.writer.writeSignedVarInt(this.stringPool.getStringIndex((TypeName)(CharSequence)param2) + 1);
    }

    private final void emitPositionAdvance(int param1) throws IOException {
        int v2 = param1 - this.currentAddress;
        if (v2 > 0) {
            this.writer.write(1);
            this.writer.writeSignedVarInt(v2);
            this.currentAddress = param1;
        }
    }

    private final void emitLineAdvance(int param1) throws IOException {
        int v2 = param1 - this.currentLine;
        if (v2 != 0) {
            this.writer.write(2);
            this.writer.writeVarInt(v2);
            this.currentLine = param1;
        }
    }

    private final void emitSpecialOpcode(int param1, int param2) throws IOException {
        this.writer.write((byte)(10 + param2 * 15 + (param1 - -4)));
        this.currentLine += param1;
        this.currentAddress += param2;
    }
}
