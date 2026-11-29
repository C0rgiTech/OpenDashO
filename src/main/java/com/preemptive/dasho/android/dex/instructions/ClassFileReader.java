package com.preemptive.dasho.android.dex.instructions;
import com.preemptive.dasho.support.crypto.X509CertificateBinder;


import com.preemptive.dasho.project.rules.ArtifactRepository;
import com.preemptive.dasho.support.io.ByteStreams;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.support.io.FilePathHelper;
import com.preemptive.dasho.support.text.Joiner;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.OatFile;
import com.preemptive.dasho.android.dex.OpcodeMetadata;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.annotation.Nullable;
import java.io.BufferedInputStream;

public final class ClassFileReader {
    /*
     * Exception decompiling
     */
    @NonNull
   public static DexFileReader readClassFile(@NonNull File param0, @Nullable OpcodeMetadata param1) throws IOException {
      if (!param0.exists()) {
         throw new ClassFileReader.MalformedClassFileException("%s does not exist", param0.getName());
      } else {
         try {
            var var17 = new ZipArchive(param0, param1);
            return new ClassFileReader.ClassFileOpener(param0.getPath(), var17).open("classes.dex", true).getDexData();
         } catch (ZipArchive.Exception var16) {
            var v2 = new BufferedInputStream(new FileInputStream(param0));

            try {
               try {
                  return DexFileReader.createReader(param1, v2);
               } catch (DexFileReader.DexParseException var13) {
               }

               OatFile v3;
               try {
                  return X509CertificateBinder.fromStream(param1, v2);
               } catch (X509CertificateBinder.CertificateParseException var14) {
                  v3 = null;

                  try {
                     v3 = OatFile.read(v2, new ClassFileReader.ClassFileData(param0));
                  } catch (OatFile.OatFormatException var12) {
                  }
               }

               if (v3 != null) {
                  if (v3.getWordSize() == 0) {
                     throw new ClassFileReader.InvalidClassFileException(v3);
                  }

                  var v4 = v3.getDexFiles();
                  if (v4.size() == 0) {
                     throw new ClassFileReader.MalformedClassFileException("Oat file %s contains no dex files", param0.getName());
                  }

                  return (DexFileReader)v4.get(0);
               }
            } finally {
               v2.close();
            }

            throw new ClassFileReader.TruncatedClassFileException("%s is not an apk, dex, odex or oat file.", param0.getPath());
         }
      }
   }

    private static boolean hasSuffix(@NonNull String param0, @NonNull String param1) {
        if (param0.equals(param1)) {
            return true;
        }
        if (param0.charAt(0) == '/') {
            param0 = param0.substring(1);
        }
        if (param1.charAt(0) != '/') return param0.equals(param1);
        param1 = param1.substring(1);
        return param0.equals(param1);
    }

    private static boolean hasPrefix(String param0, String param1) {
        if (param0.equals(param1)) {
            return true;
        }
        if (!param0.endsWith(param1)) {
            return false;
        }
        char v2 = param0.charAt(param0.length() - param1.length() - 1);
        char v3 = param1.charAt(0);
        if (v3 == ':') return true;
        if (v3 == '/') return true;
        if (v3 == '!') return true;
        if (v2 == ':') return true;
        if (v2 == '/') return true;
        if (v2 == '!') return true;
        return false;
    }

    public static /* synthetic */ boolean access$hasSuffix(String param0, String param1) {
        return ClassFileReader.hasSuffix(param0, param1);
    }

    public static /* synthetic */ boolean access$hasPrefix(String param0, String param1) {
        return ClassFileReader.hasPrefix(param0, param1);
    }

    public static class ClassFileData
    implements OatFile.DexBytesProvider {
        private final File sourceFile;
        @Nullable
        private byte[] bytes = null;
        private boolean trimmed = false;

        public ClassFileData(File param1) {
            File v2 = param1.getAbsoluteFile().getParentFile();
            String v3 = FilePathHelper.getSimpleFileName(param1.getAbsolutePath());
            this.sourceFile = new File(v2, v3 + ".vdex");
        }

        @Override
        @Nullable
        public byte[] getDexBytes() {
            if (!this.trimmed) {
                File v1 = this.sourceFile;
                if (!v1.exists()) {
                    File v2 = v1.getParentFile().getParentFile();
                    if (v2 != null) {
                        v1 = new File(v2, this.sourceFile.getName());
                    }
                }
                if (v1.exists()) {
                    try {
                        this.bytes = ByteStreams.readAllBytes(new FileInputStream(v1));
                    } catch (FileNotFoundException v0) {
                        this.bytes = null;
                    } catch (IOException v9) {
                        throw new RuntimeException(v9);
                    }
                }
                this.trimmed = true;
            }
            return this.bytes;
        }
    }

    protected static class ClassFileOpener {
        private final String fileName;
        private final ArtifactRepository<? extends DexFileReader> path;

        public ClassFileOpener(@NonNull String param1, @NonNull ArtifactRepository<? extends DexFileReader> param2) {
            this.fileName = param1;
            this.path = param2;
        }

        @NonNull
      public ArtifactRepository.ArtifactHandle<? extends DexFileReader> open(@NonNull String param1, boolean param2) throws IOException {
         if (param2) {
            try {
               var var12 = this.path.getEntryByName(param1);
               if (var12 == null) {
                  throw new ClassFileReader.MalformedClassFileException("Could not find entry %s in %s.", param1, this.fileName);
               } else {
                  return var12;
               }
            } catch (DexFileReader.DexParseException var10) {
               throw new ClassFileReader.TruncatedClassFileException("Entry %s in %s is not a dex file", param1, this.fileName);
            }
         } else {
            var v3 = Lists.newArrayList();
            var v4 = Lists.newArrayList();
            var v5 = Lists.newArrayList();
            var v6 = Lists.newArrayList();

            for (String v8 : this.path.listEntries()) {
               if (ClassFileReader.hasSuffix(v8, param1)) {
                  v3.add(v8);
                  var v9 = this.path.getEntryByName(v8);

                  assert v9 != null;

                  v4.add(v9);
               } else if (ClassFileReader.hasPrefix(v8, param1)) {
                  v5.add(v8);
                  var var14 = this.path.getEntryByName(v8);

                  assert var14 != null;

                  v6.add(var14);
               }
            }

            if (v4.size() == 1) {
               try {
                  var var13 = (ArtifactRepository.ArtifactHandle)v4.get(0);

                  assert var13 != null;

                  return var13;
               } catch (DexFileReader.DexParseException var11) {
                  throw new ClassFileReader.TruncatedClassFileException("Entry %s in %s is not a dex file", v3.get(0), this.fileName);
               }
            } else if (v4.size() > 1) {
               throw new ClassFileReader.UnsupportedClassVersionException(
                  String.format("Multiple entries in %s match %s: %s", this.fileName, param1, Joiner.createg(", ").join(v3))
               );
            } else if (v6.size() == 0) {
               throw new ClassFileReader.MalformedClassFileException("Could not find a dex entry in %s matching %s", this.fileName, param1);
            } else if (v6.size() > 1) {
               throw new ClassFileReader.UnsupportedClassVersionException(
                  String.format("Multiple dex entries in %s match %s: %s", this.fileName, param1, Joiner.createg(", ").join(v5))
               );
            } else {
               return (ArtifactRepository.ArtifactHandle<? extends DexFileReader>)v6.get(0);
            }
         }
      }
    }

    public static class TruncatedClassFileException
    extends MessageException {
        public TruncatedClassFileException(@NonNull String param1, Object ... param2) {
            super(String.format(param1, param2), new Object[0]);
        }
    }

    public static class UnsupportedClassVersionException
    extends MessageException {
        public UnsupportedClassVersionException(@NonNull String param1, Object ... param2) {
            super(String.format(param1, param2), new Object[0]);
        }
    }

    public static class InvalidClassFileException
    extends MessageException {
        @NonNull
        public final OatFile source;

        public InvalidClassFileException(@NonNull OatFile param1) {
            super("Unsupported oat version: %d", param1.getOatVersion());
            this.source = param1;
        }
    }

    public static class MalformedClassFileException
    extends MessageException {
        public MalformedClassFileException(@Nullable String param1, Object ... param2) {
            super(param1, param2);
        }

        public MalformedClassFileException(Throwable param1, @Nullable String param2, Object ... param3) {
            super(param1, param2, param3);
        }
    }
}
