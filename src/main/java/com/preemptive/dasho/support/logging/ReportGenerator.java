package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.bytecode.attributes.AttributeSelection2;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.bytecode.attributes.DebugInfoConfig;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.TargetCondition;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class ReportGenerator
extends RunLogWriter {
    private static final String reportTitle;
    private static final String outputPath;
    private static final NumberFormat percentFormat;
    private final ProjectConfig logStream;
    private int removedClassCount;
    private int removedMethodCount;
    private int removedFieldCount;
    private int removedConstantCount;
    private int entryPointCount;
    private int copiedFileCount;
    private int dynamicallyLoadedCount;
    private int bypassFlag;
    private transient ClassInfo analysisResult = null;

    public ReportGenerator(LicenseBannerPrinter param1, ProjectConfig param2, LogPrintStream param3) {
        super(param1);
        this.logStream = param2;
        File v4 = param2.getApkOutputFile();
        if (v4 == null) return;
        try {
            if (DashoCommandRuntime.logger.isVerboseEnabled()) {
                DashoCommandRuntime.logger.println();
                DashoCommandRuntime.logger.print("Creating report ");
                DashoCommandRuntime.logger.println(v4.getPath());
            }
            FileUtils.createParentDirectories(v4);
            this.writer = new PrintWriter(new FileWriter(v4));
            this.writeRunHeader("Report");
            return;
        }
        catch (IOException v5) {
            throw new DashOError("Error Opening Report File " + v4.getPath() + ".", v5);
        }
    }

    public final void writeEntryPoints(Set<String> param1, Collection<ClassName> param2) {
        if (this.writer != null) {
            if (!param1.isEmpty()) {
                this.writeSectionTitle("NOTE:");
                for (String string : param1) {
                    this.println(string);
                }
            }
            if (param2 != null && param2.size() > 0) {
                this.writeSectionTitle("Dynamically-loaded classes");
                for (ClassName className : param2) {
                    this.println(className.getDottedName());
                }
            }
        }
    }

    private final void writeSectionTitle(String param1) {
        this.printlnEmpty();
        this.println(param1);
        this.println(LINE_SEPARATOR);
    }

    public final void writeHeader() {
        if (this.writer != null) {
            this.printlnEmpty();
            this.printlnKeyValue("Statistics", 10);
            this.printKeyValue("In", 8);
            this.printKeyValue("Out", 8);
            this.printKeyValue("Change", 8);
            this.printlnEmpty();
            this.println(LINE_SEPARATOR);
            this.writeStatisticsRow("Classes", this.removedClassCount + this.removedMethodCount, this.removedClassCount);
            this.writeStatisticsRow("Methods", this.removedFieldCount, this.copiedFileCount);
            this.writeStatisticsRow("Fields", this.removedConstantCount, this.dynamicallyLoadedCount);
            this.writeStatisticsRow("Constants", this.entryPointCount, this.bypassFlag);
        }
    }

    private final void writeStatisticsRow(String param1, int param2, int param3) {
        this.printlnKeyValue(param1, 10);
        this.printIndentedPair(param2, 8);
        this.printIndentedPair(param3, 8);
        if (param2 == 0 && param3 != 0) {
            this.printKeyValue("100.0%", 8);
        } else if (param2 == param3) {
            this.printKeyValue("0.0%", 8);
        } else {
            this.printKeyValue(percentFormat.format((double)(param3 - param2) / (double)param2), 8);
        }
        this.printlnEmpty();
    }

   public final void writeFooter() {
      if (this.writer != null) {
         this.printlnEmpty();
         this.println("Removal Options:");
         this.print("\t");
         switch (this.logStream.getAndroidConfig()) {
            case NONE:
               this.println("Remove no classes");
               break;
            case UNUSED:
               this.println("Remove all unused classes");
               break;
            case UNUSED_NON_PUBLIC:
               this.println("Remove all unused non-public classes");
               break;
            default:
               throw new IllegalArgumentException();
         }

         this.print("\t");
         switch (this.logStream.getPlatformConfig()) {
            case NONE:
               this.println("Remove no methods/fields");
               break;
            case UNUSED:
               this.println("Remove all unused methods/fields");
               break;
            case UNUSED_NON_PUBLIC:
               this.println("Remove all unused non-public methods/fields");
               break;
            default:
               throw new IllegalArgumentException();
         }

         this.print("\t");
         var v1 = this.logStream.getMappingConfig();
         if (v1.isNoneSelected()) {
            this.println("Remove no debugging information");
         } else if (v1.isAllSelected()) {
            this.println("Remove all debugging information");
         } else {
            this.print("Remove debugging information - ");
            this.println(v1.toString());
         }

         this.print("\t");
         var v2 = this.logStream.getNamingConfig();
         if (v2.isNoneSelected()) {
            this.println("Remove no attributes");
         } else if (v2.isAllSelected()) {
            this.println("Remove all attributes");
         } else {
            this.print("Remove attributes - ");
            this.println(v2.toString());
         }
      }
   }

   public final void writeRemovedClasses(List<TargetCondition> param1) {
      if (this.writer != null) {
         this.println("Entry Points:");
         Collections.sort(param1);
         ClassInfo v2 = null;

         for (TargetCondition v4 : param1) {
            ClassInfo v5 = v4.getTarget();
            if (v5 != v2) {
               v2 = v5;
               this.print("\t");
               String v6 = v5.getModifiersText();
               if (v6.length() > 0) {
                  this.print(v6);
                  this.print(" ");
               }

               this.println(v5.getSimpleName());
            }

            this.print("\t");
            this.print("\t");
            this.println(v4.toString());
         }
      }
   }

    public void writeOptions(List<String> param1) {
        if (this.writer == null || this.logStream.getAndroidConfig() == UnusedMemberMode.NONE) return;
        this.printlnEmpty();
        this.println("Removed Classes:");
        if (param1.isEmpty()) {
            this.println("None");
            return;
        } else {
            this.removedMethodCount = param1.size();
            for (String v3 : param1) {
                this.print("\t");
                this.println(v3.replace('/', '.'));
            }
        }
    }

    public final void writeChangeRow(ClassInfo param1, int param2, int param3) {
        if (this.writer != null) {
            this.analysisResult = null;
            ++this.removedClassCount;
            this.removedConstantCount += param2;
            this.removedFieldCount += param3;
            this.entryPointCount += param1.getInnerClassCount();
        }
    }

    private final void writeStatistics(ClassInfo param1) {
        StringBuilder v2;
        if (param1 != this.analysisResult) {
            v2 = new StringBuilder(param1.getGenericSignature());
            if (v2.length() > 0) {
                v2.append(' ');
            }
        } else {
            return;
        }
        v2.append(param1.getSimpleName());
        this.writeSectionTitle(v2.toString());
        this.analysisResult = param1;
    }

    public final void writeIndent(int param1) {
        if (this.writer != null) {
            this.bypassFlag += param1;
        }
    }

    public final void writeRemovalOption(BytecodeMethodModel param1) {
        if (this.writer != null) {
            ++this.copiedFileCount;
        }
    }

    public final void writeAttributeOption(BytecodeMethodModel param1) {
        if (this.writer != null) {
            this.writeStatistics(param1.ownerClass);
            this.print("\t");
            this.print(param1.getNameWithPrefix(false));
            this.println(" - removed");
        }
    }

    public final void writeMethodOption(BytecodeFieldModel param1) {
        if (this.writer != null) {
            ++this.dynamicallyLoadedCount;
        }
    }

    public final void writeFieldOption(BytecodeFieldModel param1) {
        if (this.writer != null) {
            this.writeStatistics(param1.ownerClass);
            this.print("\t");
            this.print(param1.getName(false));
            this.println(" - removed");
        }
    }

    public final void openReport() {
        this.print("Bypass is enabled.  No processing is being performed.");
    }

    public final void writeCopiedFiles(int param1) {
        if (param1 == 1) {
            this.print("1 file copied.");
        } else {
            this.print(param1 + " files copied.");
        }
    }

    static {
        percentFormat = new DecimalFormat("##0.0%");
        outputPath = " - removed";
        reportTitle = "\t";
    }
}
