package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringCache;
import com.preemptive.dasho.support.http.URIUtil;
import java.io.File;
import java.io.IOError;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.nio.file.DirectoryIteratorException;
import java.util.ArrayList;

public class PathResource
extends AbstractResourceHandle {
    private static final Logger logger = ResourceLoader.getLogger(PathResource.class);
    private static final LinkOption[] copyOptions = new LinkOption[]{LinkOption.NOFOLLOW_LINKS};
    private static final LinkOption[] readOptions = new LinkOption[0];
    private final Path path;
    private final Path canonicalPath;
    private final URI uri;
    private final boolean directory;

    private final Path getPath() {
        Path v22;
        Path v1 = this.path;
        if (!URIUtil.equalsIgnoreEncodings(this.uri, this.path.toUri())) {
            try {
                return Paths.get(this.uri).toRealPath(readOptions);
            }
            catch (IOException v23) {
                logger.fatal(v23);
            }
        }
        if (!v1.isAbsolute()) {
            v1 = this.path.toAbsolutePath();
        }
        if (!PathResource.copyTo(v1, v22 = this.path.normalize())) {
            return v22;
        }
        try {
            if (Files.isSymbolicLink(this.path)) {
                return this.path.getParent().resolve(Files.readSymbolicLink(this.path));
            }
            if (!Files.exists(this.path, new LinkOption[0])) return null;
            Path v3 = v1.toRealPath(readOptions);
            if (PathResource.copyTo(v1, v3)) return null;
            return v3;
        }
        catch (IOException v3) {
            logger.fatal(v3);
            return null;
        }
        catch (Exception v3) {
            logger.debug2("bad alias ({} {}) for {}", v3.getClass().getName(), v3.getMessage(), this.path);
            return null;
        }
    }

    public static boolean copyTo(Path param0, Path param1) {
        int v3;
        int v2 = param0.getNameCount();
        if (v2 != (v3 = param1.getNameCount())) {
            return false;
        }
        int v4 = v3;
        do {
            int n = v4;
            v4 += -1;
            if (n > 0) continue;
            return true;
        } while (param0.getName(v4).toString().equals(param1.getName(v4).toString()));
        return false;
    }

    public PathResource(Path param1) {
        Path v2;
        block2: {
            v2 = param1;
            try {
                v2 = param1.toRealPath(copyOptions);
            }
            catch (IOError | IOException v3) {
                if (!logger.isDebugEnabled()) break block2;
                logger.debug("Unable to get real/canonical path for {}", param1, v3);
            }
        }
        this.path = v2;
        this.setPath(param1);
        this.uri = this.path.toUri();
        this.canonicalPath = this.getPath();
        this.directory = this.path.getFileSystem() == FileSystems.getDefault();
    }

    private PathResource(PathResource param1, String param2) {
        this.path = param1.path.getFileSystem().getPath(param1.path.toString(), param2);
        if (this.isDirectory() && !param2.endsWith("/")) {
            param2 = param2 + "/";
        }
        this.uri = URIUtil.appendPathToUri(param1.uri, param2);
        this.canonicalPath = this.getPath();
        this.directory = this.path.getFileSystem() == FileSystems.getDefault();
    }

    public PathResource(URI param1) throws IOException {
        Path v2;
        if (!param1.isAbsolute()) {
            throw new IllegalArgumentException("not an absolute uri");
        }
        if (!param1.getScheme().equalsIgnoreCase("file")) {
            throw new IllegalArgumentException("not file: scheme");
        }
        try {
            v2 = Paths.get(param1);
        }
        catch (IllegalArgumentException v3) {
            throw v3;
        }
        catch (Exception v3) {
            logger.fatal(v3);
            throw new IOException("Unable to build Path from: " + param1, v3);
        }
        this.path = v2.toAbsolutePath();
        this.uri = v2.toUri();
        this.canonicalPath = this.getPath();
        this.directory = this.path.getFileSystem() == FileSystems.getDefault();
    }

    public PathResource(URL param1) throws IOException, URISyntaxException {
        this(param1.toURI());
    }

    @Override
    public AbstractResourceHandle resolveChild(String param1) throws IOException {
        if (URIUtil.canonicalizePath(param1) == null) {
            throw new MalformedURLException(param1);
        }
        if (!"/".equals(param1)) {
            return new PathResource(this, param1);
        }
        return this;
    }

    private final void setPath(Path param1) {
        String v2 = param1.toString();
        int v3 = StringCache.hashOf(v2);
        if (v3 >= 0) {
            throw new InvalidPathException(v2, "Invalid Character at index " + v3);
        }
    }

    @Override
    public void close() {
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) {
            return false;
        }
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        PathResource v2 = (PathResource)param1;
        if (this.path != null) return this.path.equals(v2.path);
        if (v2.path == null) return true;
        return false;
    }

    @Override
    public boolean exists() {
        return Files.exists(this.path, copyOptions);
    }

    @Override
    public File getFile() throws IOException {
        if (!this.directory) {
            return null;
        }
        return this.path.toFile();
    }

    public Path getRealPath() {
        return this.path;
    }

    @Override
    public InputStream openStream() throws IOException {
        return Files.newInputStream(this.path, StandardOpenOption.READ);
    }

    @Override
    public String getName2() {
        return this.path.toAbsolutePath().toString();
    }

    @Override
    public ReadableByteChannel getReadableByteChannel() throws IOException {
        return this.openSeekableChannel();
    }

    public SeekableByteChannel openSeekableChannel() throws IOException {
        return Files.newByteChannel(this.path, StandardOpenOption.READ);
    }

    @Override
    public URI getUri() {
        return this.uri;
    }

    @Override
    public URL getURL() {
        URL uRL;
        try {
            uRL = this.path.toUri().toURL();
        }
        catch (MalformedURLException malformedURLException) {
            return null;
        }
        return uRL;
    }

    public int hashCode() {
        int v1 = 31 + (this.path == null ? 0 : this.path.hashCode());
        return v1;
    }

    @Override
    public boolean isDirectory() {
        return Files.isDirectory(this.path, readOptions);
    }

    @Override
    public long getSize() {
        long l;
        try {
            FileTime v1 = Files.getLastModifiedTime(this.path, readOptions);
            l = v1.toMillis();
        }
        catch (IOException v1) {
            logger.fatal(v1);
            return 0L;
        }
        return l;
    }

    @Override
    public long getLastModified() {
        long l;
        try {
            l = Files.size(this.path);
        }
        catch (IOException iOException) {
            return 0L;
        }
        return l;
    }

    @Override
    public boolean isFilesystemOnly() {
        if (this.canonicalPath == null) return false;
        return true;
    }

    @Override
    public URI getBaseUri() {
        if (this.canonicalPath == null) {
            return null;
        }
        URI uRI = this.canonicalPath.toUri();
        return uRI;
    }

    /*
     * Exception decompiling
     */
    @Override
   public String[] getPathSegments() {
      try {
         var v1 = Files.newDirectoryStream(this.path);

         String[] var10;
         try {
            ArrayList<String> v2 = new ArrayList<String>();

            for (Path v4 : v1) {
               var v5 = v4.getFileName().toString();
               if (Files.isDirectory(v4)) {
                  v5 = v5 + "/";
               }

               v2.add(v5);
            }

            int var9 = v2.size();
            var10 = v2.toArray(new String[var9]);
         } catch (Throwable var7) {
            if (v1 != null) {
               try {
                  v1.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (v1 != null) {
            v1.close();
         }

         return var10;
      } catch (IOException | DirectoryIteratorException var8) {
         logger.debugThrowable(var8);
         return null;
      }
   }

    @Override
    public void writeTo(OutputStream param1, long param2, long param4) throws IOException {
        long v6 = param4;
        if (param4 < 0L) {
            v6 = Files.size(this.path) - param2;
        }

        try (SeekableByteChannel v8 = Files.newByteChannel(this.path, StandardOpenOption.READ)) {
            ByteBuffer v9 = ByteBufferUtil.allocate(65536);
            this.skip(v8, v9, param2);
            long v10 = 0L;
            while (v10 < v6) {
                ByteBufferUtil.clear(v9);
                int v12 = (int)Math.min(65536L, v6 - v10);
                v9.limit(v12);
                int v13 = v8.read(v9);
                ByteBufferUtil.position(v9, 0);
                ByteBufferUtil.writeTo(v9, param1);
                v10 += (long)v13;
            }
        }
    }

   private final void skip(SeekableByteChannel param1, ByteBuffer param2, long param3) throws IOException {
      try {
         if (param1.position() != param3) {
            param1.position(param3);
         }
      } catch (UnsupportedOperationException var11) {
         if (param3 > 0L) {
            long v5 = 0L;
            int v7 = 3;

            while (v7 > 0 && v5 < param3) {
               ByteBufferUtil.clear(param2);
               int v8 = (int)Math.min(65536L, param3 - v5);
               param2.limit(v8);
               long v9 = param1.read(param2);
               if (v9 == 0L) {
                  v7 += -1;
               } else {
                  if (v9 <= 0L) {
                     throw new IOException("EOF reached before SeekableByteChannel skip destination");
                  }

                  v5 += v9;
                  v7 = 3;
               }
            }

            if (v7 <= 0) {
               throw new IOException("No progress made to reach SeekableByteChannel skip position " + param3);
            }
         }
      }
   }

    public String toString() {
        return this.uri.toASCIIString();
    }
}
