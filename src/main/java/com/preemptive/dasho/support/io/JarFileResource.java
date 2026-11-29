package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.http.URIUtil;
import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;

public class JarFileResource
extends ResourceDirectory {
    private static final Logger logger = ResourceLoader.getLogger(JarFileResource.class);
    private JarFile jarFile;
    private File file;
    private String[] entryNames;
    private JarEntry currentEntry;
    private boolean closed;
    private String jarPath;
    private String entryName;
    private boolean directory;

    public JarFileResource(URL param1, boolean param2) {
        super(param1, param2);
    }

    @Override
    public synchronized void close() {
        this.directory = false;
        this.entryNames = null;
        this.currentEntry = null;
        this.file = null;
        if (!this.isContainedInJar() && this.jarFile != null) {
            try {
                if (logger.isDebugEnabled()) {
                    logger.debug("Closing JarFile " + this.jarFile.getName(), new Object[0]);
                }
                this.jarFile.close();
            }
            catch (IOException v1) {
                logger.fatal(v1);
            }
        }
        this.jarFile = null;
        super.close();
    }

    @Override
   public synchronized boolean checkConnection() {
      try {
         super.checkConnection();
      } catch (Throwable v1) {
         if (this.file != null) {
            throw new RuntimeException(v1);
         }
         this.currentEntry = null;
         this.file = null;
         this.jarFile = null;
         this.entryNames = null;
      }
      if (this.file == null) {
         this.currentEntry = null;
         this.file = null;
         this.jarFile = null;
         this.entryNames = null;
      }
      if (this.jarFile == null) {
         return false;
      }
      return true;
   }

    @Override
    public synchronized void close2() throws IOException {
        super.close2();
        this.currentEntry = null;
        this.file = null;
        this.jarFile = null;
        this.entryNames = null;
        int v1 = this.uri.lastIndexOf("!/");
        this.jarPath = this.uri.substring(0, v1 + 2);
        this.entryName = URIUtil.decodePath(this.uri.substring(v1 + 2));
        if (this.entryName.length() == 0) {
            this.entryName = null;
        }
        this.jarFile = ((ResourceDirectory)this).file.getJarFile();
        this.file = new File(this.jarFile.getName());
    }

    @Override
   public boolean exists() {
      if (this.directory) {
         return true;
      }
      if (this.uri.endsWith("!/")) {
         String v1 = this.uri.substring(4, this.uri.length() - 2);
         try {
            return JarFileResource.fromPath(v1).exists();
         } catch (Exception v2) {
            logger.fatal(v2);
            return false;
         }
      }
      boolean v1 = this.checkConnection();
      if (this.jarPath != null && this.entryName == null) {
         this.closed = v1;
         return true;
      }
      boolean v2 = false;
      JarFile v3 = null;
      if (v1) {
         v3 = this.jarFile;
      } else {
         try {
            JarURLConnection v5 = (JarURLConnection)new URL(this.jarPath).openConnection();
            v5.setUseCaches(this.isContainedInJar());
            v3 = v5.getJarFile();
            v2 = !this.isContainedInJar();
         } catch (Exception v6) {
            logger.fatal(v6);
         }
      }
      JarEntry v4 = null;
      if (v3 != null && this.currentEntry == null && !this.closed) {
         v4 = v3.getJarEntry(this.entryName);
         if (v4 == null) {
            this.directory = false;
         } else if (v4.isDirectory()) {
            this.closed = true;
            this.currentEntry = v4;
         } else {
            JarEntry v5 = v3.getJarEntry(this.entryName + '/');
            if (v5 != null) {
               this.closed = true;
               this.currentEntry = v5;
            } else {
               this.closed = false;
               this.currentEntry = v4;
            }
         }
      }
      if (v2 && v3 != null) {
         try {
            v3.close();
         } catch (IOException v5) {
            logger.fatal(v5);
         }
      }
      this.directory = this.closed || this.currentEntry != null;
      return this.directory;
   }

    @Override
    public boolean isDirectory() {
        if (this.uri.endsWith("/")) return true;
        if (!this.exists()) return false;
        if (!this.closed) return false;
        return true;
    }

    @Override
    public long getSize() {
        if (this.checkConnection() && this.file != null) {
            if (this.exists() && this.currentEntry != null) {
                return this.currentEntry.getTime();
            }
        } else {
            return -1L;
        }
        return this.file.lastModified();
    }

    @Override
    public synchronized String[] getPathSegments() {
        if (this.isDirectory() && this.entryNames == null) {
            List<String> v1;
            block4: {
                try {
                    v1 = this.listEntries();
                    break block4;
                }
                catch (Exception v2) {
                    logger.debug2("Retrying list:" + v2, new Object[0]);
                    logger.debugThrowable(v2);
                }
                this.close();
                v1 = this.listEntries();
            }
            if (v1 != null) {
                this.entryNames = new String[v1.size()];
                v1.toArray(this.entryNames);
            }
        }
        return this.entryNames;
    }

   private final List<String> listEntries() {
      this.checkConnection();
      ArrayList v1 = new ArrayList(32);
      var v2 = this.jarFile;
      if (v2 == null) {
         try {
            var v3 = (JarURLConnection)new URL(this.jarPath).openConnection();
            v3.setUseCaches(this.isContainedInJar());
            v2 = v3.getJarFile();
         } catch (Exception var10) {
            var10.printStackTrace();
            logger.fatal(var10);
         }

         if (v2 == null) {
            throw new IllegalStateException();
         }
      }

      var var11 = v2.entries();
      var v4 = this.uri.substring(this.uri.lastIndexOf("!/") + 2);
      var v5 = URIUtil.decodePath(v4);

      while (var11.hasMoreElements()) {
         var v6 = (JarEntry)var11.nextElement();
         var v7 = v6.getName();
         if (v7.startsWith(v5) && v7.length() != v5.length()) {
            var v8 = v7.substring(v5.length());
            int v9 = v8.indexOf(47);
            if (v9 >= 0) {
               if (v9 == 0 && v8.length() == 1) {
                  continue;
               }

               if (v9 == 0) {
                  v8 = v8.substring(v9 + 1);
               } else {
                  v8 = v8.substring(0, v9 + 1);
               }

               if (v1.contains(v8)) {
                  continue;
               }
            }

            v1.add(v8);
         }
      }

      return v1;
   }

    @Override
    public long getLastModified() {
        if (this.isDirectory()) {
            return -1L;
        }
        if (this.currentEntry == null) {
            return -1L;
        }
        return this.currentEntry.getSize();
    }
}
