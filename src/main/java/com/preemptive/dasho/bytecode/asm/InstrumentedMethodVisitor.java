package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.project.model.AbstractRenameRule;
import com.preemptive.dasho.project.model.CheckLocationMethodModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.FeatureSettings;
import com.preemptive.dasho.engine.protection.InsnRewriteState;
import com.preemptive.dasho.engine.InstrumentationAnnotationRegistry;
import com.preemptive.dasho.engine.InstrumentationContext;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.validation.ModeFlags;
import com.preemptive.dasho.support.concurrent.NameCallback;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.ProjectItemProvider;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.project.rules.ScopeSymbolTable;
import com.preemptive.dasho.engine.protection.ShelfLifeTransformFactory;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.bytecode.model.TypeSignatureFormatter;
import com.preemptive.exception.DashOError;
import java.lang.reflect.Modifier;
import java.util.List;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

public class InstrumentedMethodVisitor
extends InjectionMethodGenerator
implements NamedCheckable,
InstrumentationContext,
NameCallback {
    private static final Type THROWABLE_TYPE = Type.getTypeFromClass(Throwable.class);
    private final List<AbstractPatternRule> instrumentationPoints;
    private final ScopeSymbolTable annotationRegistry;
    private final ModeFlags methodRules;
    private final InsnRewriteState[] boundaryPoints;
    private final LogPrintStream log;
    private final int accessFlags;
    private final String methodName;
    private final String methodDescriptor;
    private final SupertypeAware classDefinition;
    private final FeatureSettings instrumentationConfig;
    private final InstrumentationGeneratorAdapter delegate;

    public InstrumentedMethodVisitor(LogPrintStream param1, ProjectConfig param2, SupertypeAware param3, ClassVisitor param4, MethodVisitor param5, int param6, String param7, String param8, ShelfLifeTransformFactory param9, List<AbstractPatternRule> param10, FeatureSettings param11, PropertyResolver param12) {
        super(589824, param5, param6, param7, param8);
        this.boundaryPoints = param9.createTransforms(param2.getClassEntryFactory());
        this.log = param1;
        this.accessFlags = param6;
        this.methodName = param7;
        this.methodDescriptor = TypeSignatureFormatter.getParameterTypes(param8);
        this.classDefinition = param3;
        this.instrumentationPoints = param10;
        this.instrumentationConfig = new FeatureSettings(param11);
        this.methodRules = new ModeFlags(param2);
        this.annotationRegistry = new InstrumentationAnnotationRegistry();
        this.delegate = new InstrumentationGeneratorAdapter(param1, param2, param3, param4, param5, param6, param7, param8, this.instrumentationConfig, param12);
    }

    @Override
    public void onMethodEnter() {
        InsnRewriteState[] v1 = this.boundaryPoints;
        int v2 = v1.length;
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= v2) {
                return;
            }
            InsnRewriteState v4 = v1[v3];
            if (v4 == null) continue;
            v4.rewriteFieldAccess(this.delegate);
            this.verifyStackState("onMethodEnter", 0, v4);
        }
    }

    @Override
    public void storeTimerStart(int param1) {
        Type v2 = param1 == 191 ? THROWABLE_TYPE : this.getReturnType();
        int v3 = this.delegate.getLocalIndex(param1);
        this.delegate.setFieldType(v2);
        for (InsnRewriteState v7 : this.boundaryPoints) {
            if (v7 == null) continue;
            v7.rewriteMethodAccess(this.delegate);
            this.verifyStackState("onMethodExit", v3, v7);
        }
        this.delegate.setFieldType(null);
        this.delegate.releaseLocalIndex(param1);
        assert (this.delegate.stackFrame.getStackSize() == 0) : "onMethodExit() - " + this.classDefinition.getName2() + "." + this.methodName + " - depth=" + this.delegate.stackFrame.getStackSize() + ", expected " + v3;
    }

    private final void verifyStackState(String param1, int param2, InsnRewriteState param3) {
        assert (this.delegate.stackFrames.size() == 1) : param1 + "() - " + this.classDefinition.getName2() + "." + this.methodName + " (" + param3.getClass().getName() + ") - size=" + this.delegate.stackFrames.size() + ", expected 1";
        assert (this.delegate.stackFrame.getStackSize() == param2) : param1 + "() - " + this.classDefinition.getName2() + "." + this.methodName + " (" + param3.getClass().getName() + ") - depth=" + this.delegate.stackFrame.getStackSize() + ", expected " + param2;
        {
            return;
        }
    }

    @Override
    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        ClassAnnotationVisitor classAnnotationVisitor;
        boolean v4;
        ClassName v3 = ClassName.fromDescriptor(param1);
        if (!this.annotationRegistry.isInstrumentationAnnotation(v3)) {
            return super.visitAnnotation(param1, param2);
        }
        if (this.methodRules.isPrimary()) {
            this.annotationRegistry.checkAnnotationOnMethod(v3, new ClassName(this.classDefinition.getName2()), this.methodName);
        }
        if ((v4 = Modifier.isAbstract(this.accessFlags)) || Modifier.isNative(this.accessFlags)) {
            String v5 = v4 ? "abstract" : "native";
            this.visitVarInsnName(v3.getDottedName() + " on " + v5 + " method is not supported");
        }
        classAnnotationVisitor = new ClassAnnotationVisitor(param1, this.instrumentationConfig, this.methodRules.isPrimary(), this.methodRules.isSecondary() ? null : super.visitAnnotation(param1, param2));
        return classAnnotationVisitor;
    }

    @Override
    public void endMethod() {
        this.validatePoints();
        super.endMethod();
    }

   private final void validatePoints() {
      for (AbstractPatternRule v2 : this.instrumentationPoints) {
         if (!v2.isExcludedFromOptimization()) {
            boolean v3 = v2.isInterface();

            for (Object v5 : v2.getEntries()) {
               if (v5 instanceof AbstractRenameRule) {
                  AbstractRenameRule v6 = (AbstractRenameRule)v5;
                  if (v6.matchesMethod(v3, this)) {
                     this.checkDuplicate(v2, v6);
                  }
               }
            }
         }
      }
   }

    public void checkDuplicate(AbstractPatternRule param1, AbstractRenameRule param2) {
        CheckLocationMethodModel v3;
        if (param2 instanceof ProjectItemProvider) {
            if (this.instrumentationConfig.readSettings((ProjectItemProvider)((Object)param2))) {
                throw new DashOError("Multiple instrumentation annotations of the same type are configured on the " + param1 + "." + param2 + " method.");
            }
        } else if (param2 instanceof CheckLocationMethodModel && this.instrumentationConfig.writeSettings((v3 = (CheckLocationMethodModel)param2).getMemberReference(), v3)) {
            throw new DashOError("Multiple checks of the same type are configured on the " + param1 + "." + param2 + " method.");
        }
    }

    @Override
    public SupertypeAware getClassDefinition() {
        return this.classDefinition;
    }

    @Override
    public String getMethodDescriptor() {
        return this.methodDescriptor;
    }

    @Override
    public String getName2() {
        return this.methodName;
    }

    @Override
    public int getSize() {
        return this.accessFlags;
    }

    @Override
    public void visitVarInsnName(String param1) {
        throw new DashOError(this.classDefinition.getName2() + "." + this.methodName + "(): " + param1);
    }
}
