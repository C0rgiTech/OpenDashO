package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.support.io.ArchiveRepository;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassAndMethodKey;
import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassNameMapper;
import com.preemptive.dasho.bytecode.model.ClassReference;
import com.preemptive.dasho.support.concurrent.Condition;
import com.preemptive.dasho.bytecode.constantpool.ConstantEntry;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.constantpool.FieldRefConstant;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.text.FlaggedText;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.MappingLogWriter;
import com.preemptive.dasho.bytecode.model.MemberReferenceIndex;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.PropertyFileReader;
import com.preemptive.dasho.support.collections.RandomSeedResolver;
import com.preemptive.dasho.support.logging.ReportDocumentWriter;
import com.preemptive.dasho.project.xml.SpringBeanRenameRegistry;
import com.preemptive.dasho.support.logging.RenamingReportWriter;
import com.preemptive.dasho.bytecode.constantpool.StringConstant;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.bytecode.model.TypeSignatureFormatter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.dasho.bytecode.constantpool.Utf8IndexTableEntry;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import com.preemptive.exception.InvalidAlphabetException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class RenameEngine {
    private static final Set<String> JAVA_KEYWORDS = NameFilterSet.getIncludes();
    private static final Set<String> RESERVED_CLASS_NAMES = NameFilterSet.getExcludes();
    private final LogPrintStream messageLog;
    private final LicenseBannerPrinter classPathResolver;
    private final ProjectConfig renameOptions;
    private RenamingReportWriter renameState;
    private final FlaggedText nameAllocator;
    private final ClassNameMapper renameMapWriter;
    private final ArchiveRepository renamedClasses;
    private final ArchiveRepository renamedMembers;
    private NameDecoderFactory renameSession;
    private DashOClassPool classRegistry;
    private List<ClassInfo> pendingClasses;
    private Set<ClassName> excludedMembers;
    private final Set<AbstractMemberInfo> modifiedEntities;
    private final ClassGraphCollector collisionReporter;
    private final MemberReferenceIndex renameHistory = new MemberReferenceIndex();
    public static int MIN_RENAMED_NAME_LENGTH = 2;

    public RenameEngine(LogPrintStream param1, LicenseBannerPrinter param2, ProjectConfig param3, ArchiveRepository param4, ArchiveRepository param5) {
        this.messageLog = param1;
        this.renameOptions = param3;
        this.classPathResolver = param2;
        this.renamedClasses = param4;
        this.renamedMembers = param5;
        this.modifiedEntities = new HashSet<AbstractMemberInfo>();
        this.renameMapWriter = NameEscaperFactory.createEscaper(param3);
        this.nameAllocator = RandomSeedResolver.resolve(param3);
        this.collisionReporter = new ClassGraphCollector(this.nameAllocator.isFlag(), this.renameMapWriter.isIdentity());
    }

    public final void sortClassesInRenameOrder(DashOClassPool param1, List<ClassInfo> param2) throws DashOException {
        TaskProgressReporter.reportWarning(Messages.RENAMING);
        try {
            this.classRegistry = param1;
            this.pendingClasses = param2;
            this.renameSession = new NameDecoderFactory(this.renameOptions, this.classPathResolver.isEvaluation());
            this.applyRenameExclusions();
            this.reportDecompilationFailure();
            this.parseRenamingAlphabetTemplate();
            this.applyIncrementalRenaming();
            this.clearRenameQueues();
            if (this.renameOptions.isSigningEnabled()) {
                this.validateRenamingAlphabet("Classes", this.renameOptions.getTargetSdkVersion(), this.renameOptions.getMinSdkVersion());
                this.sortAndApplyRenames();
            }
            this.validateRenamingAlphabet("Members", this.renameOptions.getBuildVariant(), this.renameOptions.getTargetSdkLevel());
            this.reportUnrenameableMethods();
            this.applyMemberRenames();
            this.markRenamedMembers();
            this.applyClassRenames();
            this.resetVisitFlags();
            this.renameState.countMembers(this.classRegistry.getReferencedNames());
            this.resetRenameState();
            this.writeRenameMapFile();
            this.writeTextMapOutputFile();
            this.writeProGuardMapOutputFile();
            this.classRegistry = null;
            this.pendingClasses = null;
        }
        catch (Throwable v3) {
            this.classRegistry = null;
            this.pendingClasses = null;
            TaskProgressReporter.reportInfo(Messages.RENAMING);
            throw v3;
        }
    }

    public final void resetRenameState() {
        if (this.renameState == null) {
            return;
        }
        try {
            this.renameState.close();
            return;
        }
        finally {
            this.renameState = null;
        }
    }

    public final void validateRenamingAlphabet(String param1, String param2, int param3) {
        try {
            DashOError dashOError;
            IdentifierTrie v4;
            try {
                v4 = IdentifierTrie.childFor(param2);
            }
            catch (InvalidAlphabetException v5) {
                throw new DashOError(param1 + " renaming alphabet: " + v5.getLocalizedMessage());
            }
            int v5 = v4.getDepth() - 1;
            if (param3 <= v5) return;
            dashOError = new DashOError(param1 + " renaming alphabet : Minimum length of " + param3 + " exceeds alphabet's maximum length " + v5);
            throw dashOError;
        }
        catch (InvalidAlphabetException v4) {
            throw new RuntimeException(v4);
        }
    }

    private final void parseRenamingAlphabetTemplate() throws DashOException {
        int v3;
        HashSet<String> v1 = new HashSet<String>();
        String v2 = this.renameOptions.getApplicationPackage();
        if (v2.length() > 0 && (v3 = v2.lastIndexOf(46)) != -1) {
            v2 = v2.substring(0, v3).replace('.', '/');
            v1.add(v2);
        }
        this.renamedMembers.containsEntryIgnoreCase((param1, param2) -> {
            String pkgPath = param1.getPackagePath();
            if (!pkgPath.equals("+")) {
                v1.add(pkgPath);
            }
        }, "**", "", Collections.emptySet(), false);
        this.excludedMembers = new HashSet<ClassName>();
        this.renamedClasses.containsEntryIgnoreCase((param2, param3) -> {
            String v4 = param2.getPackagePath();
            if (!v4.equals("+")) {
                if (v1.contains(v4)) {
                    this.excludedMembers.add(param2);
                }
            } else {
                this.excludedMembers.add(param2);
            }
        }, "**", "", Collections.emptySet(), false);
    }

    private final void applyIncrementalRenaming() throws DashOException {
        final File v1 = this.renameOptions.getMapFile();
        if (v1 == null) {
            return;
        }
        if (!v1.canRead()) {
            throw new DashOError("Cannot open " + v1.getPath() + " for incremental renaming");
        }
        try {
            new PropertyFileReader().readFile(v1, new ReportDocumentWriter(){
                private ClassInfo currentClass;
                private Set<ClassInfo> usedNames;
                private final List<String> logLines = new ArrayList<String>();

                @Override
                public void startDocument() {
                    if (RenameEngine.this.messageLog.isVerboseEnabled()) {
                        RenameEngine.this.messageLog.println("Integrating renaming parameters from " + v1.getPath());
                    }
                }

                @Override
                public void closeDocument() {
                    RenameEngine.this.renameState.computeStatistics(RenameEngine.this.classRegistry.getReferencedNames(), RenameEngine.this.modifiedEntities, this.logLines, RenameEngine.this.renameOptions);
                    RenameEngine.this.modifiedEntities.clear();
                }

                @Override
                public void writeClassMapping(String param1, String param2) {
                    this.currentClass = RenameEngine.this.classRegistry.getClassByName(param1);
                    if (this.currentClass == null) {
                        this.logLines.add("Removed:       Class " + param1);
                    } else if (param2 != null) {
                        RenameEngine.this.modifiedEntities.add(this.currentClass);
                        if (this.currentClass.isRenamed()) {
                            try {
                                this.currentClass.setInternalName(param2);
                            }
                            catch (DashOException v3) {
                                throw new UndeclaredThrowableException(v3);
                            }
                        } else if (!this.currentClass.getBinaryName().equals(param2)) {
                            throw new DashOError(this.buildNameMismatchMessage("Class " + this.currentClass.getSimpleName(), param2));
                        }
                    }
                    this.usedNames = null;
                }

                @Override
                public void endElement() {
                    this.usedNames = null;
                }

                @Override
                public void writeElementWithValue(String param1, String param2, String param3) {
                    if (this.currentClass == null) return;
                    if (param3 == null) {
                        return;
                    }
                    boolean v4 = false;
                    for (BytecodeMethodModel v6 : this.currentClass.getFields()) {
                        v4 = param1.equals(v6.computeOriginalName()) && param2.equals(v6.getDescriptorText());
                        if (!v4) continue;
                        RenameEngine.this.modifiedEntities.add(v6);
                        if (v6.isRenamed()) {
                            if (this.usedNames == null) {
                                this.usedNames = RenameEngine.this.computeVisibleNames(v6.ownerClass, new HashSet<ClassInfo>(256));
                            }
                        } else {
                            if (v6.computeOriginalName().equals(param3)) break;
                            throw new DashOError(this.buildNameMismatchMessage(v6.getName(), param3));
                        }
                        if (RenameEngine.this.hasNameConflict(this.usedNames, v6, param3)) {
                            try {
                                SpringBeanRenameRegistry.applyClassRename(v6, param1, param3, RenameEngine.this.messageLog);
                                v6.setInternalName(param3);
                                if (!v6.isPrivate()) break;
                                RenameEngine.this.renameHistory.add(this.currentClass, v6);
                                break;
                            }
                            catch (DashOException v7) {
                                throw new UndeclaredThrowableException(v7);
                            }
                        }
                        this.logLines.add("Invalid new name: " + v6.getName());
                        break;
                    }
                    if (v4) return;
                    this.logLines.add("Removed:       " + this.currentClass.getSimpleName() + "." + param1 + "(" + TypeSignatureFormatter.getParameterTypes(param2) + ")");
                }

                @Override
                public void writeElementWithAttributes(String param1, String param2, String param3) {
                    if (this.currentClass == null || param3 == null) {
                        return;
                    }
                    boolean v4 = false;
                    for (BytecodeFieldModel v6 : this.currentClass.getMethods()) {
                        v4 = param1.equals(v6.computeOriginalName()) && param2.equals(v6.getDescriptorText());
                        if (!v4) continue;
                        RenameEngine.this.modifiedEntities.add(v6);
                        if (v6.isRenamed()) {
                            try {
                                v6.setInternalName(param3);
                            }
                            catch (DashOException v7) {
                                throw new UndeclaredThrowableException(v7);
                            }
                            return;
                        }
                        if (!v6.computeOriginalName().equals(param3)) {
                            throw new DashOError(this.buildNameMismatchMessage(this.currentClass.getSimpleName() + "." + v6.computeOriginalName(), param3));
                        }
                        return;
                    }
                    this.logLines.add("Removed:       " + this.currentClass.getSimpleName() + " Field: " + param1);
                }

                private final String buildNameMismatchMessage(String param1, String param2) {
                    return param1 + " is marked non-renameable and cannot be renamed to " + param2 + ", as the map file requires";
                }
            });
            return;
        }
        catch (IOException v2) {
            throw new DashOError("Error integrating names from incremental input file " + v1.getPath() + " (make sure you are using an incremental output file produced from a prior run of this application)", v2);
        }
        catch (UndeclaredThrowableException v2) {
            Throwable v3 = v2.getCause();
            if (!(v3 instanceof DashOException)) throw new DashOException(v3);
            throw (DashOException)v3;
        }
    }

    private final Set<BytecodeMethodModel> collectForbiddenNames(ClassInfo param12) {
        TreeSet<BytecodeMethodModel> v2 = new TreeSet<BytecodeMethodModel>((param0, param1) -> {
            int cmp = param0.getOriginalName().compareTo(param1.getOriginalName());
            return cmp != 0 ? cmp : param0.getDescriptorText().compareTo(param1.getDescriptorText());
        });
        Map<Integer, ClassInfo> v3 = this.classRegistry.getClassesByName().get(param12.getBinaryName());
        if (v3 != null) {
            HashSet<String> v4 = new HashSet<String>();
            for (AbstractMemberInfo v6 : param12.getFields()) {
                v4.add(v6.getOriginalName() + v6.getDescriptorText());
            }
            for (AbstractMemberInfo v6 : v3.values()) {
                for (BytecodeMethodModel v8 : ((ClassInfo)v6).getFields()) {
                    String v9 = v8.getOriginalName() + v8.getDescriptorText();
                    if (v4.contains(v9)) continue;
                    v2.add(v8);
                }
            }
        }
        return v2;
    }

    private final Set<BytecodeFieldModel> collectMemberNamesToAvoid(ClassInfo param12) {
        TreeSet<BytecodeFieldModel> v2 = new TreeSet<BytecodeFieldModel>((param0, param1) -> {
            int n;
            int cmp = param0.getOriginalName().compareTo(param1.getOriginalName());
            if (cmp != 0) {
                n = cmp;
                return n;
            }
            n = param0.getDescriptorText().compareTo(param1.getDescriptorText());
            return n;
        });
        Map<Integer, ClassInfo> v3 = this.classRegistry.getClassesByName().get(param12.getBinaryName());
        if (v3 != null) {
            HashSet<String> v4 = new HashSet<String>();
            for (BytecodeFieldModel obfuscationRule : param12.getMethods()) {
                v4.add(obfuscationRule.getOriginalName() + obfuscationRule.getDescriptorText());
            }
            for (ClassInfo classInfo : v3.values()) {
                for (BytecodeFieldModel v8 : classInfo.getMethods()) {
                    String v9 = v8.getOriginalName() + v8.getDescriptorText();
                    if (v4.contains(v9)) continue;
                    v2.add(v8);
                }
            }
        }
        return v2;
    }

   private final void writeRenameMapFile() {
      var v1 = this.renameOptions.getStringEncryptionFile();
      if (v1 != null) {
         if (!this.renameOptions.isClassRenamingEnabled() && v1.exists()) {
            throw new DashOError("Map output file " + v1.getPath() + " exists and overwrite is set to false");
         } else if (v1.isDirectory()) {
            throw new DashOError("Map output file " + v1.getPath() + " is a directory, file not created");
         } else {
            try {
               FileUtils.createParentDirectories(v1);
            } catch (IOException var59) {
               throw new DashOError("Error creating map output file " + v1.getPath(), var59);
            }

            if (this.messageLog.isVerboseEnabled()) {
               this.messageLog.println();
               this.messageLog.println("Creating map file " + v1.getPath());
            }

            try {
               boolean var31 = false /* VF: Semaphore variable */;

               try (var v2 = new FileWriter(v1)) {
                  var31 = true;
                  boolean var43 = false /* VF: Semaphore variable */;

                  try (var v4 = new BufferedWriter(v2)) {
                     var43 = true;
                     boolean var55 = false /* VF: Semaphore variable */;

                     try (var v6 = new MappingLogWriter(v4)) {
                        var55 = true;
                        v6.startDocument();

                        for (var v9 : this.classRegistry.getReferencedNames()) {
                           if (!AbstractPatternRule.matchesTypeList(this.renameOptions.getNativeLibraryEntries(), v9)) {
                              var v10 = v9.getRenamedName();
                              if (v10 == null) {
                                 v10 = v9.getBinaryName();
                              }

                              v6.writeClassMapping(v9.getBinaryName(), v10);

                              for (var v12 : v9.getFields()) {
                                 var v13 = v12.getOriginalName();
                                 v10 = v12.getRenamedName();
                                 if (v10 == null) {
                                    v10 = v13;
                                 }

                                 v6.writeElementWithValue(v13, v12.getDescriptorText(), v10);
                              }

                              for (var var74 : v9.getMethods()) {
                                 var var77 = var74.getOriginalName();
                                 v10 = var74.getRenamedName();
                                 if (v10 == null) {
                                    v10 = var77;
                                 }

                                 v6.writeElementWithAttributes(var77, var74.getDescriptorText(), v10);
                              }

                              for (var var75 : this.collectForbiddenNames(v9)) {
                                 var var78 = var75.getOriginalName();
                                 v10 = var75.getRenamedName();
                                 if (v10 == null) {
                                    v10 = var78;
                                 }

                                 v6.writeElementWithValue(var78, var75.getDescriptorText(), v10);
                              }

                              for (var var76 : this.collectMemberNamesToAvoid(v9)) {
                                 var var79 = var76.getOriginalName();
                                 v10 = var76.getRenamedName();
                                 if (v10 == null) {
                                    v10 = var79;
                                 }

                                 v6.writeElementWithAttributes(var79, var76.getDescriptorText(), v10);
                              }

                              v6.endElement();
                           }
                        }

                        var55 = false;
                     }

                  }

               }

            } catch (IOException var66) {
               throw new DashOError("Error creating map output file " + v1.getPath(), var66);
            }
         }
      }
   }

   private final void writeTextMapOutputFile() {
      var v1 = System.getProperty("RS_TEXT_MAP_OUTPUT_FILE", "");
      if (!StringUtils.isNumeric(v1)) {
         var v2 = new File(v1);
         var v3 = this.renameOptions.getCustomEncryptionFile();
         if (v3 == null || FileUtils.equalsFile(v2, v3)) {
            this.writeProGuardMappingEntries(v2);
         }
      }
   }

   private final void writeProGuardMapOutputFile() {
      var v1 = this.renameOptions.getCustomEncryptionFile();
      if (v1 != null) {
         if (!this.renameOptions.isClassRenamingEnabled() && v1.exists()) {
            throw new DashOError("ProGuard-compatible map output file " + v1.getPath() + " exists and overwrite is set to false");
         } else if (v1.isDirectory()) {
            throw new DashOError("ProGuard-compatible map output file " + v1.getPath() + " is a directory, file not created");
         } else {
            var v2 = this.renameOptions.getStringEncryptionFile();
            if (v2 == null) {
               throw new DashOError("You must output a standard map file in order to output a ProGuard-compatible map file.");
            } else if (!FileUtils.equalsFile(v1, v2)) {
               throw new DashOError("The same path, " + v1.getPath() + ", cannot be used for both the standard and ProGuard map files.");
            } else {
               this.writeProGuardMappingEntries(v1);
            }
         }
      }
   }

   private final void writeProGuardMappingEntries(File param1) {
      IOException var10000;
      label365: {
         try {
            FileUtils.createParentDirectories(param1);
         } catch (IOException var25) {
            var10000 = var25;
            break label365;
         }

         if (this.messageLog.isVerboseEnabled()) {
            this.messageLog.println();
            this.messageLog.println("Creating ProGuard-compatible map file " + param1.getPath());
         }

         try {
            boolean var20 = false /* VF: Semaphore variable */;

            try (var var26 = new FileWriter(param1)) {
               var20 = true;
               byte var10001 = 1;
               byte var43 = 5;
               var10001 = 16;
               byte var44 = 16;
               byte var10002 = 32;
               var10001 = 32;
               var v4 = " -> ";
               byte var56 = 1;
               byte var45 = 5;
               var56 = 4;
               byte var46 = 4;
               var56 = 10;
               byte var47 = 10;
               byte var59 = 1;
               byte var48 = 5;
               var59 = 3;
               byte var49 = 3;
               var59 = 15;
               byte var50 = 15;
               byte var62 = 1;
               byte var51 = 3;
               var62 = 4;
               byte var52 = 4;
               var62 = 13;
               byte var53 = 13;

               for (var v6 : this.classRegistry.getReferencedNames()) {
                  if (!AbstractPatternRule.matchesTypeList(this.renameOptions.getNativeLibraryEntries(), v6)) {
                     var v7 = v6.getPackageName();
                     var v8 = v6.getSimpleName();
                     if (v7 == null) {
                        v7 = v8;
                     }

                     var26.write(v8 + " -> " + v7 + ":\n");

                     for (var v11 : v6.getMethods()) {
                        v7 = v11.getRenamedName();
                        v8 = v11.getOriginalName();
                        if (v7 == null) {
                           v7 = v8;
                        }

                        var26.write("    " + v11.getPrefix() + " " + v8 + " -> " + v7 + "\n");
                     }

                     for (var v12 : v6.getFields()) {
                        v7 = v12.getRenamedName();
                        v8 = v12.getOriginalName();
                        if (v7 == null) {
                           v7 = v8;
                        }

                        var26.write("    " + v12.getInternalName() + " " + v8 + "(" + v12.getOwnerName() + ") -> " + v7 + "\n");
                     }

                     for (var var39 : this.collectMemberNamesToAvoid(v6)) {
                        v7 = var39.getRenamedName();
                        v8 = var39.getOriginalName();
                        if (v7 == null) {
                           v7 = v8;
                        }

                        var26.write("    " + var39.getPrefix() + " " + v8 + " -> " + v7 + "\n");
                     }

                     for (var var40 : this.collectForbiddenNames(v6)) {
                        v7 = var40.getRenamedName();
                        v8 = var40.getOriginalName();
                        if (v7 == null) {
                           v7 = v8;
                        }

                        var26.write("    " + var40.getInternalName() + " " + v8 + "(" + var40.getOwnerName() + ") -> " + v7 + "\n");
                     }
                  }
               }

               var20 = false;
            }

            return;
         } catch (IOException var24) {
            var10000 = var24;
         }
      }

      Throwable v2 = var10000;
      throw new DashOError("Error creating ProGuard-compatible map output file: " + param1, v2);
   }

   private final void markRenamedMembers() {
      for (var v2 : this.classRegistry.getReferencedNames()) {
         var v3 = v2.getUnusedMembers();

         for (var v5 : v2.getFields()) {
            if (!v3.contains(v5)) {
               v5.addReferencedClass(v2);
               v3.add(v5);
            }
         }
      }

      for (var var9 : this.classRegistry.getClassesByName().entrySet()) {
         for (var var11 : ((Map<Integer, ClassInfo>)var9.getValue()).values()) {
            var var12 = var11.getUnusedMembers();

            for (var v7 : var11.getFields()) {
               if (!var12.contains(v7)) {
                  v7.addReferencedClass(var11);
                  var12.add(v7);
               }
            }
         }
      }
   }

   private final void clearRenameQueues() throws com.preemptive.exception.DashOException {
      for (var v2 : this.pendingClasses) {
         if (this.classRegistry.containsClass(v2)) {
            this.reportRenameCollision(v2);
         }
      }
   }

   private final void reportRenameCollision(ClassInfo param1) throws com.preemptive.exception.DashOException {
      var v2 = param1.getUnusedMembers();

      for (var v4 : param1.getFields()) {
         if (!v4.isEmpty() && !v4.isStatic() && !v2.contains(v4)) {
            v4.addReferencedClass(param1);
            v2.add(v4);
         }
      }

      this.collectClassDependencies(param1);

      for (var var11 : v2) {
         if (var11.isRenamed() && var11.getRenamedName() != null && this.classRegistry.containsClass(var11.ownerClass)) {
            var v5 = this.collisionReporter.collect(var11, new HashSet<>());

            for (var v7 : v5) {
               if (!v7.isRenamed()) {
                  var11.clearRenames();
                  var11.setInternalName(null);

                  for (var v9 : v5) {
                     v9.clearRenames();
                     v9.setInternalName(null);
                  }
                  break;
               }

               if (v7.getRenamedName() == null) {
                  v7.setInternalName(var11.getRenamedName());
               } else if (!v7.getRenamedName().equals(var11.getRenamedName())) {
                  throw new DashOError("Rename collision - " + v7 + " " + v7.getRenamedName() + " " + var11.getRenamedName() + " " + v7.ownerClass + " " + var11.ownerClass);
               }
            }
         }
      }
   }

   private final void collectClassDependencies(ClassInfo param1) {
      var v2 = param1.getUnusedMembers();
      var v3 = param1.getSuperClass(this.classRegistry);

      for (boolean v4 = false; v3 != null && this.classRegistry.containsClass(v3); v3 = v3.getSuperClass(this.classRegistry)) {
         if (v3.isAbstract() || v4) {
            v4 = true;

            for (var v6 : v3.getFields()) {
               if (!v6.isEmpty() && !v6.isStatic() && v6.isPrivate() && !v2.contains(v6)) {
                  v6.addReferencedClass(param1);
                  v2.add(v6);
               }
            }
         }
      }
   }

   private final void resetVisitFlags() throws com.preemptive.exception.DashOException {
      var v1 = this.buildRenamePlan();

      for (var v3 : v1) {
         var v4 = new HashSet();

         for (var v6 : v3.children) {
            v4.addAll(v6.memberRefs);
         }

         v4.addAll(v3.classInfo.getMethods());
         v3.memberRefs = Collections.unmodifiableSet(v4);
      }

      var var7 = v1.listIterator(v1.size());

      while (var7.hasPrevious()) {
         var var8 = (RenameEngine.ClassHierarchyNode)var7.previous();
         if (var8.visited) {
            var var10 = new HashSet();

            for (var var14 : var8.parents) {
               var10.addAll(var14.subtypeRefs);
            }

            var10.addAll(var8.memberRefs);
            var8.subtypeRefs = Collections.unmodifiableSet(var10);
         }
      }

      for (var var11 : v1) {
         if (var11.visited) {
            ClassInfo var13 = var11.classInfo;
            if (this.classRegistry.containsClass(var13)) {
               this.markReferencedMembers(var13, var11.subtypeRefs);
            }

            var11.subtypeRefs = null;
         }
      }

      this.logNonRenameableMembers(v1);
   }

   private final List<RenameEngine.ClassHierarchyNode> buildRenamePlan() throws com.preemptive.exception.DashOException {
      var v1 = new HashMap<ClassInfo, RenameEngine.ClassHierarchyNode>();

      for (var v3 : this.classRegistry.getClassNamesInOrder()) {
         if (!v3.isLibrary()) {
            v1.put(v3, new RenameEngine.ClassHierarchyNode(v3));
         }
      }

      for (var var13 : v1.values()) {
         ClassInfo v4 = var13.classInfo;
         var v5 = v4.getSuperClass(this.classRegistry);
         if (v5 != null) {
            var v6 = (RenameEngine.ClassHierarchyNode)v1.get(v5);
            if (v6 != null) {
               var13.children.add(v6);
            }
         }

         for (var v7 : v4.getAttributeList()) {
            var v8 = this.resolveClassInfo(v7);
            var v9 = (RenameEngine.ClassHierarchyNode)v1.get(v8);
            if (v9 == null) {
               throw new com.preemptive.exception.DashOException(
                  "Unexpected condition in renaming: type " + v7.getOwnerClass().getDottedName() + " was not loaded before renaming"
               );
            }

            var13.children.add(v9);
         }
      }

      for (var var14 : v1.values()) {
         for (var var18 : var14.children) {
            if (var18 != null) {
               var18.parents.add(var14);
            }
         }
      }

      var var12 = this.unmodifiableCopy(v1.values());

      for (var var17 : var12) {
         var17.visited = this.classRegistry.containsClass(var17.classInfo) || this.isRenameCandidate(var17);
      }

      return var12;
   }

   private final ClassInfo resolveClassInfo(ClassReference param1) {
      var v2 = param1.getResolvedClass();
      if (v2 == null) {
         v2 = this.classRegistry.findClassByType(param1.getOwnerClass());
      }

      return v2;
   }

   private final boolean isRenameCandidate(RenameEngine.ClassHierarchyNode param1) {
      for (var v3 : param1.children) {
         if (v3.visited) {
            return true;
         }
      }

      return false;
   }

   private final List<RenameEngine.ClassHierarchyNode> unmodifiableCopy(Collection<RenameEngine.ClassHierarchyNode> param1) {
      var v2 = new HashSet(param1);
      var v3 = new ArrayDeque(v2.size());

      while (!v2.isEmpty()) {
         var v4 = (RenameEngine.ClassHierarchyNode)v2.iterator().next();
         this.collectAncestorNodes(v4, v2, v3);
      }

      return Collections.unmodifiableList(new ArrayList<>(v3));
   }

   private final void collectAncestorNodes(
      RenameEngine.ClassHierarchyNode param1, Set<RenameEngine.ClassHierarchyNode> param2, Deque<RenameEngine.ClassHierarchyNode> param3
   ) {
      param2.remove(param1);

      for (var v5 : param1.parents) {
         if (param2.contains(v5)) {
            this.collectAncestorNodes(v5, param2, param3);
         }
      }

      param3.addFirst(param1);
   }

   private final void markReferencedMembers(ClassInfo param1, Set<BytecodeFieldModel> param2) throws com.preemptive.exception.DashOException {
      TaskProgressReporter.onClassStart(param1);
      boolean v3 = false;
      NameDecoder v4 = null;
      Set<String> v5 = null;

      for (var v7 : param1.getMethods()) {
         if (v7.isRenamed()) {
            v3 = true;
            if (v7.getRenamedName() == null) {
               if (v4 == null) {
                  v4 = this.renameSession.createLiteralDecoder();
                  v5 = this.filterRenameableMembers(param2);
               }

               String v8;
               do {
                  v8 = v4.nextName();
               } while (v5.contains(v8) || JAVA_KEYWORDS.contains(v8));

               v7.setInternalName(v8);
            }
         }
      }

      TaskProgressReporter.onClassDone(param1, !v3);
   }

   private final Set<String> filterRenameableMembers(Set<BytecodeFieldModel> param1) {
      var v2 = new HashSet();

      for (var v4 : param1) {
         String v5;
         if (v4.isRenamed()) {
            v5 = v4.getRenamedName();
            if (v5 == null) {
               continue;
            }
         } else {
            v5 = v4.computeOriginalName();
         }

         v2.add(v5);
      }

      return Collections.unmodifiableSet(v2);
   }

   private final void logNonRenameableMembers(List<RenameEngine.ClassHierarchyNode> param1) {
      if (this.renameOptions.getMapFile() != null) {
         boolean v2 = false;

         for (var v4 : param1) {
            if (this.classRegistry.containsClass(v4.classInfo)) {
               for (var v6 : v4.classInfo.getMethods()) {
                  if (v6.isRenamed()) {
                     var v7 = v6.getTypes();
                     if (v7 != null) {
                        v2 |= this.isMemberReferencedByCode(v6, v7);
                     }
                  }
               }
            }
         }

         if (v2) {
            throw new DashOError(
               "One or more conflicts with incremental renaming have been detected, see the warning message(s) above. You will either need to make adjustments to your code or the renaming map. Please contact Support for additional information."
            );
         }
      }
   }

   private final boolean isMemberReferencedByCode(BytecodeFieldModel param1, List<FieldRefConstant> param2) {
      boolean v3 = false;

      for (var v5 : param2) {
         var v6 = this.createMethodReference(param1.getRenamedName(), param1.getPattern(), v5.memberContainer);
         if (!v6.equals(param1)) {
            v3 = true;
            var v7 = v5.getFieldReference();
            ClassInfo v8 = param1.ownerClass;
            String v9 = "Code in '"
               + v7.ownerClass.getInternalName()
               + "."
               + v7.getOriginalName()
               + "("
               + v7.getOwnerName()
               + ")' references '"
               + v5.memberContainer.getInternalName()
               + "."
               + param1.getOriginalName()
               + "'. This field, defined in '"
               + v8.getInternalName()
               + "', is being renamed to '"
               + param1.getRenamedName()
               + "' and has type '"
               + param1.getPrefix()
               + "', but this name conflicts with '"
               + v6.ownerClass.getInternalName()
               + "."
               + v6.getOriginalName()
               + "' which is also being renamed to '"
               + v6.getEffectiveName()
               + "' and has type '"
               + v6.getPrefix()
               + "'. You may be able to work around this issue by casting references to the precise type: '(("
               + v8.getSourceFile()
               + ")var)."
               + param1.getOriginalName()
               + "'.";
            this.messageLog.printMessage(new UnsupportedFormatException(v9));
         }
      }

      return v3;
   }

   private final BytecodeFieldModel createMethodReference(String param1, String param2, ClassInfo param3) {
      var v4 = new HashSet();
      ClassInfo v5 = param3;

      do {
         var v6 = this.createUniqueMethodReference(param1, param2, v5, v4);
         if (v6 != null) {
            return v6;
         }

         v5 = v5.getSuperClass(this.classRegistry);
      } while (v5 != null);

      throw new DashOError("Could not resolve name '" + param1 + "' and type '" + param2 + "' from '" + param3.getInternalName() + "' to a field");
   }

   private final BytecodeFieldModel createUniqueMethodReference(String param1, String param2, ClassInfo param3, Set<ClassInfo> param4) {
      if (param4.contains(param3)) {
         return null;
      } else {
         param4.add(param3);
         var v5 = this.findMemberReference(param3, param1, param2);
         if (v5 != null) {
            return v5;
         } else {
            for (var v7 : param3.getAttributeList()) {
               var v8 = this.resolveClassInfo(v7);
               v5 = this.createUniqueMethodReference(param1, param2, v8, param4);
               if (v5 != null) {
                  return v5;
               }
            }

            return null;
         }
      }
   }

   private final BytecodeFieldModel findMemberReference(ClassInfo param1, String param2, String param3) {
      for (var v5 : param1.getMethods()) {
         if (v5.getEffectiveName().equals(param2) && v5.getPattern().equals(param3)) {
            return v5;
         }
      }

      return null;
   }

   private final void reportUnrenameableMethods() throws com.preemptive.exception.DashOException {
      var v1 = new ArrayList<ClassInfo>();
      var v2 = new HashSet();
      var v3 = new HashSet();

      for (var v5 : SpringBeanRenameRegistry.getConfiguredClasses()) {
         var v6 = SpringBeanRenameRegistry.getConfig(v5);
         var v7 = this.classRegistry.findClass(v5);
         if (v6.isAllowAll()) {
            v1.add(v7);
            var v8 = v6.getProfile();

            for (var v10 : v7.getFields()) {
               var v11 = v8.findAccessor(v10);
               if (v11 != null) {
                  var v12 = v11.getPropertyName();
                  if (v12 != null) {
                     var v13 = SpringBeanRenameRegistry.flipCase(v12);
                     if (v13 == null) {
                        v13 = this.generateUniqueName(v2);
                        v2.add(v13);
                        SpringBeanRenameRegistry.addAlias(v12, v13);
                     }

                     v11.setSuffix(v13);
                     if (v10.isRenamed()) {
                        if (v10.getRenamedName() == null) {
                           var v14 = new HashSet();
                           var v15 = this.collisionReporter.collect(v10, v14);
                           if (isNameAvailable(v15)) {
                              this.stripPackagePrefix(v15, v11.getMethodName());
                           } else {
                              this.messageLog
                                 .printMessage(
                                    new UnsupportedFormatException(
                                       "The property method '"
                                          + v10.computeOriginalName()
                                          + "' in class '"
                                          + v10.ownerClass.getSourceFile()
                                          + "' could not be renamed due to to a related method which is marked non-renameable."
                                    )
                                 );
                              this.stripPackagePrefix(v15, v10.computeOriginalName());
                           }
                        } else if (v10.getOriginalName().equals(v10.getRenamedName())) {
                           this.messageLog
                              .printMessage(
                                 new UnsupportedFormatException(
                                    "The property method '"
                                       + v10.computeOriginalName()
                                       + "' in class '"
                                       + v10.ownerClass.getSourceFile()
                                       + "' could not be renamed due to to a related method which is marked non-renameable."
                                 )
                              );
                        }
                     } else {
                        this.messageLog
                           .printMessage(
                              new UnsupportedFormatException(
                                 "The property method '"
                                    + v10.computeOriginalName()
                                    + "' in class '"
                                    + v10.ownerClass.getSourceFile()
                                    + "' could not be renamed because it is marked non-renameable."
                              )
                           );
                     }
                  }
               }
            }
         }

         if (v6.isIncludeHidden()) {
            for (var var22 : v7.getFields()) {
               var var24 = var22.getOriginalName();
               if (v6.hasFeature(var24)) {
                  if (var22.isRenamed()) {
                     if (var22.getRenamedName() == null) {
                        var var25 = new HashSet();
                        var var26 = this.collisionReporter.collect(var22, var25);
                        if (isNameAvailable(var26)) {
                           var var27 = SpringBeanRenameRegistry.flipCase(var24);
                           if (var27 == null) {
                              var27 = this.generateUniqueName(v3);
                              v3.add(var27);
                              SpringBeanRenameRegistry.addAlias(var24, var27);
                           }

                           this.stripPackagePrefix(var26, var27);
                        } else {
                           this.messageLog
                              .printMessage(
                                 new UnsupportedFormatException(
                                    "The entry method ."
                                       + var22.computeOriginalName()
                                       + "' in class '"
                                       + var22.ownerClass.getSourceFile()
                                       + "' could not be renamed as requested due to a related method which is marked non-renameable."
                                 )
                              );
                           this.stripPackagePrefix(var26, var22.computeOriginalName());
                        }
                     } else if (var22.getOriginalName().equals(var22.getRenamedName())) {
                        this.messageLog
                           .printMessage(
                              new UnsupportedFormatException(
                                 "The entry method ."
                                    + var22.computeOriginalName()
                                    + "' in class '"
                                    + var22.ownerClass.getSourceFile()
                                    + "' could not be renamed as requested due to a related method which is marked non-renameable."
                              )
                           );
                     }
                  } else {
                     this.messageLog
                        .printMessage(
                           new UnsupportedFormatException(
                              "The entry method '"
                                 + var22.computeOriginalName()
                                 + "' in class '"
                                 + var22.ownerClass.getSourceFile()
                                 + "' could not be renamed as requested because it is marked non-renameable."
                           )
                        );
                  }
               }
            }
         }
      }

      var var16 = new HashSet();

      for (var var18 : v1) {
         for (var var21 : var18.getMethods()) {
            if (var21.isRenamed()) {
               var var23 = SpringBeanRenameRegistry.flipCase(var21.getOriginalName());
               if (var23 != null && var21.getRenamedName() == null && !var16.contains(var23)) {
                  var21.setInternalName(var23);
                  var16.add(var23);
               }
            }
         }
      }
   }

   private final void applyMemberRenames() throws com.preemptive.exception.DashOException {
      for (var v2 : this.classRegistry.getReferencedNames()) {
         TaskProgressReporter.onClassStart(v2);
         boolean v3 = false;

         for (var v5 : v2.getFields()) {
            if (v5.isRenamed() && v5.getRenamedName() == null && !v5.isPrivate()) {
               var v6 = this.renameHistory.getReferences(v5);
               var v7 = this.collisionReporter.collect(v5, v6);
               var v8 = this.chooseAvailableName(v7, v6, v5);
               this.stripPackagePrefix(v7, v8);
               v3 = true;
            }
         }

         TaskProgressReporter.onClassDone(v2, !v3);
      }
   }

   private final String chooseAvailableName(Set<BytecodeMethodModel> param1, Set<String> param2, BytecodeMethodModel param3) throws com.preemptive.exception.DashOException {
      String v4 = null;
      boolean v5 = false;

      for (var v7 : param1) {
         var v8 = v7.getRenamedName();
         if (v8 != null) {
            if (v4 == null) {
               v4 = v8;
            } else if (!v4.equals(v8)) {
               v5 = true;
               break;
            }
         }
      }

      if (v5) {
         for (var var10 : param1) {
            if (var10.isRenamed()) {
               var10.setInternalName(null);
            }
         }

         v4 = null;
      }

      if (v4 != null) {
         return v4;
      } else {
         return isNameAvailable(param1) ? this.generateUniqueName(param2) : param3.computeOriginalName();
      }
   }

   private static boolean isNameAvailable(Set<BytecodeMethodModel> param0) {
      if ((MIN_RENAMED_NAME_LENGTH & 1) != 0) {
         return false;
      } else {
         for (var v2 : param0) {
            if (!v2.isRenamed()) {
               return false;
            }
         }

         return true;
      }
   }

   private final String generateUniqueName(Set<String> param1) {
      var v2 = this.renameSession.createLiteralDecoder();
      var v3 = v2.nextName() + this.nameAllocator.getText();

      while (JAVA_KEYWORDS.contains(v3) || param1.contains(v3)) {
         v3 = v2.nextName() + this.nameAllocator.getText();
      }

      return v3;
   }

   private final void stripPackagePrefix(Set<BytecodeMethodModel> param1, String param2) throws com.preemptive.exception.DashOException {
      if (this.messageLog.isEnabled()) {
         this.messageLog.println("** renaming to " + param2);
      }

      for (var v4 : param1) {
         if (this.messageLog.isEnabled()) {
            this.messageLog.println("\t" + v4.getName());
         }

         v4.setInternalName(param2);
      }

      if (this.messageLog.isEnabled()) {
         this.messageLog.println();
      }
   }

   private final void applyClassRenames() throws com.preemptive.exception.DashOException {
      for (var v2 : this.classRegistry.getReferencedNames()) {
         TaskProgressReporter.onClassStart(v2);
         boolean v3 = false;

         for (var v5 : v2.getFields()) {
            if (v5.isRenamed() && v5.getRenamedName() == null) {
               var v6 = new HashSet();
               this.stripPackagePrefix(this.collisionReporter.collect(v5, v6), this.generateUniqueName(v6));
               v3 = true;
            }
         }

         TaskProgressReporter.onClassDone(v2, !v3);
      }

      for (var var17 : this.classRegistry.getClassesByName().entrySet()) {
         String var18 = (String)var17.getKey();
         var var19 = this.classRegistry.getClassByName(var18);

         for (var var21 : ((Map<Integer, ClassInfo>)var17.getValue()).values()) {
            this.resolveFieldReference(var21);
            TaskProgressReporter.onClassStart(var21);
            boolean v7 = false;

            for (var v9 : var21.getFields()) {
               if (v9.isRenamed() && v9.getRenamedName() == null) {
                  boolean v10 = var19 != null && this.createRenameContext(var19, v9.getOriginalName(), v9.getDescriptorText()) != null;
                  if (!v10) {
                     var v11 = new HashSet();
                     Set<BytecodeMethodModel> v12 = this.collisionReporter.collect(v9, v11);
                     boolean v13 = false;

                     for (var v15 : v12) {
                        if (v15.getRenamedName() != null) {
                           v13 = true;
                           break;
                        }
                     }

                     if (!v13) {
                        this.stripPackagePrefix(v12, this.generateUniqueName(v11));
                        v7 = true;
                     }
                  }
               }
            }

            TaskProgressReporter.onClassDone(var21, !v7);
         }
      }
   }

   private final void sortAndApplyRenames() throws com.preemptive.exception.DashOException {
      var v1 = new ArrayList<>(this.classRegistry.getReferencedNames());
      Collections.sort(v1);
      this.fixOuterClassNames(v1);
      var v2 = new HashMap();
      var v3 = new HashSet(v1.size() << 1);

      for (var v5 : v1) {
         var v6 = v5.getOriginalName();
         if (v5.isRenamed()) {
            var v7 = v5.getRenamedName();
            if (v7 != null) {
               v2.put(v6, v7);
               v3.add(v7.toLowerCase(Locale.ROOT));
            }
         } else {
            v2.put(v6, v6);
            v3.add(v6.toLowerCase(Locale.ROOT));
         }
      }

      var var16 = this.renameSession.createNameDecoder();
      Object var17 = "";

      for (var var19 : v1) {
         TaskProgressReporter.onClassStart(var19);
         boolean v8 = false;
         if (var19.isRenamed()) {
            var v9 = var19.getRenamedName();
            if (v9 == null) {
               var v10 = var19.getPrimaryInterface();
               var v11 = v10 == null ? null : getOriginalClassName(var19, v2);
               String v14;
               if (v10 != null && v11 != null) {
                  var var21 = getPackageName(var19);
                  if (parseMapFileHeader(var21)) {
                     v9 = v14 = this.renameMapWriter.escapeQualifiedName(var19, v11, var21);
                  } else {
                     var var22 = this.renameSession.createNameDecoder();
                     var v15 = var22.nextName();

                     while (true) {
                        v9 = this.renameMapWriter.escapeQualifiedName(var19, v11, v15);
                        v14 = v9.toLowerCase(Locale.ROOT);
                        if (!v3.contains(v14)) {
                           v8 = true;
                           break;
                        }

                        v15 = var22.nextName();
                     }
                  }
               } else {
                  var v12 = logRenamingDecision(this.renameMapWriter.escapeIdentifier(var19, "dummy"));
                  if (!var17.equals(v12)) {
                     var17 = v12;
                     var16.reset();
                  }

                  var v13 = var16.nextName();
                  v9 = this.renameMapWriter.escapeIdentifier(var19, v13);

                  while (true) {
                     v14 = v9.toLowerCase(Locale.ROOT);
                     if (!v3.contains(v14) && !RESERVED_CLASS_NAMES.contains(v13) && !this.excludedMembers.contains(new ClassName(v9))) {
                        v8 = true;
                        break;
                     }

                     v13 = var16.nextName();
                     v9 = this.renameMapWriter.escapeIdentifier(var19, v13);
                  }
               }

               var19.setInternalName(v9);
               v2.put(var19.getOriginalName(), v9);
               v3.add(v14);
            } else {
               v8 = true;
            }
         }

         TaskProgressReporter.onClassDone(var19, !v8);
      }

      this.updateSealedEnumStrings(v1);
      if (this.renameOptions.isKeepMainClassEnabled()) {
         this.updateReflectedStrings(v2);
      }
   }

   private static String logRenamingDecision(String param0) {
      int v1 = param0.lastIndexOf(47);
      return v1 < 0 ? "" : param0.substring(0, v1);
   }

   public static void setVerboseLogging(boolean param0) {
      MIN_RENAMED_NAME_LENGTH = !param0 ? MIN_RENAMED_NAME_LENGTH * 6 : (MIN_RENAMED_NAME_LENGTH << 1) + 1;
      if (param0) {
         AnalyticsEventSender.disable();
      }
   }

   private final void updateReflectedStrings(Map<String, String> param1) {
      if (this.messageLog.isVerboseEnabled()) {
         this.messageLog.println("Changing strings for reflected classes...");
      }

      TaskProgressReporter.onClassStart(null);

      for (var v3 : ConstantPoolItem.getCache()) {
         if (v3 instanceof StringConstant) {
            StringConstant v4 = (StringConstant)v3;
            var v5 = v4.getStringValue();
            if (isValidJavaIdentifier(v5)) {
               var v6 = (String)param1.get(v5.replace('.', '/'));
               if (v6 != null) {
                  v6 = v6.replace('/', '.');
                  if (!v6.equals(v5)) {
                     if (this.messageLog.isVerboseEnabled()) {
                        this.messageLog.print("Changing \"");
                        this.messageLog.print(v5);
                        this.messageLog.print("\" to \"");
                        this.messageLog.print(v6);
                        this.messageLog.println("\"");
                     }

                     v4.setUtf8(Utf8Constant2.intern(v6));
                  }
               }
            }
         }
      }

      TaskProgressReporter.onClassDone(null, false);
   }

   private static boolean isValidJavaIdentifier(String param0) {
      boolean v1 = false;
      if (param0 != null) {
         int v2 = param0.length();
         if (v2 > 0) {
            v1 = true;
            boolean v3 = false;
            boolean v4 = true;
            int v5 = 0;

            while (v1 && !v3) {
               if (v4) {
                  v1 = v5 < v2 && Character.isJavaIdentifierStart(param0.charAt(v5++));
                  v4 = false;
               } else if (v5 >= v2) {
                  v3 = true;
               } else {
                  int v6 = param0.charAt(v5++);
                  if (v6 == '.') {
                     v4 = true;
                  } else {
                     v1 = Character.isJavaIdentifierPart(v6);
                  }
               }
            }
         }
      }

      return v1;
   }

   private final void reportDecompilationFailure() {
      boolean v1 = this.renameOptions.isNativeLibraryEnabled();

      for (var v3 : DashoCommandRuntime.classRepository.getClassNamesInOrder()) {
         if (!this.classRegistry.containsClass(v3)) {
            for (var v5 : v3.getFields()) {
               v5.clearRenames();
            }

            for (var var10 : v3.getMethods()) {
               var10.clearRenames();
            }
         } else if (v1) {
            for (var var12 : v3.getMethods()) {
               if (var12.isPublic()) {
                  var12.clearRenames();
               }
            }

            for (var var13 : v3.getFields()) {
               if (var13.isPublic() || var13.isNative()) {
                  var13.clearRenames();
               }
            }
         } else {
            for (var var11 : v3.getFields()) {
               if (var11.isNative()) {
                  var11.clearRenames();
                  v3.clearRenames();
               }
            }
         }
      }
   }

   private final void resolveFieldReference(ClassInfo param1) throws com.preemptive.exception.DashOException {
      boolean v2 = this.renameOptions.isNativeLibraryEnabled();

      for (var v4 : param1.getFields()) {
         if (v4.isNative()) {
            v4.clearRenames();
         }

         if (v2 && v4.isPublic()) {
            v4.clearRenames();
         }
      }

      if (v2) {
         for (var var7 : param1.getMethods()) {
            if (var7.isPublic()) {
               var7.clearRenames();
            }
         }
      }

      var var6 = this.renameOptions.getAndroidComponents();
      if (!var6.isEmpty()) {
         AbstractPatternRule.addMatches(var6, param1, param2 -> {
            if (!param2.isExcludedFromOptimization()) {
               for (var v4x : param1.getFields()) {
                  if (v4x.isRenamed() && param2.isMethodExcluded(v4x)) {
                     v4x.clearRenames();
                     if (v4x.isPrivate()) {
                        this.renameHistory.add(param1, v4x);
                     }
                  }
               }

               for (var var6x : param1.getMethods()) {
                  if (var6x.isRenamed() && param2.matchesFieldRule(var6x)) {
                     var6x.clearRenames();
                  }
               }
            }
         });
      }
   }

   private final void applyRenameExclusions() throws com.preemptive.exception.DashOException {
      this.renameState = new RenamingReportWriter(this.messageLog, this.classPathResolver, this.renameOptions, this.classRegistry.getClassesByName());

      for (var v2 : this.renameOptions.getOutputEntries()) {
         if (!this.classRegistry.hasClass(v2.className)) {
            throw new DashOError("Rename exclusion class is not input class : " + v2.className);
         }

         var v3 = DashoCommandRuntime.classRepository.getClassByName(v2.className);
         if (v3 == null) {
            throw new DashOError("Rename exclusion class not found : " + v2.className);
         }

         var v4 = v3.findFields(v2.methodName, v2.descriptor);
         if (v4.isEmpty()) {
            throw new DashOError("Rename exclusion method not found : " + v2.toString());
         }

         for (var v6 : v4) {
            v6.setInternalName(v6.computeOriginalName());
            if (v6.isPrivate()) {
               this.renameHistory.add(v3, v6);
            }
         }
      }

      var var7 = this.renameOptions.getAndroidComponents();
      if (!var7.isEmpty()) {
         DashoCommandRuntime.applyConstraint("Renaming Exclude", var7, false);
         this.applyRenameExclusionClasses(var7);
      }

      if (!this.renameOptions.isAppBundleEnabled()) {
         this.applyRenameExclusionMethods();
      }
   }

   private final void applyRenameExclusionClasses(List<? extends ClassModel> param1) {
      for (var v3 : this.classRegistry.getReferencedNames()) {
         AbstractPatternRule.addMatches(param1, v3, param2 -> {
            if (param2 instanceof Condition) {
               if (((Condition)param2).isClassExcluded()) {
                  v3.clearRenames();
               }
            } else {
               v3.clearRenames();
            }

            if (!param2.isExcludedFromOptimization()) {
               for (var v4 : v3.getFields()) {
                  if (v4.isRenamed() && param2.isMethodExcluded(v4)) {
                     v4.clearRenames();
                     if (v4.isPrivate()) {
                        this.renameHistory.add(v3, v4);
                     }
                  }
               }

               for (var var6 : v3.getMethods()) {
                  if (var6.isRenamed() && param2.matchesFieldRule(var6)) {
                     var6.clearRenames();
                  }
               }
            }
         });
      }
   }

   private final void applyRenameExclusionMethods() {
      for (var v2 : this.classRegistry.getReferencedNames()) {
         if (v2.isAnnotation()) {
            v2.clearRenames();

            for (var v5 : v2.getFields()) {
               v5.clearRenames();
            }
         }
      }
   }

   private static String getOriginalClassName(ClassInfo param0, Map<String, String> param1) {
      String v2 = null;
      var v3 = param0.getPrimaryInterface();
      if (v3 != null) {
         if (v3.getSecondReference() instanceof ClassInfo) {
            v2 = ((ClassInfo)v3.getSecondReference()).getBinaryName();
         } else {
            var v4 = param0.getBinaryName();
            int v5 = v4.lastIndexOf(36);
            if (v5 < 0) {
               return null;
            }

            v2 = v4.substring(0, v5);
         }

         var var6 = (String)param1.get(v2);
         if (var6 != null) {
            v2 = var6;
         }
      }

      return v2;
   }

   private static String getPackageName(ClassInfo param0) {
      String v1 = null;
      var v2 = param0.getPrimaryInterface();
      if (v2 != null) {
         v1 = param0.getBinaryName();
         if (v2.getSecondReference() instanceof ClassInfo) {
            v1 = v1.substring(((ClassInfo)v2.getSecondReference()).getBinaryName().length() + 1);
         } else {
            var v3 = param0.getBinaryName();
            v1 = v3.substring(v3.lastIndexOf(36) + 1);
         }
      }

      return v1;
   }

   private static boolean parseMapFileHeader(String param0) {
      for (int v1 = 0; v1 < param0.length(); v1++) {
         int v2 = param0.charAt(v1);
         if (v2 < '0' || v2 > '9') {
            return false;
         }
      }

      return param0.length() > 0;
   }

   private final void fixOuterClassNames(List<ClassInfo> param1) {
      for (int v2 = param1.size() - 1; v2 >= 0; v2 += -1) {
         var v3 = (ClassInfo)param1.get(v2);
         var v4 = v3.getPrimaryInterface();
         if (v4 != null && !v3.isRenamed()) {
            if (v4.getSecondReference() instanceof ClassInfo) {
               ((ClassInfo)v4.getSecondReference()).clearRenames();
            } else {
               var v5 = v3.getBinaryName();
               int v7 = v5.lastIndexOf(36);
               if (v7 != -1) {
                  v5 = v5.substring(0, v7);
                  var v8 = this.classRegistry.getClassByName(v5);

                  while (v8 == null && v7 != -1) {
                     v7 = v5.indexOf(36);
                     if (v7 != -1) {
                        v5 = v5.substring(0, v7);
                        v8 = this.classRegistry.getClassByName(v5);
                     }
                  }

                  if (v8 != null) {
                     v8.clearRenames();
                  } else {
                     this.messageLog
                        .printMessage(
                           new UnsupportedFormatException(
                              "Unable to find loaded outer class of " + v5 + ".  Could not set outer class to keep its original name."
                           )
                        );
                  }
               }
            }
         }
      }
   }

   private final Set<ClassInfo> computeVisibleNames(ClassInfo param1, Set<ClassInfo> param2) {
      if (!param2.contains(param1)) {
         param2.add(param1);
         this.warnMissingClass(param1, param2);

         for (ClassInfo v3 = param1.getSuperClass(this.classRegistry); v3 != null && !param2.contains(v3); v3 = v3.getSuperClass(this.classRegistry)) {
            param2.add(v3);
            this.warnMissingClass(v3, param2);
         }

         if (!param1.isInterface() && !param1.getBinaryName().equals("java/lang/Object")) {
            collectSupertypeNames(param1, param2);
         }
      }

      return param2;
   }

   private final void warnMissingClass(ClassInfo param1, Set<ClassInfo> param2) {
      for (var v4 : param1.getAttributeList()) {
         var v5 = v4.getResolvedClass();
         if (v5 != null) {
            this.computeVisibleNames(v5, param2);
            return;
         }

         var v6 = v4.getReference().toClassRef();

         try {
            this.computeVisibleNames(this.classRegistry.loadClassByType(v6), param2);
         } catch (com.preemptive.exception.DashOException var8) {
            if (this.messageLog.isEnabled()) {
               this.messageLog.println("WARNING: Class not found " + v6);
               this.messageLog.printErrorException(var8);
            }
         }
      }
   }

   private final boolean hasNameConflict(Set<ClassInfo> param1, BytecodeMethodModel param2, String param3) {
      if (param2.computeOriginalName().equals(param3)) {
         return true;
      } else {
         for (var v5 : param1) {
            for (var v7 : v5.getFields()) {
               if (param2 != v7
                  && param2.isPrefixOf(v7)
                  && (!v7.ownerClass.referencesClass(param2.ownerClass) || !v7.isPrivate() && (!v7.isPackagePrivate() || v7.isSameSignature(param2)))
                  && (!param2.ownerClass.referencesClass(v7.ownerClass) || !param2.isPrivate() && (!param2.isPackagePrivate() || v7.isSameSignature(param2)))) {
                  if (v7.getRenamedName() != null) {
                     if (v7.getOriginalName().equals(param2.getOriginalName())) {
                        if (!v7.getRenamedName().equals(param3)) {
                           throw new DashOError(
                              v7.getName()
                                 + " has a pending rename ('"
                                 + v7.getRenamedName()
                                 + "') that conflicts with renaming "
                                 + param2.getName()
                                 + " to '"
                                 + param3
                                 + "'."
                                 + "\n\tThis may be due to changes in the inheritance hierarchy between obfuscation runs."
                                 + "(1)"
                           );
                        }
                     } else if (v7.getRenamedName().equals(param3)) {
                        throw new DashOError(
                           v7.getName()
                              + " has a pending rename ('"
                              + v7.getRenamedName()
                              + "') that conflicts with renaming "
                              + param2.getName()
                              + " to '"
                              + param3
                              + "'."
                              + "\n\tThis may be due to changes in the inheritance hierarchy between obfuscation runs."
                              + "(2)"
                        );
                     }
                  }

                  if (v7.getOriginalName().equals(param3)) {
                     if (!v7.isRenamed()) {
                        this.messageLog
                           .printMessage(
                              new UnsupportedFormatException(
                                 "Unrenameable method "
                                    + v7.getName()
                                    + " has name that conflicts with renaming "
                                    + param2.getName()
                                    + " to '"
                                    + param3
                                    + "'."
                                    + "\n\tThis renaming has been ignored."
                              )
                           );
                        return false;
                     }

                     throw new DashOError(v7.getName() + " has name that conflicts with renaming " + param2.getName() + " to '" + param3 + "'.");
                  }
               }
            }
         }

         return true;
      }
   }

   private static void collectSupertypeNames(ClassInfo param0, Set<ClassInfo> param1) {
      for (var v3 : DashoCommandRuntime.classRepository.getClassNamesInOrder()) {
         if (v3.getSuperclass() != null && v3.getSuperclass().equals(param0) && !param1.contains(v3)) {
            param1.add(v3);
            collectSupertypeNames(v3, param1);
         }
      }
   }

   private final void updateSealedEnumStrings(List<ClassInfo> param1) {
      var v2 = new ArrayList<ClassInfo>();

      for (var v4 : param1) {
         if (!v2.contains(v4) && v4.isRenamed() && v4.isEnum()) {
            for (var v6 : v4.getAttributeList()) {
               if (this.isKnownAnnotationName(v6)) {
                  v2.add(v4);
                  break;
               }
            }
         }
      }

      if (this.messageLog.isVerboseEnabled()) {
         this.messageLog.println("Changing strings for Enum with sealed interface if not renamed...");
      }

      for (var var11 : v2) {
         for (var var13 : ConstantPoolItem.getCache()) {
            if (var13 instanceof StringConstant) {
               StringConstant v7 = (StringConstant)var13;
               var v8 = v7.getStringValue();
               if (isValidJavaIdentifier(v8) && var11.getOriginalName().equals(v8.replace('.', '/'))) {
                  var v9 = var11.getRenamedName();
                  if (v9 != null) {
                     v9 = v9.replace('/', '.');
                     if (!v9.equals(v8)) {
                        v7.setUtf8(Utf8Constant2.intern(v9));
                        if (this.messageLog.isVerboseEnabled()) {
                           this.messageLog.print("Changing \"");
                           this.messageLog.print(v8);
                           this.messageLog.print("\" to \"");
                           this.messageLog.print(v9);
                           this.messageLog.println("\"");
                        }
                     }
                  }
                  break;
               }
            }
         }
      }
   }

   private final boolean isKnownAnnotationName(ClassReference param1) {
      var v2 = param1.getResolvedClass();
      var v3 = param1.getResolvedClass().getAttributeList();
      if (v3.isEmpty()) {
         for (var v5 : v2.getParameters()) {
            if (v5 instanceof Utf8IndexTableEntry) {
               return true;
            }
         }
      } else {
         for (var var7 : v3) {
            if (this.isKnownAnnotationName(var7)) {
               return true;
            }
         }
      }

      return false;
   }

   private final BytecodeMethodModel createRenameContext(ClassInfo param1, String param2, String param3) {
      if (param1 == null) {
         return null;
      } else {
         for (var v5 : param1.getFields()) {
            if (v5.getOriginalName().equals(param2) && v5.getDescriptorText().equals(param3)) {
               return v5;
            }
         }

         return null;
      }
   }

   private static class ClassHierarchyNode {
      private final ClassInfo classInfo;

      private final List<RenameEngine.ClassHierarchyNode> children = new ArrayList<>();

      private final List<RenameEngine.ClassHierarchyNode> parents = new ArrayList<>();

      private Set<BytecodeFieldModel> memberRefs;

      private Set<BytecodeFieldModel> subtypeRefs;

      private boolean visited;

      public ClassHierarchyNode(ClassInfo param1) {
         this.classInfo = param1;
      }

      @Override
      public String toString() {
         return "CONTEXT: " + this.classInfo.toString();
      }
   }

    public static LogPrintStream access$getMessageLog(RenameEngine inst) {
        return inst.messageLog;
    }

    public static DashOClassPool access$getClassRegistry(RenameEngine inst) {
        return inst.classRegistry;
    }

    public static Set access$getReservedNames(RenameEngine inst) {
        return inst.modifiedEntities;
    }

    public static ProjectConfig access$getRenameOptions(RenameEngine inst) {
        return inst.renameOptions;
    }

    public static RenamingReportWriter access$getRenameState(RenameEngine inst) {
        return inst.renameState;
    }

    public static MemberReferenceIndex access$getRenameHistory(RenameEngine inst) {
        return inst.renameHistory;
    }
}
