package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveEntryType;
import com.preemptive.dasho.FileUtils;
import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public abstract class DirectoryWatcher {
    private PollingTask task;
    private final ArchiveEntryType listener;
    public long lastCheckTime;

    public DirectoryWatcher(ArchiveEntryType param1) {
        this.listener = param1;
    }

    public abstract File getSourceFile();

    public abstract FilenameFilter getFilenameFilter();

    public abstract void setFileQuietly(File var1);

    public boolean isWatching() {
        return this.task != null && this.task.stopped;
    }

    public void stop() {
        if (this.task != null) {
            this.task.stop();
        }
    }

    public void start() {
        this.stop();
        this.task = new PollingTask(this.getSourceFile());
        Thread v1 = new Thread(this.task);
        v1.setDaemon(true);
        v1.start();
    }

    public static /* synthetic */ ArchiveEntryType getListener(DirectoryWatcher param0) {
        return param0.listener;
    }

    private class PollingTask
    implements Runnable {
        private final File rootFile;
        private Map<File, Long> timestamps = new HashMap<File, Long>();
        private volatile boolean stopped = false;

        public PollingTask(File param2) {
            this.rootFile = param2;
            if (param2.isDirectory()) {
                for (File v6 : FileUtils.nullSafe(param2.listFiles(DirectoryWatcher.this.getFilenameFilter()))) {
                    this.timestamps.put(v6, v6.lastModified());
                }
                return;
            }
            this.timestamps.put(param2, param2.lastModified());
        }

        public void stop() {
            this.stopped = true;
        }

        /*
         * Exception decompiling
         */
        @Override
      public void run() {
         while (!this.stopped && this.rootFile != null && this.rootFile.exists()) {
            ArrayList<File> v1 = new ArrayList<File>();
            DirectoryWatcher.this.lastCheckTime = System.currentTimeMillis();
            if (this.rootFile.isFile()) {
               long v2 = this.timestamps.get(this.rootFile);
               if (this.rootFile.lastModified() > v2) {
                  v1.add(this.rootFile);
                  this.timestamps.put(this.rootFile, this.rootFile.lastModified());
               }
            } else {
               var v4 = FileUtils.nullSafe(this.rootFile.listFiles(DirectoryWatcher.this.getFilenameFilter()));

               for (File v8 : v4) {
                  if (!this.timestamps.containsKey(v8)) {
                     v1.add(v8);
                     this.timestamps.put(v8, v8.lastModified());
                  } else {
                     long v9 = this.timestamps.get(v8);
                     if (v8.lastModified() > v9) {
                        v1.add(v8);
                        this.timestamps.put(v8, v8.lastModified());
                     }
                  }
               }
            }

            if (v1.size() > 0) {
               for (File var13 : v1) {
                  DirectoryWatcher.this.setFileQuietly(var13);
               }

               ListenerRegistry.notifyListeners(DirectoryWatcher.this.listener);
            }

            try {
               Thread.sleep(100L);
            } catch (InterruptedException var11) {
            }
         }

         this.stop();
      }
    }
}

