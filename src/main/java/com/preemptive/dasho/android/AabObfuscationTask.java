package com.preemptive.dasho.android;

import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.DestinationWriter;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.TransformationStep;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class AabObfuscationTask
extends TransformationStep {
    public static File homeDir = DashoInstallation.getInstance().getHomeDirectory();
    public File javaVersionsDir = new File(homeDir, "tools/javaVersions");
    private DestinationWriter apkTask;
    private File aabFile;
    private AndroidToolRunner processRunner;
    private static final File BUNDLETOOL_JAR = AabObfuscationTask.findBundletoolJar(homeDir);

    public AabObfuscationTask(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, DashOClassPool param5) {
        super(param1, param2, param3, param4);
        this.apkTask = new DestinationWriter(param1, param2, param3, param4, this.aabFile, param5);
        this.processRunner = new AndroidToolRunner(PlatformUtils.getInstance(), param3, param1, DashoInstallation.getInstance());
    }

    @Override
    public final void execute() throws IOException, DashOException {
        File v1 = this.config.getOutputDirectory();
        File v2 = this.config.getTempDirectory();
        boolean v3 = this.config.isMavenProject();
        if (v1 == null) throw new DashOException("Input or output AAB not configured");
        if (v2 == null) {
            throw new DashOException("Input or output AAB not configured");
        }
        File v4 = FileUtils.createTempDirectory("dasho_aab");
        FileUtils.unzip(v1, v4);
        this.config.setLogFile(v4);
        this.apkTask.execute();
        File v5 = new File(v4, "base");
        if (!v5.exists()) {
            throw new DashOException("Invalid AAB: base/ module not found");
        }
        this.buildBundle(v5, v2);
        this.validateBundle(v2);
        if (!v3) return;
        this.isDirectory(v2);
    }

    private final void validateBundle(File param1) throws DashOException {
        List<String> v2 = Arrays.asList(AndroidToolRunner.getToolSuffix(), "-jar", BUNDLETOOL_JAR.getAbsolutePath(), "validate", "--bundle=" + param1.getAbsolutePath());
        AndroidToolRunner.runTool(v2, "AAB validation failed");
    }

    private final void buildBundle(File param1, File param2) throws DashOException, IOException {
        String v3 = AndroidToolRunner.getToolSuffix();
        File v4 = new File(param1.getParentFile(), "base.zip");
        FileUtils.zipDirectory(param1, v4);
        List<String> v5 = Arrays.asList(v3, "-jar", BUNDLETOOL_JAR.getAbsolutePath(), "build-bundle", "--modules=" + v4.getAbsolutePath(), "--output=" + param2.getAbsolutePath(), "--overwrite");
        AndroidToolRunner.runTool(v5, "Failed to build AAB");
    }

    private static File findBundletoolJar(File param02) {
        File v1 = new File(param02, "tools/aabtool");
        File[] v2 = v1.listFiles((param0, param1) -> {
            if (!param1.startsWith("bundletool-all-")) return false;
            if (!param1.endsWith(".jar")) return false;
            return true;
        });
        if (v2 == null || v2.length == 0) {
            throw new IllegalStateException("bundletool jar not found in " + v1);
        }
        Arrays.sort(v2, (param0, param1) -> param1.getName().compareTo(param0.getName()));
        return v2[0];
    }
}
