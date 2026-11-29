package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.text.DurationFormatter;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.exception.DashOException;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public final class LibrarySetLoader
implements ProjectClassCollector {
    private final LogPrintStream log;
    private final ProductInfo productInfo;

    public LibrarySetLoader(ProductInfo param1, LogPrintStream param2) {
        this.productInfo = param1;
        this.log = param2;
    }

    @Override
    public void clearCache() {
        DashoCommandRuntime.resetState();
    }

    @Override
    public Set<ClassInfo> collectClasses(ProjectConfig param1) throws IOException, DashOException {
        TaskProgressReporter.reportWarning(Messages.BUILD_PROJECT_ADVANCED);
        TaskProgressReporter.reportDebug(Messages.BUILD_PROJECT_ADVANCED);
        try {
            Set<ClassInfo> v2 = this.loadInternal(param1);
            return v2;
        }
        finally {
            TaskProgressReporter.reportInfo(Messages.BUILD_PROJECT_ADVANCED);
        }
    }

    private final Set<ClassInfo> loadInternal(ProjectConfig param1) throws IOException, DashOException {
        long v5;
        Set<ClassInfo> v4;
        DashoCommandRuntime.setProductInfo(this.productInfo, this.log);
        this.clearCache();
        long v2 = System.currentTimeMillis();
        if (!param1.isDebugOutputEnabled()) {
            v4 = DashoCommandRuntime.collectProjectClasses(param1);
            v5 = DashoCommandRuntime.computeRemainingDays(v2);
        } else {
            v4 = new HashSet<ClassInfo>();
            v5 = DashoCommandRuntime.computeLicenseExpiry(v2, param1);
        }
        if (!this.log.isPrintStackTraces()) {
            this.log.print("Total time: ");
            this.log.println(DurationFormatter.formatSeconds(v5 - v2));
        }
        return v4;
    }
}
