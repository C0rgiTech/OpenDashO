package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.ByteStreams;
import com.preemptive.dasho.CallSiteItem;
import com.preemptive.dasho.ClassItemSource;
import com.preemptive.dasho.CodeItem;
import com.preemptive.dasho.DexBackedClassDef;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexHeaderParser;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DexMethodReference;
import com.preemptive.dasho.DexVersionResolver;
import com.preemptive.dasho.IndexedSet;
import com.preemptive.dasho.MethodCodeModel;
import com.preemptive.dasho.MethodHandleValue2;
import com.preemptive.dasho.NamedStringListMessage;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OpcodeMetadata;
import com.preemptive.dasho.PooledNameEntry;
import com.preemptive.dasho.StringPoolView;
import java.io.IOException;
import java.io.InputStream;
import java.util.AbstractList;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public class DexFileReader
implements ClassItemSource {
    private final DexBuffer2 stringIdsOffset;
    private final DexBuffer2 typeIdsOffset;
    @NonNull
    private final OpcodeMetadata protoIdsOffset;
    private final int fieldIdsOffset;
    private final int methodIdsOffset;
    private final int classDefsOffset;
    private final int dataSize;
    private final int dataOffset;
    private final int mapOffset;
    private final int headerSize;
    private final int endianTag;
    private final int linkSize;
    private final int linkOffset;
    private final int stringCount;
    private final int typeCount;
    private final int protoCount;
    private final int fieldCount;
    private DexTableWithName<String> methodCount = new DexTableWithName<String>(){

        public String get(int param1) {
            int v2 = this.getOffset(param1);
            int v3 = DexFileReader.this.stringIdsOffset.readSmallUint(v2);
            DexInstructionReader<? extends DexBuffer2> v4 = DexFileReader.this.typeIdsOffset.sliceAt(v3);
            int v5 = v4.readShort();
            return v4.readStringAt(v5);
        }

        @Override
        public int size() {
            return DexFileReader.this.fieldIdsOffset;
        }

        @Override
        @Nullable
        public String get2(int param1) {
            if (param1 == -1) {
                return null;
            }
            return this.get(param1);
        }

        @Override
        public int getOffset(int param1) {
            if (param1 < 0 || param1 >= this.size()) {
                throw new IndexOutOfBoundsException(String.format("Invalid string index %d, not in [0, %d)", param1, this.size()));
            }
            return DexFileReader.this.methodIdsOffset + (param1 << 2);
        }
    };
    private DexTableWithName<String> classCount = new DexTableWithName<String>(){

        public String get(int param1) {
            int v2 = this.getOffset(param1);
            int v3 = DexFileReader.this.stringIdsOffset.readSmallUint(v2);
            return (String)DexFileReader.this.getFieldIds().get(v3);
        }

        @Override
        public int size() {
            return DexFileReader.this.classDefsOffset;
        }

        @Override
        @Nullable
        public String get2(int param1) {
            if (param1 == -1) {
                return null;
            }
            return this.get(param1);
        }

        @Override
        public int getOffset(int param1) {
            if (param1 >= 0 && param1 < this.size()) {
                return DexFileReader.this.dataSize + (param1 << 2);
            }
            throw new IndexOutOfBoundsException(String.format("Invalid type index %d, not in [0, %d)", param1, this.size()));
        }
    };
    private DexTable<PooledNameEntry> fileSize = new DexTable<PooledNameEntry>(){

        public PooledNameEntry get(int param1) {
            return new PooledNameEntry(DexFileReader.this, param1);
        }

        @Override
        public int size() {
            return DexFileReader.this.headerSize;
        }

        @Override
        public int getOffset(int param1) {
            if (param1 < 0 || param1 >= this.size()) {
                throw new IndexOutOfBoundsException(String.format("Invalid field index %d, not in [0, %d)", param1, this.size()));
            }
            return DexFileReader.this.endianTag + (param1 << 3);
        }
    };
    private DexTable<DexMethodReference> checksum = new DexTable<DexMethodReference>(){

        public DexMethodReference get(int param1) {
            return new DexMethodReference(DexFileReader.this, param1);
        }

        @Override
        public int size() {
            return DexFileReader.this.linkSize;
        }

        @Override
        public int getOffset(int param1) {
            if (param1 >= 0 && param1 < this.size()) {
                return DexFileReader.this.linkOffset + (param1 << 3);
            }
            throw new IndexOutOfBoundsException(String.format("Invalid method index %d, not in [0, %d)", param1, this.size()));
        }
    };
    private DexTable<NamedStringListMessage> signature = new DexTable<NamedStringListMessage>(){

        public NamedStringListMessage get(int param1) {
            return new NamedStringListMessage(DexFileReader.this, param1);
        }

        @Override
        public int size() {
            return DexFileReader.this.dataOffset;
        }

        @Override
        public int getOffset(int param1) {
            if (param1 < 0 || param1 >= this.size()) {
                throw new IndexOutOfBoundsException(String.format("Invalid proto index %d, not in [0, %d)", param1, this.size()));
            }
            return DexFileReader.this.mapOffset + param1 * 12;
        }
    };
    private DexTable<MethodCodeModel> buffer = new DexTable<MethodCodeModel>(){

        public MethodCodeModel get(int param1) {
            return new MethodCodeModel(DexFileReader.this, this.getOffset(param1), DexFileReader.this.readUleb128(param1));
        }

        @Override
        public int size() {
            return DexFileReader.this.stringCount;
        }

        @Override
        public int getOffset(int param1) {
            if (param1 < 0 || param1 >= this.size()) {
                throw new IndexOutOfBoundsException(String.format("Invalid class index %d, not in [0, %d)", param1, this.size()));
            }
            return DexFileReader.this.typeCount + (param1 << 5);
        }
    };
    private DexTable<CallSiteItem> tableCache = new DexTable<CallSiteItem>(){

        public CallSiteItem get(int param1) {
            return new CallSiteItem(DexFileReader.this, param1);
        }

        @Override
        public int size() {
            StringPoolView v1 = DexFileReader.this.getType(7);
            if (v1 == null) {
                return 0;
            }
            return v1.getCount();
        }

        @Override
        public int getOffset(int param1) {
            StringPoolView v2 = DexFileReader.this.getType(7);
            if (param1 < 0 || param1 >= this.size()) {
                throw new IndexOutOfBoundsException(String.format("Invalid callsite index %d, not in [0, %d)", param1, this.size()));
            }
            return v2.getOffset() + (param1 << 2);
        }
    };
    private DexTable<MethodHandleValue2> reader = new DexTable<MethodHandleValue2>(){

        public MethodHandleValue2 get(int param1) {
            return new MethodHandleValue2(DexFileReader.this, param1);
        }

        @Override
        public int size() {
            StringPoolView v1 = DexFileReader.this.getType(8);
            if (v1 == null) {
                return 0;
            }
            return v1.getCount();
        }

        @Override
        public int getOffset(int param1) {
            StringPoolView v2 = DexFileReader.this.getType(8);
            if (param1 >= 0 && param1 < this.size()) {
                return v2.getOffset() + (param1 << 3);
            }
            throw new IndexOutOfBoundsException(String.format("Invalid method handle index %d, not in [0, %d)", param1, this.size()));
        }
    };

    public DexFileReader(@Nullable OpcodeMetadata param1, @NonNull byte[] param2, int param3, boolean param4) {
        this.stringIdsOffset = new DexBuffer2(param2, param3);
        this.typeIdsOffset = new DexBuffer2(param2, param3 + this.getStringCount());
        int v5 = this.readHeader(param2, param3, param4);
        this.protoIdsOffset = param1 == null ? this.getString(v5) : param1;
        this.fieldIdsOffset = this.stringIdsOffset.readSmallUint(56);
        this.methodIdsOffset = this.stringIdsOffset.readSmallUint(60);
        this.classDefsOffset = this.stringIdsOffset.readSmallUint(64);
        this.dataSize = this.stringIdsOffset.readSmallUint(68);
        this.dataOffset = this.stringIdsOffset.readSmallUint(72);
        this.mapOffset = this.stringIdsOffset.readSmallUint(76);
        this.headerSize = this.stringIdsOffset.readSmallUint(80);
        this.endianTag = this.stringIdsOffset.readSmallUint(84);
        this.linkSize = this.stringIdsOffset.readSmallUint(88);
        this.linkOffset = this.stringIdsOffset.readSmallUint(92);
        this.stringCount = this.stringIdsOffset.readSmallUint(96);
        this.typeCount = this.stringIdsOffset.readSmallUint(100);
        this.protoCount = this.stringIdsOffset.readSmallUint(52);
        StringPoolView v6 = this.getType(61440);
        if (v6 == null) {
            this.fieldCount = 0;
            return;
        }
        this.fieldCount = v6.getOffset();
    }

    public int getStringCount() {
        return 0;
    }

    public int readHeader(byte[] param1, int param2, boolean param3) {
        if (param3) {
            return DexHeaderParser.checkMagic(param1, param2);
        }
        return DexVersionResolver.readVersion(param1, param2);
    }

    public OpcodeMetadata getString(int param1) {
        return OpcodeMetadata.valueOfOpcode(param1);
    }

    public DexBuffer2 getTypeIds() {
        return this.stringIdsOffset;
    }

    public DexBuffer2 getProtoIds() {
        return this.typeIdsOffset;
    }

    public DexFileReader(@Nullable OpcodeMetadata param1, @NonNull byte[] param2, int param3) {
        this(param1, param2, param3, false);
    }

    public DexFileReader(@Nullable OpcodeMetadata param1, @NonNull byte[] param2) {
        this(param1, param2, 0, true);
    }

    @NonNull
    public static DexFileReader createReader(@Nullable OpcodeMetadata param0, @NonNull InputStream param1) throws IOException {
        DexHeaderParser.parseHeader(param1);
        byte[] v2 = ByteStreams.readAllBytes(param1);
        return new DexFileReader(param0, v2, 0, false);
    }

    @NonNull
    public OpcodeMetadata getSourceFile() {
        return this.protoIdsOffset;
    }

    @NonNull
    public Set<? extends MethodCodeModel> getClassItems() {
        return new IndexedSet<MethodCodeModel>(){

            @Override
            @NonNull
            public MethodCodeModel get(int param1) {
                return (MethodCodeModel)DexFileReader.this.getTypeListOffsets().get(param1);
            }

            @Override
            public int size() {
                return DexFileReader.this.stringCount;
            }
        };
    }

    public List<StringPoolView> getFieldNames() {
        final int v1 = this.typeIdsOffset.readSmallUint(this.protoCount);
        return new AbstractIndexedList<StringPoolView>(){

            public StringPoolView getValue(int param1) {
                int v2 = DexFileReader.this.protoCount + 4 + param1 * 12;
                return new StringPoolView(DexFileReader.this, v2);
            }

            @Override
            public int size() {
                return v1;
            }
        };
    }

    @Nullable
    public StringPoolView getType(int param1) {
        for (StringPoolView v3 : this.getFieldNames()) {
            if (v3.getIndex() != param1) continue;
            return v3;
        }
        return null;
    }

    public DexTableWithName<String> getFieldIds() {
        return this.methodCount;
    }

    public DexTableWithName<String> getMethodIds() {
        return this.classCount;
    }

    public DexTable<PooledNameEntry> getProtoIdOffsets() {
        return this.fileSize;
    }

    public DexTable<DexMethodReference> getMethodHandleOffsets() {
        return this.checksum;
    }

    public DexTable<NamedStringListMessage> getCallSiteOffsets() {
        return this.signature;
    }

    public DexTable<MethodCodeModel> getTypeListOffsets() {
        return this.buffer;
    }

    public DexTable<CallSiteItem> getStringDataOffsets() {
        return this.tableCache;
    }

    public DexTable<MethodHandleValue2> getClassDefOffsets() {
        return this.reader;
    }

    public CodeItem readTable(@NonNull DexFileReader param1, @NonNull DexBackedClassDef param2, int param3) {
        return new CodeItem(param1, param2, param3);
    }

    private final int readUleb128(int param1) {
        if (this.fieldCount == 0) {
            return 0;
        }
        int v2 = this.stringIdsOffset.readInt(this.fieldCount + 4 + (param1 << 2));
        if (v2 == 0) {
            return 0;
        }
        return this.fieldCount + v2;
    }

    public static abstract class DexTable<T>
    extends AbstractList<T> {
        public abstract int getOffset(int var1);
    }

    public static abstract class DexTableWithName<T>
    extends DexTable<T> {
        @Nullable
        public abstract T get2(int var1);
    }

    public static class DexParseException
    extends RuntimeException {
        public DexParseException() {
        }

        public DexParseException(String param1) {
            super(param1);
        }
    }
}

