package com.preemptive.dasho.engine;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;


import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.project.rules.IncludeJdkVersionMessage;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.app.JavaVersionProbe;
import com.preemptive.dasho.project.rules.LibraryRule;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.android.ManifestWrapper;
import com.preemptive.dasho.bytecode.asm.ModuleInfoScanner;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.rename.RenameRegistry;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LoadInputsTask
extends InjectionReport {
    private final ClassRepository classPool;
    private final JavaVersionProbe gradlePlugin;

    public LoadInputsTask(ProjectConfig param1, LogPrintStream param2, DashOClassPool param3, ClassRepository param4, JavaVersionProbe param5) {
        super(param1, param3, param2);
        this.classPool = param4;
        this.gradlePlugin = param5;
    }

    @Override
    public final void validateOptions() throws DashOException {
        boolean v1 = false;
        this.reportGradlePlugin();
        this.resolveInputPaths();
        this.annotationReport = new ManifestWrapper(this.configuration);
        if (!this.annotationReport.isEmpty() || this.project.isPathMapEnabled()) {
            this.addPublicEntryPoints();
            v1 = true;
        } else {
            this.addManifestEntryPoints();
        }
        this.validateModularPackage();
        DashoCommandRuntime.addRenamingRules();
        DashoCommandRuntime.applyGlobalOptions();
        this.reportUnusedChecks();
        if (!v1) {
            this.applyDefaultEntryPoints();
        }
        this.addPathMapClasses();
        DashoCommandRuntime.runTransforms();
        DashoCommandRuntime.verifyClassSet();
        DashoCommandRuntime.executeTransforms();
        DashoCommandRuntime.performPreChecks();
        List<ClassInfo> v2 = this.statistics.createDecrypters(this.configuration.getAllClassNames());
        this.configuration.addClasses(v2);
    }

    private final void validateModularPackage() throws DashOException {
        if (this.project.isPathMapEnabled()) {
            if (!this.project.isDebugBuild()) {
                throw new DashOException("Flattening hierarchy is not supported for a\n modularized package. Please set the renaming package option to \"Maintain hierarchy\".");
            }
            if (this.project.getProject().getClassPathEntries().size() > 1) {
                throw new DashOException("Multiple inputs are not accepted for a modularized package. Such a package should be a single input.");
            }
            if (this.project.getIncludePatternEntries().size() > 0) {
                throw new DashOException("Library entry points should not be specified in a project when an input is a modularized package.");
            }
        }
    }

    private final void reportGradlePlugin() {
        if (!TaskProgressReporter.isLicensed()) return;
        if (this.project.isOptimizationSafe()) {
            try {
                JavaVersionProbe.ProcessResult v1 = this.gradlePlugin.runCommand(this.project.getProjectName(), DashoCommandRuntime.logger.isEnabled());
                if (v1 == null) return;
                TaskProgressReporter.reportError(new IncludeJdkVersionMessage(v1.output, v1.durationMillis, v1.errorOutput, v1.exitCode));
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
    }

    public final void addManifestEntryPoints() throws DashOException {
        if (!this.logStream.isPrintStackTraces()) {
            this.logStream.printMessage(new InvalidInputException("No explicit entry points; following Main-Class entries in manifests"));
        }
        for (String v2 : this.annotationReport.getClassPathEntries()) {
            ClassInfo v3 = this.classPool.findClass(v2);
            boolean v4 = false;
            for (BytecodeMethodModel v6 : v3.getFields()) {
                if (!(v6.getOriginalName().equals("main") && (v6.getDescriptorText().isEmpty() || v6.getDescriptorText().equals("([Ljava/lang/String;)V")) || v6.isStatic() && v6.isPublic() && v6.getOriginalName().equals("main") && v6.getDescriptorText().equals("([Ljava/lang/String;)V"))) continue;
                DashoCommandRuntime.addMethodRule(this.unusedChecks, v3, v6, true, true);
                v4 = true;
                break;
            }
            if (v4) continue;
            this.logStream.printMessage(new UnsupportedFormatException("Main-Class: " + v3.getSimpleName() + " specified in the manifest did not contain the expected entry point: public static void main(java.lang.String[]). No method followed as an entry point."));
        }
    }

    public final void resolveInputPaths() throws DashOException {
        HashSet<ModuleInfoScanner> v1 = new HashSet<ModuleInfoScanner>();
        Iterator<ClassReferenceImpl> v2 = this.configuration.getLibraryPackages().iterator();
        while (true) {
            java.nio.file.Path v6;
            String v5;
            if (!v2.hasNext()) {
                this.project.setPathEntries(v1);
                return;
            }
            ClassReferenceImpl v3 = v2.next();
            File v4 = v3.getClassNode().getFile();
            if (v4.getName().contains(".jar")) {
                v5 = v4.getAbsolutePath();
            } else {
                v6 = this.project.getProjectFile().toPath();
                Path v7 = Paths.get(v4.toString(), new String[0]);
                Path v8 = v6.relativize(v7);
                Path v9 = v8.subpath(1, v8.getNameCount());
                v5 = v9.toString();
            }
            ModuleInfoScanner v10 = this.classPool.getConstantPoolClass(v3);
            v10.setModuleName(v5);
            v1.add(v10);
        }
    }

    public final void addPublicEntryPoints() throws DashOException {
        if (!this.logStream.isPrintStackTraces()) {
            this.logStream.printMessage(new InvalidInputException("No explicit entry points; following all public and protected members"));
        }
        Iterator<String> v1 = this.configuration.getPackages().iterator();
        while (true) {
            ClassInfo v3;
            if (v1.hasNext()) {
                String v2 = v1.next();
                if (ClassInfo.isInstrumentationName(v2) || v2.equals("module-info")) continue;
                v3 = this.classPool.findClass(v2);
                v3.incrementReferenceCount();
                if (this.applyPathMap(v3, v2)) {
                    v3.clearRenames();
                }
            } else {
                return;
            }
            this.unusedChecks.add(new LibraryRule(v3, 5, false, false));
            DashoCommandRuntime.addConstructorRule(v3, 5, true);
        }
    }

    public final boolean applyPathMap(ClassInfo param1, String param2) {
        RenameRegistry v3 = this.configuration.getConfig();
        if (v3 != null) {
            String v4 = this.configuration.getConfig().lookup(new ClassName(param2));
            if (v4 == null) {
                return false;
            }
            Set<ModuleInfoScanner> v5 = this.project.getPathMapKeys();
            for (ModuleInfoScanner v7 : v5) {
                String v8 = v7.getJarPath().toString();
                if (!v8.equals(v4)) continue;
                return v7.containsModule(param1);
            }
        }
        return false;
    }

    public final void applyDefaultEntryPoints() throws DashOException {
        switch (this.project.getAndroidConfig()) {
            case NONE: {
                for (String v5 : this.configuration.getPackages()) {
                    ClassInfo v6 = this.configuration.getClassByName(v5);
                    if (v6 != null && v6.isReferenced() || ClassInfo.isInstrumentationName(v5)) continue;
                    if (v6 != null) {
                        v6.incrementReferenceCount();
                    } else {
                        this.classPool.findClass(v5).incrementReferenceCount();
                    }
                }
                break;
            }
            case UNUSED_NON_PUBLIC: {
                for (String v2 : this.configuration.getPackages()) {
                    ClassInfo v3 = this.configuration.getClassByName(v2);
                    if (!((v3 == null || !v3.isReferenced()) && !ClassInfo.isInstrumentationName(v2) && Modifier.isPublic(this.configuration.getInputOptions().getEntryCount(v2)))) continue;
                    if (v3 != null) {
                        v3.incrementReferenceCount();
                    } else {
                        this.classPool.findClass(v2).incrementReferenceCount();
                    }
                }
                break;
            }
            case UNUSED:
            default:
                break;
        }
    }

    private final void addPathMapClasses() throws DashOException {
        Map<String, Map<Integer, ClassInfo>> v1 = this.configuration.getClassesByName();
        if (v1.isEmpty()) {
            return;
        }
        Set<String> v2 = this.configuration.getClassNames();
        Iterator<String> v3 = v1.keySet().iterator();
        while (v3.hasNext()) {
            ClassInfo v5;
            String v4 = v3.next();
            if (v2.contains(v4) || (v5 = this.configuration.getClassByName(v4)) != null) continue;
            this.classPool.findClass(v4);
        }
        return;
    }
}
