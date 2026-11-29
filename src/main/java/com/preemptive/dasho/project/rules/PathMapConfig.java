package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassPathEntry;
import com.preemptive.dasho.support.collections.CompactHashMap;
import com.preemptive.dasho.support.logging.FileProcessingException;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.JarFileReference;
import com.preemptive.dasho.support.collections.NullableMap;
import com.preemptive.dasho.support.io.PathMap;
import com.preemptive.dasho.support.io.PathMapParser;
import com.preemptive.dasho.support.text.StartsWithStringDecoder;
import com.preemptive.dasho.engine.strings.StringCipher2;
import com.preemptive.dasho.engine.strings.StringDecryptor2;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class PathMapConfig {
    private final NullableMap<File, File> pathMapFile = CompactHashMap.create();
    private final Set<FileLibraryEntry> pathMapJson = new HashSet<FileLibraryEntry>();
    private final List<JarFileReference> classKeys = new ArrayList<JarFileReference>();
    private final File dependencyKeys;
    private final File inputKeys;
    private final List<File> outputKeys;
    private final List<File> patternSet;
    private Boolean pathEntries;
    private boolean enabled;

    public PathMapConfig(File param1) {
        this.dependencyKeys = param1;
        this.inputKeys = param1.getParentFile();
        this.outputKeys = new ArrayList<File>();
        this.patternSet = new ArrayList<File>();
        this.enabled = false;
    }

    public PathMapConfig(File param1, boolean param2) {
        this(param1);
        this.enabled = param2;
    }

    public void load() {
        PathMapParser v1 = new PathMapParser();

        PathMap v6;
        try {
            try (FileInputStream v2 = new FileInputStream(this.dependencyKeys);
                 InputStreamReader v4 = new InputStreamReader(v2)) {
                v6 = v1.parse(v4);
            }
        } catch (FileProcessingException var38) {
            throw new DashOError("Path map file is not properly formatted JSON.");
        } catch (IOException var39) {
            throw new DashOError("Error reading path map: " + var39.getMessage(), var39);
        } catch (IllegalStateException var40) {
            throw new DashOError("Path map is not valid: " + var40.getMessage(), var40);
        }

        HashSet<File> var41 = new HashSet<File>();
        Boolean var42 = v6.getRuntimeJars();
        this.pathEntries = var42 != null ? var42 : false;

        for (PathMap.Entry var45 : v6.getEntries()) {
            if (this.enabled && this.pathEntries) {
                String var10000 = var45.getInput();
                if (!var10000.endsWith("classes")) {
                    continue;
                }
            }

            String var54 = var45.getInput();
            File v7 = this.resolvePath(var54, "input", var41, true);
            var54 = var45.getOutput();
            File v8 = this.resolvePath(var54, "output", var41, false);
            this.pathMapJson
                .add(new FileLibraryEntry(v7, new ClassPathEntry(var45.getInput(), ClassPathEntry.EntryKind.PATH_MAP, var45.getName(), var45.getScopes())));
            this.pathMapFile.put(v7, v8);
        }

        for (PathMap.Dependency var46 : v6.getDependencies()) {
            String var56 = var46.getPath();
            File var47 = this.resolvePath(var56, "dependency", var41, false);
            this.classKeys.add(new JarFileReference(var47, var46.getName(), var46.getScopes()));
        }

        this.outputKeys.addAll(v6.getAssets());
        this.patternSet.addAll(v6.getResources());
    }

   public File getPathMapFile() {
      return this.dependencyKeys;
   }

   private final File resolvePath(String param1, String param2, Set<File> param3, boolean param4) {
      var v5 = FileUtils.getFile(this.inputKeys, param1).getAbsoluteFile();

      File v6;
      try {
         v6 = v5.getCanonicalFile();
      } catch (IOException var8) {
         throw new DashOError("Could not resolve path map " + param2 + " \"" + param1 + "\".", var8);
      }

      if (!param3.add(v6)) {
         throw new IllegalStateException(String.format("File %s specified multiple times in path map.", v6.getPath()));
      } else {
         return param4 ? v6 : v5;
      }
   }

   public File normalizePath(File param1) {
      return this.pathMapFile.get(param1);
   }

   public Set<FileLibraryEntry> getPatterns() {
      return Collections.unmodifiableSet(this.pathMapJson);
   }

   public List<JarFileReference> getInputPaths() {
      return Collections.unmodifiableList(this.classKeys);
   }

   public List<File> getClassPaths() {
      return Collections.unmodifiableList(this.outputKeys);
   }

   public List<File> getDependencyPaths() {
      return Collections.unmodifiableList(this.patternSet);
   }

   public List<File> getOutputPaths() {
      var v1 = new ArrayList();

      for (JarFileReference v3 : this.classKeys) {
         v1.add(v3.getLibraryFile());
      }

      return Collections.unmodifiableList(v1);
   }

   public Boolean isEnabled() {
      return this.pathEntries;
   }
}
