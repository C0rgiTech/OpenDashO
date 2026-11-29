package com.preemptive.dasho.android.dex.instructions;
import com.preemptive.dasho.android.dex.DexHeaderParser;


import com.preemptive.dasho.project.rules.ArtifactRepository;
import com.preemptive.dasho.support.io.ByteStreams;
import com.preemptive.dasho.android.dex.ClassItemSource;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.OpcodeMetadata;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.BufferedInputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.annotation.Nullable;

public class ZipArchive
implements ArtifactRepository<DexFileReader> {
    private final File zipFile;
    @Nullable
    private final OpcodeMetadata entryCache;

    public ZipArchive(@NonNull File param1, @Nullable OpcodeMetadata param2) {
        this.zipFile = param1;
        this.entryCache = param2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    @Override
    @NonNull
   public List<String> listEntries() throws IOException {
      List<String> v1 = Lists.newArrayList();
      var v2 = this.getZipFile();

      try {
         var v3 = v2.entries();

         while (v3.hasMoreElements()) {
            var v4 = (ZipEntry)v3.nextElement();
            if (this.isUpToDate(v2, v4)) {
               v1.add(v4.getName());
            }
         }
      } finally {
         v2.close();
      }

      return v1;
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    @Nullable
    public ArtifactRepository.ArtifactHandle<DexFileReader> getEntryByName(@NonNull String param1) throws IOException {
        try (ZipFile v2 = this.getZipFile();){
            ZipEntry v3 = v2.getEntry(param1);
            if (v3 == null) {
                Object v4 = null;
                return null;
            }
            ArtifactRepository.ArtifactHandle v4 = this.createEntry(v2, v3);
            return v4;
        }
    }

    public boolean isUpToDate(@NonNull ZipFile param1, @NonNull ZipEntry param2) throws IOException {
        BufferedInputStream v3 = new BufferedInputStream(param1.getInputStream(param2));
        try {
            DexHeaderParser.parseHeader(v3);
            return true;
        }
        catch (DexFileReader.DexParseException v4) {
            return false;
        }
        catch (DexHeaderParser.InvalidDexException v5) {
            return false;
        }
        catch (DexHeaderParser.UnsupportedDexException v6) {
            return false;
        }
        finally {
            v3.close();
        }
    }

    public ZipFile getZipFile() throws IOException {
        ZipFile zipFile;
        try {
            zipFile = new ZipFile(this.zipFile);
        }
        catch (IOException iOException) {
            throw new Exception();
        }
        return zipFile;
    }

    @NonNull
    public ArtifactRepository.ArtifactHandle createEntry(@NonNull ZipFile param1, final @NonNull ZipEntry param2) throws IOException {
        Throwable v62 = null;
        InputStream v3;
        block2: {
            ArtifactRepository.ArtifactHandle v5;
            v3 = param1.getInputStream(param2);
            try {
                final byte[] v4 = ByteStreams.readAllBytes(v3);
                v5 = new ArtifactRepository.ArtifactHandle(){

                    @NonNull
                    public ClassItemSource getDexData() {
                        return new DexFileReader(ZipArchive.this.entryCache, v4);
                    }
                };
            }
            catch (Throwable v62x) {
                v62 = v62x;
                break block2;
            }
            v3.close();
            return v5;
        }
        v3.close();
        if (v62 instanceof IOException) {
            throw (IOException)v62;
        }
        throw new RuntimeException(v62);
    }

    public static class Exception
    extends RuntimeException {
    }
}
