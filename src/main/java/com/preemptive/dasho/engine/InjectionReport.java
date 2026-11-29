package com.preemptive.dasho.engine;

import com.preemptive.dasho.project.model.AnnotationClassMethodEditor;
import com.preemptive.dasho.project.model.AnnotationModel;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.project.model.CheckLocationMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.engine.strings.InstrumentedClassLoader;
import com.preemptive.dasho.app.JavaVersionProbe;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.android.ManifestWrapper;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.ProjectItemProvider;
import com.preemptive.dasho.engine.resources.ResourceEncryptionOptions;
import com.preemptive.dasho.engine.strings.StringDecrypterConfigurator;
import com.preemptive.dasho.project.rules.TargetCondition;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.CustomEncryptionException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class InjectionReport {
    private static final String UNUSED_CHECKS_MESSAGE = "The following checks or check annotations were unused during injection. This may be caused by:" + HtmlTextUtils.LINE_SEPARATOR + "1. A method or class name has changed in source since the DashO project was configured," + HtmlTextUtils.LINE_SEPARATOR + "2. The injection site will be removed by unused class removal, or" + HtmlTextUtils.LINE_SEPARATOR + "3. The injection site is not being processed because of global processing exclusions." + HtmlTextUtils.LINE_SEPARATOR + HtmlTextUtils.LINE_SEPARATOR;
    private static final String UNUSED_ANNOTATIONS_MESSAGE = "The following annotations were unused during injection. This may be caused by:" + HtmlTextUtils.LINE_SEPARATOR + "1. A method or class name has changed in source since the DashO project was configured," + HtmlTextUtils.LINE_SEPARATOR + "2. Information was associated with a class or method but not used by any injections, or" + HtmlTextUtils.LINE_SEPARATOR + "3. Information provided by an annotation was superseded by another annotation." + HtmlTextUtils.LINE_SEPARATOR + HtmlTextUtils.LINE_SEPARATOR;
    public final List<TargetCondition> unusedChecks = new ArrayList<TargetCondition>();
    public final ProjectConfig project;
    public final DashOClassPool configuration;
    public final LogPrintStream logStream;
    public ManifestWrapper annotationReport;
    public final StringDecrypterConfigurator statistics;
    private final List<UnusedAnnotationInfo> unusedAnnotations = new ArrayList<UnusedAnnotationInfo>();

    public static InjectionReport create(ProjectConfig param0, LogPrintStream param1, DashOClassPool param2, ClassRepository param3) {
        assert (param0 != null);
        if (param0.isMappingDisabled()) {
            return new ResourceEncryptionOptions(param0, param2, param1);
        }
        return new LoadInputsTask(param0, param1, param2, param3, new JavaVersionProbe(PlatformUtils.getInstance()));
    }

    public InjectionReport(ProjectConfig param1, DashOClassPool param2, LogPrintStream param3) {
        this.project = param1;
        this.configuration = param2;
        this.logStream = param3;
        this.statistics = new StringDecrypterConfigurator(param1, param3, param2.getConfig());
        this.collectUnusedAnnotations(param1);
    }

    public final List<TargetCondition> getUnusedChecks() {
        return this.unusedChecks;
    }

    public StringDecrypterConfigurator getStatistics() {
        return this.statistics;
    }

    public abstract void validateOptions() throws DashOException;

    public void reportUnusedChecks() throws DashOException {
        if (!this.statistics.isEmptyConfig()) {
            return;
        }
        ClassInfo[] v1 = this.statistics.generateCipherImplementations();
        for (int v82 = 0; v82 < v1.length; ++v82) {
            ClassInfo v5 = v1[v82];
            Iterator<BytecodeMethodModel> v6 = v5.getFields().iterator();
            while (v6.hasNext()) {
                BytecodeMethodModel v7 = v6.next();
                DashoCommandRuntime.processFieldRule(v5, v7);
            }
        }
        if (!this.statistics.hasConfiguredDecrypters()) return;
        if (!this.project.isClassPoolReady()) return;
        ClassRepository v2 = DashoCommandRuntime.getClassRepository();
        InstrumentedClassLoader v32;
        try {
            v32 = this.statistics.decompile(v2);
            if (!v32.isInstrumented()) return;
        }
        catch (CustomEncryptionException v83) {
            throw new DashOError("Unable to setup custom cipher: " + v83.getLocalizedMessage(), v83);
        }
        DashoCommandRuntime.processFieldRule(v32.getClassModel(), v32.getMember());
    }

    private final void collectUnusedAnnotations(ProjectConfig param1) {
        if (!param1.isVerificationEnabled()) {
            return;
        }
        Iterator<?> v2 = param1.getRegisteredClassEntries().iterator();
        while (v2.hasNext()) {
            ClassModel<?> v3 = (ClassModel<?>)v2.next();
            this.collectFromRule(v3);
        }
        return;
    }

   private final void collectFromRule(ClassModel param1) {
      var v2 = (param1.isInterface() ? "(regex) " : "") + param1.toString();
      if (param1 instanceof ProjectItemProvider) {
         for (AnnotationModel v4 : ((ProjectItemProvider)param1).getAnnotations()) {
            this.unusedAnnotations.add(new UnusedAnnotationInfo(v4, v2));
         }
      }

      for (Object var10 : param1.getEntries()) {
         var v5 = v2 + "." + var10.toString();
         if (var10 instanceof AnnotationClassMethodEditor) {
            var var11 = (AnnotationClassMethodEditor)var10;

            for (AnnotationModel v8 : var11.getAnnotations()) {
               this.unusedAnnotations.add(new UnusedAnnotationInfo(v8, v5));
            }
         } else if (var10 instanceof CheckLocationMethodModel) {
            var v6 = (CheckLocationMethodModel)var10;
            this.unusedAnnotations.add(new UnusedAnnotationInfo(v6, v6.getMemberReference().getDisplayName(), v5));
         }
      }
   }

   public void printReport() {
      var v1 = new StringBuilder();
      var v2 = new StringBuilder();

      for (UnusedAnnotationInfo v4 : this.unusedAnnotations) {
         if (!v4.isUnused()) {
            var v5 = v4.isMethodLevel() ? v2 : v1;
            v5.append("    ").append(v4.getName()).append(": ").append(v4.getDescription()).append(HtmlTextUtils.LINE_SEPARATOR);
         }
      }

      if (v1.length() > 0) {
         this.logStream.printMessage(new UnsupportedFormatException(UNUSED_ANNOTATIONS_MESSAGE + v1.toString()));
      }

      if (v2.length() > 0) {
         throw new DashOError(UNUSED_CHECKS_MESSAGE + v2.toString());
      }
   }

    private static class UnusedAnnotationInfo {
        private final TaskStatus node;
        private final String reason;
        private final String memberName;

        public UnusedAnnotationInfo(TaskStatus param1, String param2) {
            this(param1, null, param2);
        }

        public UnusedAnnotationInfo(TaskStatus param1, String param2, String param3) {
            this.node = param1;
            this.reason = param2;
            this.memberName = param3;
            param1.clearConfigured();
        }

        public boolean isUnused() {
            return this.node.isConfigured();
        }

        public String getName() {
            String string;
            if (this.reason == null) {
                string = this.node.getName();
                return string;
            }
            string = this.reason;
            return string;
        }

        public String getDescription() {
            return this.memberName;
        }

        public boolean isMethodLevel() {
            return this.node.isCancelled();
        }
    }
}
