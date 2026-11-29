package com.preemptive.dasho.support.io;
import com.preemptive.dasho.support.logging.InvalidInputException;


import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class PathMapCache {
    private File cacheRoot;
    private Project project;
    private static final int buildVariant = 8;

    public PathMapCache(Project param1) {
        this.project = param1;
        this.cacheRoot = PathMapCache.getCacheDirectory(param1);
    }

    public static File getCacheDirectory(Project param0) {
        if (param0.getDoxFile() == null) {
            return null;
        }
        return new File(new File(param0.getDoxFile(), ".dasho"), param0.getProjectDirectory().getName() + ".cache");
    }

    public void cachePathMaps(PathMapConfig param1) throws DashOException {
        if (!this.project.isMode()) {
            return;
        }
        if (param1 == null) throw new DashOException("Error caching inputs: The path map was not found.");
        if (param1.getPathMapFile() == null) throw new DashOException("Error caching inputs: The path map was not found.");
        if (!param1.getPathMapFile().exists()) {
            throw new DashOException("Error caching inputs: The path map was not found.");
        }
        File v2 = param1.getPathMapFile();
        String v3 = System.getProperty("buildVariant");
        if (v3 == null) {
            throw new DashOException("Error caching inputs: The build variant was not found.");
        }
        if (this.cacheRoot == null) {
            throw new DashOException("Error caching inputs: Could find cache directory for project " + this.project.getProjectDirectory().getName());
        }
        if (!this.cacheRoot.exists() && !this.cacheRoot.mkdirs()) {
            throw new DashOException("Error caching inputs: Could not create cache directory: " + PathUtilities.toNativePath(this.cacheRoot.getPath()));
        }
        File v4 = new File(this.cacheRoot, v3 + ".pathmap");
        try {
            FileWriter v5 = new FileWriter(v4);
            try {
                v5.write(FileUtils.getRelativePathOrAbsolute(this.cacheRoot, v2));
            }
            finally {
                v5.close();
            }
        }
        catch (IOException v5) {
            throw new DashOException("Error caching inputs: " + v5.getMessage(), v5);
        }
    }

   public void readCache(LogPrintStream param1, PathMapCache.PathMapEntrySet param2) {
      if (this.project.isMode() && this.cacheRoot != null) {
         param1.println(String.format("Looking for cache %s...", PathUtilities.toNativePath(this.cacheRoot.getPath())));
         if (!this.cacheRoot.exists()) {
            param1.printMessage(new UnsupportedFormatException("The cache directory does not exist: " + PathUtilities.toNativePath(this.cacheRoot.getPath())));
            param2.clearEntries();
         }

         List<File> v3 = Arrays.asList(FileUtils.nullSafe(this.cacheRoot.listFiles(new FileFilter() {
            @Override
            public boolean accept(File param1) {
               return param1.isFile() && param1.getName().endsWith(".pathmap");
            }
         })));
         if (v3.size() == 0) {
            param1.printMessage(new UnsupportedFormatException("No path maps have been cached in: " + PathUtilities.toNativePath(this.cacheRoot.getPath())));
            param2.clearEntries();
         }

         param2.sortEntries();

         for (int v4 = 0; v4 < v3.size(); v4++) {
            var v5 = (File)v3.get(v4);
            param1.println(String.format("Reading %s...", PathUtilities.toNativePath(v5.getPath())));

            try {
               boolean var25 = false /* VF: Semaphore variable */;

               try (FileReader v6 = new FileReader(v5)) {
                  var25 = true;
                  boolean var33 = false /* VF: Semaphore variable */;

                  try (BufferedReader v8 = new BufferedReader(v6)) {
                     var33 = true;
                     var v10 = v8.readLine();
                     var v11 = new File(this.cacheRoot, v10);
                     if (v11.exists()) {
                        param1.printMessage(new InvalidInputException("Using cached pathmap: " + PathUtilities.toNativePath(v11.getPath())));
                        var v12 = v5.getName();
                        var v13 = new PathMapCache.PathMapEntry(v11, FileUtils.stripExtensionPath(v12), v11.lastModified());
                        param2.addEntry(v13);
                        var33 = false;
                     } else {
                        param1.printMessage(new UnsupportedFormatException("Path map file does not exist: " + PathUtilities.toNativePath(v11.getPath())));
                        var33 = false;
                     }
                  }
               }
            } catch (Exception var40) {
               param1.printMessage(new UnsupportedFormatException("Could not read cache: " + var40.getMessage()));
               param1.printErrorException(var40);
            }
         }

         param2.deduplicateEntries();
         if (param2.getLatestEntry() == null) {
            param2.clearEntries();
         }
      } else {
         param2.clearEntries();
      }
   }

    public static class PathMapEntry {
        private final File file;
        private final String pathKey;
        private final long timestamp;

        public PathMapEntry(File param1, String param2, long param3) {
            this.file = param1;
            this.pathKey = param2;
            this.timestamp = param3;
        }

        public String getPathKey() {
            return this.pathKey;
        }

        public File getFile() {
            return this.file;
        }

        public long getTimestamp() {
            return this.timestamp;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null) return false;
            if (this.getClass() == param1.getClass()) {
                PathMapEntry v2 = (PathMapEntry)param1;
                return this.pathKey.equals(v2.pathKey);
            }
            return false;
        }

        public int hashCode() {
            return Objects.hash(this.pathKey);
        }
    }

    public static class PathMapEntrySet {
        private Set<PathMapEntry> entries = new HashSet<PathMapEntry>();
        private PathMapEntry latestEntry;

        public void addEntry(PathMapEntry param1) {
            this.entries.add(param1);
        }

        public void removeEntry(PathMapEntry param1) {
            this.latestEntry = param1;
        }

        public PathMapEntry getLatestEntry() {
            return this.latestEntry;
        }

        public List<PathMapEntry> getEntries() {
            return new ArrayList<PathMapEntry>(this.entries);
        }

        public void readLine(String param1) {
            PathMapEntry v3;
            if (this.entries == null) {
                return;
            }
            Iterator<PathMapEntry> v2 = this.entries.iterator();
            do {
                if (v2.hasNext()) continue;
                return;
            } while (!(v3 = v2.next()).getPathKey().equals(param1));
            this.removeEntry(v3);
        }

        public void clearEntries() {
            this.entries.clear();
            this.latestEntry = null;
        }

        public void sortEntries() {
            this.entries.clear();
        }

        public void deduplicateEntries() {
            if (this.getLatestEntry() != null) {
                return;
            }
            if (this.entries != null && this.entries.size() != 0) {
                PathMapEntry[] v1 = (PathMapEntry[])this.entries.stream().toArray(PathMapEntry[]::new);
                Arrays.sort(v1, new Comparator<PathMapEntry>(){

                    @Override
                    public int compare(PathMapEntry param1, PathMapEntry param2) {
                        return Long.compare(param1.getTimestamp(), param2.getTimestamp());
                    }
                });
                this.removeEntry(v1[v1.length - 1]);
                return;
            }
            this.clearEntries();
        }
    }
}
