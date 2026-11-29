package com.preemptive.dasho;

import com.preemptive.dasho.FileAccessFactory;
import com.preemptive.dasho.FilePathCompactor;
import com.preemptive.dasho.JavaInstallationFactory;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.Platform;
import java.io.File;

public class JdkFileLocator
implements FilePathCompactor {
    private JavaInstallationFactory javaHomeLocator;
    private Platform platform;
    private FileAccessFactory fileLocator;

    public JdkFileLocator(JavaInstallationFactory param1, Platform param2, FileAccessFactory param3) {
        this.javaHomeLocator = param1;
        this.platform = param2;
        this.fileLocator = param3;
    }

    @Override
    public File getJavaExecutable(File param1) {
        File file;
        if (!this.platform.isMacOs()) {
            return param1;
        }
        File v2 = this.getToolsJar(param1);
        if (v2 != null) {
            file = v2;
            return file;
        }
        file = param1;
        return file;
    }

    @Override
    public File getJavacExecutable(File param1) {
        File v2;
        if (!this.platform.isMacOs()) {
            return param1;
        }
        if (param1.getName().equals("Home") && (v2 = param1.getParentFile()) != null && v2.getName().equals("Contents") && v2.getParentFile() != null) {
            return v2.getParentFile();
        }
        if (param1.getName().equals("Contents") && param1.getParentFile() != null) {
            return param1.getParentFile();
        }
        return param1;
    }

    private final File getToolsJar(File param1) {
        JdkHomeLayout v2 = this.javaHomeLocator.createInstallation(param1.getPath());
        if (v2.isValid()) {
            return param1;
        }
        File v3 = this.fileLocator.resolveChildFile(param1, "Contents");
        File v4 = param1;
        if (v3 != null) {
            v4 = v3;
        }
        if ((v2 = this.javaHomeLocator.createInstallation(v4.getPath())).isValid()) {
            return v4;
        }
        File v5 = this.fileLocator.resolveChildFile(v4, "Home");
        if (v5 != null) {
            v4 = v5;
        }
        if (!(v2 = this.javaHomeLocator.createInstallation(v4.getPath())).isValid()) {
            return null;
        }
        return v4;
    }
}

