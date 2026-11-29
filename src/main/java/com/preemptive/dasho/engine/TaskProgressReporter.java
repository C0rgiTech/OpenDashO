package com.preemptive.dasho.engine;

import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.android.AndroidBuildVariantsMessage;
import com.preemptive.dasho.android.AndroidGradleBuildMessage;
import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.support.logging.BuildFailedMessage;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.model.FieldTypeProperty;
import com.preemptive.dasho.android.GradleBuildMessage;
import com.preemptive.dasho.support.logging.InjectionTimesMessage;
import com.preemptive.dasho.support.logging.InputLoadMessage;
import com.preemptive.dasho.support.logging.InstrumentationAnnotationsMessage;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ObfuscationEntry;
import com.preemptive.dasho.support.logging.ObfuscationTimesMessage;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.text.TextAndEscape;
import java.util.EmptyStackException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Stack;

public class TaskProgressReporter {
    private static Stack<TaskPhase> phaseStack = new Stack();
    private static int warningCount;
    private static long startTime;
    private static boolean cancelled;
    private static String currentClass;
    private static long elapsedTime;
    private static Set<String> processedClasses;
    private static long phaseStartTime;
    private static long analysisTime;
    private static boolean instrumented;
    private static boolean running;
    private static boolean failed;
    private static String lastMessage;
    private static long renamingTime;
    private static Set<String> reportedClasses;
    private static long optimizationTime;
    private static long encryptionTime;
    private static boolean finished;
    private static boolean signed;
    private static final Set<Messages> enabledTypes;
    public static final boolean debug = !TaskProgressReporter.class.desiredAssertionStatus();

    public static boolean isLicensed() {
        return AnalyticsEventSender.isOptedIn();
    }

    public static void reset() {
        TaskProgressReporter.onAnalysisStart();
        warningCount = 0;
        startTime = 0L;
        failed = false;
        cancelled = false;
        lastMessage = null;
        currentClass = null;
        renamingTime = 0L;
        elapsedTime = 0L;
        reportedClasses.clear();
        processedClasses.clear();
        phaseStartTime = 0L;
        optimizationTime = 0L;
        analysisTime = 0L;
        encryptionTime = 0L;
        signed = false;
        finished = false;
        instrumented = false;
        phaseStack.clear();
        phaseStack.push(TaskPhase.OTHER);
        running = false;
    }

    public static void startObfuscation() {
        TaskProgressReporter.reportWarning(new ObfuscationTimesMessage());
        TaskProgressReporter.log("Obfuscation starting...", new Object[0]);
        running = true;
    }

    public static boolean finishObfuscation() {
        block7: {
            if (running) {
                TaskProgressReporter.flushReport();
            }
            try {
                TaskPhase v0 = phaseStack.pop();
                if (v0 == TaskPhase.OTHER && phaseStack.empty()) break block7;
            }
            catch (EmptyStackException v0) {
                if (!debug) {
                    throw new AssertionError((Object)"Build ended with state stack empty");
                }
                boolean v1 = false;
                phaseStack.clear();
                return v1;
            }
            catch (Throwable v2) {
                phaseStack.clear();
                throw v2;
            }
            if (!debug) {
                throw new AssertionError((Object)"Build ended in improper state");
            }
            boolean v1 = false;
            phaseStack.clear();
            return false;
        }
        boolean v1 = true;
        phaseStack.clear();
        return true;
    }

    public static void cancel() {
        TaskProgressReporter.reportError(new BuildFailedMessage(TaskProgressReporter.getCurrentPhase()));
    }

    public static boolean startPhase(TaskPhase param0) {
        if (param0 == null || param0 == TaskPhase.OTHER || TaskProgressReporter.getCurrentPhase() == null) {
            return false;
        }
        phaseStack.push(param0);
        return true;
    }

    public static boolean isRunning() {
        TaskPhase v0 = TaskProgressReporter.getCurrentPhase();
        if (v0 == null) return false;
        if (v0 == TaskPhase.OTHER) {
            return false;
        }
        try {
            phaseStack.pop();
            return true;
        }
        catch (EmptyStackException emptyStackException) {
            return false;
        }
    }

    public static boolean endPhase(TaskPhase param0) {
        assert (TaskProgressReporter.getCurrentPhase() == param0) : "Tried to end a stage that wasn't active. Current:" + (Object)((Object)TaskProgressReporter.getCurrentPhase()) + " ToRemove:" + (Object)((Object)param0);
        return TaskProgressReporter.isRunning();
    }

    public static TaskPhase getCurrentPhase() {
        if (phaseStack.empty()) {
            return null;
        }
        TaskPhase taskPhase = phaseStack.peek();
        return taskPhase;
    }

    public static void reportError(Messages param0) {
        if (param0.isOncePerBuild()) {
            if (!enabledTypes.contains(param0)) {
                enabledTypes.add(param0);
                if (param0.hasProperties()) {
                    AnalyticsEventSender.trackPageView(param0.getName(), param0.getProperties());
                }
            }
        } else {
            if (param0.isExtended()) {
                throw new IllegalArgumentException("Extended feature reported as feature tick");
            }
            if (param0.hasProperties()) {
                AnalyticsEventSender.trackPageView(param0.getName(), param0.getProperties());
            }
        }
    }

    public static void reportWarning(Messages param0) {
        if (!param0.isExtended()) {
            throw new IllegalArgumentException("Attempted to start a feature tick");
        }
        AnalyticsEventSender.trackState(param0.getName(), param0.getProperties());
    }

    public static void reportInfo(Messages param0) {
        if (!param0.isExtended()) {
            throw new IllegalArgumentException("Attempted to stop a feature tick");
        }
        AnalyticsEventSender.trackAppStart(param0.getName(), param0.getProperties());
    }

    public static void reportDebug(Messages param0) {
        AnalyticsEventSender.trackUser(param0.getName(), param0.getProperties());
    }

    public static void onAnalysisStart() {
        enabledTypes.clear();
    }

    public static void onAnalysisEnd() {
        TaskProgressReporter.reportWarning(new InputLoadMessage());
    }

    public static void onClassesLoaded(long param0, ClassName param2) {
        ++warningCount;
        startTime += param0;
    }

    public static void onRemovalStart() {
        InputLoadMessage v0 = new InputLoadMessage(warningCount, startTime);
        TaskProgressReporter.log("Input Ended: " + v0.getProperties(), new Object[0]);
        TaskProgressReporter.reportInfo(v0);
    }

    public static void onRemovalEnd() {
        TaskProgressReporter.reportWarning(new InjectionTimesMessage());
    }

    public static void onArchiveStart(ClassName param0) {
        assert (param0 != null) : "null class name in instrumentation start";
        if (debug || !cancelled) {
            cancelled = true;
            instrumented = false;
            currentClass = param0.getInternalName().intern();
            elapsedTime = System.nanoTime();
            return;
        }
        throw new AssertionError((Object)"There is already an instrumentation running!");
    }

    public static void onArchiveDone(ClassName param0, long param1, boolean param3) {
        String v4 = param0.getInternalName().intern();
        assert (currentClass == v4) : "Instrumentation ended incorrectly";
        currentClass = null;
        cancelled = false;
        long v5 = System.nanoTime() - elapsedTime;
        phaseStartTime += v5;
        elapsedTime = 0L;
        if ((instrumented |= param3) && !processedClasses.contains(v4)) {
            processedClasses.add(v4);
            analysisTime += param1;
            return;
        }
    }

    public static void onRenameStart() {
        InjectionTimesMessage v0 = new InjectionTimesMessage(phaseStartTime, processedClasses.size(), analysisTime);
        TaskProgressReporter.log("Instrumentation Ended: " + v0.getProperties(), new Object[0]);
        TaskProgressReporter.onEncryptionEnd();
        TaskProgressReporter.reportInfo(v0);
    }

    public static void onOptimizationStart() {
        signed = true;
        instrumented = true;
    }

    public static void onEncryptionStart() {
        finished = true;
        instrumented = true;
    }

    private static void onEncryptionEnd() {
        InstrumentationAnnotationsMessage v0 = new InstrumentationAnnotationsMessage(finished, signed);
        TaskProgressReporter.reportError(v0);
        TaskProgressReporter.log("Annotations: " + ((Messages)v0).getProperties(), new Object[0]);
    }

    public static void onClassStart(ClassInfo param0) {
        assert (!failed) : "There is already an obfuscation running!";
        failed = true;
        lastMessage = param0 == null ? null : param0.getOriginalName().intern();
        renamingTime = System.nanoTime();
    }

    public static void onClassDone(ClassInfo param0, boolean param1) {
        String v2;
        String string = v2 = param0 == null ? null : param0.getOriginalName().intern();
        assert (lastMessage == v2) : "Task ended incorrectly";
        lastMessage = null;
        failed = false;
        long v3 = System.nanoTime() - renamingTime;
        optimizationTime += v3;
        renamingTime = 0L;
        if (param1) return;
        if (param0 == null) {
            return;
        }
        reportedClasses.add(v2);
    }

    public static void onMethodProcessed(ClassInfo param0, int param1) {
        String v2 = param0.getOriginalName();
        boolean v3 = reportedClasses.contains(v2);
        if (v3) {
            encryptionTime += (long)param1;
        }
        TaskProgressReporter.log(" %1$s %3$ ,9d bytes written: %4$s", v3 ? "*" : " ", "DUMMY", param1, param0);
    }

    private static void flushReport() {
        ObfuscationTimesMessage v0 = new ObfuscationTimesMessage(optimizationTime, reportedClasses.size(), encryptionTime);
        TaskProgressReporter.log("Obfuscation ended: " + v0.getProperties(), new Object[0]);
        assert (!reportedClasses.contains(null)) : "Changed classes contains null";
        TaskProgressReporter.reportInfo(v0);
    }

    public static void onSigningStart() {
        if (System.getProperty("dasho.company", "").equals("PreEmptive Solutions")) {
            TaskProgressReporter.reportError(Messages.BUILD_FROM_ANT);
            return;
        }
        switch (System.getProperty("dasho_plugin", "")) {
            case "Android_Gradle": {
                TaskProgressReporter.reportError(new AndroidGradleBuildMessage(PluginVersion.latest(), PluginVersion.current()));
                AndroidBuildVariantsMessage v2 = new AndroidBuildVariantsMessage(System.getProperty("dagp_variants"));
                if (!v2.isParsed()) return;
                TaskProgressReporter.reportError(v2);
                return;
            }
            case "Ant": {
                TaskProgressReporter.reportError(Messages.BUILD_FROM_ANT);
                return;
            }
            case "Gradle": {
                TaskProgressReporter.reportError(new GradleBuildMessage(PluginVersion.latest(), PluginVersion.minimum()));
                return;
            }
        }
    }

    public static void onRuleApplied(BuildContext param0, boolean param1) {
        AnalyticsEventSender.setLastError((param1 ? "Advanced " : "Multi-location ") + param0.getDisplayName() + " saved");
    }

    public static void onRuleAdded(BuildContext param0) {
        AnalyticsEventSender.setLastError("Add " + param0.getDisplayName());
    }

    public static void onRuleRemoved(BuildContext param0) {
        AnalyticsEventSender.setLastError("Edit " + param0.getDisplayName());
    }

    public static void onRuleSkipped(BuildContext param0) {
        AnalyticsEventSender.setLastError("Delete " + param0.getDisplayName());
    }

    public static void onProjectLoaded(ProjectConfig param0) {
        boolean v1 = false;
        boolean v2 = false;
        for (ClassModel<?> v5 : param0.getAnnotationEntryEntries()) {
            if (!v5.getAnnotations().isEmpty()) {
                v1 = true;
            }
            if (!v5.getAttributes().isEmpty()) {
                v1 = true;
            }
        }
        for (ObfuscationEntry v6 : param0.getMappingExclusionEntries()) {
            if (!v6.getRuleKind().getSupertype().isEmpty()) {
                v2 = true;
            }
            if (v6.getAnnotations().isEmpty()) continue;
            v1 = true;
        }
        for (TextAndEscape v7 : param0.getLibraryEntries()) {
            if (v7.escapeSource().isEmpty()) continue;
            v1 = true;
        }
        if (v1) {
            TaskProgressReporter.reportError(Messages.ANNOTATION_RULES_USED);
        }
        if (!v2) return;
        TaskProgressReporter.reportError(Messages.SUPERTYPE_RULES_USED);
    }

    private static void log(String param0, Object ... param1) {
        if (DashoCommandRuntime.logger == null || !DashoCommandRuntime.logger.isEnabled()) {
            return;
        }
        DashoCommandRuntime.logger.print("[DEBUG] ");
        DashoCommandRuntime.logger.printf(param0, param1);
        DashoCommandRuntime.logger.println();
    }

    static {
        processedClasses = new HashSet<String>();
        reportedClasses = new HashSet<String>();
        enabledTypes = new HashSet<Messages>();
    }

    public static enum TaskPhase {
        OTHER("Other"),
        ANALYSIS("Analysis"),
        INSTRUMENTATION("Instrumentation"),
        TRY_CATCH_DEFINITIONS("Try/Catch: Adding Exception Definitions"),
        COMMIT("Commit"),
        REMOVAL_UNUSED("Removal: Unused"),
        RENAMING("Renaming"),
        ANDROID_MANIFEST("Android: Modifying Manifest"),
        STRING_ENCRYPTION_DECRYPTERS("String Encryption: Adding Decrypters"),
        OPTIMIZATION_MAKE_FINAL("Optimization: Make Final"),
        OPTIMIZATION_MAKE_PUBLIC("Optimization: Make Public"),
        OPTIMIZATION_MAKE_SYNTHETIC("Optimization: Make Synthetic"),
        OPTIMIZATION("Optimization"),
        SPLITTING_CONTROL_FLOW("Spitting Control Flow"),
        BASIC_CONTROL_FLOW("Basic Control Flow"),
        TRY_CATCH("Try/Catch"),
        STRING_ENCRYPTION("String Encryption"),
        REMOVAL_METHOD_CALLS("Removal: Method Calls"),
        PREVERIFIER("Preverifier"),
        SIGNING("Signing"),
        WATERMARKING("Watermarking"),
        RESOURCE_ENCRYPTION("Resource Encryption");

        private final String displayName;

        private TaskPhase(String param3) {
            this.displayName = param3;
        }

        public static String accessDisplayName(TaskPhase param0) {
            if (param0 == null) {
                return "Unknown";
            }
            return param0.displayName;
        }
    }
}
