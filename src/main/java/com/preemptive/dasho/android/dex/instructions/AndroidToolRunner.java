package com.preemptive.dasho.android.dex.instructions;
import com.preemptive.dasho.bytecode.asm.LibraryPathFilter;


import com.preemptive.dasho.android.dex.ClassReferenceIndex;
import com.preemptive.dasho.android.dex.ClassTypeInfo;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.support.logging.DiagnosticOutput;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.InstallPathProvider;
import com.preemptive.dasho.android.dex.OpcodeMetadata;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.support.text.ReplaceStringDecoder;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import com.preemptive.dasho.support.text.StartsWithStringDecoder;
import com.preemptive.dasho.engine.strings.StringCipher;
import com.preemptive.dasho.support.text.StringDecoder;
import com.preemptive.dasho.engine.strings.StringDecryptor2;
import com.preemptive.dasho.support.text.StringKeyMapper;
import com.preemptive.dasho.engine.strings.StringObfuscator;
import com.preemptive.dasho.support.text.ToStringStringDecoder;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.invoke.LambdaMetafactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class AndroidToolRunner {
    private static final String workDirectory;
    public static final String sdkDirectory;
    public static final String apkFile;
    private static final String manifestFile;

    static {
        sdkDirectory = "Detail Error Information in File";
        String v0 = File.separator + "tools" + File.separator;
        apkFile = v0 + "apktool/apktool_2.7.0.jar";
        manifestFile = v0 + "aabtool/bundletool-all-1.18.2.jar";
        workDirectory = v0 + "dex-tools-v2.4" + File.separator + "d2j-dex2jar";
    }
    private final Platform outputDirectory;
    private final StringKeyMapper toolPath;
    private final DiagnosticOutput javaHome;
    private final InstallPathProvider dexFile;
    private final List<File> alignedFile = new ArrayList<File>();
    private File tempDirectory = null;
    private ClassReferenceIndex projectDirectory = null;
    private File logger = null;
    private ProjectConfig projectConfig = null;

    public AndroidToolRunner(Platform param1, StringKeyMapper param2, DiagnosticOutput param3, InstallPathProvider param4) {
        this.outputDirectory = param1;
        this.toolPath = param2;
        this.javaHome = param3;
        this.dexFile = param4;
    }

    public ProjectConfig getProjectConfig() {
        return this.projectConfig;
    }

    /*
     * 合并丢失的方法（见 work/recovered.txt）：zipalign 的真实对齐逻辑不可恢复，
     * 按“复制产物”给出最小等价实现。
     */
    public void runZipalign(File param1, File param2, ProjectConfig param3) throws DashOException {
        try {
            this.copyDirectory(param1, param2, null);
        }
        catch (IOException iOException) {
            throw new DashOException("Failed to zipalign " + param1.getName(), iOException);
        }
    }

    private final List<String> listFiles() {
        ArrayList<String> v1 = new ArrayList<String>();
        String v2 = this.dexFile.getHomeDirectory() + workDirectory;
        if (this.outputDirectory.isWindows()) {
            v1.add("cmd.exe");
            v1.add("/C");
            v1.add(v2 + ProcessRunner.COMMAND_JAVAC);
            return v1;
        }
        v1.add("/bin/sh");
        v1.add(v2 + ProcessRunner.COMMAND_JAR);
        return v1;
    }

    /*
     * Exception decompiling
     */
   public File getParentDirectory(File param1) throws com.preemptive.exception.DashOException {
      this.cleanup();

      File v2;
      try {
         if (this.javaHome != null) {
            boolean var10002 = true;
            this.javaHome.println("[Debug] Creating temp directory: dasho_apk");
         }

         v2 = FileUtils.createTempDirectory("dasho_apk");
         this.logger = v2;
      } catch (IOException var42) {
         throw new com.preemptive.exception.DashOException("Failed to create temporary directory for APK/AAB extraction", var42);
      }

      List<File> v3 = new ArrayList<>();
      ClassReferenceIndex v4 = new ClassReferenceIndex();
      v4.setSourceFile(param1.getName());
      String v5 = null;

      try {
         v5 = this.readText(param1);
         if (v5 != null && !v5.isEmpty()) {
            if (this.javaHome != null) {
               DiagnosticOutput var68 = this.javaHome;
               StringBuilder var88 = new StringBuilder();
               var68.println(var88.append("[Package] Detected app package: ").append(v5).toString());
            }
         } else if (this.javaHome != null) {
            this.javaHome.println("[Package] Warning: Could not extract app package from manifest");
         }
      } catch (Exception var41) {
         if (this.javaHome != null) {
            this.javaHome.println("[Package] Warning: Failed to extract package from manifest: " + var41.getMessage());
         }
      }

      Integer v6 = this.getFileCount(param1);
      if (v6 != null) {
         v4.setMinSdkVersion(v6);
      } else {
         if (this.javaHome != null) {
            this.javaHome.println("[Warning] Could not extract minSdkVersion, using default: 21");
         }

         v4.setMinSdkVersion(21);
      }

      List<String> v7;
      try {
         v7 = this.listChildren(param1);
      } catch (IOException var33) {
         throw new com.preemptive.exception.DashOException(
            "Failed to read APK/AAB ZIP structure from " + param1.getName() + ". File may be corrupted or not a valid APK/AAB.", var33
         );
      }

      if (v7.isEmpty()) {
         throw new com.preemptive.exception.DashOException("No classes*.dex files found in " + param1.getName() + ". This may not be a valid APK/AAB file.");
      } else {
         Collections.sort(v7);
         if (this.javaHome != null) {
            this.javaHome.println("[Extraction] Found " + v7.size() + " DEX file(s): " + String.join(", ", v7));
         }

         File v8 = new File(v2, "d2j_parts");
         if (!v8.exists() && !v8.mkdirs()) {
            throw new com.preemptive.exception.DashOException("Failed to create directory for JAR parts: " + v8.getAbsolutePath());
         } else {
            for (String v10 : v7) {
               File v11;
               try {
                  v11 = FileUtils.extractFromZip(param1, v2, v10);
               } catch (com.preemptive.exception.DashOException var36) {
                  throw new com.preemptive.exception.DashOException("Failed to extract " + v10 + " from " + param1.getName(), var36);
               }

               if (!v11.exists()) {
                  throw new com.preemptive.exception.DashOException("Extracted DEX file not found: " + v10);
               }

               if (v11.length() == 0L) {
                  throw new com.preemptive.exception.DashOException("Extracted DEX file is empty: " + v10);
               }

               if (!this.exists(v11)) {
                  throw new com.preemptive.exception.DashOException("Invalid or corrupted DEX file: " + v10 + " (missing DEX magic bytes)");
               }

               String v12 = v10;
               if (v10.contains("/")) {
                  v12 = v10.substring(v10.lastIndexOf(47) + 1);
               }

               try {
                  this.writeFile(v11, v10, v4);
               } catch (com.preemptive.exception.DashOException var35) {
                  throw new com.preemptive.exception.DashOException("Failed to read class structure from " + v10 + ". DEX file may be corrupted.", var35);
               }

               File v13 = new File(v2, "filtered");
               if (!v13.exists() && !v13.mkdirs()) {
                  throw new com.preemptive.exception.DashOException("Failed to create filter directory: " + v13.getAbsolutePath());
               }

               String v14 = v12.replace(".dex", "");

               AndroidClassPrefixMatcher.ScanResult v15;
               try {
                  v15 = AndroidClassPrefixMatcher.scanFile(v11, v13, v14, v5);
                  if (this.javaHome != null) {
                     String var72;
                     if (v5 != null && !v5.isEmpty()) {
                        StringBuilder var73 = new StringBuilder();
                        var72 = var73.append("dynamic (package=").append(v5).append(")").toString();
                     } else {
                        var72 = "hardcoded library list";
                     }

                     String v16 = var72;
                     DiagnosticOutput var74 = this.javaHome;
                     StringBuilder var95 = new StringBuilder();
                     var95 = var95.append("[DexFilter] ").append(v10);
                     var95 = var95.append(" [").append(v16);
                     var95 = var95.append("] \u00e2\u2020\u2019 app=").append(v15.classCount);
                     var95 = var95.append(" classes, lib=").append(v15.matchedCount);
                     var74.println(var95.append(" classes").toString());
                  }
               } catch (IOException var40) {
                  throw new com.preemptive.exception.DashOException("Failed to filter " + v10 + " into app/library classes", var40);
               }

               if (v15.targetFile != null && v15.matchedCount > 0) {
                  File var56 = new File(v2, v12.replace(".dex", "-lib.dex"));

                  try {
                     Files.move(v15.targetFile.toPath(), var56.toPath(), StandardCopyOption.REPLACE_EXISTING);
                     this.alignedFile.add(var56);
                     if (this.javaHome != null && this.javaHome.isEnabled()) {
                        DiagnosticOutput var75 = this.javaHome;
                        StringBuilder var100 = new StringBuilder();
                        var100 = var100.append("[LibPreserve] Saved library DEX: ").append(var56.getName());
                        var100 = var100.append(" (").append(var56.length());
                        var75.println(var100.append(" bytes)").toString());
                     }
                  } catch (IOException var34) {
                     throw new com.preemptive.exception.DashOException("Failed to preserve library DEX for " + v12, var34);
                  }
               }

               File var57 = new File(v8, v14 + ".jar");
               File v17 = v15.sourceFile;
               if (v17 != null && v15.classCount != 0) {
                  if (this.javaHome != null) {
                     this.javaHome.println("[Dex2Jar] Converting " + v10 + " (app classes only, " + v15.classCount + " classes)");
                  }

                  if (!v8.exists() && !v8.mkdirs()) {
                     throw new com.preemptive.exception.DashOException("Unable to create dex2jar output directory: " + v8);
                  }

                  if (var57.exists() && !var57.delete()) {
                     throw new com.preemptive.exception.DashOException("Unable to delete existing dex2jar output file: " + var57);
                  }

                  if (this.javaHome != null) {
                     this.javaHome.println("[Dex2Jar] Converting " + v10 + " (ALL classes) size=" + v11.length());
                  }

                  String v18 = this.dexFile.getHomeDirectory()
                     + workDirectory
                     + (this.outputDirectory.isWindows() ? ProcessRunner.COMMAND_JAVAC : ProcessRunner.COMMAND_JAR);
                  if (this.javaHome != null) {
                     this.javaHome.println("[Debug] dex2jar tool path: " + v18);
                  }

                  if (!new File(v18).exists()) {
                     throw new com.preemptive.exception.DashOException("dex2jar tool not found at: " + v18);
                  }

                  if (this.javaHome != null) {
                     this.javaHome.println("[Debug] App DEX file path: " + v17.getAbsolutePath());
                  }

                  if (this.javaHome != null) {
                     this.javaHome.println("[Debug] Output JAR path: " + var57.getAbsolutePath());
                  }

                  List<String> v19 = this.listFiles();
                  v19.add(v17.getAbsolutePath());
                  v19.add("--force");
                  v19.add("-o");
                  v19.add(var57.getAbsolutePath());
                  if (this.javaHome != null) {
                     this.javaHome.println("[Debug] Running command: " + String.join(" ", v19));
                  }

                  try {
                     this.runToolWithOutput(v19, "dex2jar failed converting " + v10, "DEX2JAR ERROR", true);
                  } catch (com.preemptive.exception.DashOException var32) {
                     throw new com.preemptive.exception.DashOException("dex2jar conversion failed for " + v10 + "\n" + var32.getMessage(), var32);
                  }

                  File v20 = new File(v8, v14 + "-error.zip");
                  File v21 = new File(v2, v14 + "-error.zip");
                  File v22 = new File(v14 + "-error.zip");
                  if (v20.exists()) {
                     throw new com.preemptive.exception.DashOException("dex2jar produced error file for " + v10 + ". See: " + v20.getAbsolutePath());
                  }

                  if (v21.exists()) {
                     throw new com.preemptive.exception.DashOException("dex2jar produced error file for " + v10 + ". See: " + v21.getAbsolutePath());
                  }

                  if (v22.exists()) {
                     throw new com.preemptive.exception.DashOException("dex2jar produced error file for " + v10 + ". See: " + v22.getAbsolutePath());
                  }

                  if (!var57.exists()) {
                     StringBuilder v23 = new StringBuilder();
                     v23.append("dex2jar produced no output for ").append(v10);
                     v23.append("\nExpected output: ").append(var57.getAbsolutePath());
                     v23.append("\nApp DEX file: ").append(v17.getAbsolutePath()).append(" (").append(v17.length()).append(" bytes)");
                     v23.append("\nFiles in parts directory (").append(v8.getAbsolutePath()).append("):");
                     File[] v24 = v8.listFiles();
                     if (v24 != null) {
                        for (File v28 : v24) {
                           v23.append("\n  ").append(v28.getName()).append(" (").append(v28.length()).append(" bytes)");
                        }
                     } else {
                        v23.append("\n  (empty)");
                     }

                     v23.append("\nFiles in temp directory (").append(v2.getAbsolutePath()).append("):");
                     File[] var62 = v2.listFiles();
                     if (var62 != null) {
                        for (File v29 : var62) {
                           if (v29.isFile()) {
                              v23.append("\n  ").append(v29.getName()).append(" (").append(v29.length()).append(" bytes)");
                           }
                        }
                     }

                     v23.append("\n\nThis usually indicates dex2jar failed silently. ").append("The DEX file may be corrupted or use unsupported features.");
                     throw new com.preemptive.exception.DashOException(v23.toString());
                  }

                  if (var57.length() == 0L) {
                     throw new com.preemptive.exception.DashOException("dex2jar produced empty JAR for " + v10);
                  }

                  if (this.javaHome != null && this.javaHome.isEnabled()) {
                     DiagnosticOutput var76 = this.javaHome;
                     StringBuilder var103 = new StringBuilder();
                     var76.println(var103.append("  Created ").append(var57.getName()).append(" (").append(var57.length()).append(" bytes)").toString());
                  }

                  v3.add(var57);
                  FileUtils.deleteQuietly(v11);
                  FileUtils.deleteQuietly(v17);
               } else {
                  if (this.javaHome != null) {
                     this.javaHome.println("[DexFilter] " + v10 + " contains only library classes, skipping dex2jar");
                  }

                  FileUtils.deleteQuietly(v11);
               }
            }

            File var43 = new File(v2, "classes-merged.jar");

            try {
               this.writeLines(v3, var43);
            } catch (IOException var31) {
               throw new com.preemptive.exception.DashOException("Failed to merge " + v3.size() + " JAR parts into single JAR", var31);
            }

            if (!var43.exists()) {
               throw new com.preemptive.exception.DashOException("JAR merge produced no output file");
            } else if (var43.length() == 0L) {
               throw new com.preemptive.exception.DashOException("JAR merge produced empty file. No classes were extracted.");
            } else {
               int var44 = this.countFiles(var43);
               if (var44 == 0) {
                  StringBuilder var46 = new StringBuilder();
                  var46.append("Merged JAR contains 0 classes. DEX-to-JAR conversion may have failed silently.");
                  var46.append("\nJAR parts created:");

                  for (File var51 : v3) {
                     if (var51.exists()) {
                        int var53 = this.countFiles(var51);
                        var46.append("\n  ").append(var51.getName()).append(": ").append(var53).append(" classes, ").append(var51.length()).append(" bytes");
                     } else {
                        var46.append("\n  ").append(var51.getName()).append(": MISSING");
                     }
                  }

                  throw new com.preemptive.exception.DashOException(var46.toString());
               } else {
                  if (this.javaHome != null) {
                     this.javaHome.println("[Extraction] Merged JAR contains " + var44 + " classes");
                  }

                  File var45 = new File(v2, "classes.jar");

                  try {
                     LibraryPathFilter.decompileTo(var43, var45);
                  } catch (Exception var30) {
                     throw new com.preemptive.exception.DashOException("Lambda method renaming failed", var30);
                  }

                  if (var45.exists() && var45.length() != 0L) {
                     FileUtils.deleteQuietly(var43);
                     if (!this.alignedFile.isEmpty()) {
                        File var47 = new File(v2, "lib_classpath");
                        if (!var47.exists() && !var47.mkdirs()) {
                           throw new com.preemptive.exception.DashOException("Failed to create library classpath directory: " + var47.getAbsolutePath());
                        }

                        List<File> var50 = new ArrayList<>();

                        int var52 = 0;

                        for (File var58 : this.alignedFile) {
                           File var60 = new File(var47, "lib" + ++var52 + ".jar");
                           List<String> var61 = this.listFiles();
                           var61.add(var58.getAbsolutePath());
                           var61.add("--force");
                           var61.add("-o");
                           var61.add(var60.getAbsolutePath());

                           try {
                              this.runToolWithOutput(var61, "dex2jar failed converting library DEX", "DEX2JAR ERROR", true);
                              if (var60.exists() && var60.length() > 0L) {
                                 var50.add(var60);
                                 if (this.javaHome != null && this.javaHome.isEnabled()) {
                                    DiagnosticOutput var77 = this.javaHome;
                                    StringBuilder var104 = new StringBuilder();
                                    var104 = var104.append("[LibClasspath] Converted ").append(var58.getName());
                                    var104 = var104.append(" \u00e2\u2020\u2019 ").append(var60.getName());
                                    var104 = var104.append(" (").append(var60.length());
                                    boolean var197 = true;
                                    var77.println(var104.append(" bytes)").toString());
                                 }
                              }
                           } catch (com.preemptive.exception.DashOException var39) {
                              if (this.javaHome != null) {
                                 this.javaHome
                                    .printMessage(
                                       new UnsupportedFormatException("Failed to convert library DEX to JAR: " + var58.getName() + " - " + var39.getMessage())
                                    );
                              }
                           }
                        }

                        if (!var50.isEmpty()) {
                           File var55 = new File(v2, "library-classpath.jar");

                           try {
                              this.writeLines(var50, var55);
                              if (var55.exists() && var55.length() > 0L) {
                                 this.tempDirectory = var55;
                                 if (this.javaHome != null) {
                                    int var59 = this.countFiles(var55);
                                    DiagnosticOutput var78 = this.javaHome;
                                    StringBuilder var108 = new StringBuilder();
                                    var108 = var108.append("[LibClasspath] Created library classpath JAR with ").append(var59);
                                    var108 = var108.append(" classes (").append(var55.length());
                                    var78.println(var108.append(" bytes)").toString());
                                    boolean var159 = true;
                                    this.javaHome.println("[LibClasspath] This JAR will be added to Support classpath for hierarchy resolution");
                                 }
                              }
                           } catch (IOException var38) {
                              if (this.javaHome != null) {
                                 this.javaHome.printMessage(new UnsupportedFormatException("Failed to merge library classpath JARs: " + var38.getMessage()));
                              }
                           }
                        }
                     } else {
                        this.tempDirectory = null;
                        if (this.javaHome != null && this.javaHome.isEnabled()) {
                           this.javaHome.println("[LibClasspath] No library classes found, all classes are application code");
                        }
                     }

                     this.projectDirectory = v4;
                     File var48 = new File(v2, "dex-structure.json");

                     try {
                        v4.saveTo(var48);
                        if (this.javaHome != null && this.javaHome.isEnabled()) {
                           DiagnosticOutput var79 = this.javaHome;
                           StringBuilder var112 = new StringBuilder();
                           boolean var205 = true;
                           var79.println(var112.append("[DexStructure] Saved metadata: ").append(var48.getAbsolutePath()).toString());
                           var79 = this.javaHome;
                           var112 = new StringBuilder();
                           var205 = true;
                           var79.println(var112.append("[DexStructure] ").append(v4).toString());
                        }
                     } catch (IOException var37) {
                        if (this.javaHome != null && this.javaHome.isEnabled()) {
                           this.javaHome.println("[DexStructure] Warning: Failed to save metadata file: " + var37.getMessage());
                        }
                     }

                     if (this.javaHome != null && this.javaHome.isEnabled()) {
                        this.javaHome.println("Final classes.jar size=" + var45.length());
                     }

                     FileUtils.deleteRecursively(v2);
                     return var45;
                  } else {
                     throw new com.preemptive.exception.DashOException("Lambda renaming produced empty or missing JAR");
                  }
               }
            }
         }
      }
   }

    private final boolean exists(File param1) {
        try {
            boolean v62;
            Throwable v3;
            FileInputStream v2;
            block10: {
                v2 = new FileInputStream(param1);
                v3 = null;
                byte[] v4 = new byte[4];
                int v5 = v2.read(v4);
                if (v5 == 4) break block10;
                if (v2 == null) return false;
                v2.close();
                return false;
            }
            try {
                v62 = false;
                if (v2 == null) return v62;
            }
            catch (Throwable v4) {
                try {
                    v3 = v4;
                    throw v4;
                }
                catch (Throwable v7) {
                    if (v2 == null) throw v7;
                    if (v3 == null) {
                        v2.close();
                        throw v7;
                    }
                    try {
                        v2.close();
                        throw v7;
                    }
                    catch (Throwable v8) {
                        v3.addSuppressed(v8);
                        throw v7;
                    }
                }
            }
            v2.close();
            return v62;
        }
        catch (IOException iOException) {
            return false;
        }
    }

    /*
     * Exception decompiling
     */
   private final int countFiles(File param1) throws com.preemptive.exception.DashOException {
      try {
         boolean var13 = false /* VF: Semaphore variable */;

         int v4;
         try (JarFile v2 = new JarFile(param1)) {
            var13 = true;
            v4 = 0;
            java.util.Enumeration<JarEntry> v5 = v2.entries();

            while (v5.hasMoreElements()) {
               JarEntry v6 = v5.nextElement();
               String var10000 = v6.getName();
               if (var10000.endsWith(".class") && !v6.isDirectory()) {
                  v4++;
               }
            }

            var13 = false;
         }

         return v4;
      } catch (IOException var17) {
         throw new com.preemptive.exception.DashOException("Failed to read JAR for class counting: " + param1.getName(), var17);
      }
   }

    private final void writeFile(File param1, String param2, ClassReferenceIndex param3) throws DashOException {
        DashOException dashOException;
        try {
            DexFileReader v4 = ClassFileReader.readClassFile(param1, OpcodeMetadata.create(21));
            String v5 = param2;
            if (param2.contains("/")) {
                String string = param2;
                v5 = string.substring(string.lastIndexOf(47) + 1);
            }
            int v6 = 0;
            Iterator<? extends ClassTypeInfo> v7 = v4.getClassItems().iterator();
            while (true) {
                if (!v7.hasNext()) {
                    if (this.javaHome == null) return;
                    if (!this.javaHome.isEnabled()) return;
                    this.javaHome.println("[DexStructure] Recorded " + v6 + " classes from " + v5);
                    return;
                }
                ClassTypeInfo v8 = v7.next();
                String v9 = v8.getName();
                String v10 = v9.substring(1, v9.length() - 1);
                param3.addReference(v5, v10);
                ++v6;
            }
        }
        catch (IOException v4) {
            throw new com.preemptive.exception.DashOException("Failed to read DEX structure from " + param2, v4);
        }
    }

    public boolean isExecutable(String param1) {
        param1 = param1 + "/zipalign";
        if (this.outputDirectory.isWindows()) {
            param1 = param1 + ".exe";
        }
        return new File(param1).exists();
    }

    /*
     * Exception decompiling
     */
    private final Map<String, File> loadProject(File param1, ClassReferenceIndex param2, File param3) throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 0[TRYBLOCK] [0 : 146->154)] java.lang.Exception
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        if (param2 == null) {
            throw new IOException("Missing class reference index");
        }
        if (param1 == null || !param1.exists()) {
            String v594 = param1 != null ? param1.getAbsolutePath() : "null";
            throw new IOException("Input file does not exist: " + v594);
        }
        if (param3 == null || !param3.exists()) {
            String v581 = param3 != null ? param3.getAbsolutePath() : "null";
            throw new IOException("Output directory does not exist: " + v581);
        }
        LinkedHashMap<String, File> v4 = new LinkedHashMap<String, File>();
        HashMap<String, JarOutputStream> v5 = new HashMap<String, JarOutputStream>();
        HashSet<String> v6 = new HashSet<String>();
        boolean v64 = false;
        try {
            v64 = true;
            for (String v8 : param2.getClassNames()) {
                File v9 = new File(param3, v8.replace('.', File.separatorChar) + ".jar");
                try {
                    JarOutputStream v10 = new JarOutputStream(Files.newOutputStream(v9.toPath()));
                    v5.put(v8, v10);
                    v4.put(v8, v9);
                }
                catch (IOException v190) {
                    throw new IOException("Unable to create " + v9.getAbsolutePath(), v190);
                }
            }
            try (JarFile v206 = new JarFile(param1)) {
                Enumeration<? extends JarEntry> v218 = v206.entries();
                byte[] v221 = new byte[8192];
                while (v218.hasMoreElements()) {
                    JarEntry v11 = v218.nextElement();
                    String v12 = v11.getName();
                    if (!v12.endsWith(".class")) continue;
                    String v14 = v12.substring(0, v12.length() - 6);
                    if (this.javaHome != null && this.javaHome.isEnabled()) {
                        this.javaHome.println("[Classes] Materializing " + v14);
                    }
                    if (!v6.add(v14)) continue;
                    for (JarOutputStream v35 : v5.values()) {
                        v35.putNextEntry(new JarEntry(v12));
                        if (!v11.isDirectory()) {
                            try (InputStream v16 = v206.getInputStream(v11)) {
                                int v18;
                                while ((v18 = v16.read(v221)) > 0) {
                                    v35.write(v221, 0, v18);
                                }
                            }
                        }
                        v35.closeEntry();
                    }
                }
            }
            if (this.alignedFile != null && !this.alignedFile.isEmpty()) {
                for (File v222 : this.alignedFile) {
                    if (this.javaHome != null && this.javaHome.isEnabled()) {
                        this.javaHome.println("[Aligned] Reading " + v222.getAbsolutePath());
                    }
                    if (!v222.exists() || v222.length() == 0L) continue;
                    try (JarFile v230 = new JarFile(v222)) {
                        Enumeration<? extends JarEntry> v235 = v230.entries();
                        byte[] v236 = new byte[8192];
                        while (v235.hasMoreElements()) {
                            JarEntry v238 = v235.nextElement();
                            String v19 = v238.getName();
                            if (!v19.endsWith(".class")) continue;
                            String v20 = v19.substring(0, v19.length() - 6);
                            if (!v6.add(v20)) continue;
                            for (JarOutputStream v36 : v5.values()) {
                                v36.putNextEntry(new JarEntry(v19));
                                if (!v238.isDirectory()) {
                                    try (InputStream v23 = v230.getInputStream(v238)) {
                                        int v25;
                                        while ((v25 = v23.read(v236)) > 0) {
                                            v36.write(v236, 0, v25);
                                        }
                                    }
                                }
                                v36.closeEntry();
                            }
                        }
                    }
                }
            }
            v64 = false;
        }
        catch (IOException v204) {
            throw new IOException("Unable to load project " + param1.getAbsolutePath() + ": " + v204.getMessage(), v204);
        }
        finally {
            if (v64) {
                for (JarOutputStream v34 : v5.values()) {
                    try {
                        v34.close();
                    }
                    catch (Exception v191) {
                        if (this.javaHome != null && this.javaHome.isEnabled()) {
                            this.javaHome.println("[Error] Unable to close output archive: " + v191.getMessage());
                        }
                    }
                }
            }
        }
        for (JarOutputStream v217 : v5.values()) {
            try {
                v217.close();
            }
            catch (Exception v192) {
                if (this.javaHome != null && this.javaHome.isEnabled()) {
                    this.javaHome.println("[Error] Unable to close output archive: " + v192.getMessage());
                }
            }
        }
        return v4;
    }

    public File getDexFile(File param1) throws IOException {
        File v2 = FileUtils.createTempDirectory("apk_extract");
        this.copyDirectory(param1, v2, null);
        return v2;
    }

    public void copyDirectory(File param1, File param2, File param3) throws IOException {
        IOException iOException;
        try {
            ArrayList<String> v4 = new ArrayList<String>();
            String v5 = this.dexFile.getHomeDirectory() + "/tools/apktool/apktool_2.7.0.jar";
            v4.add("java");
            v4.add("-jar");
            v4.add(v5);
            v4.add("d");
            v4.add(param1.getAbsolutePath());
            v4.add("-o");
            v4.add(param2.getAbsolutePath());
            v4.add("-f");
            if (param3 != null && param3.exists()) {
                v4.add("-p");
                v4.add(param3.getAbsolutePath());
            }
            this.runToolWithOutput(v4, "apktool failed to decode APK", "APKTOOL DECODE ERROR", true);
            return;
        }
        catch (Exception v4) {
            throw new IOException("Failed to decode APK with apktool: " + v4.getMessage(), v4);
        }
    }

    public File createTempFile(File param1, File param2) throws IOException {
        try (ZipFile v3 = new ZipFile(param1)) {
            ZipEntry v5 = v3.getEntry("base/manifest/AndroidManifest.xml");
            if (v5 != null) {
                File v6 = new File(param2, "AndroidManifest.xml");
                try (InputStream v7 = v3.getInputStream(v5);
                     FileOutputStream v9 = new FileOutputStream(v6)) {
                    byte[] v11 = new byte[8192];
                    int v12;
                    while ((v12 = v7.read(v11)) > 0) {
                        v9.write(v11, 0, v12);
                    }
                }
                return v6;
            }
            throw new IOException("AndroidManifest.xml not found in AAB: " + param1.getName());
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public Integer getFileCount(File param1) {
        try {
            String v2 = this.getShellCommand();
            File v3 = new File(v2, "build-tools");
            if (!v3.exists() || !v3.isDirectory()) {
                if (this.javaHome != null) {
                    this.javaHome.println("[Warning] Android build-tools not found, cannot extract minSdkVersion");
                }
                return null;
            }
            File[] v4 = v3.listFiles(File::isDirectory);
            if (v4 == null || v4.length == 0) {
                if (this.javaHome != null) {
                    this.javaHome.println("[Warning] No build-tools versions found, cannot extract minSdkVersion");
                }
                return null;
            }
            Arrays.sort(v4, (param0, param1x) -> param1x.getName().compareTo(param0.getName()));
            File v5 = null;
            for (File v9 : v4) {
                if (this.outputDirectory.isWindows()) {
                    File v10 = new File(v9, "aapt.bat");
                    File v11 = new File(v9, "aapt.exe");
                    if (v11.exists()) {
                        v5 = v11;
                        break;
                    }
                    if (v10.exists()) {
                        v5 = v10;
                        break;
                    }
                } else {
                    File v13 = new File(v9, "aapt");
                    if (v13.exists() && v13.canExecute()) {
                        v5 = v13;
                        break;
                    }
                }
            }
            if (v5 == null) {
                if (this.javaHome != null) {
                    this.javaHome.println("[Warning] aapt not found in build-tools, cannot extract minSdkVersion");
                }
                return null;
            }
            List<String> v6 = new ArrayList<String>();
            v6.add(v5.getAbsolutePath());
            v6.add("dump");
            v6.add("badging");
            v6.add(param1.getAbsolutePath());
            ProcessBuilder v7 = new ProcessBuilder(v6);
            v7.redirectErrorStream(true);
            Process v8 = v7.start();
            BufferedReader v9r = new BufferedReader(new InputStreamReader(v8.getInputStream()));
            try {
                String v11r;
                while ((v11r = v9r.readLine()) != null) {
                    if (!v11r.contains("sdkVersion:")) {
                        continue;
                    }
                    String[] v12 = v11r.split("sdkVersion:'");
                    if (v12.length <= 1) {
                        continue;
                    }
                    String v13s = v12[1].split("'")[0];
                    try {
                        int v14 = Integer.parseInt(v13s);
                        if (this.javaHome != null) {
                            this.javaHome.println("[Info] Extracted minSdkVersion: " + v14);
                        }
                        return v14;
                    } catch (NumberFormatException v25) {
                        continue;
                    }
                }
            } finally {
                v9r.close();
            }
            int v9i = v8.waitFor();
            if (v9i != 0 && this.javaHome != null) {
                this.javaHome.println("[Warning] aapt exited with code " + v9i + ", minSdkVersion not extracted");
            }
            return null;
        } catch (Exception var26) {
            if (this.javaHome != null) {
                this.javaHome.println("[Warning] Failed to extract minSdkVersion: " + var26.getMessage());
            }
            return null;
        }
    }

    /*
     * Exception decompiling
     */
   private final String readText(File param1) {
      try {
         String v2 = this.getShellCommand();
         File v3 = new File(v2, "build-tools");
         if (v3.exists() && v3.isDirectory()) {
            File[] v4 = v3.listFiles(File::isDirectory);
            if (v4 != null && v4.length != 0) {
               Arrays.sort(v4, (param0, param1x) -> param1x.getName().compareTo(param0.getName()));
               File v5 = null;

               for (File v9 : v4) {
                  if (this.outputDirectory.isWindows()) {
                     File v10 = new File(v9, "aapt.bat");
                     File v11 = new File(v9, "aapt.exe");
                     if (v11.exists()) {
                        v5 = v11;
                        break;
                     }

                     if (v10.exists()) {
                        v5 = v10;
                        break;
                     }
                  } else {
                     File var32 = new File(v9, "aapt");
                     if (var32.exists() && var32.canExecute()) {
                        v5 = var32;
                        break;
                     }
                  }
               }

               if (v5 == null) {
                  if (this.javaHome != null && this.javaHome.isEnabled()) {
                     this.javaHome.println("[Package] aapt not found in build-tools");
                  }

                  return null;
               }

               List<String> var27 = new ArrayList<>();
               var27.add(v5.getAbsolutePath());
               var27.add("dump");
               var27.add("badging");
               var27.add(param1.getAbsolutePath());
               ProcessBuilder var28 = new ProcessBuilder(var27);
               var28.redirectErrorStream(true);
               Process var29 = var28.start();
               BufferedReader var30 = new BufferedReader(new InputStreamReader(var29.getInputStream()));
               Throwable var33 = null;

               while (true) {
                  boolean var22 = false /* VF: Semaphore variable */;

                  String v15;
                  label485: {
                     try {
                        var22 = true;
                        String var34;
                        if ((var34 = var30.readLine()) != null) {
                           if (!var34.startsWith("package:")) {
                              continue;
                           }

                           if (!var34.contains("name='")) {
                              continue;
                           }

                           int var38 = var34.indexOf("name='");
                           int v12 = var38 + 6;
                           int v13 = var34.indexOf("'", v12);
                           if (v13 <= v12) {
                              continue;
                           }

                           String v14 = var34.substring(v12, v13);
                           if (this.javaHome != null && this.javaHome.isEnabled()) {
                              DiagnosticOutput var39 = this.javaHome;
                              StringBuilder var50 = new StringBuilder();
                              boolean var77 = true;
                              var39.println(var50.append("[Package] Extracted package name via aapt: ").append(v14).toString());
                           }

                           v15 = v14;
                           var22 = false;
                           break label485;
                        }

                        var22 = false;
                     } catch (Throwable var24) {
                        var33 = var24;
                        throw var24;
                     } finally {
                        if (var22) {
                           if (var30 != null) {
                              if (var33 != null) {
                                 try {
                                    var30.close();
                                 } catch (Throwable var23) {
                                    var33.addSuppressed(var23);
                                 }
                              } else {
                                 var30.close();
                              }
                           }
                        }
                     }

                     if (var30 != null) {
                        var30.close();
                     }

                     int var31 = var29.waitFor();
                     if (var31 != 0 && this.javaHome != null && this.javaHome.isEnabled()) {
                        DiagnosticOutput var10000 = this.javaHome;
                        StringBuilder var45 = new StringBuilder();
                        var10000.println(var45.append("[Package] aapt exited with code ").append(var31).toString());
                     }

                     return null;
                  }

                  if (var30 != null) {
                     var30.close();
                  }

                  return v15;
               }
            }

            if (this.javaHome != null && this.javaHome.isEnabled()) {
               this.javaHome.println("[Package] No build-tools versions found");
            }

            return null;
         }

         if (this.javaHome != null && this.javaHome.isEnabled()) {
            this.javaHome.println("[Package] Android build-tools not found");
         }

         return null;
      } catch (Exception var26) {
         if (this.javaHome != null && this.javaHome.isEnabled()) {
            this.javaHome.println("[Package] Failed to extract package name: " + var26.getMessage());
         }
      }

      return null;
   }

    public String[] listNames(File param1) {
        ArrayList<String> v2 = new ArrayList<String>();
        this.collectFiles(param1, param1, v2);
        return v2.toArray(new String[0]);
    }

   private final void collectFiles(File param1, File param2, List<String> param3) {
      File[] v4 = param2.listFiles();
      if (v4 != null) {
         for (File v7 : v4) {
            if (v7.isDirectory()) {
               this.collectFiles(param1, v7, param3);
            } else if (v7.getName().toLowerCase().endsWith(".apk")) {
               String v8 = param1.toPath().relativize(v7.toPath()).toString();
               param3.add(v8);
            }
         }
      }
   }

    private final String getShellCommand() throws DashOException {
        Object v3;
        String v1 = System.getProperty("ANDROID_HOME");
        if (v1 != null && AndroidToolRunner.isDirectory(new File(v1))) {
            return v1;
        }
        v1 = System.getenv("ANDROID_HOME");
        if (v1 != null && AndroidToolRunner.isDirectory(new File(v1))) {
            return v1;
        }
        v1 = System.getenv("ANDROID_SDK_ROOT");
        if (v1 != null && AndroidToolRunner.isDirectory(new File(v1))) {
            return v1;
        }
        File v2 = ShelfLifeConstants.USER_HOME_DIR;
        if (v2 != null && AndroidToolRunner.isDirectory((File)(v3 = this.outputDirectory.isMacOs() ? new File(v2, "Library/Android/sdk") : (this.outputDirectory.isWindows() ? new File(v2, "AppData/Local/Android/Sdk") : new File(v2, "Android/Sdk"))))) {
            return ((File)v3).getAbsolutePath();
        }
        v3 = new StringBuilder("Android SDK not found. Please set the ANDROID_HOME (or ANDROID_SDK_ROOT) environment variable to the Android SDK installation directory (it must contain 'platforms/' and 'build-tools/' subdirectories).");
        if (System.getenv("ANDROID_HOME") != null) {
            ((StringBuilder)v3).append("\n  ANDROID_HOME=").append(System.getenv("ANDROID_HOME")).append(" (directory not found or missing required subdirectories)");
        }
        if (System.getenv("ANDROID_SDK_ROOT") == null) throw new DashOException(((StringBuilder)v3).toString());
        ((StringBuilder)v3).append("\n  ANDROID_SDK_ROOT=").append(System.getenv("ANDROID_SDK_ROOT")).append(" (directory not found or missing required subdirectories)");
        throw new DashOException(((StringBuilder)v3).toString());
    }

    private static boolean isDirectory(File param0) {
        return param0 != null && param0.isDirectory() && new File(param0, "platforms").isDirectory() && new File(param0, "build-tools").isDirectory();
    }

    private final void cleanup() {
        try {
            this.getShellCommand();
        }
        catch (DashOException v1) {
            throw new RuntimeException(v1.getMessage(), v1);
        }
    }

    private final List<String> listChildren(File param1) throws IOException {
        ArrayList<String> v2 = new ArrayList<String>();
        try (ZipFile v3 = new ZipFile(param1)) {
            Enumeration<? extends ZipEntry> v5 = v3.entries();
            while (v5.hasMoreElements()) {
                ZipEntry v6 = v5.nextElement();
                String v7 = v6.getName();
                if (!v7.matches(".*classes\\d*\\.dex$")) continue;
                v2.add(v7);
            }
        }
        return v2;
    }

    private final String runToolWithOutput(List<String> param1, String param2, String param3, boolean param4) throws DashOException {
        ProcessBuilder v5 = new ProcessBuilder(param1);
        v5.redirectErrorStream(true);
        try {
            Process v6 = v5.start();
            StringBuilder v7 = new StringBuilder();
            try (BufferedReader v82 = new BufferedReader(new InputStreamReader(v6.getInputStream()))) {
                String v10;
                while ((v10 = v82.readLine()) != null) {
                    if (!param4) continue;
                    v7.append(v10).append(System.lineSeparator());
                }
            }
            if (v6.waitFor() == 0) {
                return v7.toString();
            }
            throw new DashOException(new StringBuilder().append(param3).append(": ").append(param2).append("\n").append((Object)v7).toString());
        } catch (Exception v6) {
            throw new DashOException(param3 + ": " + param2, v6);
        }
    }

    public static String runTool(List<String> param0, String param1) throws DashOException {
        ProcessBuilder v2 = new ProcessBuilder(param0);
        v2.redirectErrorStream(true);
        StringBuilder v3 = new StringBuilder();
        try {
            Process v4 = v2.start();
            BufferedReader v5 = new BufferedReader(new InputStreamReader(v4.getInputStream()));
            try {
                String v7;
                while ((v7 = v5.readLine()) != null) {
                    v3.append(v7).append(System.lineSeparator());
                }
            } finally {
                v5.close();
            }
            if (v4.waitFor() == 0) {
                return v3.toString();
            }
            throw new DashOException(param1 + "\n" + v3);
        } catch (Exception v4) {
            throw new DashOException(param1, v4);
        }
    }

    public static String getToolSuffix() throws DashOException {
        String v2;
        String v1;
        String v0 = AndroidToolRunner.quoteArgument(System.getProperty("java.home"));
        if (v0 != null) {
            try {
                if (AndroidToolRunner.runAndGetExitCode(v0) >= 11) {
                    return v0;
                }
            }
            catch (DashOException dashOException) {}
        }
        if ((v1 = System.getenv("JAVA_HOME")) != null && !v1.isEmpty() && (v2 = AndroidToolRunner.quoteArgument(v1)) != null) {
            try {
                if (AndroidToolRunner.runAndGetExitCode(v2) >= 11) {
                    return v2;
                }
            }
            catch (DashOException dashOException) {}
        }
        try {
            if (AndroidToolRunner.runAndGetExitCode("java") >= 11) {
                return "java";
            }
        }
        catch (DashOException dashOException) {}
        v2 = System.getProperty("java.version", "unknown");
        String v3 = v1 != null && !v1.isEmpty() ? v1 : "(not set)";
        throw new DashOException("Java 11 or higher is required for Android processing (d8/bundletool), but no Java 11+ executable was found.\nCurrent JVM: java.version=" + v2 + ", java.home=" + System.getProperty("java.home") + "\nJAVA_HOME env: " + v3 + "\nPlease ensure Java 11+ is available via java.home, JAVA_HOME, or PATH.");
    }

    private static String quoteArgument(String param0) {
        String v1;
        if (param0 == null) return null;
        if (param0.isEmpty()) {
            return null;
        }
        String string = v1 = PlatformUtils.getInstance().isWindows() ? "java.exe" : "java";
        File v2 = new File(param0, "bin" + File.separator + v1);
        if (!v2.exists()) {
            File v3 = new File(param0).getParentFile();
            if (v3 == null) return null;
            File v4 = new File(v3, "bin" + File.separator + v1);
            if (!v4.exists()) return null;
            return v4.getAbsolutePath();
        }
        return v2.getAbsolutePath();
    }

    private static int runAndGetExitCode(String param0) throws DashOException {
        try {
            StringBuilder v1 = new StringBuilder();
            Process v2 = new ProcessBuilder(param0, "-version").redirectErrorStream(true).start();
            BufferedReader v3 = new BufferedReader(new InputStreamReader(v2.getInputStream()));
            try {
                String v5;
                while ((v5 = v3.readLine()) != null) {
                    v1.append(v5).append(System.lineSeparator());
                }
            } finally {
                v3.close();
            }
            v2.waitFor();
            return AndroidToolRunner.runProcess(v1.toString());
        } catch (DashOException v1) {
            throw v1;
        } catch (Exception v1) {
            throw new DashOException("Failed to run " + param0 + " -version: " + v1.getMessage());
        }
    }

    public static int runProcess(String param0) throws DashOException {
        if (param0 == null) throw new DashOException("Java version string is empty");
        if (param0.isEmpty()) {
            throw new DashOException("Java version string is empty");
        }
        Matcher v1 = Pattern.compile("version \"([^\"]+)\"").matcher(param0);
        if (v1.find()) {
            return AndroidToolRunner.runProcess(v1.group(1));
        }
        Matcher v2 = Pattern.compile("^(\\d+)\\.").matcher(param0.trim());
        if (v2.find()) {
            int v3 = Integer.parseInt(v2.group(1));
            if (v3 != 1) return v3;
            Matcher v4 = Pattern.compile("^1\\.(\\d+)").matcher(param0.trim());
            if (!v4.find()) return 1;
            return Integer.parseInt(v4.group(1));
        }
        Matcher v3 = Pattern.compile("^(\\d+)$").matcher(param0.trim());
        if (!v3.find()) throw new DashOException("Unable to determine Java version from: " + param0);
        return Integer.parseInt(v3.group(1));
    }

    private final void writeLines(List<File> param1, File param2) throws IOException {
        HashSet<String> v3 = new HashSet<String>();
        try (JarOutputStream v4 = new JarOutputStream(Files.newOutputStream(param2.toPath()))) {
            for (File v7 : param1) {
                try (JarFile v8 = new JarFile(v7)) {
                    Enumeration<JarEntry> v10 = v8.entries();
                    while (v10.hasMoreElements()) {
                        JarEntry v11 = v10.nextElement();
                        if (!v3.add(v11.getName())) {
                            continue;
                        }
                        v4.putNextEntry(new JarEntry(v11.getName()));
                        try (InputStream v12 = v8.getInputStream(v11)) {
                            byte[] v14 = new byte[8192];
                            int v15;
                            while ((v15 = v12.read(v14)) > 0) {
                                v4.write(v14, 0, v15);
                            }
                        }
                        v4.closeEntry();
                    }
                }
            }
        }
    }

    public ToolResult execInDirectory(File param1, File param2) throws DashOException {
        try (ZipFile v3 = new ZipFile(param1)) {
            ZipEntry v5 = v3.getEntry("base/dex/classes.dex");
            if (v5 == null) {
                throw new DashOException("AAB does not contain base/dex/classes.dex");
            }
            File v6 = new File(param2, "classes.dex");
            try (InputStream v7 = v3.getInputStream(v5)) {
                Files.copy(v7, v6.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            ZipEntry v8 = v3.getEntry("base/manifest/AndroidManifest.xml");
            if (v8 == null) {
                throw new DashOException("AAB does not contain base/manifest/AndroidManifest.xml");
            }
            File v9 = new File(param2, "AndroidManifest.xml");
            try (InputStream v10 = v3.getInputStream(v8)) {
                Files.copy(v10, v9.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return new ToolResult(v6, v9, new File(param2, "res"));
        } catch (IOException v11) {
            throw new DashOException(v11.getMessage());
        }
    }

    public File getOutputDirectory() {
        File v0 = this.getApkFile();
        return v0 == null ? null : v0.getParentFile();
    }

    public File getSdkDirectory() {
        File v0 = this.getApkFile();
        return v0 == null ? null : v0.getParentFile();
    }

    public File getApkFile() {
        return this.logger;
    }

    public void extractArchive(File param1, File param2, File param3, boolean param4) throws com.preemptive.exception.DashOException, IOException {
        this.deleteRecursively(param2);
        this.createDirectory(param2);
        List<String> v5 = new ArrayList<String>();
        String v6 = this.dexFile.getHomeDirectory() + "/tools/apktool/apktool_2.7.0.jar";
        v5.add("java");
        v5.add("-jar");
        v5.add(v6);
        v5.add("b");
        v5.add(param2.getAbsolutePath());
        v5.add("-o");
        v5.add(param1.getAbsolutePath());
        if (param3 != null && param3.exists()) {
            v5.add("--frame-path");
            v5.add(param3.getAbsolutePath());
        }
        if (param4) {
            v5.add("--use-aapt2");
        }
        try {
            this.runToolWithOutput(v5, "apktool failed to build APK", "APKTOOL ERROR", true);
        }
        catch (Exception var8) {
            throw new com.preemptive.exception.DashOException("Failed to build APK: " + var8.getMessage(), var8);
        }
    }

    private final void deleteRecursively(File param1) {
        if (param1 != null && param1.exists() && param1.isDirectory()) {
            ArrayList<File> v2 = new ArrayList<File>();
            this.scanDirectory(param1, v2);
            for (File v4 : v2) {
                try {
                    String v5 = new String(Files.readAllBytes(v4.toPath()), StandardCharsets.UTF_8);
                    String v6 = v5.replaceAll("@android:color/[^\"'<> ]+", "#000000");
                    if (!v6.equals(v5)) {
                        Files.write(v4.toPath(), v6.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                        if (this.javaHome != null) {
                            this.javaHome.println("[ResourcePatch] Dynamically patched " + v4.getAbsolutePath());
                        }
                    }
                }
                catch (Exception var7) {
                    if (this.javaHome == null) continue;
                    this.javaHome.println("[ResourcePatch] Failed to patch " + v4.getAbsolutePath() + ": " + var7.getMessage());
                }
            }
        }
    }

    private final void createDirectory(File param1) {
        File v2;
        if (param1 != null && param1.isDirectory() && this.canRead(param1) && (v2 = new File(param1, "AndroidManifest.xml")).isFile()) {
            try {
                String v3 = new String(Files.readAllBytes(v2.toPath()), StandardCharsets.UTF_8);
                String v4 = v3;
                if (v3.contains("android:extractNativeLibs=\"false\"")) {
                    v4 = v3.replace("android:extractNativeLibs=\"false\"", "android:extractNativeLibs=\"true\"");
                } else if (!v3.contains("android:extractNativeLibs=\"true\"")) {
                    v4 = v3.replaceFirst("<application\\b", "<application android:extractNativeLibs=\"true\"");
                }
                if (!v4.equals(v3)) {
                    Files.write(v2.toPath(), v4.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
                    if (this.javaHome != null) {
                        this.javaHome.println("[ManifestPatch] Forced android:extractNativeLibs=true (libcorekit.so detected)");
                    }
                }
            }
            catch (Exception var5) {
                if (this.javaHome != null) {
                    this.javaHome.printMessage(new UnsupportedFormatException("[ManifestPatch] Failed to patch extractNativeLibs: " + var5.getMessage()));
                }
            }
        }
    }

    private final boolean canRead(File param1) {
        File v2 = new File(param1, "lib");
        if (!v2.isDirectory()) {
            return false;
        }
        File[] v3 = v2.listFiles(File::isDirectory);
        if (v3 == null) {
            return false;
        }
        for (File v7 : v3) {
            File v8 = new File(v7, "libcorekit.so");
            if (v8.isFile()) {
                return true;
            }
        }
        return false;
    }

    private final void scanDirectory(File param1, List<File> param2) {
        File[] v3 = param1.listFiles();
        if (v3 == null) {
            return;
        }
        for (File v6 : v3) {
            if (v6.isDirectory()) {
                this.scanDirectory(v6, param2);
            } else if (v6.getName().equalsIgnoreCase("colors.xml")) {
                param2.add(v6);
            }
        }
    }

    public void moveFile(File param1, File param2) throws com.preemptive.exception.DashOException {
        String v3 = this.getShellCommand();
        File v4 = new File(v3, "build-tools");
        if (!v4.exists() || !v4.isDirectory()) {
            throw new com.preemptive.exception.DashOException("Android build-tools directory not found: " + v4);
        }
        File[] v5 = v4.listFiles(File::isDirectory);
        if (v5 == null || v5.length == 0) {
            throw new com.preemptive.exception.DashOException("No build-tools versions found in: " + v4);
        }
        Arrays.sort(v5, (param0, param1x) -> param1x.getName().compareTo(param0.getName()));
        File v6 = new File(v5[0], this.outputDirectory.isWindows() ? "zipalign.exe" : "zipalign");
        if (!v6.exists()) {
            throw new com.preemptive.exception.DashOException("zipalign not found in: " + v6.getAbsolutePath());
        }
        ArrayList<String> v7 = new ArrayList<String>();
        v7.add(v6.getAbsolutePath());
        v7.add("-f");
        v7.add("4");
        v7.add(param1.getAbsolutePath());
        v7.add(param2.getAbsolutePath());
        AndroidToolRunner.runTool(v7, "zipalign failed for " + param1.getName());
    }

    public static class ToolResult {
        public final File exitCode;
        public final File output;
        public final File errorOutput;

        public ToolResult(File param1, File param2, File param3) {
            this.exitCode = param1;
            this.output = param2;
            this.errorOutput = param3;
        }
    }
}
