package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.engine.InjectionReport;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.Collection;
import java.util.Iterator;

public class ResourceEncryptionOptions
extends InjectionReport {
    public ResourceEncryptionOptions(ProjectConfig param1, DashOClassPool param2, LogPrintStream param3) {
        super(param1, param2, param3);
    }

    @Override
    public final void validateOptions() throws DashOException {
        this.configureCipher();
        for (String v2 : this.configuration.getPackages()) {
            ClassInfo v3 = this.configuration.findClass(v2);
            v3.incrementReferenceCount();
            for (AbstractMemberInfo v5 : v3.getFields()) {
                DashoCommandRuntime.checkFieldRule(v3, (BytecodeMethodModel)v5);
            }
            for (BytecodeFieldModel v6 : v3.getMethods()) {
                v6.incrementReferenceCount();
            }
        }
        DashoCommandRuntime.runTransforms();
        this.reportUnusedChecks();
        DashoCommandRuntime.initializeLicense(true);
        this.configuration.addClasses(this.statistics.createDecrypters(this.configuration.getAllClassNames()));
    }

    private final void configureCipher() throws DashOException {
        if (!this.project.isNameMappingLoaded() || !this.project.isRemapRequired() && !this.project.isAnnotationProcessed()) {
            return;
        }
        String v1 = this.project.getOutputFileName();
        if (v1 != null) {
            SecretsWrapperGenerator.generate(this.logStream, this.project, this.configuration, "AES/CBC/PKCS5Padding", v1);
            return;
        }
        throw new DashOError("Resource Encryption is enabled but the secret key was not specified");
    }
}
