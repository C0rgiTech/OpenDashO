package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Modifier;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class RenamingReportWriter
extends RunLogWriter {
    private static final NumberFormat PERCENT_FORMAT = new DecimalFormat(" (##0.0%)");
    private static final Comparator<String> STRING_COMPARATOR = new Comparator<String>(){

        @Override
        public int compare(String param1, String param2) {
            int LINE_SEPARATOR;
            int v4;
            int v3 = param1.length();
            if (v3 == (v4 = param2.length())) {
                LINE_SEPARATOR = param1.compareTo(param2);
                return LINE_SEPARATOR;
            }
            LINE_SEPARATOR = v3 - v4;
            return LINE_SEPARATOR;
        }
    };
    private static final Comparator<ClassInfo> CLASS_COMPARATOR = new Comparator<ClassInfo>(){

        @Override
        public int compare(ClassInfo param1, ClassInfo param2) {
            int v3 = param1.getSignature().compareTo(param2.getSignature());
            return v3 != 0 ? v3 : param1.getSourceFile().compareTo(param2.getSourceFile());
        }
    };
    private static final Comparator<BytecodeMethodModel> MEMBER_COMPARATOR = new Comparator<BytecodeMethodModel>(){

        @Override
        public int compare(BytecodeMethodModel param1, BytecodeMethodModel param2) {
            int LINE_SEPARATOR;
            String v3 = param1.getRenamedName();
            String v4 = param2.getRenamedName();
            if (v3 == null) {
                if (v4 != null) {
                    return 1;
                }
            } else {
                int n2;
                if (v4 == null) {
                    return -1;
                }
                int v5 = v3.compareTo(v4);
                if (v5 != 0) {
                    n2 = v5;
                    return n2;
                }
                n2 = param1.getSimpleName().compareTo(param2.getSimpleName());
                return n2;
            }
            int n3 = param1.getOriginalName().compareTo(param2.getOriginalName());
            int v5 = n3;
            if (v5 != 0) {
                LINE_SEPARATOR = v5;
                return LINE_SEPARATOR;
            }
            LINE_SEPARATOR = param1.getSimpleName().compareTo(param2.getSimpleName());
            return LINE_SEPARATOR;
        }
    };
    private int rowCount = 0;
    public final TreeMap<String, ClassInfo> classesByName = new TreeMap(STRING_COMPARATOR);
    public final TreeMap membersByClass = new TreeMap(CLASS_COMPARATOR);
    private Map<String, Map<Integer, ClassInfo>> sizeMap;
    public final StatBucket<BytecodeFieldModel> fieldBucket = new StatBucket<BytecodeFieldModel>(){

        public final void add(BytecodeFieldModel param1) {
            this.addNamed(param1.getOriginalName(), param1.getRenamedName());
        }
    };
    public final StatBucket<BytecodeMethodModel> memberBucket = new StatBucket<BytecodeMethodModel>(){

        public final void add(BytecodeMethodModel param1) {
            if (!param1.isStatic() && !param1.isEmpty()) {
                this.addNamed(param1.getOriginalName(), param1.getRenamedName());
            }
        }
    };

    public RenamingReportWriter(LogPrintStream param1, LicenseBannerPrinter param2, ProjectConfig param3) {
        super(param2);
        File v4 = param3.getBackupFile();
        if (v4 == null) return;
        try {
            if (param1.isVerboseEnabled()) {
                param1.println();
                param1.print("Creating renaming report ");
                param1.println(v4.getPath());
            }
            FileUtils.createParentDirectories(v4);
            this.writer = new PrintWriter(new FileWriter(v4));
            this.writeRunHeader("Renaming Report");
            return;
        }
        catch (IOException v5) {
            throw new DashOError("Error Opening Renaming Report File " + v4.getPath() + ". Error:" + v5, v5);
        }
    }

    public RenamingReportWriter(LogPrintStream param1, LicenseBannerPrinter param2, ProjectConfig param3, Map<String, Map<Integer, ClassInfo>> param4) {
        this(param1, param2, param3);
        this.sizeMap = param4;
    }

   public final void computeStatistics(Set<ClassInfo> param1, Set<AbstractMemberInfo> param2, List param3, ProjectConfig param4) {
      if (this.writer != null) {
         for (ClassInfo v6 : param1) {
            if (!AbstractPatternRule.matchesTypeList(param4.getNativeLibraryEntries(), v6)) {
               if (!param2.contains(v6)) {
                  param3.add("Added:         Class " + v6.getSimpleName());
               }

               for (AbstractMemberInfo v8 : v6.getFields()) {
                  if (!param2.contains(v8)) {
                     param3.add("Added:         " + v6.getSimpleName() + "." + v8.getOriginalName() + "(" + v8.getNestMember().getSimpleName() + ")");
                  }
               }

               for (AbstractMemberInfo var11 : v6.getMethods()) {
                  if (!param2.contains(var11)) {
                     param3.add("Added:         " + v6.getSimpleName() + " Field: " + var11.computeOriginalName());
                  }
               }
            }
         }

         this.printlnEmpty();
         this.println("Incremental Changes:");
         this.println(PRODUCT_BANNER);
         if (param3.isEmpty()) {
            this.println("none");
         } else {
            for (int var9 = 0; var9 < param3.size(); var9++) {
               this.println((String)param3.get(var9));
            }
         }

         this.printlnEmpty();
      }
   }

    public final void countMembers(Set<ClassInfo> param1) {
        if (this.writer != null) {
            this.collectEntries(param1);
            this.reset();
            this.finish();
            this.addAll();
        }
    }

   private final void collectEntries(Set<ClassInfo> param1) {
      HashSet v2 = new HashSet();
      HashSet v3 = new HashSet();

      for (ClassInfo v5 : param1) {
         var v6 = v5.getSimpleName();
         if (!v6.startsWith("com.preemptive.instrumentation.")) {
            this.membersByClass.put(v5, v5);

            for (BytecodeFieldModel v8 : v5.getMethods()) {
               this.fieldBucket.add(v8);
               v3.add(v8.getOriginalName() + v8.getDescriptorText());
            }

            for (BytecodeMethodModel var16 : v5.getFields()) {
               this.memberBucket.add(var16);
               if (!var16.isStatic() && !var16.isEmpty()) {
                  v2.add(var16.getOriginalName() + var16.getDescriptorText());
               }
            }

            var var15 = v5.getPackageName();
            if (var15 != null && !v6.equals(var15)) {
               this.classesByName.put(var15, v5);
               this.rowCount = Math.max(this.rowCount, var15.length());
            }

            if (this.sizeMap != null) {
               var var17 = this.sizeMap.get(v5.getBinaryName());
               if (var17 != null) {
                  for (ClassInfo v10 : var17.values()) {
                     for (BytecodeMethodModel v12 : v10.getFields()) {
                        if (!v12.isStatic() && !v12.isEmpty()) {
                           var v13 = v12.getOriginalName() + v12.getDescriptorText();
                           if (!v2.contains(v13)) {
                              this.memberBucket.add(v12);
                              v2.add(v13);
                           }
                        }
                     }

                     for (BytecodeFieldModel var19 : v10.getMethods()) {
                        var var20 = var19.getOriginalName() + var19.getDescriptorText();
                        if (!v3.contains(var20)) {
                           this.fieldBucket.add(var19);
                           v3.add(var20);
                        }
                     }
                  }
               }
            }
         }
      }

      this.rowCount = this.rowCount > 32 ? 32 : compareRows(this.rowCount, 8);
   }

    private final void reset() {
        if (this.classesByName.isEmpty()) {
            this.println("No classes renamed");
            return;
        }
        this.printlnKeyValue("New Name", this.rowCount);
        this.println(" Original Name");
        this.println(PRODUCT_BANNER);
        Iterator<String> v1 = this.classesByName.keySet().iterator();
        while (v1.hasNext()) {
            String v2 = v1.next();
            int v3 = v2.length();
            this.printlnKeyValue(v2, v3 <= this.rowCount ? this.rowCount : RenamingReportWriter.compareRows(v3, 8));
            this.printChar(' ');
            ClassInfo v4 = this.classesByName.get(v2);
            String v5 = v4.getModifiersText();
            if (v5.length() > 0) {
                this.print(v5);
                this.printChar(' ');
            }
            this.print(v4.getSimpleName());
            this.printlnEmpty();
        }
        this.println(PRODUCT_BANNER);
    }

    private final void finish() {
        Iterator v1 = this.membersByClass.keySet().iterator();
        while (v1.hasNext()) {
            this.addClass((ClassInfo)v1.next());
        }
        return;
    }

   private final void addClass(ClassInfo param1) {
      this.printlnEmpty();
      var v2 = param1.getSimpleName();
      var v3 = param1.getPackageName();
      if (v3 != null && this.classesByName.containsKey(v3)) {
         int v4 = v2.length();
         this.printlnKeyValue(v2, compareRows(v4, 8));
         this.print(" (");
         this.print(v3);
         this.printlnChar(')');
      } else {
         this.println(param1.getSimpleName());
      }

      this.println(LINE_SEPARATOR);
      Set<BytecodeMethodModel> var13 = this.getMembers(param1);
      if (var13.isEmpty()) {
         this.println("  No methods");
      } else {
         int v5 = 0;

         for (BytecodeMethodModel v7 : var13) {
            var v8 = v7.getOriginalName();
            var v9 = v7.getRenamedName();
            var v10 = v9 == null ? v8 : v9;
            v5 = Math.max(v5, v10.length());
         }

         v5 = v5 > 32 ? 32 : compareRows(v5, 4);

         for (BytecodeMethodModel var16 : var13) {
            var var17 = Modifier.toString(var16.getOriginalFlags());
            var var18 = var16.getOriginalName();
            var var19 = var16.getRenamedName();
            this.print("  ");
            var v11 = var19 == null ? var18 : var19;
            int v12 = v11.length();
            this.printlnKeyValue(v11, v12 <= v5 ? v5 : compareRows(v12, 4));
            this.printChar(' ');
            if (var17.length() > 0) {
               this.print(var17);
               this.printChar(' ');
            }

            this.print(var18);
            this.printChar('(');
            this.print(var16.getSimpleName());
            this.printlnChar(')');
         }
      }
   }

    private final void addAll() {
        if (this.fieldBucket.total <= 0 && this.memberBucket.total <= 0) {
            return;
        }
        this.printlnEmpty();
        this.println(PRODUCT_BANNER);
        this.fieldBucket.addRow("Fields");
        this.memberBucket.addRow("Methods");
    }

    private final Set<BytecodeMethodModel> getMembers(ClassInfo param1) {
        TreeSet<BytecodeMethodModel> v2 = new TreeSet<BytecodeMethodModel>(MEMBER_COMPARATOR);
        HashSet<String> v3 = new HashSet<String>();
        for (BytecodeMethodModel v5 : param1.getFields()) {
            if (v5.isStatic() || v5.isEmpty()) continue;
            v2.add(v5);
            v3.add(v5.getOriginalName() + v5.getDescriptorText());
        }
        if (this.sizeMap != null) {
            Map<Integer, ClassInfo> v4 = this.sizeMap.get(param1.getBinaryName());
            if (v4 != null) {
                for (ClassInfo v6 : v4.values()) {
                    for (BytecodeMethodModel v8 : v6.getFields()) {
                        if (v8.isStatic() || v8.isEmpty()) continue;
                        String v9 = v8.getOriginalName() + v8.getDescriptorText();
                        if (v3.contains(v9)) continue;
                        v2.add(v8);
                        v3.add(v9);
                    }
                }
            }
        }
        return v2;
    }

    private static int compareRows(int param0, int param1) {
        int v2 = param0 % param1;
        if (v2 != 0) {
            param0 = param0 + param1 - v2;
        }
        return param0;
    }

    private abstract class StatBucket<T> {
        public final LinkedList<StatEntry> entries = new LinkedList();
        public int total = 0;

        private StatBucket() {
        }

        public abstract void add(T var1);

        public final void addRow(String param1) {
            RenamingReportWriter.this.print("Number of ");
            RenamingReportWriter.this.print(param1);
            RenamingReportWriter.this.print(" : ");
            RenamingReportWriter.this.printlnInt(this.total);
            if (this.total <= 0) return;
            Collections.sort(this.entries, new Comparator<StatEntry>(){

                @Override
                public int compare(StatEntry param1, StatEntry param2) {
                    return param2.count - param1.count;
                }
            });
            int v2 = 1;
            int v3 = 0;
            for (StatEntry v5 : this.entries) {
                v2 = Math.max(v2, v5.name.length());
                if (++v3 < 10) continue;
            }
            for (StatEntry v5 : this.entries) {
                RenamingReportWriter.this.print("  Renamed to ");
                RenamingReportWriter.this.printlnKeyValue(v5.name, v2);
                RenamingReportWriter.this.print(" :");
                RenamingReportWriter.this.printIndentedPair(v5.count, 4);
                RenamingReportWriter.this.println(PERCENT_FORMAT.format((double)v5.count / (double)this.total));
                if ((v3 += -1) > 0) continue;
            }
            RenamingReportWriter.this.printlnEmpty();
        }

        public final void addNamed(String param1, String param2) {
            StatEntry v4;
            block3: {
                int v3;
                block2: {
                    block1: {
                        ++this.total;
                        if (param2 == null || param2.equals(param1)) break block1;
                        v3 = Collections.binarySearch(this.entries, param2);
                        if (v3 >= 0) break block2;
                        v4 = new StatEntry(param2);
                        this.entries.add(-v3 - 1, v4);
                        break block3;
                    }
                    return;
                }
                v4 = this.entries.get(v3);
            }
            ++v4.count;
        }

    }

    private static class StatEntry
    implements Comparable<String> {
        public final String name;
        public int count;

        public StatEntry(String param1) {
            this.name = param1;
        }

        @Override
        public int compareTo(String param1) {
            return this.name.compareTo(param1);
        }
    }
}
