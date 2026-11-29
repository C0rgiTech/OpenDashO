package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.rules.PrivilegedPackageFilter;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.project.rules.PropertyTextProvider;
import com.preemptive.dasho.support.text.TextAndEscape;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Pattern;

public final class ClassPathResolver {
    private final Project project;
    private final PropertyResolver properties = new PropertyResolver(PlatformUtils.getInstance());
    private final List<String> jarFiles = new ArrayList<String>();
    private final List<String> excludedNames = new ArrayList<String>();
    private final List<Pattern> excludedPatterns = new ArrayList<Pattern>();

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ClassPathResolver(Project param1) {
        this.project = param1;
        this.properties.setProperties(param1.getPropertyNameValue());
        this.properties.setCustomProperty("configdir", () -> {
            File v1 = param1.getDoxFile();
            if (v1 == null) {
                return null;
            }
            String string = v1.getPath();
            return string;
        });
        this.addExcludedName("jce.jar");
        this.addExcludedName("jsse.jar");
        this.addExcludedName("javaws.jar");
        Iterator<TextAndEscape> v2 = param1.getGlobalExcludes().iterator();
        while (v2.hasNext()) {
            TextAndEscape v3 = v2.next();
            String v4 = v3.getEscapedText();
            if (v4.length() <= 0) continue;
            this.excludedPatterns.add(Pattern.compile(v4));
        }
        return;
    }

    /*
     * Exception decompiling
     */
   public final void initialize() {
      java.util.List<String> v1 = this.project.getPathelementOrDirOrJarLocation();

      for (String v3 : this.project.getPathelementOrDirOrJarLocation()) {
         java.io.File v4 = this.resolveFile(v3);
         if (v4.exists()) {
            if (v4.isDirectory()) {
               if (this.copyFile(v4, v4)) {
                  this.excludedNames.add(v3);
               } else {
                  this.jarFiles.add(v3);
               }
            } else {
               JarFile v5 = null;

               try {
                  v5 = new JarFile(v4, false);
                  if (this.hasClassEntries(v5)) {
                     this.excludedNames.add(v3);
                  } else {
                     this.jarFiles.add(v3);
                  }
               } catch (IOException var9) {
                  this.jarFiles.add(v3);
               } finally {
                  closeQuietly(v5);
               }
            }
         } else {
            this.jarFiles.add(v3);
         }
      }

      this.project.setClassPathEntriesForList(this.jarFiles);
      this.project.setEmptyClasspath(this.excludedNames);
      if (!v1.isEmpty() && this.jarFiles.isEmpty()) {
         byte var10002 = 18;
         byte var10001 = 18;
         System.out.println("Unable to determine input : migration must be performed manually");
      } else {
         System.out.println("Project file migrated to version 6 format");
      }
   }

    private static void closeQuietly(JarFile param0) {
        if (param0 == null) return;
        try {
            param0.close();
            return;
        }
        catch (IOException iOException) {
            return;
        }
    }

    private final boolean hasClassEntries(JarFile param1) {
        JarEntry v3;
        Enumeration<JarEntry> v2 = param1.entries();
        do {
            if (v2.hasMoreElements()) continue;
            return false;
        } while (!(v3 = v2.nextElement()).getName().toLowerCase().endsWith(".class") || !this.isExcludedName(v3.getName()));
        return true;
    }

   private final boolean copyFile(File param1, File param2) {
      int v3 = param1.getPath().length() + 1;

      for (java.io.File v7 : FileUtils.nullSafe(param2.listFiles())) {
         if (v7.isFile() && v7.getName().toLowerCase().endsWith(".class") && this.isExcludedName(v7.getPath().substring(v3))) {
            return true;
         }
      }

      for (java.io.File var11 : FileUtils.nullSafe(param2.listFiles())) {
         if (var11.isDirectory() && this.copyFile(param1, var11)) {
            return true;
         }
      }

      return false;
   }

    private final File resolveFile(String param1) {
        param1 = this.properties.getProperty(param1);
        File v2 = this.project.getDoxFile();
        File v3 = new File(param1);
        File v4 = v3.isAbsolute() || v2 == null ? v3 : new File(v2, param1);
        try {
            return v4.getCanonicalFile();
        }
        catch (IOException iOException) {
            return v4.getAbsoluteFile();
        }
    }

    private final boolean isExcludedName(String param1) {
        Pattern v4;
        param1 = param1.substring(0, param1.length() - 6).replace('\\', '/');
        if (!this.project.isReadOnly() && PrivilegedPackageFilter.isPrivileged(param1)) {
            return true;
        }
        String v2 = param1.replace('/', '.');
        if (this.excludedPatterns.isEmpty()) return false;
        Iterator<Pattern> v3 = this.excludedPatterns.iterator();
        do {
            if (!v3.hasNext()) return false;
        } while (!(v4 = v3.next()).matcher(v2).matches());
        return true;
    }

    private final void addExcludedName(String param1) {
        this.properties.setCustomProperty(param1, new ResolverProperty(param1));
    }

    private class ResolverProperty
    implements PropertyTextProvider {
        private final String targetName;

        public ResolverProperty(String param2) {
            this.targetName = param2;
        }

        @Override
        public String getText() {
            return FileUtils.toCanonicalFileFromPath(ClassPathResolver.this.properties.resolve("java.home") + "/lib/" + this.targetName).getPath();
        }
    }
}
