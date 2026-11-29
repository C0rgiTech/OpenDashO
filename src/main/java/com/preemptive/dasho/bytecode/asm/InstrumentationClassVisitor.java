package com.preemptive.dasho.bytecode.asm;

import com.preemptive.annotation.instrumentation.DebugEnabledCheck;
import com.preemptive.annotation.instrumentation.DebugEnabledResponse;
import com.preemptive.annotation.instrumentation.DebuggingCheck;
import com.preemptive.annotation.instrumentation.DebuggingResponse;
import com.preemptive.annotation.instrumentation.TamperCheck;
import com.preemptive.annotation.instrumentation.TamperResponse;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.project.model.AnnotationModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.FeatureSettings;
import com.preemptive.dasho.engine.InstrumentationAnnotationRegistry;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.validation.ModeFlags;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.ProjectItemProvider;
import com.preemptive.dasho.project.rules.ProjectItemVisitor;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.project.rules.ScopeSymbolTable;
import com.preemptive.dasho.engine.protection.ShelfLifeTransformFactory;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.TransformerProvider;
import com.preemptive.exception.DashOError;
import java.beans.Introspector;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

public class InstrumentationClassVisitor
extends ClassVisitor
implements SupertypeAware,
ProjectItemVisitor {
    public static final Set<String> EXCLUDED_CHECK_NAMES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(DebugEnabledCheck.class.getSimpleName(), DebugEnabledResponse.class.getSimpleName(), DebuggingCheck.class.getSimpleName(), DebuggingResponse.class.getSimpleName(), TamperCheck.class.getSimpleName(), TamperResponse.class.getSimpleName())));
    private final LogPrintStream logStream;
    private final ClassVisitor delegate;
    private final ProjectConfig project;
    private final FeatureSettings annotationVisitor = new FeatureSettings(null);
    private final PropertyResolver checkVisitor;
    private final ShelfLifeTransformFactory transformerProvider;
    private ScopeSymbolTable annotationFilter = new InstrumentationAnnotationRegistry();
    private boolean interfaceFlag;
    private ClassName lastUnusedAnnotation;
    private int transformCount;
    private String className;
    private final List<AbstractPatternRule> transformContexts = new ArrayList<AbstractPatternRule>();
    private boolean checkAllMethods = true;
    private final ModeFlags annotationIndex;

    public static ClassTransformer2 create(final LogPrintStream param0, final ProjectConfig param1) {
        return new ClassTransformer2(){

            @Override
            public boolean isEnabled() {
                return true;
            }

            @Override
            public void startTransform() {
                super.startTransform();
                TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.INSTRUMENTATION);
            }

            @Override
            public void endTransform() {
                super.endTransform();
                TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.INSTRUMENTATION);
            }

            @Override
            public ClassVisitor wrapClassVisitor(ClassVisitor param12) {
                return new InstrumentationClassVisitor(param0, param1, param12, new TransformerProvider());
            }
        };
    }

    public InstrumentationClassVisitor(LogPrintStream param1, ProjectConfig param2, ClassVisitor param3, ShelfLifeTransformFactory param4) {
        super(589824, param3);
        this.logStream = param1;
        this.delegate = param3;
        this.project = param2;
        this.annotationIndex = new ModeFlags(param2);
        this.checkVisitor = new PropertyResolver(param2.getClassPool(), PlatformUtils.getInstance());
        this.annotationVisitor.setDefaults(param2.getProjectProperties());
        this.transformerProvider = param4;
    }

    @Override
    public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
        super.visit(param1, param2, param3, param4, param5, param6);
        this.interfaceFlag = Modifier.isInterface(param2);
        this.lastUnusedAnnotation = new ClassName(param3);
        this.transformCount = param2;
        this.className = this.lastUnusedAnnotation.getSimpleName();
        this.checkVisitor.setProperty("CLASS_NAME", this.lastUnusedAnnotation.getDottedName());
        this.checkVisitor.setProperty("CLASS_SIMPLENAME", this.className);
        String v7 = this.lastUnusedAnnotation.getPackageName();
        this.checkVisitor.setProperty("CLASS_PACKAGE", v7.equals("+") ? "" : v7 + ".");
    }

    @Override
    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        ClassName v3 = ClassName.fromDescriptor(param1);
        if (this.annotationFilter.isInstrumentationAnnotation(v3)) {
            if (this.annotationIndex.isPrimary()) {
                this.annotationFilter.checkAnnotationOnClass(v3, this.lastUnusedAnnotation);
            }
            if (!this.interfaceFlag) {
                ClassAnnotationVisitor classAnnotationVisitor;
                classAnnotationVisitor = new ClassAnnotationVisitor(param1, this.annotationVisitor, this.annotationIndex.isPrimary(), this.annotationIndex.isSecondary() ? null : super.visitAnnotation(param1, param2));
                return classAnnotationVisitor;
            }
        } else {
            return super.visitAnnotation(param1, param2);
        }
        throw new DashOError(this.lastUnusedAnnotation + " : " + param1.substring(1, param1.length() - 1).replace('/', '.') + " on interface is not supported");
    }

    @Override
    public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
        boolean v62;
        if (this.checkAllMethods) {
            this.checkAllMethods = false;
            AbstractPatternRule.addMatches(this.project.getRegisteredClassEntries(), this, this);
        }
        this.checkVisitor.setProperty("METHOD_NAME", (v62 = JvmNameConstants.isConstructorName(param2)) ? this.className : param2);
        this.checkVisitor.setProperty("PROP_NAME", v62 ? this.className : InstrumentationClassVisitor.normalizeName(param2));
        MethodVisitor v7 = super.visitMethod(param1, param2, param3, param4, param5);
        return new InstrumentedMethodVisitor(this.logStream, this.project, this, this.delegate, v7, param1, param2, param3, this.transformerProvider, this.transformContexts, this.annotationVisitor, this.checkVisitor);
    }

    @Override
    public String getName2() {
        if (this.lastUnusedAnnotation == null) {
            return null;
        }
        return this.lastUnusedAnnotation.getDottedName();
    }

    @Override
    public int getSize() {
        return this.transformCount;
    }

    @Override
    public void addTransformContext(AbstractPatternRule param1) {
        block4: {
            block3: {
                this.transformContexts.add(param1);
                if (!(param1 instanceof ProjectItemProvider)) break block3;
                ProjectItemProvider v2 = (ProjectItemProvider)((Object)param1);
                for (AnnotationModel v4 : v2.getAnnotations()) {
                    if (!EXCLUDED_CHECK_NAMES.contains(v4.getName())) continue;
                    throw new DashOError("Virtual annotation (" + v4.getName() + ") cannot be applied at the class level.  Fix this by re-creating the annotation within a new method entry within the class entry.  Use method pattern-matching to annotate only the appropriate methods.");
                }
                if (this.annotationVisitor.readSettings(v2)) break block4;
            }
            return;
        }
        throw new DashOError("Multiple instrumentation annotations of the same type are configured on the " + param1 + " class.");
    }

    private static String normalizeName(String param0) {
        if (param0.length() >= 4 && (param0.startsWith("get") || param0.startsWith("set")) && Character.isUpperCase(param0.charAt(3))) {
            return Introspector.decapitalize(param0.substring(3));
        }
        if (param0.length() < 3 || !param0.startsWith("is") || !Character.isUpperCase(param0.charAt(2))) {
            return param0;
        }
        return Introspector.decapitalize(param0.substring(2));
    }
}
