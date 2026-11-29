package com.preemptive.dasho.support.collections;

import java.nio.channels.OverlappingFileLockException;
import com.preemptive.dasho.support.io.ArchiveEntryInfo;
import com.preemptive.dasho.support.logging.LogAdapter;
import com.preemptive.dasho.app.analytics.MetricsCollector;
import com.preemptive.dasho.app.SupportKitLoader;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

public abstract class DiskCache
implements DownloadCacheAdapter {
    private static final String name = "0000000000000";
    private static final String directoryPath = ".ri";
    private static final String lockFileName = "ris";
    private static final String prefix = "-";
    private static final String suffix = "q.lck";
    public static final String channelName = ".psrios";
    private static final String tempPrefix = "rw";
    private static final FileFilter fileFilter = new FileFilter(){
        @Override
        public boolean accept(File param0) {
            return param0.isFile() && param0.canRead() && param0.getName().endsWith(".ri");
        }
    };
    private static final Comparator fileComparator = new Comparator(){
        @Override
        public int compare(Object param0, Object param1) {
            return ((File)param0).getName().compareTo(((File)param1).getName());
        }
    };
    private final LogAdapter lockMode = SupportKitLoader.getSupportKit().getService();
    private String lockKey;
    private File directory;
    private FileLock fileLock;
    private FileChannel fileChannel;
    public MetricsCollector lockHandle;

    public DiskCache(MetricsCollector param1) {
        this.lockHandle = param1;
    }

    public void setName(String param1) {
        if (param1 == null) {
            this.lockKey = null;
            this.directory = this.getOfflineDirectory();
        } else {
            this.lockKey = param1.toUpperCase();
            DiskCache diskCache = this;
            this.directory = diskCache.resolve(diskCache.lockKey);
        }
        if (this.directory != null) {
            return;
        }
        this.lockMode.warning("Unable to determine offline storage directory.");
    }

    public boolean isInitialized() {
        if (this.directory == null) return false;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public int deleteMatching(DownloadCacheAdapter.HashCodeHolder param1) {
      if (!this.createIfMissing()) {
         return 0;
      } else {
         try {
            var v2 = this.directory.listFiles(fileFilter);
            this.initialize();
            if (v2 != null && v2.length > 0) {
               Arrays.sort(v2, fileComparator);
               boolean v3 = true;

               for (File v6 : v2) {
                  try {
                     if (!this.createIfMissing()) {
                        return 0;
                     }

                     var v7 = File.createTempFile("ris", null, this.directory);
                     if (!this.deleteFile(v7)) {
                        int var22 = -3;
                        return -3;
                     }

                     if (this.moveFile(v6, v7)) {
                        this.initialize();
                        this.fileLock = null;
                        v3 &= this.copyWithFilter(v7, param1, v6);
                     }
                  } catch (IOException var17) {
                     return -2;
                  } finally {
                     this.initialize();
                  }
               }

               int v4 = v2.length;
               if (v4 > 0) {
                  return v3 ? 1 : -2;
               }
            }

            int var20 = -1;
            return -1;
         } finally {
            this.initialize();
         }
      }
   }
   public boolean storeEntry(String param1, long param2, InputStream param4) {
      var v5 = new File(this.directory, formatSize(param2) + "-" + param1 + ".ri");
      OutputStream v6 = null;
      File v7 = null;
      boolean var13 = false /* VF: Semaphore variable */;

      label112: {
         label104: {
            label113: {
               try {
                  var13 = true;
                  this.directory = this.resolve(this.lockKey);
                  if (!this.isInitialized()) {
                     var13 = false;
                     break label104;
                  }

                  v7 = File.createTempFile("ris", null, this.directory);
                  v6 = new FileOutputStream(v7);
                  var v8 = new byte[1024];
                  int v9 = 0;

                  do {
                     v9 = param4.read(v8);
                     if (v9 > 0) {
                        v6.write(v8, 0, v9);
                     }
                  } while (v9 >= 0);

                  v6.close();
                  v6 = null;
                  if (this.moveFile(v7, v5)) {
                     v7 = null;
                     var13 = false;
                     break label112;
                  }

                  this.deleteFile(v7);
                  var13 = false;
                  break label113;
               } catch (IOException var14) {
                  this.lockMode.warning(var14.getLocalizedMessage());
                  var13 = false;
               } finally {
                  if (var13) {
                     this.closeQuietly(param4);
                     this.closeQuietlyOutput(v6);
                     if (v7 != null) {
                        this.deleteFile(v7);
                     }
                  }
               }

               this.closeQuietly(param4);
               this.closeQuietlyOutput(v6);
               if (v7 != null) {
                  this.deleteFile(v7);
               }

               return false;
            }

            this.closeQuietly(param4);
            this.closeQuietlyOutput(null);
            if (v7 != null) {
               this.deleteFile(v7);
            }

            return false;
         }

         this.closeQuietly(param4);
         this.closeQuietlyOutput(null);
         return false;
      }

      this.closeQuietly(param4);
      this.closeQuietlyOutput(null);
      return true;
   }

   @Override
   public boolean deleteExpired(long param1) {
      if (!this.createIfMissing()) {
         return false;
      } else {
         try {
            var v3 = this.directory.listFiles(fileFilter);
            this.initialize();
            this.fileLock = null;
            if (v3 == null || v3.length <= 0) {
               return false;
            } else {
               Arrays.sort(v3, fileComparator);

               for (File v6 : v3) {
                  if (param1 < 1L) {
                     return true;
                  }

                  long v7 = v6.length();
                  if (this.deleteFile(v6)) {
                     param1 -= v7;
                  }
               }

               return false;
            }
         } finally {
            this.initialize();
         }
      }
   }

   private final boolean copyWithFilter(File param1, DownloadCacheAdapter.HashCodeHolder param2, File param3) {
      BufferedInputStream v4;
      try {
         v4 = new BufferedInputStream(new FileInputStream(param1), 512);
      } catch (FileNotFoundException var13) {
         return false;
      }

      ArchiveEntryInfo v6 = null;

      try {
         v6 = new ArchiveEntryInfo(v4);
      } catch (IOException var11) {
         this.closeQuietly(v4);
         v4 = null;
      } finally {
         this.closeQuietly(v4);
      }

      boolean v5 = param2.isFailed(v6);
      v6.reset();
      if (!v5 && !this.lockHandle.isNewerThan(new Date(v6.getEntrySize()), v6.getMethodCount())) {
         this.readInto(param1, v6);
         this.moveFile(param1, param3);
      } else {
         this.deleteFile(param1);
      }

      return v5;
   }

   private final void readInto(File param1, ArchiveEntryInfo param2) {
      try {
         param2.writeToFile(param1);
      } catch (IOException var4) {
         this.lockMode.warning("Updating transmission count failed: " + var4.getMessage());
      }
   }

   private final boolean moveFile(File param1, File param2) {
      if (!param1.renameTo(param2)) {
         this.lockMode.warning("rename(" + param1.getPath() + ", " + param2.getPath() + ") failed");
         return false;
      } else {
         return true;
      }
   }

   private final boolean deleteFile(File param1) {
      if (!param1.delete()) {
         this.lockMode.warning("delete(" + param1.getPath() + ") failed");
         return false;
      } else {
         return true;
      }
   }

   private final void closeQuietly(InputStream param1) {
      if (param1 != null) {
         try {
            param1.close();
         } catch (IOException var3) {
            this.lockMode.warning(var3.getMessage());
         }
      }
   }

   private final void closeQuietlyOutput(OutputStream param1) {
      if (param1 != null) {
         try {
            param1.close();
         } catch (IOException var3) {
            this.lockMode.warning(var3.getMessage());
         }
      }
   }

   private final boolean createIfMissing() {
      this.directory = this.resolve(this.lockKey);
      if (this.isInitialized()) {
         try {
            var v1 = new File(this.directory, "q.lck");
            if (!v1.exists() && !v1.createNewFile()) {
               this.lockMode.warning("failed to create lock file in " + this.directory.getPath());
               return false;
            }

            this.fileChannel = new RandomAccessFile(v1, "rw").getChannel();

            try {
               this.fileLock = this.fileChannel.tryLock();
               return this.fileLock != null;
            } catch (OverlappingFileLockException var2) {
            }
         } catch (IOException var3) {
            this.lockMode.warning(var3.getMessage());
         }
      }

      return false;
   }

   private final void initialize() {
      if (this.fileLock != null) {
         try {
            this.fileLock.release();
         } catch (IOException var14) {
            this.lockMode.warning(var14.getMessage());
         } finally {
            this.fileLock = null;
         }
      }

      if (this.fileChannel != null) {
         try {
            this.fileChannel.close();
         } catch (IOException var12) {
            this.lockMode.warning(var12.getMessage());
         } finally {
            this.fileChannel = null;
         }
      }
   }

   private static String formatSize(long param0) {
      var v2 = Long.toString(Math.abs(param0), 36);
      int v3 = v2.length();
      return v3 < 13 ? "0000000000000".substring(v3) + v2 : v2;
   }

   public abstract File getOfflineDirectory();

   private final File resolve(String param1) {
      var v2 = this.getOfflineDirectory();
      return v2 == null ? null : this.getRelativeFile(new File(v2, param1));
   }

   public File getRelativeFile(File param1) {
      if (param1.exists()) {
         if (!param1.isDirectory()) {
            if (this.lockMode != null) {
               this.lockMode.warning(param1.getPath() + " exists, but is not a directory");
            }

            return null;
         }
      } else if (!param1.mkdir() && !param1.isDirectory()) {
         if (this.lockMode != null) {
            this.lockMode.warning(param1.getPath() + " exists, but is not a directory");
         }

         return null;
      }

      return param1;
   }
}
