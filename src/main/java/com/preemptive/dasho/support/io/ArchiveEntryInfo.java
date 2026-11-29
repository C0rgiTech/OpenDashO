package com.preemptive.dasho.support.io;

import com.preemptive.dasho.app.analytics.MessagesXmlWriter;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.Vector;

public class ArchiveEntryInfo {
    private static final String entryName = "psrios";
    private int methodCount;
    private int fieldCount;
    private UniqueIdGenerator entryHash;
    private String className;
    private long entrySize;
    private String sourceFile;
    private String superName;
    private String signature;

    public ArchiveEntryInfo() {
        this.methodCount = 3;
        this.fieldCount = 0;
    }

    public ArchiveEntryInfo(InputStream param1) throws IOException {
        DataInputStream v2 = new DataInputStream(param1);
        String v3 = v2.readUTF();
        if (!v3.equals("psrios")) {
            throw new IOException("Bad magic - " + v3);
        }
        this.className = v2.readUTF();
        this.entrySize = v2.readLong();
        this.methodCount = v2.readInt();
        switch (this.methodCount) {
            default: {
                throw new IOException("Unsupported version - " + this.methodCount);
            }
            case 2: {
                this.readFields(v2);
                return;
            }
            case 3: {
                this.readHeader(v2);
                return;
            }
            case 1:
        }
        this.readFrom(v2);
    }

    public InputStream openStream() throws IOException {
        ByteArrayOutputStream v1 = new ByteArrayOutputStream();
        DataOutputStream v2 = new DataOutputStream(v1);
        this.writeTo(v2);
        v2.close();
        return new ByteArrayInputStream(v1.toByteArray());
    }

    private final void writeTo(DataOutput param1) throws IOException {
        param1.writeUTF("psrios");
        param1.writeUTF(this.className);
        param1.writeLong(this.entrySize);
        param1.writeInt(3);
        param1.writeInt(this.fieldCount);
        param1.writeUTF(this.entryHash.toString());
        param1.writeUTF(this.sourceFile);
        param1.writeUTF(this.superName);
        param1.writeUTF(this.signature);
    }

    public void writeToFile(File param1) throws IOException {
        RandomAccessFile v2;
        block5: {
            block4: {
                v2 = null;
                try {
                    v2 = new RandomAccessFile(param1, "rw");
                    if (this.methodCount != 3) break block4;
                    v2.readUTF();
                    v2.readUTF();
                    v2.readLong();
                    v2.readInt();
                    v2.writeInt(this.fieldCount);
                    break block5;
                }
                catch (Throwable v3) {
                    if (v2 != null) {
                        v2.close();
                    }
                    throw v3;
                }
            }
            this.writeTo(v2);
        }
        if (v2 != null) {
            v2.close();
        }
    }

    private final void readFrom(DataInputStream param1) throws IOException {
        this.entryHash = new UniqueIdGenerator(param1.readUTF());
        this.sourceFile = param1.readUTF();
        this.superName = param1.readUTF();
        param1.readUTF();
        this.signature = param1.readUTF();
    }

    private final void readFields(DataInputStream param1) throws IOException {
        this.entryHash = new UniqueIdGenerator(param1.readUTF());
        this.sourceFile = param1.readUTF();
        this.superName = param1.readUTF();
        this.signature = param1.readUTF();
    }

    private final void readHeader(DataInputStream param1) throws IOException {
        this.fieldCount = param1.readInt();
        this.readFields(param1);
    }

    public UniqueIdGenerator getEntryHash() {
        return this.entryHash;
    }

    public void setEntryHash(UniqueIdGenerator param1) {
        this.entryHash = param1;
    }

    public String getEntryName() {
        return this.className;
    }

    public void setEntryName(String param1) {
        this.className = param1;
    }

    public String getClassName() {
        return this.sourceFile;
    }

    public void setClassName(String param1) {
        this.sourceFile = param1;
    }

    public String getSuperName() {
        return this.superName;
    }

    public void setSuperName(String param1) {
        this.superName = param1;
    }

    public String getSourceFile() {
        return this.signature;
    }

    public void collectEntries(Vector param1) {
        this.signature = MessagesXmlWriter.nextMessage(param1);
    }

    public long getEntrySize() {
        return this.entrySize;
    }

    public void setEntrySize(long param1) {
        this.entrySize = param1;
    }

    public int getMethodCount() {
        return this.fieldCount;
    }

    public void reset() {
        ++this.fieldCount;
    }

    public long getTimestamp() {
        long v1 = 8L + (long)(this.className.getBytes().length + 2);
        v1 += 8L;
        v1 += 4L;
        v1 += 4L;
        v1 += (long)(this.entryHash.toString().getBytes().length + 2);
        v1 += (long)(this.sourceFile.getBytes().length + 2);
        v1 += (long)(this.superName.getBytes().length + 2);
        return v1 += (long)(this.signature.getBytes().length + 2);
    }
}
