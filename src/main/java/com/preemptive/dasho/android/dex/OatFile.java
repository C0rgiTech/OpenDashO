package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.project.rules.ArtifactRepository;
import com.preemptive.dasho.support.io.ByteStreams;
import com.preemptive.dasho.android.dex.instructions.ClassFileReader;
import com.preemptive.dasho.android.dex.instructions.CompactDexReader;
import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.support.collections.Function;
import com.preemptive.dasho.support.collections.IteratorBackedList;
import com.preemptive.dasho.support.collections.Iterators;
import com.preemptive.dasho.annotations.NonNull;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

public class OatFile
extends DexBuffer2
implements ArtifactRepository<DexFileReader> {
    private static final byte[] oatBytes = new byte[]{127, 69, 76, 70};
    private static final byte[] fileBytes = new byte[]{111, 97, 116, 10};
    private final boolean supportsMark;
    @NonNull
    private final OatHeader header;
    @NonNull
    private final OpcodeMetadata symbolTable;
    @Nullable
    private final DexBytesProvider dexBytesProvider;

    public OatFile(@NonNull byte[] param1, @Nullable DexBytesProvider param2) {
        super(param1);
        if (param1.length < 52) {
            throw new OatFormatException();
        }
        OatFile.parse(param1);
        if (param1[4] == 1) {
            this.supportsMark = false;
        } else {
            if (param1[4] != 2) {
                throw new OatVersionException(String.format("Invalid word-size value: %x", param1[5]));
            }
            this.supportsMark = true;
        }
        OatHeader v3 = null;
        ElfSection v4 = this.getStringSection();
        for (ElfSection.ElfSymbol v6 : v4.getSymbols()) {
            if (!v6.getName().equals("oatdata")) continue;
            v3 = new OatHeader(v6.getSectionIndex());
            break;
        }
        if (v3 == null) {
            throw new OatVersionException("Oat file has no oatdata symbol");
        }
        this.header = v3;
        if (!v3.isSupportedVersion()) {
            throw new OatVersionException("Invalid oat magic value");
        }
        this.symbolTable = OpcodeMetadata.forOpcode(v3.getWordSize());
        this.dexBytesProvider = param2;
    }

    private static void parse(byte[] param0) {
        int v1 = 0;
        while (v1 < oatBytes.length) {
            if (param0[v1] != oatBytes[v1]) {
                throw new OatFormatException();
            }
            ++v1;
        }
        return;
    }

   public static OatFile read(@NonNull InputStream param0, @Nullable OatFile.DexBytesProvider param1) throws IOException {
      if (!param0.markSupported()) {
         throw new IllegalArgumentException("InputStream must support mark");
      } else {
         param0.mark(4);
         var v2 = new byte[4];

         try {
            ByteStreams.readFully(param0, v2);
         } catch (EOFException var7) {
            throw new OatFile.OatFormatException();
         } finally {
            param0.reset();
         }

         parse(v2);
         param0.reset();
         var v3 = ByteStreams.readAllBytes(param0);
         return new OatFile(v3, param1);
      }
   }

    public int getOatVersion() {
        return this.header.getWordSize();
    }

    public int getWordSize() {
        int v1 = this.getOatVersion();
        if (v1 < 56) {
            return 0;
        }
        if (v1 <= 178) {
            return 1;
        }
        return 2;
    }

    @NonNull
    public List<DexFileReader> getDexFiles() {
        return new IteratorBackedList<DexFileReader>(){

            @Override
            public int size() {
                return Iterators.size(Iterators.filter(new SymbolIterator(), Objects::nonNull));
            }

            @Override
            @NonNull
            public Iterator<DexFileReader> iterator() {
                return Iterators.transform(Iterators.filter(new SymbolIterator(), Objects::nonNull), new Function<OatDexFile, DexFileReader>(){

                    @Override
                    @Nullable
                    public DexFileReader apply(OatDexFile param1) {
                        return param1.getClassReference();
                    }
                });
            }
        };
    }

    @Override
    @NonNull
    public List<String> listEntries() throws IOException {
        return new IteratorBackedList<String>(){

            @Override
            public int size() {
                return Iterators.size(Iterators.filter(new SymbolIterator(), Objects::nonNull));
            }

            @Override
            @NonNull
            public Iterator<String> iterator() {
                return Iterators.transform(Iterators.filter(new SymbolIterator(), Objects::nonNull), new Function<OatDexFile, String>(){

                    @Override
                    @Nullable
                    public String apply(OatDexFile param1) {
                        return param1.location;
                    }
                });
            }
        };
    }

    @Nullable
    @Override
    @NonNull
    public OatDexFile getEntryByName(@NonNull String param1) throws IOException {
        return this.getDexFile(param1);
    }

    public OatDexFile getDexFile(@NonNull String param1) throws IOException {
        OatDexFile v3;
        SymbolIterator v2 = new SymbolIterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while ((v3 = v2.next()) == null || !v3.getName().equals(param1));
        return v3;
    }

    @NonNull
    private final List<OatMember> getSections() {
        int v3;
        int v2;
        int v1;
        if (this.supportsMark) {
            v1 = this.readUlongAsInt(40);
            v2 = this.readUshort(58);
            v3 = this.readUshort(60);
        } else {
            v1 = this.readSmallUint(32);
            v2 = this.readUshort(46);
            v3 = this.readUshort(48);
        }
        if (v1 + v2 * v3 > this.buf.length) {
            throw new OatVersionException("The ELF section headers extend past the end of the file");
        }
        return new AbstractList<OatMember>(){

            public OatMember get(int param1) {
                if (param1 < 0 || param1 >= v3) {
                    throw new IndexOutOfBoundsException();
                }
                if (OatFile.this.supportsMark) {
                    return new OatField(v1 + param1 * v2);
                }
                return new OatMethod(v1 + param1 * v2);
            }

            @Override
            public int size() {
                return v3;
            }
        };
    }

    @NonNull
    private final ElfSection getStringSection() {
        OatMember v2;
        Iterator<OatMember> v1 = this.getSections().iterator();
        do {
            if (v1.hasNext()) continue;
            throw new OatVersionException("Oat file has no symbol table");
        } while ((v2 = v1.next()).getIndex() != 11);
        return new ElfSection(v2);
    }

    public static /* synthetic */ byte[] getOatBytes() {
        return fileBytes;
    }

    public static interface DexBytesProvider {
        @Nullable
        public byte[] getDexBytes();
    }

    public static class OatFormatException
    extends RuntimeException {
    }

    public static class OatVersionException
    extends RuntimeException {
        public OatVersionException(String param1) {
            super(param1);
        }
    }

    private class SymbolIterator
    implements Iterator<OatDexFile> {
        public int index = 0;
        public int count = OatFile.this.header.getChecksum();

        private SymbolIterator() {
        }

        @Override
        public boolean hasNext() {
            if (this.index >= OatFile.this.header.getDexFileCount()) return false;
            return true;
        }

        @Override
        public OatDexFile next() {
            byte[] v4;
            String v2;
            int v3;
            do {
                if (!this.hasNext()) {
                    return null;
                }
                int v1 = OatFile.this.readSmallUint(this.count);
                this.count += 4;
                v2 = new String(OatFile.this.buf, this.count, v1, Charset.forName("US-ASCII"));
                this.count += v1;
                this.count += 4;
                v3 = OatFile.this.readSmallUint(this.count);
                this.count += 4;
                if (OatFile.this.getOatVersion() >= 87 && OatFile.this.dexBytesProvider != null && OatFile.this.dexBytesProvider.getDexBytes() != null) {
                    v4 = OatFile.this.dexBytesProvider.getDexBytes();
                } else {
                    v4 = OatFile.this.buf;
                    v3 += OatFile.this.header.version;
                }
                if (OatFile.this.getOatVersion() >= 75) {
                    this.count += 4;
                }
                if (OatFile.this.getOatVersion() >= 73) {
                    this.count += 4;
                }
                if (OatFile.this.getOatVersion() >= 131) {
                    this.count += 4;
                }
                if (OatFile.this.getOatVersion() >= 127) {
                    this.count += 4;
                }
                if (OatFile.this.getOatVersion() >= 135) {
                    this.count += 8;
                }
                if (OatFile.this.getOatVersion() < 75) {
                    int v5 = OatFile.this.readSmallUint(v3 + 96);
                    this.count += 4 * v5;
                }
                ++this.index;
            } while (OatFile.this.getOatVersion() >= 138 && v3 == 0);
            return new OatDexFile(v2, v4, v3);
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }

    }

    private class OatDexFile
    implements ArtifactRepository.ArtifactHandle<DexFileReader> {
        public final String location;
        public final byte[] dexBytes;
        public final int offset;

        public OatDexFile(String param2, byte[] param3, int param4) {
            this.location = param2;
            this.dexBytes = param3;
            this.offset = param4;
        }

        public DexFileReader getClassReference() {
            if (CompactDexReader.isValidMagic(this.dexBytes, this.offset)) {
                return new OatSymbolReference(this.dexBytes, this.offset);
            }
            try {
                DexHeaderParser.checkMagic(this.dexBytes, this.offset);
            }
            catch (DexFileReader.DexParseException v1) {
                if (OatFile.this.getOatVersion() >= 87) {
                    throw new ClassFileReader.MalformedClassFileException(v1, "Could not locate the embedded dex file %s. Is the vdex file missing?", this.location);
                }
                throw new ClassFileReader.MalformedClassFileException(v1, "The embedded dex file %s does not appear to be a valid dex file.", this.location);
            }
            return new OatTypeReference(this.dexBytes, this.offset);
        }

        @NonNull
        public String getName() {
            return this.location;
        }

        @Override
        @NonNull
        public DexFileReader getDexData() {
            return this.getClassReference();
        }
    }

    private class StringTable {
        private final int size;
        private final int offset;

        public StringTable(OatMember param2) {
            this.size = param2.getAccessFlags();
            this.offset = param2.getCodeOffset();
            if (this.size + this.offset > OatFile.this.buf.length) {
                throw new OatVersionException("String table extends past end of file");
            }
        }

        @NonNull
        public String get(int param1) {
            int v2;
            if (param1 >= this.offset) {
                throw new OatVersionException("String index is out of bounds");
            }
            int v3 = v2 = this.size + param1;
            while (OatFile.this.buf[v3] != 0) {
                if (++v3 < this.size + this.offset) continue;
                throw new OatVersionException("String extends past end of string table");
            }
            return new String(OatFile.this.buf, v2, v3 - v2, Charset.forName("US-ASCII"));
        }
    }

    public class ElfSection {
        @NonNull
        private final StringTable stringTable;
        private final int size;
        private final int offset;
        private final int nameOffset;

        public ElfSection(OatMember param2) {
            try {
                this.stringTable = new StringTable((OatMember)OatFile.this.getSections().get(param2.getFrameSize()));
            }
            catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                throw new OatVersionException("String table section index is invalid");
            }
            this.size = param2.getAccessFlags();
            this.nameOffset = param2.getInvokeType();
            this.offset = param2.getCodeOffset() / this.nameOffset;
            if (this.size + this.offset * this.nameOffset <= OatFile.this.buf.length) {
                return;
            }
            throw new OatVersionException("Symbol table extends past end of file");
        }

        @NonNull
        public List<ElfSymbol> getSymbols() {
            return new AbstractList<ElfSymbol>(){

                public ElfSymbol get(int param1) {
                    if (param1 >= 0 && param1 < ElfSection.this.offset) {
                        if (OatFile.this.supportsMark) {
                            ElfSection elfSection = ElfSection.this;
                            return elfSection.new ObjectSymbol(elfSection.size + param1 * ElfSection.this.nameOffset);
                        }
                        ElfSection elfSection = ElfSection.this;
                        return elfSection.new FunctionSymbol(elfSection.size + param1 * ElfSection.this.nameOffset);
                    }
                    throw new IndexOutOfBoundsException();
                }

                @Override
                public int size() {
                    return ElfSection.this.offset;
                }
            };
        }

        public class ObjectSymbol
        extends ElfSymbol {
            public ObjectSymbol(int param2) {
                super(param2);
            }

            @Override
            @NonNull
            public String getName() {
                return ElfSection.this.stringTable.get(OatFile.this.readSmallUint(this.info));
            }

            @Override
            public long getValue() {
                return OatFile.this.readLong(this.info + 8);
            }

            @Override
            public int getSize() {
                return OatFile.this.readUshort(this.info + 6);
            }
        }

        public class FunctionSymbol
        extends ElfSymbol {
            public FunctionSymbol(int param2) {
                super(param2);
            }

            @Override
            @NonNull
            public String getName() {
                return ElfSection.this.stringTable.get(OatFile.this.readSmallUint(this.info));
            }

            @Override
            public long getValue() {
                return OatFile.this.readSmallUint(this.info + 4);
            }

            @Override
            public int getSize() {
                return OatFile.this.readUshort(this.info + 14);
            }
        }

        public abstract class ElfSymbol {
            public final int info;

            public ElfSymbol(int param2) {
                this.info = param2;
            }

            @NonNull
            public abstract String getName();

            public abstract long getValue();

            public abstract int getSize();

            public int getSectionIndex() {
                OatMember v1;
                try {
                    v1 = (OatMember)OatFile.this.getSections().get(this.getSize());
                }
                catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    throw new OatVersionException("Section index for symbol is out of bounds");
                }
                long v2 = v1.getAddress();
                int v4 = v1.getAccessFlags();
                int v5 = v1.getCodeOffset();
                long v6 = this.getValue();
                if (v6 < v2) throw new OatVersionException("symbol address lies outside it's associated section");
                if (v6 < v2 + (long)v5) {
                    long v8 = (long)v4 + (this.getValue() - v2);
                    if (this instanceof FunctionSymbol) return (int)v8;
                    if (v8 <= Integer.MAX_VALUE) return (int)v8;
                    throw new AssertionError();
                }
                throw new OatVersionException("symbol address lies outside it's associated section");
            }
        }
    }

    private class OatField
    extends OatMember {
        public OatField(int param2) {
            super(param2);
        }

        @Override
        public long getAddress() {
            return OatFile.this.readLong(this.index + 16);
        }

        @Override
        public int getAccessFlags() {
            return OatFile.this.readUlongAsInt(this.index + 24);
        }

        @Override
        public int getCodeOffset() {
            return OatFile.this.readUlongAsInt(this.index + 32);
        }

        @Override
        public int getFrameSize() {
            return OatFile.this.readSmallUint(this.index + 40);
        }

        @Override
        public int getInvokeType() {
            return OatFile.this.readUlongAsInt(this.index + 56);
        }
    }

    private class OatMethod
    extends OatMember {
        public OatMethod(int param2) {
            super(param2);
        }

        @Override
        public long getAddress() {
            return (long)OatFile.this.readInt(this.index + 12) & 0xFFFFFFFFL;
        }

        @Override
        public int getAccessFlags() {
            return OatFile.this.readSmallUint(this.index + 16);
        }

        @Override
        public int getCodeOffset() {
            return OatFile.this.readSmallUint(this.index + 20);
        }

        @Override
        public int getFrameSize() {
            return OatFile.this.readSmallUint(this.index + 24);
        }

        @Override
        public int getInvokeType() {
            return OatFile.this.readSmallUint(this.index + 36);
        }
    }

    private abstract class OatMember {
        public final int index;

        public OatMember(int param2) {
            this.index = param2;
        }

        public int getIndex() {
            return this.index;
        }

        public abstract long getAddress();

        public abstract int getAccessFlags();

        public abstract int getCodeOffset();

        public abstract int getFrameSize();

        public abstract int getInvokeType();
    }

    private class OatHeader {
        private final int version;
        private final int checksum;

        public OatHeader(int param2) {
            this.version = param2;
            if (this.getWordSize() >= 170) {
                this.checksum = 56;
                return;
            }
            if (this.getWordSize() >= 166) {
                this.checksum = 64;
                return;
            }
            if (this.getWordSize() >= 162) {
                this.checksum = 68;
                return;
            }
            if (this.getWordSize() < 127) {
                this.checksum = 72;
                return;
            }
            this.checksum = 76;
        }

      public boolean isSupportedVersion() {
         for (int v1 = 0; v1 < OatFile.fileBytes.length; v1++) {
            if (OatFile.this.buf[this.version + v1] != OatFile.fileBytes[v1]) {
               return false;
            }
         }

         for (int var2 = 4; var2 < 7; var2++) {
            if (OatFile.this.buf[this.version + var2] < 48 || OatFile.this.buf[this.version + var2] > 57) {
               return false;
            }
         }

         return OatFile.this.buf[this.version + 7] == 0;
      }

        public int getWordSize() {
            return Integer.valueOf(new String(OatFile.this.buf, this.version + 4, 3));
        }

        public int getDexFileCount() {
            return OatFile.this.readSmallUint(this.version + 20);
        }

        public int getFlags() {
            if (this.getWordSize() < 56) {
                throw new IllegalStateException("Unsupported oat version");
            }
            int v1 = this.checksum - 4;
            return OatFile.this.readSmallUint(this.version + v1);
        }

        public int getVersion() {
            if (this.getWordSize() < 56) {
                throw new IllegalStateException("Unsupported oat version");
            }
            return this.checksum + this.getFlags();
        }

        public int getChecksum() {
            if (this.getWordSize() >= 127) {
                return this.version + OatFile.this.readSmallUint(this.version + 24);
            }
            return this.version + this.getVersion();
        }
    }

    public class OatSymbolReference
    extends CompactDexReader {
        public OatSymbolReference(byte[] param2, int param3) {
            super(OatFile.this.symbolTable, param2, param3);
        }
    }

    public class OatTypeReference
    extends DexFileReader {
        public OatTypeReference(byte[] param2, int param3) {
            super(OatFile.this.symbolTable, param2, param3);
        }
    }
}
